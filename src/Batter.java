public class Batter {
    private String name;
    private int hit;
    private int pow;
    private int spd;

    public Batter(String name, int hit, int pow, int spd) {
        this.name = name;
        this.hit = hit;
        this.pow = pow;
        this.spd = spd;
    }

    public String getName() {
        return name;
    }

    public int getHit() {
        return hit;
    }

    public int getPow() {
        return pow;
    }

    public int getSpd() {
        return spd;
    }

    @Override
    public String toString() {
        return String.format("%s (HIT:%d POW:%d SPD:%d)", name, hit, pow, spd);
    }

}
