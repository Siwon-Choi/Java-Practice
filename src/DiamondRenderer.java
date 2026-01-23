public class DiamondRenderer implements InningRenderer {

    private String mark(Batter b) {
        return (b == null) ? " " : "●";
    }

    // 이름 표시 버전으로 바꾸고 싶으면 이걸 쓰면 됨
    // private String mark(Batter b) {
    //     return (b == null) ? " " : b.getName().substring(0, 1);
    // }

    @Override
    public void render(InningState state, int inning, String half, int pa, int inningScore, int myTotalScore) {
        Batter b1 = state.getRunner(0);
        Batter b2 = state.getRunner(1);
        Batter b3 = state.getRunner(2);

        String m1 = mark(b1);
        String m2 = mark(b2);
        String m3 = mark(b3);

        System.out.println();
        System.out.printf("=== [%d회%s | %d타석]  이닝득점:%d  총점:%d  아웃:%d ===%n",
                inning, half, pa, inningScore, myTotalScore, state.getOuts());

        System.out.println("           ["+ m2 + " 2루 ]");
        System.out.println("              |");
        System.out.println("[" + m3 + " 3루 ] ---   --- [" + m1 + " 1루 ]");
        System.out.println("              |");
        System.out.println("             (홈)");
        System.out.println();
    }
}
