package study.math;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.BinaryOperator;
public final class Operations {
    private static final Map<String, BinaryOperator<BigDecimal>> OPERATORS = Map.of(
        "+", BigDecimal::add, "-", BigDecimal::subtract, "*", BigDecimal::multiply,
        "/", (a, b) -> a.divide(b, 12, RoundingMode.HALF_UP));
    public static BigDecimal compute(BigDecimal first, String symbol, BigDecimal second) {
        var action = OPERATORS.get(symbol);
        if (action == null) throw new IllegalArgumentException("Допустимы + - * /");
        return action.apply(first, second).stripTrailingZeros();
    }
    public static BigDecimal parse(String line) {
        // Разбиваем выражение на три токена: например, 2 * 6.5.
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 3) throw new IllegalArgumentException("Нужны пробелы: 2 * 6.5");
        return compute(new BigDecimal(parts[0]), parts[1], new BigDecimal(parts[2]));
    }
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Выражение с пробелами: "); System.out.println(parse(scanner.nextLine()).toPlainString());
        } catch (IllegalArgumentException | ArithmeticException ex) { System.out.println("Невозможно вычислить: " + ex.getMessage()); }
    }
}
