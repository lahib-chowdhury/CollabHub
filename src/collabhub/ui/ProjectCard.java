package collabhub.ui;

import collabhub.AppContext;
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

/** A project summary card used across Discover, Dashboard and My Projects. */
public class ProjectCard extends Ui.RoundedPanel {

    public enum Mode { DISCOVER, OWNER, MEMBER }

    public ProjectCard(MainFrame frame, AppContext ctx, Project p, Mode mode) {
        this(frame, ctx, p, mode, 560);
    }

    public ProjectCard(MainFrame frame, AppContext ctx, Project p, Mode mode, int textWidth) {
        super(18, Theme.CARD, Theme.LINE);
        setLayout(new BorderLayout(16, 0));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        User me = ctx.me();
        User owner = ctx.db.user(p.getOwnerId());

        // ----- center info -----
        JPanel info = Ui.transparent();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel title = Ui.wrap(p.getTitle(), textWidth, Theme.H3, Theme.INK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(title);
        info.add(Box.createVerticalStrut(7));

        List<JComponent> badgeChips = new ArrayList<>();
        badgeChips.add(Ui.projectStatusBadge(p.getStatus()));
        badgeChips.add(Ui.categoryChip(p.getCategory()));
        if (mode == Mode.OWNER) {
            long pending = ctx.db.applicationsForProject(p.getId()).stream()
                    .filter(a -> a.getStatus() == collabhub.model.Application.Status.PENDING).count();
            if (pending > 0) badgeChips.add(Ui.chip(pending + " new application" + (pending > 1 ? "s" : ""),
                    Theme.WARNING_SOFT, Theme.WARNING));
        }
        info.add(Ui.chipRows(badgeChips, textWidth));
        info.add(Box.createVerticalStrut(8));

        JPanel metaRow = Ui.transparent();
        metaRow.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        if (owner != null) {
            metaRow.add(Ui.avatar(owner, 20));
            metaRow.add(Ui.label(mode == Mode.OWNER ? "You" : owner.getName(), Theme.SMALL_BOLD, Theme.MUTED));
        }
        metaRow.add(Ui.label("·  " + Times.ago(p.getCreatedAt()), Theme.SMALL, Theme.FAINT));
        info.add(metaRow);
        info.add(Box.createVerticalStrut(8));

        String desc = p.getDescription();
        int maxDesc = textWidth >= 500 ? 190 : 120;
        if (desc.length() > maxDesc) desc = desc.substring(0, maxDesc).trim() + "…";
        JLabel descLabel = Ui.wrap(desc, textWidth, Theme.BODY, Theme.MUTED);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(descLabel);
        info.add(Box.createVerticalStrut(10));

        Set<String> mine = new HashSet<>();
        for (String s : me.getSkills()) mine.add(s.toLowerCase(Locale.ROOT));
        List<JComponent> skillChips = new ArrayList<>();
        List<String> skills = p.getRequiredSkills();
        int shown = 0;
        int maxChips = textWidth >= 500 ? 4 : 3;
        for (String s : skills) {
            if (shown >= maxChips) break;
            skillChips.add(Ui.skillChip(s, mine.contains(s.toLowerCase(Locale.ROOT))));
            shown++;
        }
        if (skills.size() > shown)
            skillChips.add(Ui.chip("+" + (skills.size() - shown), new Color(0xF1F2F6), Theme.MUTED));
        if (!skillChips.isEmpty()) info.add(Ui.chipRows(skillChips, textWidth));

        add(info, BorderLayout.CENTER);

        // ----- east actions -----
        JPanel east = Ui.transparent();
        east.setLayout(new BoxLayout(east, BoxLayout.Y_AXIS));
        east.setPreferredSize(new Dimension(150, 10));

        if (mode == Mode.DISCOVER) {
            int pct = ctx.projects.matchPercent(p, me);
            JLabel match = pct > 0
                    ? Ui.chip(pct + "% skill match", Theme.SUCCESS_SOFT, Theme.SUCCESS)
                    : Ui.chip("Explore", new Color(0xF1F2F6), Theme.MUTED);
            match.setAlignmentX(Component.RIGHT_ALIGNMENT);
            east.add(match);
            east.add(Box.createVerticalStrut(8));
        }
        JLabel team = Ui.label(p.filledPositions() + " / " + p.getTeamSize() + " members", Theme.SMALL, Theme.MUTED);
        team.setAlignmentX(Component.RIGHT_ALIGNMENT);
        east.add(team);
        east.add(Box.createVerticalStrut(8));
        JLabel open = Ui.label(p.isFull() ? "Team full" : p.openPositions() + " open position" + (p.openPositions() > 1 ? "s" : ""),
                Theme.TINY, p.isFull() ? Theme.FAINT : Theme.SUCCESS);
        open.setAlignmentX(Component.RIGHT_ALIGNMENT);
        east.add(open);
        east.add(Box.createVerticalStrut(12));

        Ui.FlatButton action = mode == Mode.OWNER ? Ui.soft("Manage") : Ui.primary("View & apply");
        if (mode == Mode.MEMBER) action = Ui.soft("Open");
        action.setAlignmentX(Component.RIGHT_ALIGNMENT);
        action.addActionListener(e -> frame.openProject(p));
        east.add(action);

        if (mode != Mode.DISCOVER) {
            east.add(Box.createVerticalStrut(8));
            Ui.FlatButton chatBtn = Ui.outline("Team chat");
            chatBtn.setAlignmentX(Component.RIGHT_ALIGNMENT);
            chatBtn.addActionListener(e -> frame.openTeamChat(p));
            east.add(chatBtn);
        }

        add(east, BorderLayout.EAST);
        Ui.onClick(this, () -> frame.openProject(p));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }
}
