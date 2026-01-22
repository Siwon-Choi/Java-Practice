public class InningState {
    // 1루, 2루, 3루 설정
    private final boolean[] bases = new boolean[3];
    private int outs = 0;

    public boolean isOver() {
        return outs >= 3;
    }

    public int getOuts() {
        return outs;
    }

    public void addOut() {
        if (outs < 3) outs++;
    }

    // 1루타: 모두 한 칸씩, 3루 득점
    public int applySingle() {
        int runs = 0;
        if (bases[2]) runs++;

        bases[2] = bases[1];
        bases[1] = bases[0];
        bases[0] = true;

        return runs;
    }

    // 2루타:
    // - 3루 득점, 2루 득점
    // - 1루 주자는 3루
    // - 타자는 2루
    public int applyDouble() {
        int runs = 0;
        if (bases[2]) runs++;
        if (bases[1]) runs++;

        boolean oldOn1 = bases[0];

        bases[2] = oldOn1; // 1루 -> 3루
        bases[1] = true;   // 타자 -> 2루
        bases[0] = false;  // 1루 비움

        return runs;
    }

    // 3루타:
    // - 기존 주자 전원 득점
    // - 타자만 3루
    public int applyTriple() {
        int runs = 0;
        for (boolean b : bases) if (b) runs++;

        bases[0] = false;
        bases[1] = false;
        bases[2] = true; // 타자 3루

        return runs;
    }

    // 홈런:
    // - 베이스에 있는 주자 + 타자 득점
    // - 베이스 비움
    public int applyHomeRun() {
        int runs = 1; // 타자 1점
        for (boolean b : bases) if (b) runs++;

        bases[0] = bases[1] = bases[2] = false;
        return runs;
    }

    public String baseString() {
        return String.format("1루%s 2루%s 3루%s",
                bases[0] ? "O" : "X",
                bases[1] ? "O" : "X",
                bases[2] ? "O" : "X");
    }
}
