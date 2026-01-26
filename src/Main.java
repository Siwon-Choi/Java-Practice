import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();

        // 입력 핸들러
        InputHandler input = new InputHandler(sc);

        // 타자 / 시뮬레이터
        Batter batter = new Batter("타자1", 75, 85, 75); // HIT / POW / SPD
        BatSimulator sim = new BatSimulator(random);

        // 이닝 수
        int innings = 9;

        // 난이도 선택 (InputHandler 사용)
        int diffSelect = input.readIntInRange(
                "난이도를 선택하세요.\n1) EASY\n2) NORMAL\n3) HARD",
                1, 3
        );

        Difficulty difficulty;
        switch (diffSelect) {
            case 1: difficulty = Difficulty.Easy; break;
            case 2: difficulty = Difficulty.Normal; break;
            case 3: difficulty = Difficulty.Hard; break;
            default: throw new IllegalStateException("Unexpected value: " + diffSelect);
        }

        // 설정 / 렌더러 / 매치 생성
        MatchConfig config = MatchConfigs.preset(innings, difficulty);
        InningRenderer renderer = new DiamondRenderer();

        Match match = new Match(batter, sim, sc, random, config, renderer);
        match.playGame();
    }
}
