package com.pms.ui;

import com.pms.dao.ProjectDao;
import com.pms.dao.StatusDao;
import com.pms.dao.TaskDao;
import com.pms.model.Project;
import com.pms.model.Status;
import com.pms.model.Task;
import com.pms.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.*;
import java.util.stream.Collectors;

public class MainView {

    private final BorderPane root = new BorderPane();
    private final ComboBox<Project> projectPicker = new ComboBox<>();
    private final HBox kanban = new HBox(12);
    private final User currentUser;
    private final List<Status> statuses;

    private void showProjectCreateForm() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        TextField name = new TextField();
        name.setPromptText("Project name");

        TextArea desc = new TextArea();
        desc.setPromptText("Description");

        Button save = new Button("Create");

        save.setOnAction(ev -> {
            new com.pms.dao.ProjectDao()
                    .create(name.getText().trim(), desc.getText().trim());

            // refresh project picker
            projectPicker.getItems().setAll(new com.pms.dao.ProjectDao().findAll());
            if (!projectPicker.getItems().isEmpty())
                projectPicker.getSelectionModel().selectLast(); // auto select new one

            ((Stage)save.getScene().getWindow()).close();
        });

        box.getChildren().addAll(new Label("Create New Project"), name, desc, save);

        Scene sc = new Scene(box, 320, 220);
        sc.getStylesheets().add("styles.css");
        Stage st = new Stage();
        st.setTitle("New Project");
        st.setScene(sc);
        st.show();
    }


    public MainView(User user) {
        this.currentUser = user;

        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(14));

        // ======= Top Bar =======
        HBox top = new HBox(12);
        top.getStyleClass().add("top-bar");
        top.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("PROJECT PROGRESS");
        title.getStyleClass().add("neon-title");

        ProjectDao projectDao = new ProjectDao();
        statuses = new StatusDao().findAll();

        projectPicker.getItems().addAll(projectDao.findAll());
        if (!projectPicker.getItems().isEmpty()) {
            projectPicker.getSelectionModel().selectFirst();
        }
        // make combo text white
        projectPicker.setStyle("-fx-text-fill: white; -fx-prompt-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLbl = new Label(user.getName());
        userLbl.getStyleClass().add("subtle");

        Button profileBtn = new Button("Profile");
        profileBtn.setOnAction(e -> showProfilePage());
        Button addProjectBtn = new Button("New Project");
        addProjectBtn.setOnAction(e -> showProjectCreateForm());

        top.getChildren().addAll(title, spacer, new Label("Project:"), projectPicker, addProjectBtn, profileBtn, userLbl);

        root.setTop(top);

        // ======= Left Quick Add =======
        VBox left = new VBox(10);
        left.setMinWidth(300);
        left.setMaxWidth(300);
        left.getStyleClass().add("left-pane");

        Label newTaskLbl = new Label("New Task");
        TextField titleField = new TextField();
        titleField.setPromptText("Task title");

        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(4);

        DatePicker due = new DatePicker();

        // Tag checkboxes
        CheckBox cbDesign = new CheckBox("DESIGN");
        CheckBox cbBacklog = new CheckBox("BACKLOG");
        CheckBox cbUI = new CheckBox("UI");
        HBox tagsRow = new HBox(10, cbDesign, cbBacklog, cbUI);

        Button addTask = new Button("Add Task");
        addTask.setOnAction(e -> {
            Project p = projectPicker.getValue();
            if (p == null) return;

            String dueDate = (due.getValue() == null ? null : due.getValue().toString());

            StringBuilder sb = new StringBuilder();
            if (cbDesign.isSelected())  sb.append("DESIGN,");
            if (cbBacklog.isSelected()) sb.append("BACKLOG,");
            if (cbUI.isSelected())      sb.append("UI,");
            String tagsString = sb.toString();

            new TaskDao().create(
                    p.getProjectId(),
                    titleField.getText().trim(),
                    desc.getText().trim(),
                    statuses.get(0).getStatusId(), // Draft
                    dueDate,
                    tagsString
            );

            titleField.clear();
            desc.clear();
            due.setValue(null);
            cbDesign.setSelected(false);
            cbBacklog.setSelected(false);
            cbUI.setSelected(false);

            refreshKanban();
        });

        left.getChildren().addAll(
                newTaskLbl, titleField, desc,
                new Label("Tags"), tagsRow,
                new Label("Due date"), due, addTask
        );
        root.setLeft(left);

        // ======= Center Kanban (in a transparent ScrollPane so Done column never cuts) =======
        kanban.getStyleClass().add("kanban");
        kanban.setFillHeight(true);

        ScrollPane sp = new ScrollPane(kanban);
        sp.setFitToHeight(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(sp);

        HBox.setHgrow(kanban, Priority.NEVER);

        // No right panel in main view (you open it via Profile button)
        projectPicker.setOnAction(e -> refreshKanban());
        refreshKanban();
    }

    /** Opens the full-screen profile/stats window with a close (×) button */
    private void showProfilePage() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(20));

        // Close button
        Button closeBtn = new Button("×");
        closeBtn.setOnAction(ev -> ((Stage)closeBtn.getScene().getWindow()).close());
        BorderPane.setAlignment(closeBtn, Pos.TOP_RIGHT);
        pane.setTop(closeBtn);

        pane.setCenter(buildRightStatsPane(currentUser)); // pass real user

        Scene sc = new Scene(pane, 1200, 800);
        sc.getStylesheets().add("styles.css");
        Stage st = new Stage();
        st.setTitle("Profile & Stats");
        st.setScene(sc);
        st.show();
    }

    private VBox buildRightStatsPane(User user) {
        VBox right = new VBox(12);
        right.setMinWidth(300);
        right.setMaxWidth(300);
        right.setPrefWidth(300);
        right.getStyleClass().add("right-pane");

        // user card
        VBox userCard = new VBox(6);
        userCard.getStyleClass().add("user-card");
        Label u = new Label(user.getName().toUpperCase());
        u.getStyleClass().add("task-title");
        Label role = new Label("Adapting work to demand");
        role.getStyleClass().add("subtle");
        userCard.getChildren().addAll(u, role);

        Region rule1 = new Region(); rule1.getStyleClass().add("rule");

        // computed stats
        Map<String, Integer> counts = computeCounts();

        HBox metrics = new HBox(8);
        metrics.setAlignment(Pos.CENTER);
        metrics.getChildren().addAll(
                metric("Draft", counts.get("Draft")),
                metric("In", counts.get("In Progress")),
                metric("Edit", counts.get("Editing")),
                metric("Done", counts.get("Done"))
        );

        Region rule2 = new Region(); rule2.getStyleClass().add("rule");

        VBox plan = new VBox(8);
        Label planTitle = new Label("PLAN");
        planTitle.getStyleClass().add("subtle");
        plan.getChildren().addAll(
                pill("10:00 - 11:00  |  Standup & triage"),
                pill("11:00 - 13:00  |  Feature work"),
                pill("13:00 - 14:00  |  Lunch"),
                pill("14:00 - 16:00  |  Code reviews"),
                pill("16:00 - 18:00  |  QA & polish")
        );

        right.getChildren().addAll(userCard, rule1, new Label("COMPLETED TASKS"), metrics, rule2, plan);
        return right;
    }

    private VBox pill(String text) {
        VBox v = new VBox(new Label(text));
        v.getStyleClass().add("metric-card");
        return v;
    }

    private VBox metric(String label, int value) {
        VBox box = new VBox(2);
        box.getStyleClass().add("metric-card");
        Label v = new Label(String.valueOf(value));
        v.getStyleClass().add("task-title");
        Label l = new Label(label);
        l.getStyleClass().add("subtle");
        box.setAlignment(Pos.CENTER);
        box.getChildren().addAll(v, l);
        return box;
    }

    private Map<String, Integer> computeCounts() {
        Project p = projectPicker.getValue();
        List<Task> tasks = p == null ? Collections.emptyList() : new TaskDao().byProject(p.getProjectId());
        Map<Integer, Long> map = tasks.stream().collect(Collectors.groupingBy(Task::getStatusId, Collectors.counting()));
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Status s : statuses) out.put(s.getStatusName(), map.getOrDefault(s.getStatusId(), 0L).intValue());
        return out;
    }

    private void refreshKanban() {
        kanban.getChildren().clear();

        Project current = projectPicker.getValue();
        if (current == null) return;

        List<Task> tasks = new TaskDao().byProject(current.getProjectId());
        Map<Integer, List<Task>> byStatus = tasks.stream().collect(Collectors.groupingBy(Task::getStatusId));

        for (int i = 0; i < statuses.size(); i++) {
            Status s = statuses.get(i);
            VBox col = new VBox(10);
            col.getStyleClass().add("kanban-col");

            // header with count pill
            HBox header = new HBox(8);
            Label tl = new Label(s.getStatusName().toUpperCase());
            tl.getStyleClass().add("col-title");
            Label count = new Label(String.valueOf(byStatus.getOrDefault(s.getStatusId(), Collections.emptyList()).size()));
            count.getStyleClass().add("col-count");
            Region spHead = new Region(); HBox.setHgrow(spHead, Priority.ALWAYS);
            header.getChildren().addAll(tl, spHead, count);

            VBox list = new VBox(10);
            for (Task t : byStatus.getOrDefault(s.getStatusId(), Collections.emptyList())) {
                list.getChildren().add(taskCard(t, i));
            }

            col.getChildren().addAll(header, list);
            kanban.getChildren().add(col);
        }
    }

    private VBox taskCard(Task t, int columnIndex) {
        VBox card = new VBox(8);
        card.getStyleClass().add("task-card");
        card.setPadding(new Insets(10));

        Label title = new Label(t.getTitle());
        title.getStyleClass().add("task-title");

        Label desc = new Label(t.getDescription() == null ? "" : t.getDescription());
        desc.getStyleClass().add("task-subtle");

        // chips only for selected tags
        HBox chips = new HBox(6);
        String tags = t.getTags();
        if (tags != null) {
            if (tags.contains("DESIGN"))  chips.getChildren().add(chip("DESIGN", "pink"));
            if (tags.contains("BACKLOG")) chips.getChildren().add(chip("BACKLOG", "orange"));
            if (tags.contains("UI"))      chips.getChildren().add(chip("UI", "cyan"));
        }

        // progress (visual)
        ProgressBar pb = new ProgressBar();
        pb.setPrefWidth(180);
        pb.setProgress(progressForColumn(columnIndex));
        switch (columnIndex) {
            case 0 -> pb.getStyleClass().add("pb-purple");
            case 1 -> pb.getStyleClass().add("pb-pink");
            case 2 -> pb.getStyleClass().add("pb-cyan");
            default -> pb.getStyleClass().add("pb-orange");
        }

        // nav buttons
        HBox actions = new HBox(6);
        Button prev = new Button("←");
        Button next = new Button("→");
        prev.setOnAction(e -> move(t, -1));
        next.setOnAction(e -> move(t, +1));
        actions.getChildren().addAll(prev, next);

        Label due = new Label(t.getDueDate() == null ? "" : "Due: " + t.getDueDate());
        due.getStyleClass().add("subtle");

        card.getChildren().addAll(title, desc, chips, pb, due, actions);
        return card;
    }

    private double progressForColumn(int idx) {
        return switch (idx) {
            case 0 -> 0.2; // Draft
            case 1 -> 0.5; // In Progress
            case 2 -> 0.75; // Editing
            default -> 1.0; // Done
        };
    }

    private Label chip(String text, String colorClass) {
        Label l = new Label(text);
        l.getStyleClass().addAll("chip", colorClass);
        return l;
    }

    private void move(Task t, int delta) {
        int idx = -1;
        for (int i = 0; i < statuses.size(); i++) {
            if (statuses.get(i).getStatusId() == t.getStatusId()) { idx = i; break; }
        }
        int next = Math.max(0, Math.min(statuses.size()-1, idx + delta));
        if (next != idx) {
            new TaskDao().updateStatus(t.getTaskId(), statuses.get(next).getStatusId());
            refreshKanban();
        }
    }

    public BorderPane getRoot() { return root; }
}
