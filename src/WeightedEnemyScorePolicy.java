import java.util.Random;


public class WeightedEnemyScorePolicy implements EnemyScorePolicy {
    private final int[] weights; // 0~8

    public WeightedEnemyScorePolicy(int[] weights) {
        this.weights = weights.clone();
    }

    @Override
    public int generateRuns(Random random, int inning) {
        int total = 0;
        for (int w : weights) total += w;

        int pick = random.nextInt(total); // [0, total-1]
        int acc = 0;
        for (int runs = 0; runs <= 8; runs++) {
            acc += weights[runs];
            if (pick < acc) return runs;
        }
        return 0; // 이론상 도달 안 함
    }
}
