public class Runner {
    private final String name;      // 표시용(없어도 됨)
    private final int stealSkill;   // 0~100

    public Runner(String name, int stealSkill) {
        this.name = name;
        this.stealSkill = stealSkill;
    }

    public String getName() { return name; }
    public int getStealSkill() { return stealSkill; }

    @Override
    public String toString() {
        return name + "(도루" + stealSkill + ")";
    }
}
