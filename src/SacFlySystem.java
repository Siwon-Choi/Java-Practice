import java.util.Random;

public class SacFlySystem {
    private final Random random;
    private final InputHandler input;

    public SacFlySystem(Random random, InputHandler input) {
        this.random = random;
        this.input = input;
    }

    /**
     * 희생플라이(태그업) 처리
     * @return 태그업으로 추가된 득점(보통 0 또는 1)
     */
    public int trySacFlyTagUp(InningState state, BatOutcome outcome) {
        // 1) 플라이아웃이 아니면 태그업 이벤트 자체가 없음
        if (!(outcome instanceof FlyOutOutcome)) return 0;

        // 2) 3루 주자가 있어야 함 (여기서 2 = 3루 인덱스라고 가정)
        if (!state.hasRunner(2)) return 0;

        // 3) 이미 이닝 종료면 불가
        if (state.isOver()) return 0;

        // 4) 3루 주자 객체 가져오기
        //    InningState에 이 메소드가 없으면 아래 "InningState 수정" 참고
        Batter runnerOnThird = state.getRunner(2);
        if (runnerOnThird == null) return 0; // 안전장치

        // 5) 플레이어 선택
        boolean want = input.readYesNo("3루 주자 태그업(희생플라이)을 시도하시겠습니까?");
        if (!want) return 0;

        // 6) 성공 확률: 3루 주자 스피드 기반
        int chance = clamp(runnerOnThird.getSpd(), 5, 95); // 너무 극단값 방지(선택)
        boolean safe = random.nextInt(100) < chance;

        if (safe) {
            System.out.printf("태그업 성공! (주자:%s, 확률 %d%%) 3루 주자 득점!%n",
                    runnerOnThird.getName(), chance);
        } else {
            System.out.printf("태그업 실패! (주자:%s, 확률 %d%%) 3루 주자 홈에서 아웃!%n",
                    runnerOnThird.getName(), chance);
        }

        // 7) 상태 적용: 3루 주자 홈 쇄도 처리
        int tagRuns = state.tryTagUpFromThird(safe);

        if (tagRuns > 0) System.out.println("희생플라이로 득점 +1!");
        return tagRuns;
    }

    private int clamp(int v, int lo, int hi) {
        if (v < lo) return lo;
        if (v > hi) return hi;
        return v;
    }
}
