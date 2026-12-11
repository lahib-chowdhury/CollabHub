package collabhub.ui.pages;

import collabhub.AppContext;
import collabhub.model.Project;
import collabhub.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Projects the user leads or collaborates on. */
public class MyProjectsPage extends JPanel implements Page {
    private final AppContext ctx;
    private final MainFrame frame;
    private final JPanel body = Ui.stack(14);

    public MyProjectsPage(AppContext ctx, MainFrame frame) {
        this.ctx = ctx;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = Ui.transparent();
        header.setLayout(new BorderLayout());
        JPanel titles = Ui.transparent();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.h1("My projects"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.muted("Projects you lead and teams you collaborate with."));
        header.add(titles, BorderLayout.WEST);
        Ui.FlatButton newBtn = Ui.iconButton("New project", "plus", Ui.ButtonKind.PRIMARY);
        newBtn.addActionListener(e -> frame.openNewProject());
        JPanel wrap = Ui.transparent();
        wrap.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        wrap.add(newBtn);
        header.add(wrap, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JScrollPane sp = Ui.scroll(body);
        sp.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        add(sp, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        body.removeAll();
        List<Project> owned = ctx.projects.ownedBy(ctx.me().getId());
        List<Project> joined = ctx.projects.joinedBy(ctx.me().getId());

        body.add(sectionHeader("folder", "Led by you (" + owned.size() + ")"));
        if (owned.isEmpty()) {
            Ui.RoundedPanel empty = Ui.card();
            empty.setLayout(new BorderLayout());
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            JPanel es = Ui.emptyState("spark", "You haven't published a project yet",
                    "Share your idea and recruit teammates.");
            JPanel btnRow = Ui.transparent();
            btnRow.setLayout(new FlowLayout(FlowLayout.CENTER));
            Ui.FlatButton create = Ui.primary("Publish your first project");
            create.addActionListener(e -> frame.openNewProject());
            btnRow.add(create);
            es.add(btnRow, BorderLayout.SOUTH);
            empty.add(es, BorderLayout.CENTER);
            body.add(empty);
        } else {
            for (Project p : owned) body.add(new ProjectCard(frame, ctx, p, ProjectCard.Mode.OWNER));
        }

        body.add(Box.createVerticalStrut(8));
        body.add(sectionHeader("users", "Teams you've joined (" + joined.size() + ")"));
        if (joined.isEmpty()) {
            JPanel hint = Ui.transparent();
            hint.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
            hint.setAlignmentX(Component.LEFT_ALIGNMENT);
            hint.add(Ui.muted("Apply to projects in "));
            hint.add(Ui.link("Discover", () -> frame.navigate("discover")));
            hint.add(Ui.muted(" to join teams."));
            body.add(hint);
        } else {
            for (Project p : joined) body.add(new ProjectCard(frame, ctx, p, ProjectCard.Mode.MEMBER));
        }

        body.revalidate();
        body.repaint();
    }

    private JPanel sectionHeader(String icon, String text) {
        JPanel p = Ui.transparent();
        p.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        p.add(new JLabel(new VectorIcon(icon, 18, Theme.MUTED)));
        p.add(Ui.h2(text));
        return p;
    }
}
