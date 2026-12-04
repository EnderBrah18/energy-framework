package esperanza.energy;

import java.util.Objects;
import java.util.Optional;

/** In-memory energy registry. Use from the game thread. */
public final class EnergyFramework {
    private static final EnergyRegistry GLOBAL = new EnergyRegistry();
    private final EnergyRegistry registry;

    /** Isolated registry, retained for compatibility and tests. */
    public EnergyFramework() {
        this(new EnergyRegistry());
    }

    public EnergyFramework(EnergyRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    /** Shared registry for integrations. Register each identifier once. */
    public static EnergyRegistry globalRegistry() {
        return GLOBAL;
    }

    public EnergyType register(String id) {
        return registry.register(id);
    }

    public Optional<EnergyType> find(String id) {
        return registry.find(id);
    }

    public static final class EnergyType {
        private final String id;

        EnergyType(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        @Override public boolean equals(Object other) {
            return other instanceof EnergyType type && id.equals(type.id);
        }

        @Override public int hashCode() { return id.hashCode(); }

        @Override public String toString() { return id; }
    }

    public static final class Storage implements EnergyStorage {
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
            if (destination == this || !type.equals(destination.type)) {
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
