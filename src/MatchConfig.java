import java.util.Arrays;

public class MatchConfig {
    private final int totalInnings;
    private final Difficulty difficulty;
    private final int[] enemyRunWeights; // index=득점(0~8), value=가중치

    // 경기 세팅이 올바르게 됐는지 검증해주는 생성자
    public MatchConfig(int totalInnings, Difficulty difficulty, int[] enemyRunWeights) {
        // 이닝
        if (totalInnings <= 0) throw new IllegalArgumentException("전체 이닝은 1 이상이어야합니다.");

        // 상대 점수 배열의 가중치 - 배열의 길이가 없거나, 길이가 9가 아니라면
        if (enemyRunWeights == null || enemyRunWeights.length != 9)
            throw new IllegalArgumentException("가중치를 9개 입력하셔야합니다.");
        int sum = 0;

        // 점수를 얻을 확률은 0퍼센트 이상이어야한다.
        for (int w : enemyRunWeights) {
            if (w < 0) throw new IllegalArgumentException("점수를 얻을 확률은 0퍼센트 이상이어야합니다.");
            sum += w;
        }
        // 점수의 합도 0 이상 (비율로 나뉘기 때문에 꼭 특정 숫자에 맞출 필요는 없다)
        if (sum == 0) throw new IllegalArgumentException("점수의 합도 0 이상이어야합니다.");

        this.totalInnings = totalInnings;
        this.difficulty = difficulty;
        this.enemyRunWeights = Arrays.copyOf(enemyRunWeights, enemyRunWeights.length);
    }

    //
    public int totalInnings() {
        return totalInnings;
    }

    public Difficulty difficulty() {
        return difficulty;
    }

    public int[] enemyRunWeights() {
        return Arrays.copyOf(enemyRunWeights, enemyRunWeights.length);
    }
}
