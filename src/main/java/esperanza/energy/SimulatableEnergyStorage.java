package esperanza.energy;

/** Optional extension for storage supporting side-effect-free previews.
 * Preview results must match execution if state has not changed.
 * Limits are per operation, not per tick.
 */
public interface SimulatableEnergyStorage extends EnergyStorage {
    long simulateInsert(long amount);
    long simulateConsume(long amount);
}
