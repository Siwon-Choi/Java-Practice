public class DoubleOutcome extends HitOutcome {
    @Override
    public String name() {
        return "2루타";
    }

    @Override
    public int apply(InningState state, Batter batter) {
        return state.applyDouble(batter);
    }
}
