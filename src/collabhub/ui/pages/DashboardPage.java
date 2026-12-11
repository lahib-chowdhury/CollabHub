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

/** Landing page: greeting, stats, recommended projects and activity. */
public class DashboardPage extends JPanel implements Page {
    private final AppContext ctx;
    private final MainFrame frame;
    private final JPanel body = Ui.stack(16);

    public DashboardPage(AppContext ctx, MainFrame frame) {
        this.ctx = ctx;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = Ui.transparent();
        header.setLayout(new BorderLayout());
        JPanel titles = Ui.transparent();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.h1("Welcome back, " + ctx.me().getName().split(" ")[0]));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.muted("Here's what's happening in your collaboration network."));
        header.add(titles, BorderLayout.WEST);
        Ui.FlatButton publish = Ui.iconButton("Publish a project", "plus", Ui.ButtonKind.PRIMARY);
        publish.addActionListener(e -> frame.openNewProject());
        JPanel publishWrap = Ui.transparent();
        publishWrap.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        publishWrap.add(publish);
        header.add(publishWrap, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JScrollPane sp = Ui.scroll(body);
        sp.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        add(sp, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        body.removeAll();
        User me = ctx.me();

        // ----- stat cards -----
        long openCount = ctx.db.projects().stream()
                .filter(p -> p.getStatus() == Project.Status.OPEN && !p.isFull()).count();
        long myCount = ctx.projects.ownedBy(me.getId()).size() + ctx.projects.joinedBy(me.getId()).size();
        long pending = ctx.applications.pendingReceivedCount(me.getId());
        long unread = ctx.chat.totalUnread(me);

        JPanel stats = Ui.transparent();
        stats.setLayout(new GridLayout(1, 4, 14, 0));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        stats.add(stat("compass", String.valueOf(openCount), "Open projects", Theme.PRIMARY, () -> frame.navigate("discover")));
        stats.add(stat("folder", String.valueOf(myCount), "My teams", Theme.INFO, () -> frame.navigate("projects")));
        stats.add(stat("inbox", String.valueOf(pending), "Applications to review", Theme.WARNING, () -> frame.openApplications(true)));
        stats.add(stat("chat", String.valueOf(unread), "Unread messages", Theme.SUCCESS, () -> frame.navigate("messages")));
        body.add(stats);

        // ----- two columns -----
        JPanel columns = Ui.transparent();
        columns.setLayout(new GridBagLayout());
        columns.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.66; gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 0, 16);
        columns.add(recommended(), gbc);
        gbc.gridx = 1; gbc.weightx = 0.34; gbc.insets = new Insets(0, 0, 0, 0);
        columns.add(activity(), gbc);
        body.add(columns);

        body.revalidate();
        body.repaint();
    }

    private JPanel stat(String icon, String value, String caption, Color color, Runnable onClick) {
        Ui.RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(14, 0));
        JLabel ic = new JLabel(new VectorIcon(icon, 26, color));
        ic.setVerticalAlignment(SwingConstants.CENTER);
        JPanel text = Ui.transparent();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel v = Ui.label(value, Theme.font(Font.BOLD, 24), Theme.INK);
        JLabel c = Ui.label(caption, Theme.SMALL, Theme.MUTED);
        text.add(v);
        text.add(c);
        card.add(ic, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        Ui.onClick(card, onClick);
        return card;
    }

    private JPanel recommended() {
        JPanel wrap = Ui.transparent();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JPanel head = Ui.transparent();
        head.setLayout(new BorderLayout());
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JPanel left = Ui.transparent();
        left.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.add(new JLabel(new VectorIcon("spark", 18, Theme.PRIMARY)));
        left.add(Ui.h2("Recommended for you"));
        head.add(left, BorderLayout.CENTER);
        head.add(Ui.link("Browse all", () -> frame.navigate("discover")), BorderLayout.EAST);
        wrap.add(head);
        wrap.add(Box.createVerticalStrut(12));

        List<Project> recs = ctx.projects.recommendedFor(ctx.me(), 3);
        if (recs.isEmpty()) {
            wrap.add(Ui.emptyState("compass", "No recommendations yet",
                    "Add skills to your profile or publish your own project."));
        } else {
            for (Project p : recs) {
                wrap.add(new ProjectCard(frame, ctx, p, ProjectCard.Mode.DISCOVER, 350));
                wrap.add(Box.createVerticalStrut(12));
            }
        }
        return wrap;
    }

    private JPanel activity() {
        Ui.RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel head = Ui.transparent();
        head.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        head.add(new JLabel(new VectorIcon("clock", 18, Theme.MUTED)));
        head.add(Ui.h2("Recent activity"));
        card.add(head);
        card.add(Box.createVerticalStrut(12));

        List<Application> sent = ctx.db.applicationsByUser(ctx.me().getId());
        List<Application> received = ctx.applications.receivedBy(ctx.me().getId());
        int shown = 0;

        for (Application a : received) {
            if (shown >= 4) break;
            if (a.getStatus() != Application.Status.PENDING) continue;
            User u = ctx.db.user(a.getApplicantId());
            Project p = ctx.db.project(a.getProjectId());
            if (u == null || p == null) continue;
            card.add(activityRow(u.initials() + "", u.getName() + " applied to your project",
                    shorten(p.getTitle()) + " · " + Times.ago(a.getCreatedAt()),
                    Theme.WARNING, () -> frame.openApplications(true)));
            shown++;
        }
        for (Application a : sent) {
            if (shown >= 6) break;
            Project p = ctx.db.project(a.getProjectId());
            if (p == null) continue;
            String what;
            Color color;
            switch (a.getStatus()) {
                case ACCEPTED: what = "You joined \"" + shorten(p.getTitle()) + "\""; color = Theme.SUCCESS; break;
                case PENDING: what = "Application pending: \"" + shorten(p.getTitle()) + "\""; color = Theme.INFO; break;
                case REJECTED: what = "Application declined: \"" + shorten(p.getTitle()) + "\""; color = Theme.DANGER; break;
                default: what = "Application withdrawn: \"" + shorten(p.getTitle()) + "\""; color = Theme.MUTED;
            }
            card.add(activityRow("•", what, Times.ago(a.getDecidedAt() > 0 ? a.getDecidedAt() : a.getCreatedAt()),
                    color, () -> frame.openApplications(false)));
            shown++;
        }
        if (shown == 0) {
            card.add(Ui.emptyState("clock", "Nothing yet", "Apply to a project to get started."));
        }
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel activityRow(String bullet, String title, String sub, Color color, Runnable onClick) {
        JPanel row = Ui.transparent();
        row.setLayout(new BorderLayout(10, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        JLabel dot = Ui.label("●", Theme.font(Font.PLAIN, 10), color);
        dot.setVerticalAlignment(SwingConstants.TOP);
        JPanel text = Ui.transparent();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.wrap(title, 250, Theme.SMALL_BOLD, Theme.INK));
        text.add(Ui.wrap(sub, 250, Theme.TINY, Theme.FAINT));
        row.add(dot, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        Ui.onClick(row, onClick);
        return row;
    }

    private static String shorten(String s) {
        return s.length() <= 34 ? s : s.substring(0, 33) + "…";
    }
}
