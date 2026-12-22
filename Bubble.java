package study.arrays;
import java.util.*;
public class Bubble {
    public static int sort(int[] array) {
        int boundary = array.length, swaps = 0;
        while (boundary > 1) {
            int lastExchange = 0;
            for (int j = 1; j < boundary; j++) {
                if (array[j - 1] > array[j]) {
                    int temp = array[j]; array[j] = array[j - 1]; array[j - 1] = temp;
                    lastExchange = j; swaps++;
                }
            }
            boundary = lastExchange;
        }
        return swaps;
    }
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Целые числа через запятую:"); String text = scanner.nextLine().trim();
            int[] data = text.isEmpty() ? new int[0] : Arrays.stream(text.split(",", -1)).map(String::trim).mapToInt(Integer::parseInt).toArray();
            int count = sort(data); System.out.println(Arrays.toString(data)); System.out.println("Обменов: " + count);
        } catch (RuntimeException ex) { System.out.println("Некорректный массив"); }
    }
}
