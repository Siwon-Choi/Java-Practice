public final class MatchConfigs {
    private MatchConfigs() {}

    public static MatchConfig preset(int totalInnings, Difficulty difficulty) {
        return switch (difficulty) {
            case Easy -> new MatchConfig(totalInnings, difficulty,
                    new int[]{60, 25, 10, 3, 1, 1, 0, 0, 0}); // 0점 위주
            case Normal -> new MatchConfig(totalInnings, difficulty,
                    new int[]{50, 20, 10, 5, 5, 4, 3, 2, 1}); // 균형
            case Hard -> new MatchConfig(totalInnings, difficulty,
                    new int[]{35, 20, 15, 10, 7, 5, 4, 3, 1}); // 다득점 증가
        };
    }
}
