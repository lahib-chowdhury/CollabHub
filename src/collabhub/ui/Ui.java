package collabhub.ui;

import collabhub.model.Application;
import collabhub.model.Project;
import collabhub.model.User;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/** Factory helpers for consistently styled Swing components. */
public final class Ui {
    private Ui() {}

    // ---------- Panels ----------

    public static class RoundedPanel extends JPanel {
        private final int arc;
        private Color fill;
        private Color borderColor;

        public RoundedPanel(int arc, Color fill, Color borderColor) {
            this.arc = arc;
            this.fill = fill;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setFill(Color fill) { this.fill = fill; repaint(); }
        public void setBorderColor(Color b) { this.borderColor = b; repaint(); }
        public Color getFill() { return fill; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static RoundedPanel card() {
        RoundedPanel p = new RoundedPanel(18, Theme.CARD, Theme.LINE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }

    public static JPanel bg() {
        JPanel p = new JPanel();
        p.setBackground(Theme.BG);
        return p;
    }

    public static JPanel transparent() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    /** Vertical stack with gaps; tracks the viewport width inside scroll panes. */
    public static class VStack extends JPanel implements Scrollable {
        public VStack() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(18, r.height - 18); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    public static JPanel stack(int gap) {
        JPanel p = new VStack();
        p.putClientProperty("stackGap", gap);
        return p;
    }

    /** GridBag body that tracks the viewport width inside scroll panes. */
    public static class GridBody extends JPanel implements Scrollable {
        public GridBody() {
            setOpaque(false);
            setLayout(new GridBagLayout());
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(18, r.height - 18); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Lay chips out in rows that fit the given width (deterministic height). */
    public static JPanel chipRows(java.util.List<JComponent> chips, int width) {
        JPanel stack = transparent();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel row = null;
        int x = 0;
        boolean first = true;
        for (JComponent chip : chips) {
            int w = chip.getPreferredSize().width + 6;
            if (row == null || x + w > width) {
                if (!first) stack.add(Box.createVerticalStrut(5));
                first = false;
                row = transparent();
                row.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                stack.add(row);
                x = 0;
            }
            row.add(chip);
            x += w;
        }
        stack.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(1, stack.getPreferredSize().height)));
        return stack;
    }

    public static void addToStack(JPanel stack, JComponent c) {
        if (stack.getComponentCount() > 0) {
            Object gapProp = stack.getClientProperty("stackGap");
            int gap = gapProp instanceof Integer ? (Integer) gapProp : 0;
            if (gap > 0) stack.add(Box.createVerticalStrut(gap));
        }
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(c);
    }

    /** Horizontal row, left aligned, with gaps. */
    public static JPanel row(int gap, JComponent... items) {
        JPanel p = transparent();
        p.setLayout(new FlowLayout(FlowLayout.LEFT, gap, 0));
        for (JComponent c : items) p.add(c);
        return p;
    }

    // ---------- Labels ----------

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel h1(String text) { return label(text, Theme.H1, Theme.INK); }
    public static JLabel h2(String text) { return label(text, Theme.H2, Theme.INK); }
    public static JLabel h3(String text) { return label(text, Theme.H3, Theme.INK); }
    public static JLabel body(String text) { return label(text, Theme.BODY, Theme.INK); }
    public static JLabel muted(String text) { return label(text, Theme.SMALL, Theme.MUTED); }

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Multi-line wrapping label using HTML at a fixed pixel width. */
    public static JLabel wrap(String text, int width, Font font, Color color) {
        String html = "<html><body style='width:" + width + "px'>"
                + esc(text).replace("\n", "<br>") + "</body></html>";
        JLabel l = new JLabel(html);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JTextArea readOnlyArea(String text, int rows) {
        JTextArea a = new JTextArea(text, rows, 30);
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Theme.BODY);
        a.setForeground(Theme.INK);
        a.setBackground(Theme.BG);
        a.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        a.setCaretColor(Theme.BG);
        return a;
    }

    // ---------- Buttons ----------

    public enum ButtonKind { PRIMARY, SOFT, OUTLINE, DANGER, SUCCESS, GHOST }

    public static class FlatButton extends JButton {
        private final ButtonKind kind;
        private boolean hover, pressed;

        public FlatButton(String text, ButtonKind kind) {
            super(text);
            this.kind = kind;
            setFont(Theme.BODY_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
            setForeground(fgFor(false));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        private Color fgFor(boolean disabled) {
            if (disabled) return Theme.FAINT;
            switch (kind) {
                case PRIMARY: return Color.WHITE;
                case DANGER: return Color.WHITE;
                case SUCCESS: return Color.WHITE;
                case SOFT: return Theme.PRIMARY;
                default: return Theme.INK;
            }
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setForeground(fgFor(!b));
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = null, border = null;
            boolean en = isEnabled();
            switch (kind) {
                case PRIMARY:
                    bg = !en ? new Color(0xC7CBF5) : pressed ? Theme.PRIMARY_DARK : hover ? Theme.PRIMARY_DARK : Theme.PRIMARY;
                    break;
                case DANGER:
                    bg = !en ? new Color(0xF3C1C1) : hover ? Theme.DANGER.darker() : Theme.DANGER;
                    break;
                case SUCCESS:
                    bg = !en ? new Color(0xB5DFC3) : hover ? Theme.SUCCESS.darker() : Theme.SUCCESS;
                    break;
                case SOFT:
                    bg = hover ? new Color(0xE0E5FF) : Theme.PRIMARY_SOFT;
                    break;
                case OUTLINE:
                    bg = hover ? new Color(0xF6F7FB) : Theme.CARD;
                    border = Theme.LINE;
                    break;
                case GHOST:
                    bg = hover ? new Color(0xE9ECF3) : null;
                    break;
            }
            if (bg != null) {
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static FlatButton primary(String text) { return new FlatButton(text, ButtonKind.PRIMARY); }
    public static FlatButton soft(String text) { return new FlatButton(text, ButtonKind.SOFT); }
    public static FlatButton outline(String text) { return new FlatButton(text, ButtonKind.OUTLINE); }
    public static FlatButton danger(String text) { return new FlatButton(text, ButtonKind.DANGER); }
    public static FlatButton success(String text) { return new FlatButton(text, ButtonKind.SUCCESS); }
    public static FlatButton ghost(String text) { return new FlatButton(text, ButtonKind.GHOST); }

    public static FlatButton iconButton(String text, String icon, ButtonKind kind) {
        FlatButton b = new FlatButton(text, kind);
        Color ic = kind == ButtonKind.PRIMARY || kind == ButtonKind.DANGER || kind == ButtonKind.SUCCESS
                ? Color.WHITE : kind == ButtonKind.SOFT ? Theme.PRIMARY : Theme.MUTED;
        b.setIcon(new VectorIcon(icon, 16, ic));
        b.setIconTextGap(7);
        return b;
    }

    public static JButton link(String text, Runnable action) {
        JButton b = new JButton("<html><u>" + esc(text) + "</u></html>");
        b.setFont(Theme.SMALL_BOLD);
        b.setForeground(Theme.PRIMARY);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        b.addActionListener(e -> action.run());
        return b;
    }

    // ---------- Inputs ----------

    public static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                new RoundedBorder(10, Theme.LINE),
                BorderFactory.createEmptyBorder(8, 11, 8, 11));
    }

    public static class RoundedBorder implements Border {
        private final int arc;
        private final Color color;
        public RoundedBorder(int arc, Color color) { this.arc = arc; this.color = color; }
        @Override public Insets getBorderInsets(Component c) { return new Insets(2, 2, 2, 2); }
        @Override public boolean isBorderOpaque() { return false; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.hasFocus() ? Theme.PRIMARY : color);
            g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1.5, h - 1.5, arc, arc));
            g2.dispose();
        }
    }

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        styleInput(f, placeholder);
        return f;
    }

    public static JPasswordField passwordField(String placeholder) {
        JPasswordField f = new JPasswordField();
        styleInput(f, placeholder);
        return f;
    }

    private static void styleInput(JTextComponent f, String placeholder) {
        f.setFont(Theme.BODY);
        f.setForeground(Theme.INK);
        f.setBackground(Theme.CARD);
        f.setCaretColor(Theme.PRIMARY);
        f.setBorder(fieldBorder());
        if (placeholder != null && !placeholder.isEmpty() && f instanceof JTextField) {
            JTextField tf = (JTextField) f;
            tf.putClientProperty("placeholder", placeholder);
            tf.setUI(new javax.swing.plaf.basic.BasicTextFieldUI() {
                @Override
                protected void paintSafely(Graphics g) {
                    super.paintSafely(g);
                    if (tf.getText().isEmpty() && !tf.hasFocus()) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        g2.setColor(Theme.FAINT);
                        g2.setFont(Theme.BODY);
                        Insets in = tf.getInsets();
                        g2.drawString(placeholder, in.left, tf.getHeight() / 2 + 5);
                        g2.dispose();
                    }
                }
            });
        }
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.repaint(); }
            @Override public void focusLost(FocusEvent e) { f.repaint(); }
        });
    }

    public static JTextArea area(int rows, String placeholder) {
        JTextArea a = new JTextArea(rows, 30);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Theme.BODY);
        a.setForeground(Theme.INK);
        a.setBackground(Theme.CARD);
        a.setCaretColor(Theme.PRIMARY);
        a.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));
        if (placeholder != null) a.setToolTipText(placeholder);
        return a;
    }

    public static JScrollPane areaScroll(JTextArea a, int rows) {
        JScrollPane sp = new JScrollPane(a);
        sp.setBorder(new RoundedBorder(10, Theme.LINE));
        sp.setPreferredSize(new Dimension(300, rows * 22 + 18));
        sp.getVerticalScrollBar().setUnitIncrement(12);
        return sp;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(Theme.BODY);
        c.setBackground(Theme.CARD);
        c.setForeground(Theme.INK);
        ((JComponent) c.getRenderer()).setOpaque(true);
        return c;
    }

    public static JCheckBox check(String text, boolean selected) {
        JCheckBox c = new JCheckBox(text, selected);
        c.setFont(Theme.BODY);
        c.setOpaque(false);
        c.setForeground(Theme.INK);
        c.setFocusPainted(false);
        return c;
    }

    // ---------- Chips / badges / avatars ----------

    public static JLabel chip(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Theme.TINY.deriveFont(Font.BOLD));
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return l;
    }

    public static JLabel skillChip(String skill, boolean matched) {
        return matched ? chip(skill, Theme.SUCCESS_SOFT, Theme.SUCCESS)
                : chip(skill, new Color(0xE7EAF2), new Color(0x4B5563));
    }

    public static JLabel categoryChip(String category) {
        return chip(category, new Color(0xE4E9FF), Theme.PRIMARY);
    }

    public static JLabel projectStatusBadge(Project.Status status) {
        switch (status) {
            case OPEN: return chip("Open", Theme.SUCCESS_SOFT, Theme.SUCCESS);
            case IN_PROGRESS: return chip("In progress", Theme.INFO_SOFT, Theme.INFO);
            default: return chip("Completed", new Color(0xF1F2F6), Theme.MUTED);
        }
    }

    public static JLabel applicationStatusBadge(Application.Status status) {
        switch (status) {
            case PENDING: return chip("Pending", Theme.WARNING_SOFT, Theme.WARNING);
            case ACCEPTED: return chip("Accepted", Theme.SUCCESS_SOFT, Theme.SUCCESS);
            case REJECTED: return chip("Declined", Theme.DANGER_SOFT, Theme.DANGER);
            default: return chip("Withdrawn", new Color(0xF1F2F6), Theme.MUTED);
        }
    }

    public static JComponent avatar(User u, int size) {
        Color color = Theme.avatarColor(u.getId() + u.getName());
        String initials = u.initials();
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, size, size);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, Math.max(10, size * 36 / 100)));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(initials);
                g2.drawString(initials, (size - tw) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        c.setMinimumSize(new Dimension(size, size));
        c.setMaximumSize(new Dimension(size, size));
        return c;
    }

    /** Small circular count badge (for sidebar). */
    public static JComponent countBadge(long count) {
        String text = count > 99 ? "99+" : String.valueOf(count);
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xEF4444));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        int w = Math.max(18, text.length() * 8 + 10);
        c.setPreferredSize(new Dimension(w, 18));
        c.setMaximumSize(new Dimension(w, 18));
        c.setMinimumSize(new Dimension(w, 18));
        return c;
    }

    // ---------- Misc ----------

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.BG);
        sp.setBackground(Theme.BG);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    public static JSeparator separator() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.LINE);
        s.setBackground(Theme.LINE);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public static JPanel emptyState(String icon, String title, String subtitle) {
        JPanel p = transparent();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));
        JLabel ic = new JLabel(new VectorIcon(icon, 44, Theme.FAINT));
        ic.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel t = label(title, Theme.H3, Theme.MUTED);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = label(subtitle, Theme.SMALL, Theme.FAINT);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(ic);
        p.add(Box.createVerticalStrut(12));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    public static JLabel errorLabel() {
        JLabel l = label(" ", Theme.SMALL, Theme.DANGER);
        return l;
    }

    /** Form row: caption above the input. */
    public static JPanel formRow(String caption, JComponent input) {
        JPanel p = transparent();
        p.setLayout(new BorderLayout(0, 5));
        p.add(label(caption, Theme.SMALL_BOLD, Theme.MUTED), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "CollabHub", JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "CollabHub", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Run action on click for any component (makes cards clickable). */
    public static void onClick(JComponent c, Runnable action) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });
    }

    /** Constrain a component's max width so BoxLayout stacks fill nicely. */
    public static JComponent fill(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    public static Consumer<String> noop() { return s -> {}; }
}
