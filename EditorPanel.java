package study.text;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import javax.swing.*;
import javax.swing.event.*;
public class EditorPanel extends JPanel {
    private final JTextArea area = new JTextArea(24, 75);
    private final JLabel status = new JLabel("Готово");
    private final JMenuBar bar = new JMenuBar();
    private Path file;
    private long version;
    private boolean changed;
    public EditorPanel() {
        super(new BorderLayout()); area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        add(new JScrollPane(area)); add(status, BorderLayout.SOUTH);
        JMenu menu = new JMenu("Файл"); bar.add(menu);
        command(menu, "Открыть текст", this::open); command(menu, "Записать", () -> save(false)); command(menu, "Записать как…", () -> save(true));
        JMenu options = new JMenu("Вид"); bar.add(options);
        JCheckBoxMenuItem wrap = new JCheckBoxMenuItem("Перенос строк"); wrap.addActionListener(e -> { area.setLineWrap(wrap.isSelected()); area.setWrapStyleWord(true); }); options.add(wrap);
        area.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
            private void update() { version++; changed = true; status.setText("Изменён | символов: " + area.getDocument().getLength()); }
        });
    }
    public JTextArea area() { return area; }
    public long version() { return version; }
    public void message(String value) { status.setText(value); }
    public JMenuBar menu() { return bar; }
    private void command(JMenu menu, String name, Runnable action) { JMenuItem item = new JMenuItem(name); menu.add(item); item.addActionListener(e -> action.run()); }
    public boolean confirmClose() {
        if (!changed) return true;
        int result = JOptionPane.showConfirmDialog(this, "Записать изменения перед продолжением?", "Редактор", JOptionPane.YES_NO_CANCEL_OPTION);
        return result == JOptionPane.NO_OPTION || result == JOptionPane.YES_OPTION && save(false);
    }
    private void open() {
        if (!confirmClose()) return;
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path selected = chooser.getSelectedFile().toPath();
        try {
            String text = Files.readString(selected, StandardCharsets.UTF_8); area.setText(text); area.setCaretPosition(0);
            file = selected; changed = false; message("Открыт " + selected.getFileName());
        } catch (IOException ex) { error(ex); }
    }
    private boolean save(boolean askPath) {
        Path target = file;
        if (askPath || target == null) {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
            target = chooser.getSelectedFile().toPath();
            if (Files.exists(target) && JOptionPane.showConfirmDialog(this, "Заменить файл?", "Запись", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return false;
        }
        try { Files.writeString(target, area.getText(), StandardCharsets.UTF_8); file = target; changed = false; message("Записан " + target.getFileName()); return true; }
        catch (IOException ex) { error(ex); return false; }
    }
    private void error(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE); }
    public static JFrame window(String title, EditorPanel editor) {
        JFrame frame = new JFrame(title); frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setJMenuBar(editor.menu()); frame.setContentPane(editor);
        frame.addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { if (editor.confirmClose()) frame.dispose(); } });
        frame.pack(); frame.setLocationRelativeTo(null); return frame;
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> window("Редактор текста", new EditorPanel()).setVisible(true)); }
}
