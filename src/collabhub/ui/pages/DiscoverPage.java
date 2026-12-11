package collabhub.ui.pages;

import collabhub.AppContext;
import collabhub.model.Project;
import collabhub.ui.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Browse & search projects with category / skill filters. */
public class DiscoverPage extends JPanel implements Page {
    private final AppContext ctx;
    private final MainFrame frame;

    private final JTextField search = Ui.field(null);
    private final JComboBox<String> category;
    private final JCheckBox openOnly = Ui.check("Open for collaborators", true);
    private final JCheckBox matchSkills = Ui.check("Matches my skills", false);
    private final JLabel countLabel = Ui.muted(" ");
    private final JPanel results = Ui.stack(12);
    private Timer debounce;

    public DiscoverPage(AppContext ctx, MainFrame frame) {
        this.ctx = ctx;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        List<String> cats = new ArrayList<>();
        cats.add("All categories");
        cats.addAll(Project.CATEGORIES);
        category = Ui.combo(cats.toArray(new String[0]));

        JPanel header = Ui.transparent();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JPanel titleRow = Ui.transparent();
        titleRow.setLayout(new BorderLayout());
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JPanel titles = Ui.transparent();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.h1("Discover projects"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.muted("Find ideas that match your skills and interests."));
        titleRow.add(titles, BorderLayout.WEST);
        Ui.FlatButton publish = Ui.iconButton("Publish a project", "plus", Ui.ButtonKind.PRIMARY);
        publish.addActionListener(e -> frame.openNewProject());
        JPanel publishWrap = Ui.transparent();
        publishWrap.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        publishWrap.add(publish);
        titleRow.add(publishWrap, BorderLayout.EAST);
        header.add(titleRow);
        header.add(Box.createVerticalStrut(16));

        // filter card
        Ui.RoundedPanel filters = Ui.card();
        filters.setLayout(new BorderLayout(12, 8));
        filters.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel searchRow = Ui.transparent();
        searchRow.setLayout(new BorderLayout(10, 0));
        JLabel searchIcon = new JLabel(new VectorIcon("search", 18, Theme.MUTED));
        search.setColumns(20);
        search.putClientProperty("JTextField.placeholderText", "Search by title, skill, technology or student…");
        JPanel searchWrap = Ui.transparent();
        searchWrap.setLayout(new BorderLayout(8, 0));
        searchWrap.add(searchIcon, BorderLayout.WEST);
        searchWrap.add(search, BorderLayout.CENTER);
        searchRow.add(searchWrap, BorderLayout.CENTER);
        JPanel catWrap = Ui.transparent();
        catWrap.setLayout(new BorderLayout(8, 0));
        catWrap.add(Ui.muted("Category"), BorderLayout.WEST);
        category.setPreferredSize(new Dimension(210, 36));
        catWrap.add(category, BorderLayout.CENTER);
        searchRow.add(catWrap, BorderLayout.EAST);
        filters.add(searchRow, BorderLayout.NORTH);

        JPanel checkRow = Ui.transparent();
        checkRow.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 0));
        checkRow.add(openOnly);
        checkRow.add(matchSkills);
        checkRow.add(countLabel);
        filters.add(checkRow, BorderLayout.CENTER);
        header.add(filters);
        add(header, BorderLayout.NORTH);

        JScrollPane sp = Ui.scroll(results);
        sp.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        add(sp, BorderLayout.CENTER);

        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { scheduleSearch(); }
            @Override public void removeUpdate(DocumentEvent e) { scheduleSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { scheduleSearch(); }
        };
        search.getDocument().addDocumentListener(dl);
        category.addActionListener(e -> runSearch());
        openOnly.addActionListener(e -> runSearch());
        matchSkills.addActionListener(e -> runSearch());

        debounce = new Timer(220, e -> runSearch());
        debounce.setRepeats(false);
    }

    private void scheduleSearch() { debounce.restart(); }

    private void runSearch() {
        results.removeAll();
        List<Project> found = ctx.projects.discover(ctx.me(), search.getText(),
                (String) category.getSelectedItem(), openOnly.isSelected(), matchSkills.isSelected());
        countLabel.setText("·  " + found.size() + " project" + (found.size() == 1 ? "" : "s") + " found");
        if (found.isEmpty()) {
            results.add(Ui.emptyState("search", "No projects match your filters",
                    "Try a different keyword, or turn off the filters above."));
        } else {
            for (Project p : found) results.add(new ProjectCard(frame, ctx, p, ProjectCard.Mode.DISCOVER));
        }
        results.revalidate();
        results.repaint();
    }

    @Override
    public void refresh() { runSearch(); }
}
