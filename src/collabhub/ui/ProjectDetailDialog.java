package collabhub.ui;

import collabhub.AppContext;
import collabhub.model.Application;
import collabhub.model.Project;
import collabhub.model.User;
import collabhub.util.Times;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Full project details with role-aware actions: apply, manage, review, chat. */
public class ProjectDetailDialog extends JDialog {
    private final AppContext ctx;
    private final MainFrame frame;
    private final Project project;
    private final JPanel content = Ui.stack(14);

    public ProjectDetailDialog(MainFrame owner, AppContext ctx, Project project) {
        super(owner, project.getTitle(), true);
        this.ctx = ctx;
        this.frame = owner;
        this.project = project;
        setSize(720, 780);
        setMinimumSize(new Dimension(620, 560));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        add(Ui.scroll(content), BorderLayout.CENTER);

        JPanel footer = Ui.transparent();
        footer.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(8, 26, 14, 26));
        Ui.FlatButton close = Ui.outline("Close");
        close.addActionListener(e -> dispose());
        footer.add(close);
        add(footer, BorderLayout.SOUTH);

        rebuild();
    }

    private void add(JComponent c) { Ui.addToStack(content, c); }

    private void rebuild() {
        content.removeAll();
        User me = ctx.me();
        User owner = ctx.db.user(project.getOwnerId());
        boolean isOwner = project.getOwnerId().equals(me.getId());
        boolean isMember = project.getMemberIds().contains(me.getId());

        // ----- header -----
        JPanel chips = Ui.transparent();
        chips.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.add(Ui.categoryChip(project.getCategory()));
        chips.add(Ui.projectStatusBadge(project.getStatus()));
        if (isOwner) chips.add(Ui.chip("Your project", Theme.PRIMARY_SOFT, Theme.PRIMARY));
        else if (isMember) chips.add(Ui.chip("You're on this team", Theme.SUCCESS_SOFT, Theme.SUCCESS));
        add(chips);

        add(Ui.wrap(project.getTitle(), 600, Theme.H1, Theme.INK));

        if (owner != null) {
            JPanel ownerRow = Ui.transparent();
            ownerRow.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
            ownerRow.add(Ui.avatar(owner, 30));
            JButton ownerBtn = Ui.link(isOwner ? "You" : owner.getName(), () -> frame.openUserProfile(owner));
            ownerBtn.setFont(Theme.BODY_BOLD);
            ownerRow.add(ownerBtn);
            ownerRow.add(Ui.muted(owner.affiliation() + "  ·  posted " + Times.ago(project.getCreatedAt())));
            add(ownerRow);
        }

        // ----- stats -----
        JPanel stats = Ui.transparent();
        stats.setLayout(new GridLayout(1, 3, 10, 0));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        stats.add(miniStat(String.valueOf(project.filledPositions()) + " / " + project.getTeamSize(), "Team members"));
        stats.add(miniStat(project.isFull() ? "Full" : String.valueOf(project.openPositions()), "Open positions"));
        int pct = ctx.projects.matchPercent(project, me);
        stats.add(miniStat(pct + "%", "Your skill match"));
        add(stats);

        // ----- sections -----
        section("About this project", project.getDescription());
        if (!project.getObjectives().isEmpty()) section("Objectives & expected outcomes", project.getObjectives());
        if (!project.getRequirements().isEmpty()) section("Collaboration requirements", project.getRequirements());

        // skills
        JPanel skillsBlock = Ui.stack(7);
        Ui.addToStack(skillsBlock, Ui.h3("Required skills"));
        Set<String> mine = new HashSet<>();
        for (String s : me.getSkills()) mine.add(s.toLowerCase(Locale.ROOT));
        if (project.getRequiredSkills().isEmpty()) {
            Ui.addToStack(skillsBlock, Ui.muted("No specific skills required — enthusiasm welcome!"));
        } else {
            List<JComponent> skillChips = new ArrayList<>();
            for (String s : project.getRequiredSkills()) skillChips.add(Ui.skillChip(s, mine.contains(s.toLowerCase(Locale.ROOT))));
            Ui.addToStack(skillsBlock, Ui.chipRows(skillChips, 600));
            if (pct > 0 && !isOwner) Ui.addToStack(skillsBlock, Ui.muted("Green skills are ones you already have."));
        }
        add(skillsBlock);

        // roles
        if (!project.getRoles().isEmpty()) {
            JPanel rolesBlock = Ui.stack(7);
            Ui.addToStack(rolesBlock, Ui.h3("Open roles"));
            List<JComponent> roleChips = new ArrayList<>();
            for (String r : project.getRoles()) roleChips.add(Ui.categoryChip(r));
            Ui.addToStack(rolesBlock, Ui.chipRows(roleChips, 600));
            add(rolesBlock);
        }

        // team
        JPanel teamBlock = Ui.stack(7);
        Ui.addToStack(teamBlock, Ui.h3("Team"));
        List<JComponent> pills = new ArrayList<>();
        if (owner != null) pills.add(memberPill(owner, "Owner"));
        for (String id : project.getMemberIds()) {
            User u = ctx.db.user(id);
            if (u != null) pills.add(memberPill(u, "Member"));
        }
        Ui.addToStack(teamBlock, Ui.chipRows(pills, 600));
        add(teamBlock);

        add(Ui.separator());

        // ----- role-specific action area -----
        if (isOwner) buildOwnerActions();
        else if (isMember) buildMemberActions();
        else buildApplicantArea(owner);

        content.revalidate();
        content.repaint();
    }

    private JPanel miniStat(String value, String caption) {
        Ui.RoundedPanel p = new Ui.RoundedPanel(14, new Color(0xF8F9FC), Theme.LINE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel v = Ui.label(value, Theme.H2, Theme.INK);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel c = Ui.label(caption, Theme.TINY, Theme.MUTED);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(v);
        p.add(Box.createVerticalStrut(2));
        p.add(c);
        return p;
    }

    private void section(String heading, String text) {
        JPanel block = Ui.stack(6);
        Ui.addToStack(block, Ui.h3(heading));
        JTextArea area = Ui.readOnlyArea(text, 1);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        Ui.addToStack(block, area);
        add(block);
    }

    private JPanel memberPill(User u, String role) {
        Ui.RoundedPanel pill = new Ui.RoundedPanel(14, new Color(0xF8F9FC), Theme.LINE);
        pill.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pill.add(Ui.avatar(u, 26));
        JPanel text = Ui.transparent();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label(u.getId().equals(ctx.me().getId()) ? u.getName() + " (you)" : u.getName(), Theme.SMALL_BOLD, Theme.INK));
        text.add(Ui.label(role, Theme.TINY, Theme.FAINT));
        pill.add(text);
        Ui.onClick(pill, () -> frame.openUserProfile(u));
        return pill;
    }

    // ----- owner -----
    private void buildOwnerActions() {
        long pending = ctx.db.applicationsForProject(project.getId()).stream()
                .filter(a -> a.getStatus() == Application.Status.PENDING).count();

        add(Ui.h3("Manage your project"));

        JPanel buttons = Ui.transparent();
        buttons.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

        Ui.FlatButton review = Ui.iconButton("Review applications (" + pending + ")", "inbox", Ui.ButtonKind.PRIMARY);
        review.addActionListener(e -> {
            dispose();
            frame.openApplications(true);
        });
        buttons.add(review);

        Ui.FlatButton edit = Ui.iconButton("Edit", "edit", Ui.ButtonKind.OUTLINE);
        edit.addActionListener(e -> {
            new ProjectEditorDialog(frame, ctx, project).setVisible(true);
            rebuild();
        });
        buttons.add(edit);

        Ui.FlatButton chat = Ui.iconButton("Team chat", "chat", Ui.ButtonKind.SOFT);
        chat.addActionListener(e -> {
            dispose();
            frame.openTeamChat(project);
        });
        buttons.add(chat);

        Ui.FlatButton delete = Ui.iconButton("Delete", "trash", Ui.ButtonKind.GHOST);
        delete.setForeground(Theme.DANGER);
        delete.addActionListener(e -> {
            if (!Ui.confirm(this, "Delete \"" + project.getTitle() + "\"?\nApplications and the team chat will also be removed.",
                    "Delete project")) return;
            ctx.projects.delete(project);
            dispose();
        });
        buttons.add(delete);
        add(buttons);
    }

    // ----- member -----
    private void buildMemberActions() {
        JPanel row = Ui.transparent();
        row.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.add(Ui.label("You're a member of this team.", Theme.BODY_BOLD, Theme.SUCCESS));
        Ui.FlatButton chat = Ui.iconButton("Open team chat", "chat", Ui.ButtonKind.PRIMARY);
        chat.addActionListener(e -> {
            dispose();
            frame.openTeamChat(project);
        });
        row.add(chat);
        add(row);
    }

    // ----- visitor / applicant -----
    private void buildApplicantArea(User owner) {
        User me = ctx.me();
        Application active = ctx.applications.findActive(me.getId(), project.getId());

        JPanel messageRow = Ui.transparent();
        messageRow.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        if (owner != null) {
            Ui.FlatButton msg = Ui.iconButton("Message " + owner.getName().split(" ")[0], "chat", Ui.ButtonKind.OUTLINE);
            msg.addActionListener(e -> {
                dispose();
                frame.openChatWith(owner);
            });
            messageRow.add(msg);
        }

        if (active != null && active.getStatus() == Application.Status.PENDING) {
            JPanel pendingRow = Ui.transparent();
            pendingRow.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
            pendingRow.add(Ui.applicationStatusBadge(Application.Status.PENDING));
            pendingRow.add(Ui.muted("You applied " + Times.ago(active.getCreatedAt()) + " — waiting for the owner's review."));
            Ui.FlatButton withdraw = Ui.ghost("Withdraw application");
            withdraw.addActionListener(e -> {
                if (!Ui.confirm(this, "Withdraw your application?", "Withdraw")) return;
                ctx.applications.withdraw(me, active);
                rebuild();
            });
            pendingRow.add(withdraw);
            add(pendingRow);
            add(messageRow);
            return;
        }

        if (project.getStatus() != Project.Status.OPEN) {
            add(Ui.muted("This project is not recruiting right now (" + project.getStatus().label.toLowerCase() + ")."));
            add(messageRow);
            return;
        }
        if (project.isFull()) {
            add(Ui.muted("This team is currently full. Message the owner to express interest for the future."));
            add(messageRow);
            return;
        }

        add(Ui.h3("Apply to join this project"));

        List<String> roleOptions = new ArrayList<>();
        roleOptions.add("Any role");
        roleOptions.addAll(project.getRoles());
        JComboBox<String> roleCombo = Ui.combo(roleOptions.toArray(new String[0]));
        JPanel roleRow = Ui.formRow("Role you're applying for", roleCombo);
        roleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        add(roleRow);

        JTextArea pitch = Ui.area(3, "Introduce yourself and explain how you can contribute…");
        add(Ui.formRow("Your message to the owner", Ui.areaScroll(pitch, 3)));

        JPanel applyRow = Ui.transparent();
        applyRow.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        Ui.FlatButton apply = Ui.iconButton("Send application", "send", Ui.ButtonKind.PRIMARY);
        apply.addActionListener(e -> {
            try {
                String role = (String) roleCombo.getSelectedItem();
                ctx.applications.apply(me, project, "Any role".equals(role) ? "" : role, pitch.getText());
                Ui.showInfo(this, "Application sent! The owner has been notified by message.\nTrack its status under Applications → Sent.");
                rebuild();
            } catch (IllegalArgumentException ex) {
                Ui.showError(this, ex.getMessage());
            }
        });
        applyRow.add(apply);
        applyRow.add(messageRow);
        add(applyRow);
    }
}
