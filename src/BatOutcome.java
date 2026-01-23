    public abstract class BatOutcome {
        public abstract String name();

        public abstract int apply(InningState state, Batter batter);
    }
