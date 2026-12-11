package collabhub.ui.pages;

import collabhub.AppContext;
import collabhub.data.Json;
import collabhub.model.User;
import collabhub.ui.*;
import collabhub.util.Times;

import javax.swing.*;
import java.awt.*;

/** View & edit the signed-in student's profile, plus password change. */
public class ProfilePage extends JPanel implements Page {
    private final AppContext ctx;
    private final MainFrame frame;

    private final JTextField name = Ui.field(null);
    private final JTextField university = Ui.field(null);
    private final JTextField department = Ui.field(null);
    private final JComboBox<String> year = Ui.combo(new String[]{
            "", "1st year", "2nd year", "3rd year", "4th year", "Masters", "PhD", "Other"});
    private final JTextArea bio = Ui.area(3, "A short introduction…");
    private final JTextField skills = Ui.field("e.g. Python, Machine Learning, Figma");
    private final JTextField interests = Ui.field("e.g. AI, Robotics, EdTech");
    private final JTextArea achievements = Ui.area(3, "One achievement or past project per line");
    private final JLabel saveStatus = Ui.muted(" ");

    private final JPasswordField oldPw = Ui.passwordField("Current password");
    private final JPasswordField newPw = Ui.passwordField("New password");
    private final JPasswordField confirmPw = Ui.passwordField("Repeat new password");

    private JPanel identity;

    public ProfilePage(AppContext ctx, MainFrame frame) {
        this.ctx = ctx;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel titles = Ui.transparent();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.h1("My profile"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.muted("This is what other students see when you apply or publish."));
        add(titles, BorderLayout.NORTH);

        JPanel body = new Ui.GridBody();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0; gbc.fill = GridBagConstraints.BOTH; gbc.anchor = GridBagConstraints.NORTH;
        gbc.gridx = 0; gbc.weightx = 0.30; gbc.insets = new Insets(0, 0, 0, 16);
        identity = Ui.card();
        body.add(identity, gbc);
        gbc.gridx = 1; gbc.weightx = 0.70; gbc.insets = new Insets(0, 0, 0, 0);
        body.add(form(), gbc);

        JScrollPane sp = Ui.scroll(body);
        sp.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        add(sp, BorderLayout.CENTER);
    }

    private JPanel form() {
        JPanel stack = Ui.stack(14);

        Ui.RoundedPanel edit = Ui.card();
        edit.setLayout(new BoxLayout(edit, BoxLayout.Y_AXIS));
        edit.setAlignmentX(Component.LEFT_ALIGNMENT);
        edit.add(Ui.h2("Profile details"));
        edit.add(Box.createVerticalStrut(14));

        Ui.addToStack(edit, Ui.formRow("Full name", name));
        edit.add(Box.createVerticalStrut(10));
        Ui.addToStack(edit, Ui.formRow("University / college", university));
        edit.add(Box.createVerticalStrut(10));
        JPanel deptRow = Ui.transparent();
        deptRow.setLayout(new BorderLayout(10, 0));
        deptRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        deptRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        deptRow.add(Ui.formRow("Department", department), BorderLayout.CENTER);
        JPanel yearRow = Ui.formRow("Year", year);
        yearRow.setPreferredSize(new Dimension(130, 64));
        deptRow.add(yearRow, BorderLayout.EAST);
        edit.add(deptRow);
        edit.add(Box.createVerticalStrut(10));
        Ui.addToStack(edit, Ui.formRow("Bio", Ui.areaScroll(bio, 3)));
        edit.add(Box.createVerticalStrut(10));
        Ui.addToStack(edit, Ui.formRow("Skills (comma separated)", skills));
        edit.add(Box.createVerticalStrut(10));
        Ui.addToStack(edit, Ui.formRow("Interests (comma separated)", interests));
        edit.add(Box.createVerticalStrut(10));
        Ui.addToStack(edit, Ui.formRow("Achievements & past projects (one per line)", Ui.areaScroll(achievements, 3)));
        edit.add(Box.createVerticalStrut(14));

        JPanel saveRow = Ui.transparent();
        saveRow.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        saveRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.FlatButton save = Ui.iconButton("Save profile", "check", Ui.ButtonKind.PRIMARY);
        save.addActionListener(e -> saveProfile());
        saveRow.add(save);
        saveRow.add(saveStatus);
        edit.add(saveRow);
        Ui.addToStack(stack, edit);

        Ui.RoundedPanel security = Ui.card();
        security.setLayout(new BoxLayout(security, BoxLayout.Y_AXIS));
        security.setAlignmentX(Component.LEFT_ALIGNMENT);
        security.add(Ui.h2("Security"));
        security.add(Box.createVerticalStrut(12));
        JPanel pwRow = Ui.transparent();
        pwRow.setLayout(new GridLayout(1, 3, 10, 0));
        pwRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pwRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        pwRow.add(Ui.formRow("Current password", oldPw));
        pwRow.add(Ui.formRow("New password", newPw));
        pwRow.add(Ui.formRow("Repeat new password", confirmPw));
        security.add(pwRow);
        security.add(Box.createVerticalStrut(12));
        Ui.FlatButton change = Ui.outline("Change password");
        change.setAlignmentX(Component.LEFT_ALIGNMENT);
        change.addActionListener(e -> {
            try {
                ctx.auth.changePassword(new String(oldPw.getPassword()),
                        new String(newPw.getPassword()), new String(confirmPw.getPassword()));
                oldPw.setText(""); newPw.setText(""); confirmPw.setText("");
                Ui.showInfo(this, "Password changed successfully.");
            } catch (IllegalArgumentException ex) {
                Ui.showError(this, ex.getMessage());
            }
        });
        security.add(change);
        Ui.addToStack(stack, security);

        return stack;
    }

    private void saveProfile() {
        try {
            java.util.List<String> ach = new java.util.ArrayList<>();
            for (String line : achievements.getText().split("\n")) {
                if (!line.trim().isEmpty()) ach.add(line.trim());
            }
            ctx.auth.updateProfile(name.getText(), university.getText(), department.getText(),
                    (String) year.getSelectedItem(), bio.getText(),
                    Json.splitCsv(skills.getText()), Json.splitCsv(interests.getText()), ach);
            saveStatus.setText("Saved ✓");
            saveStatus.setForeground(Theme.SUCCESS);
            buildIdentity();
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            Ui.showError(this, ex.getMessage());
        }
    }

    private void buildIdentity() {
        User me = ctx.me();
        identity.removeAll();
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));

        JPanel header = Ui.transparent();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        JComponent avatar = Ui.avatar(me, 84);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(avatar);
        header.add(Box.createVerticalStrut(12));
        JLabel nm = Ui.label(me.getName(), Theme.H2, Theme.INK);
        nm.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(nm);
        header.add(Box.createVerticalStrut(4));
        JLabel aff = Ui.wrap(me.affiliation(), 240, Theme.SMALL, Theme.MUTED);
        aff.setAlignmentX(Component.CENTER_ALIGNMENT);
        aff.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(aff);
        if (!me.getYear().isEmpty()) {
            header.add(Box.createVerticalStrut(2));
            JLabel yr = Ui.label(me.getYear(), Theme.SMALL, Theme.FAINT);
            yr.setAlignmentX(Component.CENTER_ALIGNMENT);
            header.add(yr);
        }
        header.add(Box.createVerticalStrut(6));
        JLabel joined = Ui.label("Member since " + Times.date(me.getJoinedAt()), Theme.TINY, Theme.FAINT);
        joined.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(joined);
        identity.add(header);
        identity.add(Box.createVerticalStrut(16));
        identity.add(Ui.separator());
        identity.add(Box.createVerticalStrut(12));

        addChipSection(identity, "Skills", me.getSkills(), true);
        addChipSection(identity, "Interests", me.getInterests(), false);

        if (!me.getAchievements().isEmpty()) {
            identity.add(Box.createVerticalStrut(10));
            JLabel h = Ui.label("Achievements", Theme.SMALL_BOLD, Theme.MUTED);
            h.setAlignmentX(Component.LEFT_ALIGNMENT);
            identity.add(h);
            identity.add(Box.createVerticalStrut(6));
            for (String a : me.getAchievements()) {
                JLabel l = Ui.wrap("★  " + a, 240, Theme.SMALL, Theme.INK);
                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                identity.add(l);
                identity.add(Box.createVerticalStrut(4));
            }
        }
        identity.revalidate();
        identity.repaint();
    }

    private void addChipSection(JPanel parent, String title, java.util.List<String> items, boolean skillStyle) {
        JLabel h = Ui.label(title, Theme.SMALL_BOLD, Theme.MUTED);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(h);
        parent.add(Box.createVerticalStrut(6));
        if (items.isEmpty()) {
            JLabel none = Ui.label("Not set yet", Theme.TINY, Theme.FAINT);
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            parent.add(none);
            return;
        }
        java.util.List<JComponent> chips = new java.util.ArrayList<>();
        for (String s : items) chips.add(skillStyle ? Ui.skillChip(s, true) : Ui.categoryChip(s));
        parent.add(Ui.chipRows(chips, 250));
    }

    @Override
    public void refresh() {
        User me = ctx.me();
        name.setText(me.getName());
        university.setText(me.getUniversity());
        department.setText(me.getDepartment());
        year.setSelectedItem(me.getYear());
        bio.setText(me.getBio());
        skills.setText(Json.joinCsv(me.getSkills()));
        interests.setText(Json.joinCsv(me.getInterests()));
        achievements.setText(String.join("\n", me.getAchievements()));
        saveStatus.setText(" ");
        buildIdentity();
    }
}
