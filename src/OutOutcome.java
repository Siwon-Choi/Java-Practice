public abstract class OutOutcome extends BatOutcome {

    @Override
    public int apply(InningState state, Batter batter) {
        state.addOut();
        return 0;
    }
}
