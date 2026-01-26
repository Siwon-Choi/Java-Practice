import java.util.Random;

// 난이도 - 상대 점수 획득 방식
public interface EnemyScorePolicy {
    int generateRuns(Random random, int inning);
}

