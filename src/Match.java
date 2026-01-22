import java.sql.SQLOutput;
import java.util.Random;
import java.util.Scanner;


public class Match {
    private Batter batter;
    private BatSimulator sim;
    private Scanner sc;
    private Random random;

    // 점수 관련 변수
    private int myScore = 0;
    private int enemyScore = 0;

    public int getRandom() {
        int r = random.nextInt(100); // 0~99

        if (r < 40) return 0;          // 40%
        else if (r < 60) return 1;     // 20%
        else if (r < 72.5) return 2;
        else if (r < 85) return 3;
        else if (r < 90) return 4;
        else if (r < 94) return 5;
        else if (r < 97) return 6;
        else if (r < 99) return 7;
        else return 8;
    }

    public Match(Batter batter, BatSimulator sim, Scanner sc, Random random) {
        this.batter = batter;
        this.sim = sim;
        this.sc = sc;
        this.random = random;
    }


    // 9이닝 게임
    public void play9Innings() {
        System.out.println("=== 9이닝 경기 시작 ===");
        System.out.println("내 타자: " + batter);
        System.out.println("상대팀 득점: 이닝마다 0~8점 랜덤");
        System.out.println();

        int select = 0;
        while (true) {
            System.out.println("초/말 공격을 선택하세요.(1 or 2 입력).");
            System.out.println("1) 초 공격 선택 2) 말 공격 선택");
            select = sc.nextInt();
            if (select == 1) break;
            if (select == 2) break;
            System.out.println("잘못 입력하셨습니다. 1과 2 중에서 선택하세요,");
        }

        String s = select==1 ? "초" : "말";
        String s_enemy = select==1 ? "말" : "초";

        for (int inning = 1; inning <= 9; inning++) {

            System.out.println("----- [" + inning + "회" + s +"] -----");

            if(select == 2) {
                int enemyRuns = getRandom();
                enemyScore += enemyRuns;

                System.out.printf("[" + inning + "회" + s_enemy + " 공격 종료] 상대방 득점: +%d   |  스코어: 나 %d - %d 상대%n",
                        inning, enemyRuns, myScore, enemyScore);
            }

            int myRuns = playMyInning(inning);
            myScore += myRuns;

            System.out.printf("[%d회" + s + " 종료] 내 득점: +%d    |  스코어: 나 %d - %d 상대%n",
                    inning, myRuns, myScore, enemyScore);

            if(select == 1) {
                int enemyRuns = getRandom();
                enemyScore += enemyRuns;

                System.out.printf("[" + inning + "회" + s_enemy + " 공격 종료] 상대방 득점: +%d    |  스코어: 나 %d - %d 상대%n"
                        ,inning, enemyRuns, myScore, enemyScore);
            }
            System.out.println();
        }

        System.out.println("=== 경기 종료 ===");
        System.out.printf("최종 스코어: 나 %d - %d 상대%n", myScore, enemyScore);

        if (myScore > enemyScore) {
            System.out.println("결과: 승리");
        } else if (myScore < enemyScore) {
            System.out.println("결과: 패배");
        } else {
            System.out.println("결과: 무승부");
        }
    }

    public int playMyInning(int inning) {
        // 공격 이닝 세팅
        InningState state = new InningState();
        int score = 0;
        int pa = 0;

        System.out.println();

        while (!state.isOver()) {
            pa++;

            BatStyle style = readStyle(sc);
            BatResult result = sim.play(batter, style);

            switch (result) {
                // 땅볼 -> 아웃카운트 추가만
                case GROUND_OUT -> {
                    state.addOut();
                    System.out.printf("[타석 %d] 땅볼 아웃!  (%s)  아웃:%d  주자:%s  점수:%d%n",
                            pa, style, state.getOuts(), state.baseString(), score);
                    System.out.println();
                }
                // 플라이 아웃 -> 아웃카운트 추가만
                case FLY_OUT -> {
                    state.addOut();
                    System.out.printf("[타석 %d] 플라이 아웃!  (%s)  아웃:%d  주자:%s  점수:%d%n",
                            pa, style, state.getOuts(), state.baseString(), score);
                    System.out.println();
                }
                // 1루타
                case SINGLE -> {
                    int runs = state.applySingle();
                    score += runs;
                    System.out.printf("[타석 %d] 1루타!  (%s)  득점:+%d  아웃:%d  주자:%s  점수:%d%n",
                            pa, style, runs, state.getOuts(), state.baseString(), score);
                    System.out.println();
                }
                // 2루타
                case DOUBLE -> {
                    int runs = state.applyDouble();
                    score += runs;
                    System.out.printf("[타석 %d] 2루타!  (%s)  득점:+%d  아웃:%d  주자:%s  점수:%d%n",
                            pa, style, runs, state.getOuts(), state.baseString(), score);
                    System.out.println();
                }
                // 3루타
                case TRIPLE -> {
                    int runs = state.applyTriple();
                    score += runs;
                    System.out.printf("[타석 %d] 3루타!  (%s)  득점:+%d  아웃:%d  주자:%s  점수:%d%n",
                            pa, style, runs, state.getOuts(), state.baseString(), score);
                    System.out.println();
                }
                // 홈런
                case HOME_RUN -> {
                    int runs = state.applyHomeRun();
                    score += runs;
                    System.out.printf("[타석 %d] 홈런!  (%s)  득점:+%d  아웃:%d  주자:%s  점수:%d%n",
                            pa, style, runs, state.getOuts(), state.baseString(), score);
                    System.out.println();
                }
            }
        }

        System.out.println();
        return score;
    }

    private static BatStyle readStyle(Scanner sc) {
        while (true) {
            System.out.println("스타일을 선택하세요.(1,2,3 중 선택)");
            System.out.println("1) 일반 타격, 2) 정밀 타격, 3) 파워 타격");
            int x = sc.nextInt();
            if (x == 1) return BatStyle.NORMAL;
            if (x == 2) return BatStyle.PRECISION;
            if (x == 3) return BatStyle.POWER;
            System.out.println("잘못 입력하셨습니다. 1~3 중에서 선택하세요.");
        }
    }
}