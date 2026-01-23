public class SingleOutcome extends HitOutcome {
    @Override
    public String name() {
        return "1루타";
    }

    @Override
    public int apply(InningState state, Batter batter) {
        return state.applySingle(batter);
    }
}
