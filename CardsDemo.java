package study.layout;
import java.awt.*;
import javax.swing.*;
public class CardsDemo {
    public static JPanel create() {
        JPanel root = new JPanel(new BorderLayout()); CardLayout manager = new CardLayout(); JPanel pages = new JPanel(manager);
        pages.add(new JLabel("Первая карточка — сведения о программе", SwingConstants.CENTER), "about");
        pages.add(new JScrollPane(new JTextArea("Вторая карточка — редактируемая заметка")), "notes");
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton about = new JButton("О программе"), notes = new JButton("Заметки"); navigation.add(about); navigation.add(notes);
        about.addActionListener(e -> manager.show(pages, "about")); notes.addActionListener(e -> manager.show(pages, "notes"));
        root.add(navigation, BorderLayout.NORTH); root.add(pages, BorderLayout.CENTER); return root;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Компоновка карточками"); frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(create()); frame.setSize(600, 320); frame.setLocationRelativeTo(null); frame.setVisible(true);
        });
    }
}
