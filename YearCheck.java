package study.years;
import java.time.Year;
import java.util.*;
public class YearCheck {
    public static boolean check(String text) {
        int year = Integer.parseInt(text.trim());
        if (year <= 0 || year > Year.MAX_VALUE) throw new IllegalArgumentException("Год от 1 до " + Year.MAX_VALUE);
        return Year.of(year).isLeap();
    }
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Введите год: "); String text = scanner.nextLine();
            System.out.println(check(text) ? "Високосный год" : "Обычный год");
        } catch (NumberFormatException ex) { System.out.println("Год должен быть целым числом"); }
        catch (IllegalArgumentException ex) { System.out.println("Недопустимый год: " + ex.getMessage()); }
    }
}
