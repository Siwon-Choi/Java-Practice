import java.util.*;

public class StealSystem {
    private final Random random;
    private final InputHandler input;

    private static final int[] PENALTY = {0, 20, 70}; // 1루,2루,3루

    public StealSystem(Random random, InputHandler input) {
        this.random = random;
        this.input = input;
    }

    public int trySteal(InningState state) {
        if (state.isOver() || !state.anyRunnerOnBase()) return 0;

        boolean want = input.readYesNo("도루를 시도하시겠습니까?");
        if (!want) return -1;

        List<Set<Integer>> options = generateOptions(state);

        System.out.println("어떤 주자를 도루시키겠습니까?");
        for (int i = 0; i < options.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, label(options.get(i)));
        }

        int pick = input.readIntInRange("번호를 선택하세요.", 1, options.size());
        Set<Integer> chosen = options.get(pick - 1);

        return resolve(state, chosen);
    }

    // 가능한 도루 조합 생성 + 충돌 제약 필터
    private List<Set<Integer>> generateOptions(InningState state) {
        List<Integer> occ = new ArrayList<>();
        for (int b = 0; b < 3; b++) if (state.hasRunner(b)) occ.add(b);

        List<Set<Integer>> res = new ArrayList<>();
        int n = occ.size();

        for (int mask = 1; mask < (1 << n); mask++) {
            Set<Integer> subset = new HashSet<>();
            for (int i = 0; i < n; i++) if ((mask & (1 << i)) != 0) subset.add(occ.get(i));

            if (valid(state, subset)) res.add(subset);
        }

        // 보기 좋은 순서(리드가 큰 것 먼저, 그 다음 인원 많은 것)
        res.sort((a, b) -> {
            int la = Collections.max(a), lb = Collections.max(b);
            if (la != lb) return Integer.compare(lb, la);
            return Integer.compare(b.size(), a.size());
        });

        return res;
    }

    // 충돌 규칙:
    // 1루가 움직이려면 2루가 비어있거나 2루도 같이 움직여야 함
    // 2루가 움직이려면 3루가 비어있거나 3루도 같이 움직여야 함
    private boolean valid(InningState state, Set<Integer> subset) {
        if (subset.contains(0) && state.hasRunner(1) && !subset.contains(1)) return false;
        if (subset.contains(1) && state.hasRunner(2) && !subset.contains(2)) return false;
        return true;
    }

    private int resolve(InningState state, Set<Integer> movingBases) {
        int leadBase = Collections.max(movingBases);      // 가장 앞 주자
        Batter leadRunner = state.getRunner(leadBase);

        int chance = clamp(leadRunner.getSpd() - PENALTY[leadBase], 0, 100);
        boolean safe = (random.nextInt(100) < chance);

        if (safe) {
            System.out.printf("도루 판정: %d루 주자 세이프! (확률 %d%%)%n", leadBase + 1, chance);
        } else {
            System.out.printf("도루 판정: %d루 주자 아웃! (확률 %d%%)%n", leadBase + 1, chance);
        }

        // 리드만 아웃 가능, 나머지는 전진
        int runs = state.applyStealMove(movingBases, leadBase, safe);

        if (runs > 0) System.out.printf("도루로 득점: +%d%n", runs);
        return runs;
    }

    private String label(Set<Integer> subset) {
        List<Integer> list = new ArrayList<>(subset);
        Collections.sort(list);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i) + 1).append("루 주자");
            if (i + 1 < list.size()) sb.append(" + ");
        }
        return sb.toString();
    }

    private int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
