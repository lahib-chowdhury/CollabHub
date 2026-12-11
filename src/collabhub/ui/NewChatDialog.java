package collabhub.ui;

import collabhub.AppContext;
import collabhub.model.User;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Locale;

/** Pick a student to start a direct conversation with. */
public class NewChatDialog extends JDialog {
    public User selectedUser;

    private final AppContext ctx;
    private final JPanel list = Ui.stack(6);
    private final JTextField search = Ui.field("Search students by name, skill or university…");

    public NewChatDialog(Frame owner, AppContext ctx) {
        super(owner, "New message", true);
        this.ctx = ctx;
        setSize(460, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG);

        JPanel top = Ui.transparent();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        JLabel title = Ui.h2("Start a conversation");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(10));
        search.setAlignmentX(Component.LEFT_ALIGNMENT);
        search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        top.add(search);
        add(top, BorderLayout.NORTH);

        JScrollPane sp = Ui.scroll(list);
        sp.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        add(sp, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { rebuild(); }
            @Override public void removeUpdate(DocumentEvent e) { rebuild(); }
            @Override public void changedUpdate(DocumentEvent e) { rebuild(); }
        });
        rebuild();
    }

    private void rebuild() {
        list.removeAll();
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        int n = 0;
        for (User u : ctx.db.users()) {
            if (u.getId().equals(ctx.me().getId())) continue;
            String hay = (u.getName() + " " + u.affiliation() + " " + String.join(" ", u.getSkills()))
                    .toLowerCase(Locale.ROOT);
            if (!q.isEmpty() && !hay.contains(q)) continue;
            list.add(userRow(u));
            n++;
        }
        if (n == 0) list.add(Ui.emptyState("user", "No students found", "Try another search."));
        list.revalidate();
        list.repaint();
    }

    private JComponent userRow(User u) {
        Ui.RoundedPanel row = Ui.card();
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        row.add(Ui.avatar(u, 36), BorderLayout.WEST);
        JPanel text = Ui.transparent();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label(u.getName(), Theme.BODY_BOLD, Theme.INK));
        text.add(Ui.label(u.affiliation(), Theme.TINY, Theme.FAINT));
        row.add(text, BorderLayout.CENTER);
        JLabel go = new JLabel(new VectorIcon("chat", 18, Theme.PRIMARY));
        row.add(go, BorderLayout.EAST);
        Ui.onClick(row, () -> {
            selectedUser = u;
            dispose();
        });
        return row;
    }
}
