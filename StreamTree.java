package study.xml;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayDeque;
import javax.swing.*;
import javax.swing.tree.*;
import javax.xml.stream.*;
public class StreamTree {
    public static DefaultMutableTreeNode parse(Path file) throws Exception {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setProperty(XMLInputFactory.IS_COALESCING, true);
        factory.setXMLResolver((publicId, systemId, base, namespace) -> { throw new XMLStreamException("Внешние ресурсы запрещены"); });
        DefaultMutableTreeNode root = null; ArrayDeque<DefaultMutableTreeNode> parents = new ArrayDeque<>();
        try (InputStream input = Files.newInputStream(file)) {
            XMLStreamReader reader = factory.createXMLStreamReader(input);
            try {
                while (reader.hasNext()) {
                    int event = reader.next();
                    if (event == XMLStreamConstants.DTD || event == XMLStreamConstants.ENTITY_REFERENCE) throw new XMLStreamException("DTD и сущности не поддерживаются");
                    if (event == XMLStreamConstants.START_ELEMENT) {
                        if (reader.getAttributeCount() != 0) throw new XMLStreamException("Теги должны быть без атрибутов");
                        String prefix = reader.getPrefix();
                        var node = new DefaultMutableTreeNode((prefix == null || prefix.isEmpty() ? "" : prefix + ":") + reader.getLocalName());
                        if (parents.isEmpty()) root = node; else parents.peek().add(node);
                        parents.push(node);
                    } else if (event == XMLStreamConstants.END_ELEMENT) parents.pop();
                    else if (event == XMLStreamConstants.CHARACTERS || event == XMLStreamConstants.CDATA) {
                        if (!reader.isWhiteSpace() && !parents.isEmpty()) parents.peek().add(new DefaultMutableTreeNode(reader.getText().trim()));
                    }
                }
            } finally { reader.close(); }
        }
        if (root == null) throw new XMLStreamException("Нет корневого элемента");
        return root;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("XML-дерево (StAX)"); window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JTree tree = new JTree(new DefaultMutableTreeNode("Выберите XML")); JButton open = new JButton("Открыть");
            JProgressBar progress = new JProgressBar(); progress.setVisible(false);
            open.addActionListener(e -> {
                JFileChooser chooser = new JFileChooser(); if (chooser.showOpenDialog(window) != JFileChooser.APPROVE_OPTION) return;
                Path file = chooser.getSelectedFile().toPath(); open.setEnabled(false); progress.setIndeterminate(true); progress.setVisible(true);
                new SwingWorker<DefaultMutableTreeNode, Void>() {
                    @Override protected DefaultMutableTreeNode doInBackground() throws Exception { return parse(file); }
                    @Override protected void done() {
                        open.setEnabled(true); progress.setVisible(false);
                        try { tree.setModel(new DefaultTreeModel(get())); for (int i = 0; i < tree.getRowCount(); i++) tree.expandRow(i); }
                        catch (Exception ex) { JOptionPane.showMessageDialog(window, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage(), "Ошибка XML", JOptionPane.ERROR_MESSAGE); }
                    }
                }.execute();
            });
            window.add(open, BorderLayout.NORTH); window.add(new JScrollPane(tree)); window.add(progress, BorderLayout.SOUTH);
            window.setSize(580, 420); window.setLocationRelativeTo(null); window.setVisible(true);
        });
    }
}
