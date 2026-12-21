package gui;

import dao.StudentDAO;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JWindow;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Student;

public class StudentGUI extends JFrame {
    private static final Color CANVAS_BG = new Color(0xF5, 0xF4, 0xF0);
    private static final Color SURFACE = Color.WHITE;
    private static final Color SURFACE_ALT = new Color(0xFA, 0xF9, 0xF7);
    private static final Color LINE = new Color(0xE0, 0xDD, 0xD6);
    private static final Color LINE_STRONG = new Color(0xC5, 0xC0, 0xB7);

    private static final Color INK = new Color(0x1D, 0x22, 0x27);
    private static final Color INK_SUBTLE = new Color(0x63, 0x6B, 0x74);

    private static final Color CHARCOAL = new Color(0x2B, 0x33, 0x3B);
    private static final Color CHARCOAL_HOVER = new Color(0x19, 0x1E, 0x23);
    private static final Color SELECTION_BG = new Color(0xEC, 0xF0, 0xF4);

    private static final Color DANGER_INK = new Color(0x9F, 0x2D, 0x2D);
    private static final Color DANGER_BG = new Color(0xFC, 0xF4, 0xF4);
    private static final Color DANGER_LINE = new Color(0xE5, 0xC1, 0xC1);

    private static final Color TOAST_INFO_ACCENT = new Color(0x3B, 0x59, 0x78);
    private static final Color TOAST_OK_ACCENT = new Color(0x24, 0x6B, 0x43);
    private static final Color TOAST_ERR_ACCENT = new Color(0xA3, 0x2A, 0x2A);

    private final StudentDAO dao = new StudentDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Age"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JLabel lblSelectedId = new JLabel("-");
    private final JTextField tfName = new JTextField();
    private final JTextField tfAge = new JTextField();

    private final JButton btnAdd = new FlatButton("Add", ButtonTone.PRIMARY);
    private final JButton btnUpdate = new FlatButton("Update", ButtonTone.NEUTRAL);
    private final JButton btnDelete = new FlatButton("Delete", ButtonTone.DANGER);
    private final JButton btnRefresh = new FlatButton("Refresh", ButtonTone.NEUTRAL);
    private final JButton btnClear = new FlatButton("Clear", ButtonTone.GHOST);

    private final JLabel lblStatus = new JLabel("Ready");
    private final ToastPopup toastPopup = new ToastPopup(this);

    public StudentGUI() {
        super("Student Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 470);
        setMinimumSize(new Dimension(760, 420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(CANVAS_BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 16);
        JPanel leftCol = buildLeftColumn();
        leftCol.setPreferredSize(new Dimension(350, 0));
        split.add(leftCol, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        split.add(buildTablePanel(), gbc);

        root.add(split, BorderLayout.CENTER);
        setContentPane(root);

        wireEvents();
        loadStudentsAsync();
    }

    private static Font uiFont(int style, int size) {
        String[] families = {"Segoe UI", "Calibri", "SansSerif"};
        for (String name : families) {
            Font f = new Font(name, style, size);
            if (f.getFamily().equalsIgnoreCase(name) || name.equals("SansSerif")) {
                return f;
            }
        }
        return new Font("SansSerif", style, size);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("Student Management");
        title.setFont(uiFont(Font.BOLD, 20));
        title.setForeground(INK);

        JPanel statusPill = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        statusPill.setBackground(SURFACE);
        statusPill.setBorder(new RoundedBorder(LINE, 12));
        lblStatus.setFont(uiFont(Font.BOLD, 12));
        lblStatus.setForeground(INK_SUBTLE);
        statusPill.add(lblStatus);

        header.add(title, BorderLayout.WEST);
        header.add(statusPill, BorderLayout.EAST);
        return header;
    }

    private JPanel buildLeftColumn() {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(SURFACE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(LINE, 10),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblId = fieldLabel("ID (Primary Key)");
        lblSelectedId.setFont(uiFont(Font.BOLD, 13));
        lblSelectedId.setForeground(INK_SUBTLE);
        lblSelectedId.setBackground(SURFACE_ALT);
        lblSelectedId.setOpaque(true);
        lblSelectedId.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(LINE, 7),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));

        JLabel lblName = fieldLabel("Name");
        styleInput(tfName);

        JLabel lblAge = fieldLabel("Age");
        styleInput(tfAge);

        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 5, 0);
        formCard.add(lblId, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 13, 0);
        formCard.add(lblSelectedId, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 5, 0);
        formCard.add(lblName, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 13, 0);
        formCard.add(tfName, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 5, 0);
        formCard.add(lblAge, gbc);

        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 0, 0);
        formCard.add(tfAge, gbc);

        JPanel actionCard = new JPanel();
        actionCard.setLayout(new BoxLayout(actionCard, BoxLayout.Y_AXIS));
        actionCard.setBackground(SURFACE);
        actionCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(LINE, 10),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        actionCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel rowPrimary = new JPanel(new GridLayout(1, 2, 10, 0));
        rowPrimary.setOpaque(false);
        rowPrimary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        rowPrimary.add(btnAdd);
        rowPrimary.add(btnUpdate);

        JPanel rowSecondary = new JPanel(new GridLayout(1, 3, 8, 0));
        rowSecondary.setOpaque(false);
        rowSecondary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        rowSecondary.add(btnDelete);
        rowSecondary.add(btnRefresh);
        rowSecondary.add(btnClear);

        actionCard.add(rowPrimary);
        actionCard.add(Box.createVerticalStrut(10));
        actionCard.add(rowSecondary);

        col.add(formCard);
        col.add(Box.createVerticalStrut(12));
        col.add(actionCard);
        col.add(Box.createVerticalGlue());
        return col;
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(uiFont(Font.PLAIN, 12));
        l.setForeground(INK_SUBTLE);
        return l;
    }

    private static void styleInput(JTextField field) {
        field.setFont(uiFont(Font.PLAIN, 14));
        field.setForeground(INK);
        field.setBackground(SURFACE);
        field.setCaretColor(INK);
        field.setPreferredSize(new Dimension(0, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(LINE_STRONG, 7),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    private JPanel buildTablePanel() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(LINE, 10),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        table.setFont(uiFont(Font.PLAIN, 13));
        table.setForeground(INK);
        table.setBackground(SURFACE);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xF0, 0xEE, 0xEA));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(uiFont(Font.BOLD, 12));
        table.getTableHeader().setForeground(INK_SUBTLE);
        table.getTableHeader().setBackground(SURFACE_ALT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer idRenderer = new DefaultTableCellRenderer();
        idRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(62);
        table.getColumnModel().getColumn(0).setMinWidth(54);
        table.getColumnModel().getColumn(0).setMaxWidth(74);
        table.getColumnModel().getColumn(0).setCellRenderer(idRenderer);

        DefaultTableCellRenderer nameRenderer = new DefaultTableCellRenderer();
        nameRenderer.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(1).setCellRenderer(nameRenderer);

        DefaultTableCellRenderer ageRenderer = new DefaultTableCellRenderer();
        ageRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        ageRenderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 14));
        table.getColumnModel().getColumn(2).setPreferredWidth(72);
        table.getColumnModel().getColumn(2).setMinWidth(60);
        table.getColumnModel().getColumn(2).setMaxWidth(88);
        table.getColumnModel().getColumn(2).setCellRenderer(ageRenderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(SURFACE);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void wireEvents() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row >= 0) {
                lblSelectedId.setText("#" + model.getValueAt(row, 0));
                tfName.setText(String.valueOf(model.getValueAt(row, 1)));
                tfAge.setText(String.valueOf(model.getValueAt(row, 2)));
            }
        });

        btnClear.addActionListener(e -> {
            clearInputs();
            table.clearSelection();
        });

        btnAdd.addActionListener(e -> addStudentAsync());
        btnUpdate.addActionListener(e -> updateStudentAsync());
        btnDelete.addActionListener(e -> deleteStudentAsync());
        btnRefresh.addActionListener(e -> loadStudentsAsync());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                toastPopup.reposition();
            }

            @Override
            public void componentResized(ComponentEvent e) {
                toastPopup.reposition();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowIconified(WindowEvent e) {
                toastPopup.hideToast();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                toastPopup.dispose();
            }
        });
    }

    private void clearInputs() {
        lblSelectedId.setText("-");
        tfName.setText("");
        tfAge.setText("");
    }

    private void setBusy(boolean busy, String statusText) {
        btnAdd.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnDelete.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        btnClear.setEnabled(!busy);
        tfName.setEnabled(!busy);
        tfAge.setEnabled(!busy);
        lblStatus.setText(statusText);
        lblStatus.setForeground(busy ? CHARCOAL : INK_SUBTLE);
    }

    private void loadStudentsAsync() {
        setBusy(true, "Loading...");
        toastPopup.showToast("Loading", "Fetching students...", "info");
        new Thread(() -> {
            try {
                List<Student> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : list) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    setBusy(false, "Ready");
                    toastPopup.showToast("Loaded", list.size() + " student records ready.", "ok");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    toastPopup.showToast("Load Failed", e.getMessage(), "err");
                });
            }
        }).start();
    }

    private void addStudentAsync() {
        String name = tfName.getText().trim();
        String ageText = tfAge.getText().trim();
        if (name.isEmpty() || ageText.isEmpty()) {
            toastPopup.showToast("Missing Input", "Please fill in both Name and Age.", "err");
            return;
        }
        final int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            toastPopup.showToast("Invalid Age", "Age must be a valid number.", "err");
            return;
        }

        setBusy(true, "Saving...");
        toastPopup.showToast("Saving...", "Inserting " + name + "...", "info");
        new Thread(() -> {
            try {
                dao.insertWithTransaction(new Student(name, age));
                List<Student> updated = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : updated) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    clearInputs();
                    setBusy(false, "Saved");
                    toastPopup.showToast("Saved", "\"" + name + "\" added to database.", "ok");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Failed");
                    toastPopup.showToast("Save Failed", e.getMessage(), "err");
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Save Failed", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void updateStudentAsync() {
        int row = table.getSelectedRow();
        if (row == -1) {
            toastPopup.showToast("No Selection", "Select a row in the table to update.", "err");
            return;
        }
        String name = tfName.getText().trim();
        String ageText = tfAge.getText().trim();
        if (name.isEmpty() || ageText.isEmpty()) {
            toastPopup.showToast("Missing Input", "Name and Age cannot be empty.", "err");
            return;
        }
        final int id = (int) model.getValueAt(row, 0);
        final int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            toastPopup.showToast("Invalid Age", "Age must be a valid number.", "err");
            return;
        }

        setBusy(true, "Updating...");
        toastPopup.showToast("Updating...", "Updating student #" + id + "...", "info");
        new Thread(() -> {
            try {
                dao.updateWithTransaction(new Student(id, name, age));
                List<Student> updated = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : updated) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    clearInputs();
                    setBusy(false, "Updated");
                    toastPopup.showToast("Updated", "Student #" + id + " saved.", "ok");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Failed");
                    toastPopup.showToast("Update Failed", e.getMessage(), "err");
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Update Failed", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void deleteStudentAsync() {
        int row = table.getSelectedRow();
        if (row == -1) {
            toastPopup.showToast("No Selection", "Select a row in the table to delete.", "err");
            return;
        }
        final int id = (int) model.getValueAt(row, 0);
        String name = String.valueOf(model.getValueAt(row, 1));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete " + name + " (#" + id + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true, "Deleting...");
        toastPopup.showToast("Deleting...", "Removing student #" + id + "...", "info");
        new Thread(() -> {
            try {
                dao.deleteWithTransaction(id);
                List<Student> updated = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : updated) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    clearInputs();
                    setBusy(false, "Deleted");
                    toastPopup.showToast("Deleted", "Student #" + id + " removed.", "ok");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Failed");
                    toastPopup.showToast("Delete Failed", e.getMessage(), "err");
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Delete Failed", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGUI().setVisible(true));
    }

    private enum ButtonTone {
        PRIMARY, NEUTRAL, DANGER, GHOST
    }

    private static final class FlatButton extends JButton {
        private final ButtonTone tone;
        private boolean hover;

        FlatButton(String text, ButtonTone tone) {
            super(text);
            this.tone = tone;
            setFont(uiFont(tone == ButtonTone.PRIMARY ? Font.BOLD : Font.PLAIN, 13));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(0, 36));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            Color stroke;
            Color text;

            if (!isEnabled()) {
                fill = new Color(0xF1, 0xF0, 0xEC);
                stroke = LINE;
                text = new Color(0xA3, 0xA8, 0xB0);
            } else if (tone == ButtonTone.PRIMARY) {
                fill = hover ? CHARCOAL_HOVER : CHARCOAL;
                stroke = fill;
                text = Color.WHITE;
            } else if (tone == ButtonTone.DANGER) {
                fill = hover ? new Color(0xF7, 0xE6, 0xE6) : DANGER_BG;
                stroke = DANGER_LINE;
                text = DANGER_INK;
            } else if (tone == ButtonTone.GHOST) {
                fill = hover ? SURFACE_ALT : CANVAS_BG;
                stroke = LINE;
                text = INK_SUBTLE;
            } else {
                fill = hover ? SURFACE_ALT : SURFACE;
                stroke = hover ? LINE_STRONG : LINE;
                text = INK;
            }

            int w = getWidth();
            int h = getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, 8, 8);
            g2.setColor(stroke);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);

            g2.setColor(text);
            g2.setFont(getFont());
            var fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    private static final class RoundedBorder implements Border {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }

    private static final class ToastPopup extends JWindow {
        private final JPanel accentBar = new JPanel();
        private final JLabel lblTitle = new JLabel();
        private final JLabel lblMsg = new JLabel();
        private final Timer hideTimer;

        ToastPopup(JFrame owner) {
            super(owner);
            setFocusableWindowState(false);

            JPanel container = new JPanel(new BorderLayout(0, 0));
            container.setBackground(SURFACE);
            container.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(LINE_STRONG, 10),
                    BorderFactory.createEmptyBorder(0, 0, 0, 0)
            ));

            accentBar.setPreferredSize(new Dimension(5, 0));
            accentBar.setOpaque(true);

            JPanel textBox = new JPanel();
            textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
            textBox.setOpaque(false);
            textBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 14));

            lblTitle.setFont(uiFont(Font.BOLD, 12));
            lblTitle.setForeground(INK);
            lblMsg.setFont(uiFont(Font.PLAIN, 12));
            lblMsg.setForeground(INK_SUBTLE);

            textBox.add(lblTitle);
            textBox.add(Box.createVerticalStrut(2));
            textBox.add(lblMsg);

            container.add(accentBar, BorderLayout.WEST);
            container.add(textBox, BorderLayout.CENTER);
            setContentPane(container);

            hideTimer = new Timer(2800, e -> hideToast());
            hideTimer.setRepeats(false);
        }

        void showToast(String title, String message, String type) {
            Color accent = switch (type) {
                case "ok" -> TOAST_OK_ACCENT;
                case "err" -> TOAST_ERR_ACCENT;
                default -> TOAST_INFO_ACCENT;
            };
            accentBar.setBackground(accent);
            lblTitle.setText(title);
            lblTitle.setForeground(accent);
            lblMsg.setText(message);

            pack();
            reposition();
            if (!isVisible()) {
                setVisible(true);
            }
            repaint();

            hideTimer.restart();
        }

        void reposition() {
            java.awt.Window owner = getOwner();
            if (!isOwnerReady(owner) || !isVisible()) return;
            Point loc = owner.getLocationOnScreen();
            Dimension size = owner.getSize();
            int x = loc.x + size.width - getWidth() - 28;
            int y = loc.y + size.height - getHeight() - 28;
            setLocation(x, y);
        }

        void hideToast() {
            hideTimer.stop();
            setVisible(false);
        }

        private static boolean isOwnerReady(java.awt.Window owner) {
        return owner != null && owner.isShowing();
        }
    }
}