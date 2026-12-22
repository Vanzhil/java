package study.archive;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
/** Каждая строка записана буквально при первом появлении или ссылкой на предыдущее. */
public class RowPack {
    private static void separate(Path input, Path output) throws IOException {
        if (input.toAbsolutePath().normalize().equals(output.toAbsolutePath().normalize()) || Files.exists(output) && Files.isSameFile(input, output))
            throw new IOException("Нельзя писать результат в исходный файл");
    }
    public static int pack(Path input, Path output) throws IOException {
        separate(input, output);
        String text = Files.readString(input, StandardCharsets.UTF_8);
        var rows = Pattern.compile("[^\\r\\n]*(?:\\r\\n|\\r|\\n)|[^\\r\\n]+$").matcher(text);
        Map<String, Integer> earlier = new HashMap<>(); List<String> records = new ArrayList<>(); int index = 0, repeats = 0;
        while (rows.find()) {
            String row = rows.group(); Integer reference = earlier.get(row);
            if (reference == null) {
                earlier.put(row, index); records.add("L:" + Base64.getEncoder().encodeToString(row.getBytes(StandardCharsets.UTF_8)));
            } else { records.add("R:" + reference); repeats++; }
            index++;
        }
        try (var writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            writer.write("ROWREF/1\n"); writer.write("duplicates=" + repeats + "\n");
            for (String record : records) { writer.write(record); writer.newLine(); }
        }
        return repeats;
    }
    public static void unpack(Path input, Path output) throws IOException {
        separate(input, output); List<String> restored = new ArrayList<>(); int repeats = 0, expected;
        try (var reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
            if (!"ROWREF/1".equals(reader.readLine())) throw new IOException("Неизвестный формат");
            String header = reader.readLine();
            if (header == null || !header.startsWith("duplicates=")) throw new IOException("Нет счетчика повторов");
            try { expected = Integer.parseInt(header.substring(11)); } catch (NumberFormatException ex) { throw new IOException("Неверный счетчик", ex); }
            if (expected < 0) throw new IOException("Отрицательный счетчик");
            String record;
            while ((record = reader.readLine()) != null) {
                if (record.startsWith("L:")) {
                    try {
                        String row = new String(Base64.getDecoder().decode(record.substring(2)), StandardCharsets.UTF_8);
                        if (row.isEmpty()) throw new IOException("Пустая запись строки");
                        restored.add(row);
                    } catch (IllegalArgumentException ex) { throw new IOException("Неверная строка", ex); }
                } else if (record.startsWith("R:")) {
                    int reference;
                    try { reference = Integer.parseInt(record.substring(2)); } catch (NumberFormatException ex) { throw new IOException("Неверная ссылка", ex); }
                    if (reference < 0 || reference >= restored.size()) throw new IOException("Ссылка должна указывать назад");
                    restored.add(restored.get(reference)); repeats++;
                } else throw new IOException("Неверная запись");
            }
        }
        if (repeats != expected) throw new IOException("Счетчик повторов не совпадает");
        Files.writeString(output, String.join("", restored), StandardCharsets.UTF_8);
    }
    public static void main(String[] args) {
        if (args.length != 3 || !(args[0].equals("pack") || args[0].equals("unpack"))) {
            System.out.println("pack|unpack вход выход"); return;
        }
        try {
            if (args[0].equals("pack")) System.out.println("Убрано повторов: " + pack(Path.of(args[1]), Path.of(args[2])));
            else { unpack(Path.of(args[1]), Path.of(args[2])); System.out.println("Восстановление завершено"); }
        } catch (IOException | RuntimeException ex) { System.out.println("Ошибка: " + ex.getMessage()); }
    }
}
