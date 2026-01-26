public class BattingDecision {
    private final InputHandler input;

    public BattingDecision(InputHandler input) {
        this.input = input;
    }

    public BatStyle chooseStyle() {
        int x = input.readIntInRange(
                "타격 스타일을 선택하세요.\n1) 일반 타격  2) 정밀 타격  3) 파워 타격",
                1, 3
        );

        if (x == 1) return BatStyle.NORMAL;
        if (x == 2) return BatStyle.PRECISION;
        return BatStyle.POWER;
    }
}
