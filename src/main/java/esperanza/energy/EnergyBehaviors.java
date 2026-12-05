package esperanza.energy;

import java.math.BigInteger;
import java.util.Objects;
import java.util.function.Consumer;
import esperanza.energy.EnergyFramework.Storage;
import esperanza.energy.EnergyFramework.EnergyType;

/** Explicit game-thread operations; no global ticking or implicit energy creation. */
public final class EnergyBehaviors {
    private EnergyBehaviors() {}
    public enum Kind { REGENERATION, CONVERSION }
    public record Event(Kind kind, EnergyType source, EnergyType target, long consumed, long produced) {}
    /** Rational multiplier, rounded down, saturated at the long boundary. */
    public record Modifier(long numerator, long denominator) {
        public Modifier {
            if (numerator < 0 || denominator <= 0) throw new IllegalArgumentException("Invalid multiplier");
        }
        public long apply(long amount) {
            if (amount < 0) throw new IllegalArgumentException("Negative amount");
            if (amount == 0 || numerator == 0) return 0;
            if (numerator == denominator) return amount;
            if (amount <= Long.MAX_VALUE / numerator) return amount * numerator / denominator;
            return BigInteger.valueOf(amount).multiply(BigInteger.valueOf(numerator))
                .divide(BigInteger.valueOf(denominator)).min(BigInteger.valueOf(Long.MAX_VALUE)).longValueExact();
        }
    }
    public record Conversion(EnergyType source, EnergyType target, long input, long output) {
        public Conversion {
            Objects.requireNonNull(source); Objects.requireNonNull(target);
            if (source.equals(target) || input <= 0 || output <= 0) throw new IllegalArgumentException("Invalid conversion");
        }
    }
    public record Result(long consumed, long produced) {}
    /** Caller controls tick interval. Listener runs after commit and only for nonzero changes. */
    public static long regenerate(Storage target, long base, Modifier modifier, Consumer<Event> listener) {
        Objects.requireNonNull(listener);
        long produced = target.insert(modifier.apply(base));
        if (produced > 0) listener.accept(new Event(Kind.REGENERATION, null, target.type(), 0, produced));
        return produced;
    }
    /** Whole batches only; preview honors both operation limits. */
    public static Result preview(Storage source, Storage target, Conversion rule, long maxInput) {
        if (maxInput < 0) throw new IllegalArgumentException("Negative amount");
        Objects.requireNonNull(rule);
        if (source == target || !source.type().equals(rule.source()) || !target.type().equals(rule.target())) return new Result(0,0);
        long batches = Math.min(source.simulateConsume(maxInput) / rule.input(),
            target.simulateInsert(Long.MAX_VALUE) / rule.output());
        return new Result(batches * rule.input(), batches * rule.output());
    }
    public static Result convert(Storage source, Storage target, Conversion rule, long maxInput, Consumer<Event> listener) {
        Objects.requireNonNull(listener);
        Result result = preview(source, target, rule, maxInput);
        if (result.consumed() == 0) return result;
        source.consume(result.consumed());
        target.insert(result.produced());
        listener.accept(new Event(Kind.CONVERSION, source.type(), target.type(), result.consumed(), result.produced()));
        return result;
    }
}
