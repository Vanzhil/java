package study.deposit;
import java.util.*;
public class Deposit {
    private static void check(double sum, int n) {
        if (!Double.isFinite(sum) || sum <= 0 || n < 0) throw new IllegalArgumentException("Сумма > 0 и N >= 0");
    }
    public static double growth(double start, double percent, int n) {
        check(start, n);
        if (!Double.isFinite(percent) || percent <= -100) throw new IllegalArgumentException("Процент > -100");
        return finite(start * Math.pow(1 + percent / 100, n));
    }
    public static double percent(double start, double finish, int n) {
        check(start, n); check(finish, n);
        if (n == 0) throw new IllegalArgumentException("Для обратной задачи N > 0");
        return finite(100 * Math.expm1((Math.log(finish) - Math.log(start)) / n));
    }
    private static double finite(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Переполнение результата");
        return value;
    }
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in).useLocale(Locale.US)) {
            System.out.println("Введите режим (1 — сумма; 2 — ставка):"); int mode = scanner.nextInt();
            if (mode != 1 && mode != 2) throw new IllegalArgumentException("Режим 1 или 2");
            System.out.println(mode == 1 ? "Начальная сумма, ставка (%), N:" : "Начальная сумма, конечная сумма, N:");
            double a = scanner.nextDouble(), b = scanner.nextDouble(); int n = scanner.nextInt();
            if (mode == 1) {
                System.out.println("Период | Сумма");
                for (int step = 0; step <= n; step++) System.out.printf(Locale.US, "%d | %.4f%n", step, growth(a, b, step));
            } else System.out.printf(Locale.US, "Ставка за период: %.8f%%%n", percent(a, b, n));
        } catch (RuntimeException ex) { System.out.println("Ошибка ввода: " + ex.getMessage()); }
    }
}
