package study.gui;
import study.math.Operations;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
public class Keypad {
    public static JPanel create() {
        JPanel panel = new JPanel(); panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JTextField screen = new JTextField("0", 18); screen.setEditable(false); screen.setHorizontalAlignment(JTextField.RIGHT);
        screen.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        JPanel keys = new JPanel(new GridLayout(5, 4, 4, 4));
        class State {
            BigDecimal memory; String operator; boolean fresh = true;
            void reset() { memory = null; operator = null; fresh = true; screen.setText("0"); }
            void press(String key) {
                try {
                    if (key.equals("C")) { reset(); return; }
                    if (key.equals("±")) { screen.setText(new BigDecimal(screen.getText()).negate().toPlainString()); return; }
                    if (key.equals("←")) {
                        String text = screen.getText(); screen.setText(text.length() > 1 ? text.substring(0, text.length() - 1) : "0");
                        if (screen.getText().equals("-")) screen.setText("0"); return;
                    }
                    if (key.matches("[0-9.]")) {
                        String text = fresh ? "" : screen.getText();
                        if (key.equals(".") && text.contains(".")) return;
                        if (text.equals("0") && !key.equals(".")) text = "";
                        screen.setText(text + (text.isEmpty() && key.equals(".") ? "0." : key)); fresh = false; return;
                    }
                    BigDecimal current = new BigDecimal(screen.getText());
                    if (operator != null && memory != null && !fresh) {
                        current = Operations.compute(memory, operator, current); screen.setText(current.toPlainString());
                    }
                    memory = current; operator = key.equals("=") ? null : key; fresh = true;
                } catch (RuntimeException ex) { reset(); screen.setText("Ошибка"); fresh = true; }
            }
        }
        State state = new State();
        for (String label : new String[]{"C", "±", "←", "/", "7", "8", "9", "*", "4", "5", "6", "-", "1", "2", "3", "+", "0", ".", "=", ""}) {
            JButton button = new JButton(label); keys.add(button); button.setEnabled(!label.isEmpty()); button.addActionListener(e -> state.press(label));
        }
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); panel.add(screen); panel.add(Box.createVerticalStrut(8)); panel.add(keys); return panel;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Калькулятор"); frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(create()); frame.setSize(320, 420); frame.setLocationRelativeTo(null); frame.setVisible(true);
        });
    }
}
