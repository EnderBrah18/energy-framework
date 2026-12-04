package esperanza.energy;

/** Public contract for single-type storage, accessed on the game thread.
 * Implementations must return the actual amount processed, between zero and
 * the requested amount, and reject negative requests.
 */
public interface EnergyStorage {
    EnergyFramework.EnergyType type();
    long capacity();
    long stored();
    long insert(long amount);
    long consume(long amount);
}
