import java.util.Random;
import java.util.Scanner;

public class Match {
    private final Batter batter;
    private final BatSimulator sim;

    // 사실상 InputHandler가 쓰므로 sc 필드는 없어도 됨 (원하면 제거 가능)
    private final Scanner sc;

    private final Random random;
    private final InputHandler input;

    private final StealSystem stealSystem;
    private final SacFlySystem sacFlySystem;
    private final BattingDecision battingDecision;
    private final InningRenderer renderer;

    private final MatchConfig config;
    private final EnemyScorePolicy enemyPolicy;

    // 반이닝 엔진(내 공격을 수행)
    private final HalfInning halfInning;

    private int myScore = 0;
    private int enemyScore = 0;

    public Match(Batter batter, BatSimulator sim, Scanner sc, Random random,
                 MatchConfig config, InningRenderer renderer) {
        this.batter = batter;
        this.sim = sim;
        this.sc = sc;
        this.random = random;

        this.input = new InputHandler(sc);

        this.stealSystem = new StealSystem(random, input);
        this.sacFlySystem = new SacFlySystem(random, input);
        this.battingDecision = new BattingDecision(input);

        this.config = config;
        this.renderer = renderer;

        this.enemyPolicy = new WeightedEnemyScorePolicy(config.enemyRunWeights());

        this.halfInning = new HalfInning(
                batter, sim, stealSystem, sacFlySystem, battingDecision, renderer
        );
    }

    public void playGame() {
        System.out.println("=== 경기 시작 ===");
        System.out.println("총 이닝: " + config.totalInnings());
        System.out.println("난이도: " + config.difficulty());
        System.out.println("내 타자: " + batter);
        System.out.println();

        int select = input.readIntInRange(
                "초/말 공격을 선택하세요.\n1) 초 공격 선택  2) 말 공격 선택",
                1, 2
        );

        String myHalf = (select == 1) ? "초" : "말";
        String enemyHalf = (select == 1) ? "말" : "초";

        for (int inning = 1; inning <= config.totalInnings(); inning++) {

            // 내가 '말' 공격이면 상대가 먼저 침
            if (select == 2) {
                enemyScore += enemyPolicy.generateRuns(random, inning);
                System.out.printf(
                        "----- [%d회%s] -----%n[상대방 공격 종료] | 스코어: 나 %d - %d 상대%n%n",
                        inning, enemyHalf, myScore, enemyScore
                );
            }

            // 내 공격(반이닝)
            System.out.printf("----- [%d회%s] -----%n", inning, myHalf);

            int myRuns = halfInning.play(inning, myHalf, myScore);
            myScore += myRuns;

            System.out.printf("[%d회%s 종료] 내 득점:+%d | 스코어: 나 %d - %d 상대%n",
                    inning, myHalf, myRuns, myScore, enemyScore);

            // 내가 '초' 공격이면 상대가 뒤에 침
            if (select == 1) {
                enemyScore += enemyPolicy.generateRuns(random, inning);
                System.out.printf(
                        "----- [%d회%s] -----%n[상대방 공격 종료] | 스코어: 나 %d - %d 상대%n%n",
                        inning, enemyHalf, myScore, enemyScore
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
}
