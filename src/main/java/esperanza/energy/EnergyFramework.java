package esperanza.energy;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** In-memory energy registry. Use from the game thread. */
public final class EnergyFramework {
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
    private final Map<String, EnergyType> types = new HashMap<>();

    public EnergyType register(String id) {
        if (!ID.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid energy type ID: " + id);
        }
        EnergyType type = new EnergyType(id);
        if (types.putIfAbsent(id, type) != null) {
            throw new IllegalArgumentException("Energy type already registered: " + id);
        }
        return type;
    }

    public Optional<EnergyType> find(String id) {
        return Optional.ofNullable(types.get(id));
    }

    public static final class EnergyType {
        private final String id;

        private EnergyType(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }

    public static final class Storage {
        private final EnergyType type;
        private final long capacity;
        private long stored;

        public Storage(EnergyType type, long capacity) {
            this.type = Objects.requireNonNull(type);
            this.capacity = nonNegative(capacity);
        }

        public EnergyType type() {
            return type;
        }

        public long capacity() {
            return capacity;
        }

        public long stored() {
            return stored;
        }

        public long insert(long amount) {
            long accepted = Math.min(nonNegative(amount), capacity - stored);
            stored += accepted;
            return accepted;
        }

        public long consume(long amount) {
            long consumed = Math.min(nonNegative(amount), stored);
            stored -= consumed;
            return consumed;
        }

        public long transferTo(Storage destination, long amount) {
            nonNegative(amount);
            if (destination == this || destination.type != type) {
                return 0;
            }
            long transferred = destination.insert(Math.min(amount, stored));
            stored -= transferred;
            return transferred;
        }

        private static long nonNegative(long amount) {
            if (amount < 0) {
                throw new IllegalArgumentException("Energy quantity cannot be negative");
            }
            return amount;
        }
    }
}
