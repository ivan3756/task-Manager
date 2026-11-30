package ru.taskmanager;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;
import ru.taskmanager.model.*;
import ru.taskmanager.model.Priority;
import ru.taskmanager.repository.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

public class Main extends Application {
    private TaskRepository tasks;
    private ProjectRepository projects;
    private final ObservableList<Task> taskData = FXCollections.observableArrayList();
    private final ObservableList<Project> projectData = FXCollections.observableArrayList();
    private BorderPane root;
    private VBox sidebar;
    private Label footer;

    @Override public void start(Stage stage) {
        SqliteDatabase db = new SqliteDatabase(Path.of(System.getProperty("user.home"), ".task-manager", "tasks.db").toString());
        new DatabaseInitializer(db).initialize();
        tasks = new SqliteTaskRepository(db);
        projects = new SqliteProjectRepository(db);
        refresh();

        root = new BorderPane(); root.getStyleClass().add("root-pane");
        sidebar = new VBox(8); sidebar.getStyleClass().add("sidebar"); sidebar.setPadding(new Insets(24, 14, 20, 14)); sidebar.setPrefWidth(205);
        Label brand = new Label("TASK MANAGER"); brand.getStyleClass().add("brand"); brand.setPadding(new Insets(0, 8, 22, 8)); sidebar.getChildren().add(brand);
        addNav("Обзор", "overview"); addNav("Мои задачи", "tasks"); addNav("Kanban-доска", "kanban"); addNav("Календарь", "calendar"); addNav("Проекты", "projects"); addNav("Аналитика", "analytics");
        root.setLeft(sidebar);
        footer = new Label(); footer.getStyleClass().add("muted"); footer.setPadding(new Insets(12, 28, 18, 28)); root.setBottom(footer);
        showOverview();
        Scene scene = new Scene(root, 1180, 760); scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/app.css")).toExternalForm());
        stage.setTitle("Task Manager"); stage.setMinWidth(900); stage.setMinHeight(620); stage.setScene(scene); stage.show();
    }

    private void addNav(String caption, String page) {
        Button b = new Button(caption); b.getStyleClass().add("nav-button"); b.setMaxWidth(Double.MAX_VALUE); b.setOnAction(e -> navigate(page)); sidebar.getChildren().add(b);
    }
    private void navigate(String page) {
        refresh();
        switch (page) { case "overview" -> showOverview(); case "tasks" -> showTasks(); case "kanban" -> showKanban(); case "calendar" -> showCalendar(); case "projects" -> showProjects(); case "analytics" -> showAnalytics(); }
    }
    private VBox page(String title, String subtitle, Node... content) {
        Label h = new Label(title); h.getStyleClass().add("heading"); Label s = new Label(subtitle); s.getStyleClass().add("muted");
        VBox box = new VBox(16); box.setPadding(new Insets(28, 32, 26, 32)); box.getChildren().addAll(h, s); box.getChildren().addAll(content); root.setCenter(box); return box;
    }
    private void showOverview() {
        long done = taskData.stream().filter(t -> t.getStatus() == TaskStatus.DONE).count();
        long overdue = taskData.stream().filter(Task::isOverdue).count();
        long active = taskData.stream().filter(t -> !t.getStatus().isFinished()).count();
        int overallProgress = taskData.isEmpty() ? 0 : (int)Math.round(taskData.stream().mapToInt(Task::getProgress).average().orElse(0));
        HBox stats = new HBox(12, stat("Всего задач", String.valueOf(taskData.size())), stat("В работе", String.valueOf(active)), stat("Выполнено", String.valueOf(done)), stat("Просрочено", String.valueOf(overdue)), progressStat("Общая готовность", overallProgress));
        Label section = new Label("Ближайшие задачи"); section.getStyleClass().add("section-title");
        ListView<Task> list = new ListView<>(); list.setItems(FXCollections.observableArrayList(taskData.stream().filter(t -> !t.getStatus().isFinished()).sorted(Comparator.comparing(t -> t.getDeadline() == null ? LocalDate.MAX : t.getDeadline())).limit(8).toList()));
        list.setCellFactory(v -> taskCell()); list.setPrefHeight(360); page("Обзор", "Краткая сводка по текущей работе", stats, section, list); VBox.setVgrow(list, javafx.scene.layout.Priority.ALWAYS); updateFooter();
    }
    private VBox stat(String name, String value) { VBox card = new VBox(8, new Label(name), new Label(value)); card.getStyleClass().add("stat-card"); card.getChildren().get(1).getStyleClass().add("stat-value"); HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS); card.setMaxWidth(Double.MAX_VALUE); return card; }
    private void showTasks() {
        TextField search = new TextField(); search.setPromptText("Поиск по названию...");
        ComboBox<TaskStatus> filter = new ComboBox<>(FXCollections.observableArrayList(TaskStatus.values())); filter.setPromptText("Все статусы");
        Button add = primary("＋ Новая задача", e -> createTask()); HBox tools = new HBox(10, search, filter, add); HBox.setHgrow(search, javafx.scene.layout.Priority.ALWAYS);
        TableView<Task> table = taskTable();
        Runnable apply = () -> table.setItems(FXCollections.observableArrayList(taskData.stream().filter(t -> (search.getText().isBlank() || t.getTitle().toLowerCase().contains(search.getText().toLowerCase())) && (filter.getValue() == null || t.getStatus() == filter.getValue())).toList()));
        search.textProperty().addListener((o,a,b)->apply.run()); filter.valueProperty().addListener((o,a,b)->apply.run()); apply.run();
        table.setRowFactory(v -> { TableRow<Task> row = new TableRow<>(); ContextMenu menu = new ContextMenu(); MenuItem edit = new MenuItem("Изменить"); edit.setOnAction(e -> editTask(row.getItem())); MenuItem done = new MenuItem("Завершить"); done.setOnAction(e -> changeStatus(row.getItem(), TaskStatus.DONE)); MenuItem delete = new MenuItem("Удалить"); delete.setOnAction(e -> { if(row.getItem()!=null){tasks.deleteById(row.getItem().getId()); navigate("tasks");} }); menu.getItems().addAll(edit,done,delete); row.contextMenuProperty().bind(javafx.beans.binding.Bindings.when(row.emptyProperty()).then((ContextMenu)null).otherwise(menu)); return row; });
        page("Мои задачи", "Создавайте, находите и редактируйте задачи", tools, table); VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS); updateFooter();
    }
    private TableView<Task> taskTable() {
        TableView<Task> t = new TableView<>();
        TableColumn<Task,String> name = col("Задача", x -> x.getTitle(), 270); TableColumn<Task,String> priority = col("Приоритет", x -> x.getPriority().getDisplayName(), 105); TableColumn<Task,String> status = col("Статус", x -> x.getStatus().getDisplayName(), 125); TableColumn<Task,String> date = col("Срок", x -> x.getDeadline()==null?"—":x.getDeadline().toString(), 115);
        TableColumn<Task,Task> progress = new TableColumn<>("Готовность"); progress.setPrefWidth(90); progress.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue()));
        progress.setCellFactory(v -> new TableCell<>() { @Override protected void updateItem(Task task, boolean empty) { super.updateItem(task, empty); setText(null); setGraphic(empty || task == null ? null : progressRing(task.getProgress(), 42)); setAlignment(javafx.geometry.Pos.CENTER); } });
        t.getColumns().setAll(name,priority,status,progress,date); t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN); t.setPlaceholder(new Label("Задач пока нет")); return t;
    }
    private TableColumn<Task,String> col(String title, java.util.function.Function<Task,String> value, double width) { TableColumn<Task,String> c=new TableColumn<>(title); c.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(value.apply(v.getValue()))); c.setPrefWidth(width); return c; }
    private void showKanban() {
        HBox board = new HBox(12); board.setFillHeight(true);
        for (TaskStatus status : List.of(TaskStatus.TODO,TaskStatus.IN_PROGRESS,TaskStatus.REVIEW,TaskStatus.DONE)) {
            VBox lane = new VBox(10); lane.getStyleClass().add("lane"); Label heading = new Label(status.getDisplayName()+" · "+taskData.stream().filter(t->t.getStatus()==status).count()); heading.getStyleClass().add("section-title"); ListView<Task> cards = new ListView<>(FXCollections.observableArrayList(taskData.stream().filter(t->t.getStatus()==status).toList())); cards.setCellFactory(v->taskCell()); cards.setPrefWidth(205); VBox.setVgrow(cards,javafx.scene.layout.Priority.ALWAYS);
            ComboBox<TaskStatus> move = new ComboBox<>(FXCollections.observableArrayList(TaskStatus.values())); move.setPromptText("Переместить выбранную"); Button apply = new Button("Изменить статус"); apply.setOnAction(e->{Task selected=cards.getSelectionModel().getSelectedItem(); if(selected!=null&&move.getValue()!=null){changeStatus(selected,move.getValue());showKanban();}});
            lane.getChildren().addAll(heading,cards,move,apply); HBox.setHgrow(lane,javafx.scene.layout.Priority.ALWAYS); board.getChildren().add(lane);
        }
        page("Kanban-доска", "Выберите карточку и измените её статус", board); VBox.setVgrow(board,javafx.scene.layout.Priority.ALWAYS); updateFooter();
    }
    private ListCell<Task> taskCell() { return new ListCell<>() { @Override protected void updateItem(Task t, boolean empty) { super.updateItem(t,empty); if(empty||t==null){setText(null);setGraphic(null);} else { VBox v=new VBox(5); Label n=new Label(t.getTitle()); n.setWrapText(true); Label d=new Label(t.getPriority().getDisplayName()+"  ·  "+(t.getDeadline()==null?"без срока":t.getDeadline())); d.getStyleClass().add("muted"); v.getChildren().addAll(n,d); HBox card = new HBox(10, progressRing(t.getProgress(), 38), v); card.setAlignment(javafx.geometry.Pos.CENTER_LEFT); setGraphic(card); } } }; }
    private void showCalendar() {
        DatePicker date = new DatePicker(LocalDate.now()); ListView<Task> list = new ListView<>(); list.setCellFactory(v->taskCell()); Runnable load=()->list.setItems(FXCollections.observableArrayList(taskData.stream().filter(t->date.getValue()!=null && (date.getValue().equals(t.getDeadline())||date.getValue().equals(t.getScheduledDate()))).toList())); date.valueProperty().addListener((o,a,b)->load.run()); load.run();
        page("Календарь", "Задачи по запланированной дате или сроку", new HBox(10,new Label("Дата:"),date),list); VBox.setVgrow(list,javafx.scene.layout.Priority.ALWAYS); updateFooter();
    }
    private void showProjects() {
        Button add=primary("＋ Новый проект",e->createProject()); ListView<Project> list=new ListView<>(projectData); list.setCellFactory(v->new ListCell<>(){@Override protected void updateItem(Project p,boolean empty){super.updateItem(p,empty);if(empty||p==null){setText(null);setGraphic(null);}else{int percent=projectProgress(p);Label name=new Label(p.getName());name.setStyle("-fx-font-weight: bold;");Label detail=new Label((p.getDescription()==null?"":p.getDescription())+"   ·   срок: "+(p.getDeadline()==null?"—":p.getDeadline()));detail.getStyleClass().add("muted");VBox text=new VBox(4,name,detail);setGraphic(new HBox(12,progressRing(percent,48),text));}}}); list.setPrefHeight(450);
        page("Проекты", "Список проектов и их сроков",add,list); VBox.setVgrow(list,javafx.scene.layout.Priority.ALWAYS); updateFooter();
    }
    private void showAnalytics() {
        VBox rows=new VBox(12); for(TaskStatus s:TaskStatus.values()){long n=taskData.stream().filter(t->t.getStatus()==s).count(); rows.getChildren().add(stat(s.getDisplayName(),String.valueOf(n)));}
        long urgent=taskData.stream().filter(t->t.getPriority().isUrgent()&&!t.getStatus().isFinished()).count(); long minutes=taskData.stream().mapToLong(Task::getEstimatedMinutes).sum();
        page("Аналитика", "Распределение задач и плановая нагрузка", new HBox(12,stat("Срочные активные",String.valueOf(urgent)),stat("Оценка времени",minutes+" мин")),new Label("Задачи по статусам"),rows); updateFooter();
    }
    private VBox progressStat(String title, int percent) {
        VBox card = new VBox(8, new Label(title), progressRing(percent, 58));
        card.getStyleClass().add("stat-card"); HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS); card.setMaxWidth(Double.MAX_VALUE); return card;
    }
    private int projectProgress(Project project) {
        List<Task> linked = taskData.stream().filter(t -> (t.getProjectId()!=null && t.getProjectId().equals(project.getId())) || project.getTaskIds().contains(t.getId())).toList();
        return linked.isEmpty() ? 0 : (int)Math.round(linked.stream().mapToInt(Task::getProgress).average().orElse(0));
    }
    private StackPane progressRing(int percent, double size) {
        int value = Math.max(0, Math.min(100, percent)); double center=size/2.0, radius=size/2.0-4;
        Circle track = new Circle(center, center, radius, Color.TRANSPARENT); track.setStroke(Color.web("#E4E7EC")); track.setStrokeWidth(5);
        Arc arc = new Arc(center, center, radius, radius, 90, -3.6*value); arc.setType(ArcType.OPEN); arc.setFill(Color.TRANSPARENT); arc.setStroke(Color.web("#315FCE")); arc.setStrokeWidth(5); arc.setStrokeLineCap(StrokeLineCap.ROUND);
        Label label = new Label(value+"%"); label.setStyle("-fx-font-size: "+Math.max(9,(int)(size/5.2))+"px; -fx-font-weight: bold; -fx-text-fill: #344054;");
        StackPane ring = new StackPane(track, arc, label); ring.setMinSize(size,size); ring.setPrefSize(size,size); ring.setMaxSize(size,size); return ring;
    }
    private void createTask() { editTask(new Task("Новая задача",Priority.MEDIUM),true); }
    private void editTask(Task task) { if(task!=null) editTask(task,false); }
    private void editTask(Task task, boolean fresh) {
        Dialog<Boolean> d=new Dialog<>(); d.setTitle(fresh?"Новая задача":"Изменить задачу"); d.getDialogPane().getButtonTypes().addAll(new ButtonType("Сохранить",ButtonBar.ButtonData.OK_DONE),ButtonType.CANCEL);
        TextField title=new TextField(task.getTitle()); TextArea desc=new TextArea(task.getDescription()==null?"":task.getDescription()); desc.setPrefRowCount(3); ComboBox<Priority> priority=new ComboBox<>(FXCollections.observableArrayList(Priority.values())); priority.setValue(task.getPriority()); ComboBox<TaskStatus> status=new ComboBox<>(FXCollections.observableArrayList(TaskStatus.values())); status.setValue(task.getStatus()); DatePicker deadline=new DatePicker(task.getDeadline()); DatePicker scheduled=new DatePicker(task.getScheduledDate()); Spinner<Integer> estimate=new Spinner<>(0,100000,Math.max(0,task.getEstimatedMinutes()),15); estimate.setEditable(true); ComboBox<Project> projectSelect=new ComboBox<>(projectData); projectSelect.setPromptText("Без проекта"); projectSelect.setConverter(new javafx.util.StringConverter<>(){public String toString(Project p){return p==null?"":p.getName();}public Project fromString(String value){return null;}}); if(task.getProjectId()!=null) projectData.stream().filter(p->p.getId().equals(task.getProjectId())).findFirst().ifPresent(projectSelect::setValue);
        GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);g.addRow(0,new Label("Название"),title);g.addRow(1,new Label("Описание"),desc);g.addRow(2,new Label("Приоритет"),priority);g.addRow(3,new Label("Статус"),status);g.addRow(4,new Label("Срок"),deadline);g.addRow(5,new Label("Запланировано"),scheduled);g.addRow(6,new Label("Минуты"),estimate); Spinner<Integer> progress = new Spinner<>(0,100,task.getProgress(),5); progress.setEditable(true); g.addRow(7,new Label("Готовность (%)"),progress);g.addRow(8,new Label("Проект"),projectSelect);d.getDialogPane().setContent(g);
        d.setResultConverter(b->{if(b.getButtonData()==ButtonBar.ButtonData.OK_DONE){if(title.getText().isBlank()){alert("Название задачи обязательно");return false;}task.setTitle(title.getText().trim());task.setDescription(desc.getText());task.setPriority(priority.getValue());task.setStatus(status.getValue());task.setProgress(status.getValue()==TaskStatus.DONE?100:progress.getValue());task.setProjectId(projectSelect.getValue()==null?null:projectSelect.getValue().getId());task.setDeadline(deadline.getValue());task.setScheduledDate(scheduled.getValue());task.setEstimatedMinutes(estimate.getValue());return true;}return false;}); d.showAndWait().filter(Boolean::booleanValue).ifPresent(ok->{tasks.save(task);navigate("tasks");});
    }
    private void createProject() { Dialog<Project> d=new Dialog<>();d.setTitle("Новый проект");d.getDialogPane().getButtonTypes().addAll(new ButtonType("Создать",ButtonBar.ButtonData.OK_DONE),ButtonType.CANCEL);TextField name=new TextField();TextArea desc=new TextArea();desc.setPrefRowCount(3);DatePicker start=new DatePicker(LocalDate.now()),end=new DatePicker();GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);g.addRow(0,new Label("Название"),name);g.addRow(1,new Label("Описание"),desc);g.addRow(2,new Label("Начало"),start);g.addRow(3,new Label("Срок"),end);d.getDialogPane().setContent(g);d.setResultConverter(b->b.getButtonData()==ButtonBar.ButtonData.OK_DONE&&!name.getText().isBlank()?new Project(name.getText().trim(),desc.getText(),start.getValue(),end.getValue()):null);d.showAndWait().ifPresent(p->{projects.save(p);navigate("projects");}); }
    private void changeStatus(Task t,TaskStatus s){if(t==null)return;try{t.setStatus(s);tasks.save(t);refresh();}catch(Exception ex){alert(ex.getMessage());}}
    private Button primary(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action){Button b=new Button(text);b.getStyleClass().add("primary-button");b.setOnAction(action);return b;}
    private void refresh(){taskData.setAll(tasks.findAll());projectData.setAll(projects.findAll());updateFooter();}
    private void updateFooter(){if(footer!=null)footer.setText("Всего задач: "+taskData.size()+"     ·     Проектов: "+projectData.size());}
    private void alert(String message){new Alert(Alert.AlertType.INFORMATION,message,ButtonType.OK).showAndWait();}
    public static void main(String[] args){launch(args);}
}
