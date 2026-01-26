public class HalfInning {
    private final Batter batter;
    private final BatSimulator sim;
    private final StealSystem stealSystem;
    private final SacFlySystem sacFlySystem;
    private final BattingDecision battingDecision;
    private final InningRenderer renderer;

    public HalfInning(
            Batter batter,
            BatSimulator sim,
            StealSystem stealSystem,
            SacFlySystem sacFlySystem,
            BattingDecision battingDecision,
            InningRenderer renderer
    ) {
        this.batter = batter;
        this.sim = sim;
        this.stealSystem = stealSystem;
        this.sacFlySystem = sacFlySystem;
        this.battingDecision = battingDecision;
        this.renderer = renderer;
    }

    /**
     * @param inning 현재 이닝
     * @param half "초"/"말"
     * @param totalScoreBeforeInning 이 반이닝 시작 시점의 내 총점(= myScore)
     * @return 이 반이닝 득점
     */
    public int play(int inning, String half, int totalScoreBeforeInning) {
        InningState state = new InningState();
        int inningScore = 0;
        int pa = 0;

        System.out.println();

        while (!state.isOver()) {
            pa++;

            // 1) 주자 있으면 도루 시도 루프
            while (state.anyRunnerOnBase() && !state.isOver()) {
                int stealRuns = stealSystem.trySteal(state);

                // -1 같은 값이면 "도루 시도 안 함/중단" 의미로 사용 중인 듯
                if (stealRuns < 0) break;

                inningScore += stealRuns;
                renderer.render(state, inning, half, pa, inningScore, totalScoreBeforeInning + inningScore);
            }

            if (state.isOver()) break;

            // 2) 타격
            BatStyle style = battingDecision.chooseStyle();
            BatOutcome outcome = sim.play(batter, style);

            int runs = outcome.apply(state, batter);
            inningScore += runs;

            System.out.printf("[%d회%s-%d타석] %s (%s)%n득점:+%d  아웃:%d%n",
                    inning, half, pa, outcome.name(), style, runs, state.getOuts());
            renderer.render(state, inning, half, pa, inningScore, totalScoreBeforeInning + inningScore);

            // 3) 희생플라이(플라이아웃 적용 후) 체크
            int extraRuns = sacFlySystem.trySacFlyTagUp(state, outcome);
            if (extraRuns != 0) {
                inningScore += extraRuns;
                renderer.render(state, inning, half, pa, inningScore, totalScoreBeforeInning + inningScore);
            }
        }

        System.out.printf(">> %d회%s 내 공격 종료! (이닝 득점: %d)%n", inning, half, inningScore);
        return inningScore;
    }
}
