import java.util.Random;

public class BatSimulator {
    private Random random;

    public BatSimulator(Random random) {
        this.random = random;
    }

    public BatOutcome play(Batter batter, BatStyle style) {
        double hitEff = batter.getHit();
        double powEff = batter.getPow();
        double spdEff = batter.getSpd();

        // 1) 타격 스타일에 따른 능력치 일시 조정
        if (style == BatStyle.PRECISION) {
            hitEff *= 1.20;
            powEff *= 0.80;
        } else if (style == BatStyle.POWER) {
            hitEff *= 0.80;
            powEff *= 1.20;
        }

        // 2) 안타 확률은 HIT만으로 결정
        int pHitTotal = (int) hitEff;

        int roll = random.nextInt(200);
        if (roll >= pHitTotal) {
            // 아웃이면 땅볼/플라이 반반
            return random.nextBoolean() ? new GroundOutOutcome() : new FlyOutOutcome();
        }

        // 3) 안타가 나왔으면: 스피드와 파워로 장타 비중 결정
        double wHR = powEff * 0.25;                    // 파워가 90이면 홈런 기준점수 18점 -> 홈런이 쉽게 나오게해야한다.
        double w3B = (powEff * 0.35 + spdEff * 0.65) * 0.10;   // 3루타는 주력 영향이 크게 + 실제 야구에서 잘 안 나온다.
        double w2B = (powEff * 0.5 + spdEff * 0.5) * 0.4;    // 2루타는 파워+컨택

        double is_HR = random.nextDouble(100);
        if (is_HR < wHR) return new HomeRunOutcome();

        double is_3B = random.nextDouble(100);
        if (is_3B < w3B) return new TripleOutcome();

        double is_2B = random.nextDouble(100);
        if (is_2B < w2B) return new DoubleOutcome();
        return new SingleOutcome();
    }
}


