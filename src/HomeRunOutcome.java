public class HomeRunOutcome extends HitOutcome {
    @Override
    public String name() {
        return "홈런";
    }

    @Override
    public int apply(InningState state, Batter batter) {
        return state.applyHomeRun(batter);
    }
}
