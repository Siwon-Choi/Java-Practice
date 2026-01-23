public class TripleOutcome extends HitOutcome {
    @Override
    public String name() {
        return "3루타";
    }

    @Override
    public int apply(InningState state, Batter batter) {
        return state.applyTriple(batter);
    }
}
