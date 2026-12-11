package collabhub.ui;

import collabhub.AppContext;
import collabhub.data.Json;
import collabhub.data.SeedData;

import javax.swing.*;
import java.awt.*;

/** Sign-in / account-creation window with a branding panel. */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel right = new JPanel(cards);

    // login fields
    private final JTextField loginEmail = Ui.field("you@university.edu");
    private final JPasswordField loginPassword = Ui.passwordField("Your password");
    private final JLabel loginError = Ui.errorLabel();

    // register fields
    private final JTextField regName = Ui.field("e.g. Ayesha Rahman");
    private final JTextField regEmail = Ui.field("you@university.edu");
    private final JPasswordField regPassword = Ui.passwordField("At least 6 characters");
    private final JPasswordField regConfirm = Ui.passwordField("Repeat password");
    private final JTextField regUniversity = Ui.field("e.g. University of Dhaka");
    private final JTextField regDepartment = Ui.field("e.g. Computer Science & Engineering");
    private final JComboBox<String> regYear = Ui.combo(new String[]{
            "1st year", "2nd year", "3rd year", "4th year", "Masters", "PhD", "Other"});
    private final JTextField regSkills = Ui.field("e.g. Python, Machine Learning, Figma");
    private final JTextField regInterests = Ui.field("e.g. AI, Robotics, Entrepreneurship");
    private final JLabel regError = Ui.errorLabel();

    public LoginFrame(AppContext ctx) {
        this.ctx = ctx;
        setTitle("CollabHub — Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 660);
        setMinimumSize(new Dimension(940, 620));
        setLocationRelativeTo(null);
        setIconImage(AppIcon.create());

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(branding());
        right.setBackground(Theme.BG);
        right.add(loginCard(), "login");
        right.add(registerCard(), "register");
        root.add(right);
        setContentPane(root);
        cards.show(right, "login");
        getRootPane().setDefaultButton(signInButton);
    }

    private JPanel branding() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x312E81), getWidth(), getHeight(), new Color(0x6D28D9)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(-80, getHeight() - 260, 340, 340);
                g2.fillOval(getWidth() - 190, -110, 320, 320);
                g2.dispose();
            }
        };
        p.setLayout(new GridBagLayout());
        JPanel inner = Ui.transparent();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(30, 44, 30, 44));

        JLabel logo = new JLabel(new AppIcon.IconImpl(54));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name = Ui.label("CollabHub", Theme.font(Font.BOLD, 34), Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tag = Ui.label("Where student ideas find their teams.", Theme.font(Font.PLAIN, 15), new Color(0xC7CBF5));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(logo);
        inner.add(Box.createVerticalStrut(18));
        inner.add(name);
        inner.add(Box.createVerticalStrut(8));
        inner.add(tag);
        inner.add(Box.createVerticalStrut(34));
        inner.add(feature("spark", "Publish your ideas", "Share project concepts, research proposals and the skills you need."));
        inner.add(Box.createVerticalStrut(20));
        inner.add(feature("compass", "Discover projects", "Search by category, technology or skill and find your match."));
        inner.add(Box.createVerticalStrut(20));
        inner.add(feature("users", "Build your team", "Apply, recruit and chat — turn ideas into real projects."));
        p.add(inner);
        return p;
    }

    private JPanel feature(String icon, String title, String subtitle) {
        JPanel row = Ui.transparent();
        row.setLayout(new BorderLayout(14, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel ic = new JLabel(new VectorIcon(icon, 22, new Color(0xA5B4FC)));
        ic.setVerticalAlignment(SwingConstants.TOP);
        JPanel text = Ui.transparent();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label(title, Theme.font(Font.BOLD, 14), Color.WHITE));
        text.add(Box.createVerticalStrut(3));
        text.add(Ui.wrap(subtitle, 300, Theme.SMALL, new Color(0xC7CBF5)));
        row.add(ic, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(420, 70));
        return row;
    }

    private Ui.FlatButton signInButton;

    private JPanel loginCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Theme.BG);
        Ui.RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 34, 26, 34));
        card.setPreferredSize(new Dimension(400, 470));

        JLabel title = Ui.label("Welcome back", Theme.font(Font.BOLD, 22), Theme.INK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Ui.muted("Sign in to continue to your projects and teams.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        signInButton = Ui.primary("Sign in");
        signInButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        signInButton.addActionListener(e -> doLogin());

        JButton demo = Ui.link("Use the demo account", () -> {
            loginEmail.setText(SeedData.DEMO_EMAIL);
            loginPassword.setText(SeedData.DEMO_PASSWORD);
            doLogin();
        });
        demo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton toRegister = Ui.link("New to CollabHub? Create an account", () -> {
            cards.show(right, "register");
            getRootPane().setDefaultButton(null);
        });
        toRegister.setAlignmentX(Component.LEFT_ALIGNMENT);

        Ui.addToStack(card, title);
        Ui.addToStack(card, sub);
        card.add(Box.createVerticalStrut(20));
        Ui.addToStack(card, Ui.formRow("Email", loginEmail));
        card.add(Box.createVerticalStrut(12));
        Ui.addToStack(card, Ui.formRow("Password", loginPassword));
        card.add(Box.createVerticalStrut(8));
        loginError.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(loginError);
        card.add(Box.createVerticalStrut(8));
        card.add(signInButton);
        card.add(Box.createVerticalStrut(14));
        card.add(demo);
        card.add(Box.createVerticalStrut(4));
        card.add(toRegister);
        wrap.add(card);
        return wrap;
    }

    private JPanel registerCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Theme.BG);
        Ui.RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 30, 20, 30));
        card.setPreferredSize(new Dimension(430, 596));

        JLabel title = Ui.label("Create your student account", Theme.font(Font.BOLD, 20), Theme.INK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Ui.muted("Tell the community who you are and what you're great at.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        Ui.addToStack(card, title);
        Ui.addToStack(card, sub);
        card.add(Box.createVerticalStrut(14));
        Ui.addToStack(card, Ui.formRow("Full name", regName));
        card.add(Box.createVerticalStrut(9));
        Ui.addToStack(card, Ui.formRow("Email", regEmail));
        card.add(Box.createVerticalStrut(9));

        JPanel pwRow = Ui.transparent();
        pwRow.setLayout(new GridLayout(1, 2, 10, 0));
        pwRow.add(Ui.formRow("Password", regPassword));
        pwRow.add(Ui.formRow("Confirm password", regConfirm));
        pwRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pwRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        card.add(pwRow);
        card.add(Box.createVerticalStrut(9));
        Ui.addToStack(card, Ui.formRow("University / college", regUniversity));
        card.add(Box.createVerticalStrut(9));

        JPanel deptRow = Ui.transparent();
        deptRow.setLayout(new BorderLayout(10, 0));
        deptRow.add(Ui.formRow("Department", regDepartment), BorderLayout.CENTER);
        JPanel yearRow = Ui.formRow("Year", regYear);
        yearRow.setPreferredSize(new Dimension(110, 62));
        deptRow.add(yearRow, BorderLayout.EAST);
        deptRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        deptRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        card.add(deptRow);
        card.add(Box.createVerticalStrut(9));
        Ui.addToStack(card, Ui.formRow("Skills (comma separated)", regSkills));
        card.add(Box.createVerticalStrut(9));
        Ui.addToStack(card, Ui.formRow("Interests (comma separated)", regInterests));
        card.add(Box.createVerticalStrut(8));
        regError.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(regError);
        card.add(Box.createVerticalStrut(6));

        Ui.FlatButton create = Ui.primary("Create account");
        create.setAlignmentX(Component.LEFT_ALIGNMENT);
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        create.addActionListener(e -> doRegister());
        card.add(create);
        card.add(Box.createVerticalStrut(10));
        JButton back = Ui.link("Already have an account? Sign in", () -> {
            cards.show(right, "login");
            getRootPane().setDefaultButton(signInButton);
        });
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(back);
        wrap.add(card);
        return wrap;
    }

    private void doLogin() {
        try {
            ctx.auth.login(loginEmail.getText(), new String(loginPassword.getPassword()));
            enterApp();
        } catch (IllegalArgumentException ex) {
            loginError.setText(ex.getMessage());
        }
    }

    private void doRegister() {
        try {
            ctx.auth.register(regName.getText(), regEmail.getText(),
                    new String(regPassword.getPassword()), new String(regConfirm.getPassword()),
                    regUniversity.getText(), regDepartment.getText(), (String) regYear.getSelectedItem(),
                    Json.splitCsv(regSkills.getText()), Json.splitCsv(regInterests.getText()));
            enterApp();
        } catch (IllegalArgumentException ex) {
            regError.setText(ex.getMessage());
        }
    }

    private void enterApp() {
        dispose();
        MainFrame frame = new MainFrame(ctx);
        frame.setVisible(true);
    }
}
