package esperanza.energy;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** Registry of namespaced energy identifiers. Access on the game thread. */
public final class EnergyRegistry {
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
    private final Map<String, EnergyFramework.EnergyType> types = new HashMap<>();

    public EnergyFramework.EnergyType register(String id) {
        Objects.requireNonNull(id, "id");
        if (!ID.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid energy type ID: " + id);
        }
        var type = new EnergyFramework.EnergyType(id);
        if (types.putIfAbsent(id, type) != null) {
            throw new IllegalArgumentException("Energy type already registered: " + id);
        }
        return type;
    }

    public Optional<EnergyFramework.EnergyType> find(String id) {
        return Optional.ofNullable(types.get(Objects.requireNonNull(id, "id")));
    }
}
