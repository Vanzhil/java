package study.spelling;
import study.text.EditorPanel;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import javax.swing.*;
public class Proofreader {
    private static final Map<String, String> WORDS = Map.of("teh", "the", "recieve", "receive", "adress", "address", "becuase", "because");
    public record Edit(int start, String oldWord, String replacement) {}
    public static List<Edit> scan(String text) {
        List<Edit> changes = new ArrayList<>(); Matcher words = Pattern.compile("\\b[A-Za-z]+\\b").matcher(text);
        while (words.find()) {
            String old = words.group(), corrected = WORDS.get(old.toLowerCase(Locale.ROOT));
            if (corrected == null) continue;
            if (old.equals(old.toUpperCase(Locale.ROOT))) corrected = corrected.toUpperCase(Locale.ROOT);
            else if (Character.isUpperCase(old.charAt(0))) corrected = Character.toUpperCase(corrected.charAt(0)) + corrected.substring(1);
            changes.add(new Edit(words.start(), old, corrected));
        }
        return changes;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EditorPanel editor = new EditorPanel(); JFrame frame = EditorPanel.window("Редактор с автокоррекцией", editor);
            ScheduledExecutorService background = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r, "proofreader"); t.setDaemon(true); return t; });
            final long[] last = {-1};
            background.scheduleWithFixedDelay(() -> SwingUtilities.invokeLater(() -> {
                if (!frame.isDisplayable() || last[0] == editor.version()) return;
                String snapshot = editor.area().getText(); long revision = editor.version(); last[0] = revision;
                background.execute(() -> {
                    List<Edit> edits = scan(snapshot);
                    SwingUtilities.invokeLater(() -> {
                        if (!frame.isDisplayable() || revision != editor.version() || edits.isEmpty()) return;
                        int caret = editor.area().getCaretPosition();
                        for (int i = edits.size() - 1; i >= 0; i--) {
                            Edit edit = edits.get(i); int end = edit.start() + edit.oldWord().length();
                            editor.area().replaceRange(edit.replacement(), edit.start(), end);
                            if (caret >= end) caret += edit.replacement().length() - edit.oldWord().length();
                            else if (caret > edit.start()) caret = edit.start() + Math.min(caret - edit.start(), edit.replacement().length());
                        }
                        editor.area().setCaretPosition(Math.min(caret, editor.area().getDocument().getLength()));
                        last[0] = editor.version(); editor.message("Исправлено: " + edits.size());
                    });
                });
            }), 1, 1, TimeUnit.SECONDS);
            frame.addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosed(java.awt.event.WindowEvent e) { background.shutdownNow(); } });
            editor.message("Примеры: teh, recieve, adress, becuase — проверка раз в секунду"); frame.setVisible(true);
        });
    }
}
