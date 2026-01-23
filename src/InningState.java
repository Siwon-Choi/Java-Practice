import java.util.Set;

public class InningState {
    private final Batter[] bases = new Batter[3];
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

    public boolean anyRunnerOnBase() {
        return bases[0] != null || bases[1] != null || bases[2] != null;
    }

    public boolean hasRunner(int baseIdx) {
        return bases[baseIdx] != null;
    }

    public Batter getRunner(int baseIdx) {
        return bases[baseIdx];
    }


    public String baseString() {
        return String.format("1루%s 2루%s 3루%s",
                bases[0] != null ? "O" : "X",
                bases[1] != null ? "O" : "X",
                bases[2] != null ? "O" : "X");
    }

    // 안타 적용 (타자 인자로 받음)
    public int applySingle(Batter batter) {
        int runs = 0;
        if (bases[2] != null) runs++;

        bases[2] = bases[1];
        bases[1] = bases[0];
        bases[0] = batter;

        return runs;
    }

    public int applyDouble(Batter batter) {
        int runs = 0;
        if (bases[2] != null) runs++;
        if (bases[1] != null) runs++;

        Batter oldOn1 = bases[0];

        bases[2] = oldOn1;
        bases[1] = batter;
        bases[0] = null;

        return runs;
    }

    public int applyTriple(Batter batter) {
        int runs = 0;
        for (Batter b : bases) if (b != null) runs++;

        bases[0] = null;
        bases[1] = null;
        bases[2] = batter;

        return runs;
    }

    public int applyHomeRun(Batter batter) {
        int runs = 1;
        for (Batter b : bases) if (b != null) runs++;

        bases[0] = bases[1] = bases[2] = null;
        return runs;
    }

    // ===== 도루 적용 =====
    public int applyStealMove(Set<Integer> movingBases, int leadBase, boolean leadSafe) {
        int runs = 0;
        Batter[] next = new Batter[]{bases[0], bases[1], bases[2]};

        // 움직이는 애들은 원래 자리 비우기
        for (int b : movingBases) next[b] = null;

        // 뒤에서부터 이동
        for (int b = 2; b >= 0; b--) {
            if (!movingBases.contains(b)) continue;

            Batter runner = bases[b];
            if (runner == null) continue;

            if (b == leadBase && !leadSafe) { // 리드만 아웃 가능
                addOut();
                continue;
            }

            if (b == 2) runs++;              // 3루 -> 홈
            else next[b + 1] = runner;        // b -> b+1
        }

        bases[0] = next[0];
        bases[1] = next[1];
        bases[2] = next[2];

        return runs;
    }

    public int tryTagUpFromThird(boolean safe) {
        // 3루 주자 없으면 아무 것도 안 함
        if (bases[2] == null) return 0;

        if (safe) {
            // 성공: 득점
            bases[2] = null;
            return 1;
        } else {
            // 실패: 홈에서 아웃(추가 아웃 1개)
            bases[2] = null;
            addOut();
            return 0;
        }
    }
}
