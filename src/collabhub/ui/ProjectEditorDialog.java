package collabhub.ui;

import collabhub.AppContext;
import collabhub.data.Json;
import collabhub.model.Project;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Create a new project or edit an existing one. */
public class ProjectEditorDialog extends JDialog {
    public Project savedProject;

    private final AppContext ctx;
    private final Project existing;

    private final JTextField title = Ui.field("e.g. AI-powered crop disease detector");
    private final JComboBox<String> category = Ui.combo(Project.CATEGORIES.toArray(new String[0]));
    private final JComboBox<String> status = Ui.combo(new String[]{"Open for collaborators", "In progress", "Completed"});
    private final JSpinner teamSize = new JSpinner(new SpinnerNumberModel(4, 2, 20, 1));
    private final JTextArea description = Ui.area(4, "What are you building or researching? What exists so far?");
    private final JTextArea objectives = Ui.area(3, "What should the team achieve? e.g. prototype, paper, pilot launch…");
    private final JTextArea requirements = Ui.area(2, "Time commitment, meeting schedule, remote/on-site…");
    private final JTextField skills = Ui.field("e.g. Python, Machine Learning, React");
    private final JTextField roles = Ui.field("e.g. ML Engineer, Frontend Developer, Data Analyst");

    public ProjectEditorDialog(Frame owner, AppContext ctx, Project existing) {
        super(owner, existing == null ? "Publish a project" : "Edit project", true);
        this.ctx = ctx;
        this.existing = existing;
        setSize(640, 760);
        setMinimumSize(new Dimension(560, 620));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        JPanel form = Ui.stack(12);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        JLabel heading = Ui.h1(existing == null ? "Publish a project" : "Edit project");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);
        JLabel sub = Ui.muted(existing == null
                ? "Describe your idea and the teammates you're looking for."
                : "Update your project's details and recruiting status.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(6));

        Ui.addToStack(form, Ui.formRow("Project title *", title));

        JPanel row = Ui.transparent();
        row.setLayout(new GridBagLayout());
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0; gbc.gridx = 0; gbc.weightx = 0.55; gbc.insets = new Insets(0, 0, 0, 10);
        row.add(Ui.formRow("Category", category), gbc);
        gbc.gridx = 1; gbc.weightx = 0.22;
        row.add(Ui.formRow("Team size (incl. you)", teamSize), gbc);
        gbc.gridx = 2; gbc.weightx = 0.23; gbc.insets = new Insets(0, 10, 0, 0);
        JPanel statusRow = Ui.formRow("Status", status);
        if (existing == null) {
            status.setSelectedIndex(0);
            status.setEnabled(false);
        }
        row.add(statusRow, gbc);
        form.add(row);

        Ui.addToStack(form, Ui.formRow("Description * (min 30 characters)", Ui.areaScroll(description, 4)));
        Ui.addToStack(form, Ui.formRow("Objectives & expected outcomes", Ui.areaScroll(objectives, 3)));
        Ui.addToStack(form, Ui.formRow("Required skills (comma separated)", skills));
        Ui.addToStack(form, Ui.formRow("Open roles (comma separated)", roles));
        Ui.addToStack(form, Ui.formRow("Collaboration requirements", Ui.areaScroll(requirements, 2)));

        JScrollPane sp = Ui.scroll(form);
        add(sp, BorderLayout.CENTER);

        JPanel footer = Ui.transparent();
        footer.setLayout(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(10, 24, 16, 24));
        JLabel hint = Ui.muted("* required");
        footer.add(hint, BorderLayout.WEST);
        JPanel buttons = Ui.transparent();
        buttons.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        Ui.FlatButton cancel = Ui.outline("Cancel");
        cancel.addActionListener(e -> dispose());
        Ui.FlatButton save = Ui.iconButton(existing == null ? "Publish project" : "Save changes",
                "check", Ui.ButtonKind.PRIMARY);
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        footer.add(buttons, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        if (existing != null) prefill(existing);
        getRootPane().setDefaultButton(save);
    }

    private void prefill(Project p) {
        title.setText(p.getTitle());
        category.setSelectedItem(p.getCategory());
        teamSize.setValue(p.getTeamSize());
        description.setText(p.getDescription());
        objectives.setText(p.getObjectives());
        requirements.setText(p.getRequirements());
        skills.setText(Json.joinCsv(p.getRequiredSkills()));
        roles.setText(Json.joinCsv(p.getRoles()));
        switch (p.getStatus()) {
            case OPEN: status.setSelectedIndex(0); break;
            case IN_PROGRESS: status.setSelectedIndex(1); break;
            default: status.setSelectedIndex(2);
        }
    }

    private void save() {
        try {
            List<String> skillList = Json.splitCsv(skills.getText());
            List<String> roleList = Json.splitCsv(roles.getText());
            int size = (Integer) teamSize.getValue();
            if (existing == null) {
                savedProject = ctx.projects.publish(ctx.me(), title.getText(),
                        (String) category.getSelectedItem(), description.getText(),
                        objectives.getText(), requirements.getText(), skillList, roleList, size);
                ctx.chat.teamChatFor(savedProject);
            } else {
                Project.Status st = status.getSelectedIndex() == 0 ? Project.Status.OPEN
                        : status.getSelectedIndex() == 1 ? Project.Status.IN_PROGRESS : Project.Status.COMPLETED;
                ctx.projects.update(existing, title.getText(), (String) category.getSelectedItem(),
                        description.getText(), objectives.getText(), requirements.getText(),
                        skillList, roleList, size, st);
                savedProject = existing;
            }
            dispose();
        } catch (IllegalArgumentException ex) {
            Ui.showError(this, ex.getMessage());
        }
    }
}
