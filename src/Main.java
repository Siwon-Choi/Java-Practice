import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();
        Batter batter = new Batter("타자1", 75, 85, 75); // HIT/POW/SPD
        BatSimulator sim = new BatSimulator(random);
        Match match = new Match(batter, sim, sc, random);
        match.play9Innings();
    }
}
