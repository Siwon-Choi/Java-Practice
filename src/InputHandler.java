import java.util.Scanner;

public class InputHandler {
    private final Scanner sc;

    public InputHandler(Scanner sc) {
        this.sc = sc;
    }


    public int readIntInRange(String title, int min, int max) {
        while (true) {
            System.out.println(title);
            System.out.print("> ");

            String line = sc.nextLine().trim();

            // 빈 입력 방지
            if (line.isEmpty()) {
                System.out.printf("아무것도 입력하지 않으셨습니다. %d~%d 사이 숫자를 입력하세요.%n", min, max);
                continue;
            }

            try {
                int v = Integer.parseInt(line);

                if (v < min || v > max) {
                    System.out.printf("범위 밖의 숫자를 입력하셨습니다. %d~%d 사이로 입력하세요.%n", min, max);
                    continue;
                }

                return v;
            } catch (NumberFormatException e) {
                System.out.printf("숫자만 입력하세요. (입력: %s)%n", line);
            }
        }
    }

    public boolean readYesNo(String title) {
        while (true) {
            System.out.println(title + " (y/n)");
            System.out.print("> ");
            String line = sc.nextLine().trim().toLowerCase();

            if (line.equals("y") || line.equals("yes")) return true;
            if (line.equals("n") || line.equals("no")) return false;

            System.out.println("y 또는 n 으로 입력하세요.");
        }
    }
}
