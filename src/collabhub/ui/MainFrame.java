package collabhub.ui;

import collabhub.AppContext;
import collabhub.model.Conversation;
import collabhub.model.Project;
import collabhub.model.User;
import collabhub.ui.pages.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main application window: dark sidebar + card-switched pages. */
public class MainFrame extends JFrame {
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private String current = "dashboard";

    private final DashboardPage dashboard;
    private final DiscoverPage discover;
    private final MyProjectsPage myProjects;
    private final ApplicationsPage applications;
    private final MessagesPage messages;
    private final ProfilePage profile;

    public MainFrame(AppContext ctx) {
        this.ctx = ctx;
        setTitle("CollabHub — " + ctx.me().getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        setIconImage(AppIcon.create());

        dashboard = new DashboardPage(ctx, this);
        discover = new DiscoverPage(ctx, this);
        myProjects = new MyProjectsPage(ctx, this);
        applications = new ApplicationsPage(ctx, this);
        messages = new MessagesPage(ctx, this);
        profile = new ProfilePage(ctx, this);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar(), BorderLayout.WEST);
        content.setBackground(Theme.BG);
        addPage("dashboard", dashboard);
        addPage("discover", discover);
        addPage("projects", myProjects);
        addPage("applications", applications);
        addPage("messages", messages);
        addPage("profile", profile);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        navigate("dashboard");
    }

    private void addPage(String key, Page page) {
        pages.put(key, (Page) page);
        content.add((Component) page, key);
    }

    // ---------- Sidebar ----------

    private class NavItem extends JComponent {
        final String key, icon, text;
        boolean selected, hover;
        long badge;

        NavItem(String key, String icon, String text) {
            this.key = key;
            this.icon = icon;
            this.text = text;
            setPreferredSize(new Dimension(206, 42));
            setMaximumSize(new Dimension(206, 42));
            setMinimumSize(new Dimension(206, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { navigate(key); }
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected || hover) {
                g2.setColor(selected ? Theme.SIDEBAR_HOVER : new Color(0x1D2240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (selected) {
                g2.setColor(new Color(0x818CF8));
                g2.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
            }
            Color fg = selected ? Color.WHITE : Theme.SIDEBAR_TEXT;
            new VectorIcon(icon, 18, fg).paintIcon(this, g2, 14, (getHeight() - 18) / 2);
            g2.setColor(fg);
            g2.setFont(selected ? Theme.BODY_BOLD : Theme.BODY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 44, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            if (badge > 0) {
                String t = badge > 99 ? "99+" : String.valueOf(badge);
                g2.setFont(Theme.font(Font.BOLD, 10));
                FontMetrics bf = g2.getFontMetrics();
                int w = Math.max(18, bf.stringWidth(t) + 10);
                int x = getWidth() - w - 10, y = (getHeight() - 18) / 2;
                g2.setColor(new Color(0xEF4444));
                g2.fillRoundRect(x, y, w, 18, 18, 18);
                g2.setColor(Color.WHITE);
                g2.drawString(t, x + (w - bf.stringWidth(t)) / 2, y + (18 - bf.getHeight()) / 2 + bf.getAscent());
            }
            g2.dispose();
        }
    }

    private JPanel sidebar() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.SIDEBAR);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(230, 0));
        p.setLayout(new BorderLayout());

        JPanel top = Ui.transparent();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(20, 12, 0, 12));

        JPanel logoRow = Ui.transparent();
        logoRow.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoRow.add(new JLabel(new AppIcon.IconImpl(34)));
        JLabel logoText = Ui.label("CollabHub", Theme.font(Font.BOLD, 18), Color.WHITE);
        logoRow.add(logoText);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoRow.setMaximumSize(new Dimension(206, 40));
        top.add(logoRow);
        top.add(Box.createVerticalStrut(26));

        navItems.put("dashboard", new NavItem("dashboard", "home", "Dashboard"));
        navItems.put("discover", new NavItem("discover", "compass", "Discover"));
        navItems.put("projects", new NavItem("projects", "folder", "My Projects"));
        navItems.put("applications", new NavItem("applications", "inbox", "Applications"));
        navItems.put("messages", new NavItem("messages", "chat", "Messages"));
        navItems.put("profile", new NavItem("profile", "user", "My Profile"));
        for (NavItem item : navItems.values()) {
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            top.add(item);
            top.add(Box.createVerticalStrut(4));
        }
        p.add(top, BorderLayout.NORTH);

        JPanel bottom = Ui.transparent();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        JPanel userRow = Ui.transparent();
        userRow.setLayout(new BorderLayout(10, 0));
        userRow.add(Ui.avatar(ctx.me(), 36), BorderLayout.WEST);
        JPanel userText = Ui.transparent();
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        JLabel nm = Ui.label(ctx.me().getName(), Theme.SMALL_BOLD, Color.WHITE);
        JLabel aff = Ui.label(shorten(ctx.me().affiliation(), 24), Theme.TINY, Theme.SIDEBAR_TEXT);
        userText.add(nm);
        userText.add(aff);
        userRow.add(userText, BorderLayout.CENTER);
        userRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        userRow.setMaximumSize(new Dimension(206, 40));
        Ui.onClick(userRow, () -> navigate("profile"));

        JButton logout = new JButton("Sign out");
        logout.setFont(Theme.SMALL_BOLD);
        logout.setForeground(Theme.SIDEBAR_TEXT);
        logout.setIcon(new VectorIcon("logout", 15, Theme.SIDEBAR_TEXT));
        logout.setIconTextGap(8);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(e -> logout());

        bottom.add(userRow);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(logout);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private static String shorten(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private void logout() {
        if (!Ui.confirm(this, "Sign out of CollabHub?", "Sign out")) return;
        ctx.auth.logout();
        dispose();
        new LoginFrame(ctx).setVisible(true);
    }

    // ---------- Navigation ----------

    public void navigate(String key) {
        current = key;
        pages.get(key).refresh();
        cards.show(content, key);
        updateBadges();
        for (Map.Entry<String, NavItem> e : navItems.entrySet()) {
            e.getValue().selected = e.getKey().equals(key);
            e.getValue().repaint();
        }
    }

    /** Refresh current page + sidebar counters (call after any data change). */
    public void refreshAll() {
        pages.get(current).refresh();
        updateBadges();
    }

    private void updateBadges() {
        navItems.get("applications").badge = ctx.applications.pendingReceivedCount(ctx.me().getId());
        navItems.get("messages").badge = ctx.chat.totalUnread(ctx.me());
        for (NavItem i : navItems.values()) i.repaint();
    }

    // ---------- Cross-page helpers ----------

    public void openProject(Project p) {
        ProjectDetailDialog d = new ProjectDetailDialog(this, ctx, p);
        d.setVisible(true);
        refreshAll();
    }

    public void openChatWith(User other) {
        Conversation c = ctx.chat.directWith(ctx.me(), other);
        navigate("messages");
        messages.selectConversation(c.getId());
    }

    public void openTeamChat(Project p) {
        Conversation c = ctx.chat.teamChatFor(p);
        navigate("messages");
        messages.selectConversation(c.getId());
    }

    public void openApplications(boolean receivedTab) {
        navigate("applications");
        applications.selectTab(receivedTab);
    }

    public void openNewProject() {
        ProjectEditorDialog d = new ProjectEditorDialog(this, ctx, null);
        d.setVisible(true);
        if (d.savedProject != null) {
            navigate("projects");
        }
        refreshAll();
    }

    public void openUserProfile(User u) {
        if (u.getId().equals(ctx.me().getId())) {
            navigate("profile");
            return;
        }
        new UserProfileDialog(this, ctx, u).setVisible(true);
    }
}
