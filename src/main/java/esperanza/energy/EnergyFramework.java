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

    /** Immutable persistence payload; format version belongs to the serializer. */
    public record Snapshot(String typeId, long stored) {
        public Snapshot {
            Objects.requireNonNull(typeId);
            if (stored < 0) throw new IllegalArgumentException("Negative stored energy");
        }
    }

    public static final class Storage implements SimulatableEnergyStorage {
        private final EnergyType type;
        private final long capacity;
        private long stored;
        private final long maxInsert;
        private final long maxConsume;

        public Storage(EnergyType type, long capacity) {
            this(type, capacity, Long.MAX_VALUE, Long.MAX_VALUE);
        }

        public Storage(EnergyType type, long capacity, long maxInsert, long maxConsume) {
            this.type = Objects.requireNonNull(type);
            this.maxInsert = nonNegative(maxInsert);
            this.maxConsume = nonNegative(maxConsume);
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

        public Snapshot snapshot() { return new Snapshot(type.id(), stored); }

        /** Restore exact balance, bypassing operation limits, without changing configuration. */
        public void restore(Snapshot snapshot) {
            Objects.requireNonNull(snapshot);
            if (!type.id().equals(snapshot.typeId()) || snapshot.stored() > capacity) {
                throw new IllegalArgumentException("Incompatible energy snapshot");
            }
            stored = snapshot.stored();
        }

        public long maxInsert() { return maxInsert; }
        public long maxConsume() { return maxConsume; }

        public long simulateInsert(long amount) {
            return Math.min(Math.min(nonNegative(amount), maxInsert), capacity - stored);
        }

        public long simulateConsume(long amount) {
            return Math.min(Math.min(nonNegative(amount), maxConsume), stored);
        }

        public long insert(long amount) {
            long accepted = simulateInsert(amount);
            stored += accepted;
            return accepted;
        }

        public long consume(long amount) {
            long consumed = simulateConsume(amount);
            stored -= consumed;
            return consumed;
        }

        public long simulateTransferTo(Storage destination, long amount) {
            nonNegative(amount);
            Objects.requireNonNull(destination);
            if (destination == this || !type.equals(destination.type)) {
                return 0;
            }
            return destination.simulateInsert(simulateConsume(amount));
        }

        public long transferTo(Storage destination, long amount) {
            long transferred = simulateTransferTo(destination, amount);
            destination.stored += transferred;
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
