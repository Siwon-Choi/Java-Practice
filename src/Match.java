import java.util.Random;
import java.util.Scanner;

public class Match {
    private final Batter batter;
    private final BatSimulator sim;

    private final Scanner sc;
    private final Random random;
    private final InputHandler input;
    private final StealSystem stealSystem;
    private final InningRenderer renderer;

    // 점수 관련 변수
    private int myScore = 0;
    private int enemyScore = 0;

    public Match(Batter batter, BatSimulator sim, Scanner sc, Random random) {
        this.batter = batter;
        this.sim = sim;
        this.sc = sc;
        this.random = random;
        this.input = new InputHandler(sc);
        this.stealSystem = new StealSystem(random, input);
        this.renderer = new DiamondRenderer();
    }

    // 상대팀 이닝 득점 랜덤(0~8)
    public int getRandom() {
        int r = random.nextInt(100);
        if (r < 50) return 0;
        else if (r < 70) return 1;
        else if (r < 80) return 2;
        else if (r < 85) return 3;
        else if (r < 90) return 4;
        else if (r < 94) return 5;
        else if (r < 97) return 6;
        else if (r < 99) return 7;
        else return 8;
    }

    // 희생플라이(태그업) 처리
    private int handleSacFlyTagUpIfPossible(InningState state, BatOutcome outcome) {
        if (!(outcome instanceof FlyOutOutcome)) return 0;
        if (!state.hasRunner(2)) return 0;
        if (state.isOver()) return 0;

        boolean want = input.readYesNo("3루 주자 태그업(희생플라이)을 시도하시겠습니까?");
        if (!want) return 0;

        // 확률: 타자 주력 기반 (너가 말한 방식)
        int chance = clamp(batter.getSpd() - 30, 0, 100);
        boolean safe = random.nextInt(100) < chance;

        if (safe) System.out.printf("태그업 성공! (확률 %d%%) 3루 주자 득점!%n", chance);
        else System.out.printf("태그업 실패! (확률 %d%%) 3루 주자 홈에서 아웃!%n", chance);

        int tagRuns = state.tryTagUpFromThird(safe);
        if (tagRuns > 0) System.out.println("희생플라이로 득점 +1!");

        return tagRuns;
    }

    private int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // 9이닝 게임
    public void play9Innings() {
        System.out.println("=== 9이닝 경기 시작 ===");
        System.out.println("내 타자: " + batter);
        System.out.println("상대팀 득점: 이닝마다 0~8점 랜덤");
        System.out.println();

        int select = input.readIntInRange(
                "초/말 공격을 선택하세요.\n1) 초 공격 선택  2) 말 공격 선택",
                1, 2
        );

        String s = (select == 1) ? "초" : "말";
        String sEnemy = (select == 1) ? "말" : "초";

        for (int inning = 1; inning <= 9; inning++) {
            if (select == 2) {
                int enemyRuns = getRandom();
                enemyScore += enemyRuns;
                System.out.printf(
                        "----- [%d회%s] -----%n[상대방 공격 종료] 상대방 득점:+%d | 스코어: 나 %d - %d 상대%n%n",
                        inning, sEnemy, enemyRuns, myScore, enemyScore
                );
            }

            System.out.printf("----- [%d회%s] -----%n", inning, s);

            int myRuns = playMyInning(inning, s);
            myScore += myRuns;

            System.out.printf("[%d회%s 종료] 내 득점:+%d | 스코어: 나 %d - %d 상대%n",
                    inning, s, myRuns, myScore, enemyScore);

            if (select == 1) {
                int enemyRuns = getRandom();
                enemyScore += enemyRuns;
                System.out.printf(
                        "----- [%d회%s] -----%n[상대방 공격 종료] 상대방 득점:+%d | 스코어: 나 %d - %d 상대%n%n",
                        inning, sEnemy, enemyRuns, myScore, enemyScore
                );
            }

            System.out.println();
        }

        System.out.println("=== 경기 종료 ===");
        System.out.printf("최종 스코어: 나 %d - %d 상대%n", myScore, enemyScore);

        if (myScore > enemyScore) System.out.println("결과: 승리");
        else if (myScore < enemyScore) System.out.println("결과: 패배");
        else System.out.println("결과: 무승부");
    }

    public int playMyInning(int inning, String half) {
        InningState state = new InningState();
        int inningScore = 0;
        int pa = 0;

        System.out.println();

        while (!state.isOver()) {
            pa++;

            while (state.anyRunnerOnBase() && !state.isOver()) {
                int stealRuns = stealSystem.trySteal(state);

                if (stealRuns >= 0) {
                    inningScore += stealRuns;
                    // 도루 후 베이스 2D 출력
                    renderer.render(state, inning, half, pa, inningScore, myScore + inningScore);
                }
                else{
                    break;
                }
            }


            if (state.isOver()) break;

            BatStyle style = readStyle();
            BatOutcome outcome = sim.play(batter, style);

            int runs = outcome.apply(state, batter);
            inningScore += runs;

            // 타격 직후 출력
            System.out.printf("[%d회%s-%d타석] %s (%s)%n득점:+%d  아웃:%d%n",
                    inning, half, pa, outcome.name(), style, runs, state.getOuts());
            renderer.render(state, inning, half, pa, inningScore, myScore + inningScore);

            // 희생플라이 태그업은 "플라이아웃 적용 후"에 체크
            int extraRuns = handleSacFlyTagUpIfPossible(state, outcome);
            if (extraRuns != 0) {
                inningScore += extraRuns;
                // 태그업 후 출력
                renderer.render(state, inning, half, pa, inningScore, myScore + inningScore);
            }
        }

        System.out.printf(">> %d회%s 내 공격 종료! (이닝 득점: %d)%n", inning, half, inningScore);
        return inningScore;
    }

    private BatStyle readStyle() {
        int x = input.readIntInRange(
                "타격 스타일을 선택하세요.\n1) 일반 타격  2) 정밀 타격  3) 파워 타격",
                1, 3
        );

        if (x == 1) return BatStyle.NORMAL;
        if (x == 2) return BatStyle.PRECISION;
        return BatStyle.POWER;
    }
}
