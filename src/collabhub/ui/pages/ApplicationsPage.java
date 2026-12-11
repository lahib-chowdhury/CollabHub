package collabhub.ui.pages;

import collabhub.AppContext;
import collabhub.model.Application;
import collabhub.model.Project;
import collabhub.model.User;
import collabhub.ui.*;
import collabhub.util.Times;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Received applications (review/accept/reject) and sent applications (track status). */
public class ApplicationsPage extends JPanel implements Page {
    private final AppContext ctx;
    private final MainFrame frame;
    private final CardLayout tabs = new CardLayout();
    private final JPanel tabContent = new JPanel(tabs);
    private final JPanel receivedList = Ui.stack(12);
    private final JPanel sentList = Ui.stack(12);
    private Ui.FlatButton receivedTab;
    private Ui.FlatButton sentTab;
    private boolean showingReceived = true;

    public ApplicationsPage(AppContext ctx, MainFrame frame) {
        this.ctx = ctx;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = Ui.transparent();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JPanel titles = Ui.transparent();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(Ui.h1("Applications"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.muted("Review who wants to join your projects, and track your own applications."));
        header.add(titles);
        header.add(Box.createVerticalStrut(16));

        JPanel tabRow = Ui.transparent();
        tabRow.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        receivedTab = Ui.soft("Received");
        sentTab = Ui.ghost("Sent");
        receivedTab.addActionListener(e -> selectTab(true));
        sentTab.addActionListener(e -> selectTab(false));
        tabRow.add(receivedTab);
        tabRow.add(sentTab);
        header.add(tabRow);
        add(header, BorderLayout.NORTH);

        tabContent.setOpaque(false);
        tabContent.add(Ui.scroll(receivedList), "received");
        tabContent.add(Ui.scroll(sentList), "sent");
        tabContent.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        add(tabContent, BorderLayout.CENTER);
    }

    public void selectTab(boolean received) {
        showingReceived = received;
        tabs.show(tabContent, received ? "received" : "sent");
        styleTabs();
    }

    private void styleTabs() {
        Container parent = receivedTab.getParent();
        parent.removeAll();
        receivedTab = showingReceived ? Ui.soft(receivedTab.getText()) : Ui.ghost(receivedTab.getText());
        sentTab = showingReceived ? Ui.ghost(sentTab.getText()) : Ui.soft(sentTab.getText());
        receivedTab.addActionListener(e -> selectTab(true));
        sentTab.addActionListener(e -> selectTab(false));
        parent.add(receivedTab);
        parent.add(sentTab);
        parent.revalidate();
        parent.repaint();
    }

    @Override
    public void refresh() {
        receivedTab.setText("Received (" + ctx.applications.receivedBy(ctx.me().getId()).size() + ")");
        sentTab.setText("Sent (" + ctx.db.applicationsByUser(ctx.me().getId()).size() + ")");
        buildReceived();
        buildSent();
        selectTab(showingReceived);
    }

    private void buildReceived() {
        receivedList.removeAll();
        List<Application> apps = ctx.applications.receivedBy(ctx.me().getId());
        if (apps.isEmpty()) {
            receivedList.add(Ui.emptyState("inbox", "No applications received yet",
                    "When students apply to your projects, they'll appear here."));
        }
        for (Application a : apps) {
            Project p = ctx.db.project(a.getProjectId());
            User applicant = ctx.db.user(a.getApplicantId());
            if (p == null || applicant == null) continue;
            receivedList.add(receivedCard(a, p, applicant));
        }
        receivedList.revalidate();
        receivedList.repaint();
    }

    private JPanel receivedCard(Application a, Project p, User applicant) {
        Ui.RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(16, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel info = Ui.transparent();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel top = Ui.transparent();
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(Ui.avatar(applicant, 34));
        JPanel who = Ui.transparent();
        who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
        JButton nameBtn = Ui.link(applicant.getName(), () -> frame.openUserProfile(applicant));
        nameBtn.setFont(Theme.BODY_BOLD);
        nameBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        who.add(nameBtn);
        JLabel aff = Ui.muted(applicant.affiliation());
        aff.setAlignmentX(Component.LEFT_ALIGNMENT);
        who.add(aff);
        top.add(who);
        top.add(Ui.applicationStatusBadge(a.getStatus()));
        info.add(top);
        info.add(Box.createVerticalStrut(8));

        JPanel meta = Ui.transparent();
        meta.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.add(Ui.muted("Applied to"));
        JButton projBtn = Ui.link(p.getTitle(), () -> frame.openProject(p));
        meta.add(projBtn);
        meta.add(Ui.chip(a.getRole(), Theme.PRIMARY_SOFT, Theme.PRIMARY));
        int pct = ctx.projects.matchPercent(p, applicant);
        if (pct > 0) meta.add(Ui.chip(pct + "% skill match", Theme.SUCCESS_SOFT, Theme.SUCCESS));
        meta.add(Ui.muted("· " + Times.ago(a.getCreatedAt())));
        info.add(meta);
        info.add(Box.createVerticalStrut(8));

        JLabel msg = Ui.wrap("“" + a.getMessage() + "”", 540, Theme.BODY, Theme.MUTED);
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(msg);

        if (!applicant.getSkills().isEmpty()) {
            info.add(Box.createVerticalStrut(8));
            java.util.List<JComponent> chips = new java.util.ArrayList<>();
            int n = 0;
            for (String s : applicant.getSkills()) {
                if (n++ >= 5) break;
                chips.add(Ui.skillChip(s, false));
            }
            info.add(Ui.chipRows(chips, 540));
        }
        card.add(info, BorderLayout.CENTER);

        JPanel actions = Ui.transparent();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setPreferredSize(new Dimension(140, 10));
        if (a.getStatus() == Application.Status.PENDING) {
            Ui.FlatButton accept = Ui.iconButton("Accept", "check", Ui.ButtonKind.SUCCESS);
            accept.setAlignmentX(Component.RIGHT_ALIGNMENT);
            accept.addActionListener(e -> {
                try {
                    ctx.applications.accept(ctx.me(), a);
                    Ui.showInfo(this, applicant.getName() + " is now on the team!\nA welcome message was sent and the team chat is ready.");
                    frame.refreshAll();
                } catch (IllegalArgumentException ex) {
                    Ui.showError(this, ex.getMessage());
                }
            });
            actions.add(accept);
            actions.add(Box.createVerticalStrut(8));
            Ui.FlatButton reject = Ui.iconButton("Decline", "x", Ui.ButtonKind.OUTLINE);
            reject.setAlignmentX(Component.RIGHT_ALIGNMENT);
            reject.addActionListener(e -> {
                if (!Ui.confirm(this, "Decline " + applicant.getName() + "'s application?", "Decline application")) return;
                try {
                    ctx.applications.reject(ctx.me(), a);
                    frame.refreshAll();
                } catch (IllegalArgumentException ex) {
                    Ui.showError(this, ex.getMessage());
                }
            });
            actions.add(reject);
            actions.add(Box.createVerticalStrut(8));
        }
        Ui.FlatButton message = Ui.iconButton("Message", "chat", Ui.ButtonKind.GHOST);
        message.setAlignmentX(Component.RIGHT_ALIGNMENT);
        message.addActionListener(e -> frame.openChatWith(applicant));
        actions.add(message);
        card.add(actions, BorderLayout.EAST);

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private void buildSent() {
        sentList.removeAll();
        List<Application> apps = ctx.db.applicationsByUser(ctx.me().getId());
        if (apps.isEmpty()) {
            JPanel empty = Ui.emptyState("send", "You haven't applied to any projects",
                    "Find something exciting in Discover and apply.");
            sentList.add(empty);
        }
        for (Application a : apps) {
            Project p = ctx.db.project(a.getProjectId());
            if (p == null) continue;
            User owner = ctx.db.user(p.getOwnerId());
            sentList.add(sentCard(a, p, owner));
        }
        sentList.revalidate();
        sentList.repaint();
    }

    private JPanel sentCard(Application a, Project p, User owner) {
        Ui.RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(16, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel info = Ui.transparent();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JPanel top = Ui.transparent();
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton title = Ui.link(p.getTitle(), () -> frame.openProject(p));
        title.setFont(Theme.H3);
        top.add(title);
        top.add(Ui.applicationStatusBadge(a.getStatus()));
        top.add(Ui.chip(a.getRole(), Theme.PRIMARY_SOFT, Theme.PRIMARY));
        info.add(top);
        info.add(Box.createVerticalStrut(6));
        JPanel meta = Ui.transparent();
        meta.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (owner != null) {
            meta.add(Ui.avatar(owner, 20));
            meta.add(Ui.muted(owner.getName() + " · " + owner.affiliation()));
        }
        meta.add(Ui.muted("· applied " + Times.ago(a.getCreatedAt())));
        info.add(meta);
        info.add(Box.createVerticalStrut(6));
        JLabel msg = Ui.wrap("“" + a.getMessage() + "”", 540, Theme.SMALL, Theme.FAINT);
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(msg);
        card.add(info, BorderLayout.CENTER);

        JPanel actions = Ui.transparent();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setPreferredSize(new Dimension(150, 10));
        if (owner != null) {
            Ui.FlatButton message = Ui.iconButton("Message owner", "chat", Ui.ButtonKind.OUTLINE);
            message.setAlignmentX(Component.RIGHT_ALIGNMENT);
            message.addActionListener(e -> frame.openChatWith(owner));
            actions.add(message);
            actions.add(Box.createVerticalStrut(8));
        }
        if (a.getStatus() == Application.Status.PENDING) {
            Ui.FlatButton withdraw = Ui.ghost("Withdraw");
            withdraw.setAlignmentX(Component.RIGHT_ALIGNMENT);
            withdraw.addActionListener(e -> {
                if (!Ui.confirm(this, "Withdraw this application?", "Withdraw")) return;
                try {
                    ctx.applications.withdraw(ctx.me(), a);
                    frame.refreshAll();
                } catch (IllegalArgumentException ex) {
                    Ui.showError(this, ex.getMessage());
                }
            });
            actions.add(withdraw);
        } else if (a.getStatus() == Application.Status.ACCEPTED) {
            Ui.FlatButton chat = Ui.iconButton("Team chat", "users", Ui.ButtonKind.SOFT);
            chat.setAlignmentX(Component.RIGHT_ALIGNMENT);
            chat.addActionListener(e -> frame.openTeamChat(p));
            actions.add(chat);
        }
        card.add(actions, BorderLayout.EAST);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }
}
