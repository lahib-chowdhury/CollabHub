package collabhub.ui;

import collabhub.AppContext;
import collabhub.model.Project;
import collabhub.model.User;
import collabhub.util.Times;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Read-only profile of another student, with a message action. */
public class UserProfileDialog extends JDialog {
    public UserProfileDialog(MainFrame owner, AppContext ctx, User user) {
        super(owner, user.getName(), true);
        setSize(520, 640);
        setMinimumSize(new Dimension(460, 480));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        JPanel content = Ui.stack(12);
        content.setBorder(BorderFactory.createEmptyBorder(24, 26, 16, 26));

        // identity
        JPanel idRow = Ui.transparent();
        idRow.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
        idRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        idRow.add(Ui.avatar(user, 64));
        JPanel idText = Ui.transparent();
        idText.setLayout(new BoxLayout(idText, BoxLayout.Y_AXIS));
        idText.add(Ui.label(user.getName(), Theme.H2, Theme.INK));
        idText.add(Ui.label(user.affiliation(), Theme.SMALL, Theme.MUTED));
        if (!user.getYear().isEmpty()) idText.add(Ui.label(user.getYear(), Theme.SMALL, Theme.FAINT));
        idText.add(Ui.label("Member since " + Times.date(user.getJoinedAt()), Theme.TINY, Theme.FAINT));
        idRow.add(idText);
        content.add(idRow);

        if (!user.getBio().isEmpty()) {
            JTextArea bio = Ui.readOnlyArea(user.getBio(), 2);
            bio.setAlignmentX(Component.LEFT_ALIGNMENT);
            bio.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            content.add(bio);
        }

        chipSection(content, "Skills", user.getSkills(), true);
        chipSection(content, "Interests", user.getInterests(), false);

        if (!user.getAchievements().isEmpty()) {
            JLabel h = Ui.h3("Achievements & past projects");
            h.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(h);
            for (String a : user.getAchievements()) {
                JLabel l = Ui.wrap("★  " + a, 420, Theme.BODY, Theme.INK);
                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                content.add(l);
            }
        }

        List<Project> owned = ctx.projects.ownedBy(user.getId());
        if (!owned.isEmpty()) {
            JLabel h = Ui.h3("Projects by " + user.getName().split(" ")[0]);
            h.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(h);
            for (Project p : owned) {
                JPanel row = Ui.transparent();
                row.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                JButton link = Ui.link(p.getTitle(), () -> {
                    dispose();
                    owner.openProject(p);
                });
                row.add(link);
                row.add(Ui.projectStatusBadge(p.getStatus()));
                content.add(row);
            }
        }

        add(Ui.scroll(content), BorderLayout.CENTER);

        JPanel footer = Ui.transparent();
        footer.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(8, 26, 14, 26));
        Ui.FlatButton close = Ui.outline("Close");
        close.addActionListener(e -> dispose());
        footer.add(close);
        if (!user.getId().equals(ctx.me().getId())) {
            Ui.FlatButton message = Ui.iconButton("Message", "chat", Ui.ButtonKind.PRIMARY);
            message.addActionListener(e -> {
                dispose();
                owner.openChatWith(user);
            });
            footer.add(message);
        }
        add(footer, BorderLayout.SOUTH);
    }

    private void chipSection(JPanel parent, String title, List<String> items, boolean skillStyle) {
        if (items.isEmpty()) return;
        JLabel h = Ui.h3(title);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(h);
        java.util.List<JComponent> chips = new java.util.ArrayList<>();
        for (String s : items) chips.add(skillStyle ? Ui.skillChip(s, false) : Ui.categoryChip(s));
        parent.add(Ui.chipRows(chips, 420));
    }
}
