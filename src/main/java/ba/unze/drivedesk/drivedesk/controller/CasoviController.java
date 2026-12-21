package ba.unze.drivedesk.drivedesk.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class CasoviController {
    private static final String[] DAY_NAMES = {"Ponedjeljak", "Utorak", "Srijeda", "Četvrtak", "Petak", "Subota", "Nedjelja"};
    private static final String[] MONTH_NAMES = {"januar", "februar", "mart", "april", "maj", "juni",
            "juli", "august", "septembar", "oktobar", "novembar", "decembar"};
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private VBox pageContent;
    @FXML private HBox weekDays;
    @FXML private StackPane lessonOverlay;
    @FXML private VBox lessonDrawer;
    @FXML private Label selectedDateLabel;
    @FXML private Label todayCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private Label emptyTitleLabel;
    @FXML private Label emptyDescriptionLabel;
    @FXML private VBox lessonsList;
    @FXML private VBox emptyState;
    @FXML private Label scheduledLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label doneLabel;
    @FXML private Label cancelledLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> instructorFilter;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button tabAll;
    @FXML private Button tabTheory;
    @FXML private Button tabDriving;
    @FXML private Button tabMoto;

    private final List<Lesson> lessons = new ArrayList<>();
    private LocalDate selectedDate = LocalDate.of(2026, 12, 10);
    private String selectedType = "Svi časovi";

    @FXML
    private void initialize() {
        lessons.add(new Lesson(LocalDate.of(2026, 12, 10), "09:00", "60", "Lejla Hadžić",
                "Amila Čehajić", "Vožnja", "B", "VW Golf", "Zakazan"));
        if (!instructorFilter.getItems().contains("Amila Čehajić")) instructorFilter.getItems().add("Amila Čehajić");
        if (!instructorFilter.getItems().contains("Adnan Mešić")) instructorFilter.getItems().add("Adnan Mešić");
        instructorFilter.setValue("Svi instruktori");
        categoryFilter.setValue("Sve");
        statusFilter.setValue("Svi statusi");
        for (int index = 0; index < weekDays.getChildren().size(); index++) {
            final int dayIndex = index;
            VBox day = (VBox) weekDays.getChildren().get(index);
            day.setOnMouseClicked(event -> selectDate(selectedDate.with(DayOfWeek.MONDAY).plusDays(dayIndex)));
        }
        selectDate(selectedDate);
        setActiveTab(tabAll);
        playEntranceAnimation();
    }

    private void playEntranceAnimation() {
        if (pageContent == null) return;
        List<Node> children = pageContent.getChildren().stream().toList();
        for (int index = 0; index < children.size(); index++) {
            Node node = children.get(index);
            node.setOpacity(0);
            node.setTranslateY(10);
            FadeTransition fade = new FadeTransition(Duration.millis(280), node);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setInterpolator(Interpolator.EASE_OUT);
            TranslateTransition rise = new TranslateTransition(Duration.millis(280), node);
            rise.setFromY(10);
            rise.setToY(0);
            rise.setInterpolator(Interpolator.EASE_OUT);
            ParallelTransition entrance = new ParallelTransition(fade, rise);
            entrance.setDelay(Duration.millis(index * 55L));
            entrance.play();
        }
    }

    @FXML private void previousDay() { selectDate(selectedDate.minusDays(1)); }
    @FXML private void nextDay() { selectDate(selectedDate.plusDays(1)); }
    @FXML private void goToToday() { selectDate(LocalDate.now()); }
    @FXML private void selectAllLessons() { chooseType("Svi časovi", tabAll); }
    @FXML private void selectTheoryLessons() { chooseType("Teorija", tabTheory); }
    @FXML private void selectDrivingLessons() { chooseType("Vožnja", tabDriving); }
    @FXML private void selectMotorLessons() { chooseType("Motoristika", tabMoto); }

    private void chooseType(String type, Button activeTab) {
        selectedType = type;
        setActiveTab(activeTab);
        renderLessons();
    }

    private void setActiveTab(Button active) {
        for (Button tab : List.of(tabAll, tabTheory, tabDriving, tabMoto)) {
            tab.getStyleClass().remove("tab-active");
        }
        if (!active.getStyleClass().contains("tab-active")) active.getStyleClass().add("tab-active");
    }

    private void selectDate(LocalDate date) {
        selectedDate = date;
        selectedDateLabel.setText(date.getDayOfMonth() + ". " + MONTH_NAMES[date.getMonthValue() - 1] + " " + date.getYear() + ".");
        updateWeek();
        renderLessons();
    }

    private void updateWeek() {
        LocalDate monday = selectedDate.with(DayOfWeek.MONDAY);
        for (int index = 0; index < weekDays.getChildren().size(); index++) {
            VBox chip = (VBox) weekDays.getChildren().get(index);
            LocalDate date = monday.plusDays(index);
            chip.setUserData(date);
            ((Label) chip.getChildren().get(0)).setText(DAY_NAMES[index]);
            ((Label) chip.getChildren().get(1)).setText(Integer.toString(date.getDayOfMonth()));
            long count = lessons.stream().filter(lesson -> lesson.date.equals(date)).count();
            ((Label) chip.getChildren().get(2)).setText(count + (count == 1 ? " čas" : " časova"));
            chip.getStyleClass().remove("day-active");
            if (date.equals(selectedDate)) chip.getStyleClass().add("day-active");
        }
    }

    @FXML private void applyFilters() { renderLessons(); }

    @FXML private void clearFilters() {
        searchField.clear();
        instructorFilter.setValue("Svi instruktori");
        categoryFilter.setValue("Sve");
        statusFilter.setValue("Svi statusi");
        renderLessons();
    }

    private void renderLessons() {
        List<Lesson> visible = lessons.stream()
                .filter(lesson -> lesson.date.equals(selectedDate))
                .filter(lesson -> selectedType.equals("Svi časovi") || lesson.type.equals(selectedType))
                .filter(this::matchesFilters)
                .sorted(Comparator.comparing(lesson -> lesson.time))
                .toList();
        if (visible.isEmpty()) {
            if (!lessonsList.getChildren().contains(emptyState)) {
                lessonsList.getChildren().setAll(emptyState);
            }
            emptyState.setVisible(true);
            emptyState.setManaged(true);
            boolean hasDayLessons = lessons.stream().anyMatch(lesson -> lesson.date.equals(selectedDate));
            emptyTitleLabel.setText(hasDayLessons ? "Nema časova za odabrane filtere" : "Nema zakazanih časova");
            emptyDescriptionLabel.setText(hasDayLessons
                    ? "Promijenite filtere ili odaberite drugi tip časa."
                    : "Za odabrani dan trenutno nema podataka za prikaz.");
        } else {
            lessonsList.getChildren().setAll(visible.stream().map(this::createLessonRow).toList());
        }
        pageInfoLabel.setText("Prikazano " + visible.size() + " od " + visible.size() + " časova");
        updateDailySummary();
        updateWeek();
    }

    private boolean matchesFilters(Lesson lesson) {
        String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String instructor = instructorFilter.getValue();
        String category = categoryFilter.getValue();
        String status = statusFilter.getValue();
        boolean textMatch = search.isEmpty() || (lesson.candidate + " " + lesson.instructor + " " + lesson.vehicle)
                .toLowerCase(Locale.ROOT).contains(search);
        return textMatch
                && (instructor == null || instructor.equals("Svi instruktori") || lesson.instructor.equals(instructor))
                && (category == null || category.equals("Sve") || lesson.category.equals(category))
                && (status == null || status.equals("Svi statusi") || lesson.status.equals(status));
    }

    private GridPane createLessonRow(Lesson lesson) {
        GridPane row = new GridPane();
        row.getStyleClass().add("table-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setHgap(0);
        double[] widths = {12, 12, 12, 12, 12, 12, 12, 16};
        for (double width : widths) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            column.setMinWidth(0);
            row.getColumnConstraints().add(column);
        }
        VBox time = new VBox(2, label(lesson.time, "cell-name"), label(lesson.duration + " min", "cell-muted"));
        time.setAlignment(Pos.CENTER);
        addCell(row, time, 0, Pos.CENTER);
        addCell(row, label(lesson.candidate, "cell-name"), 1, Pos.CENTER);
        addCell(row, label(lesson.instructor, "cell-text"), 2, Pos.CENTER);
        Label type = label(lesson.type, "pill, lesson-type");
        if (lesson.type.equals("Teorija")) type.getStyleClass().add("pill-purple");
        else if (lesson.type.equals("Motoristika")) type.getStyleClass().add("pill-orange");
        else type.getStyleClass().add("pill-blue");
        addCell(row, type, 3, Pos.CENTER);
        addCell(row, label(lesson.category, "category-chip"), 4, Pos.CENTER);
        addCell(row, label(lesson.vehicle, "cell-text"), 5, Pos.CENTER);
        Label status = label(lesson.status, "pill");
        status.getStyleClass().add(statusClass(lesson.status));
        addCell(row, status, 6, Pos.CENTER);

        HBox actions = new HBox(4);
        actions.setAlignment(Pos.CENTER);
        Button details = new Button("Detalji");
        details.getStyleClass().addAll("row-action-button", "details-action");
        details.setOnAction(event -> openLessonDetails(lesson));
        Button edit = new Button("Uredi");
        edit.getStyleClass().addAll("row-action-button", "edit-action");
        edit.setOnAction(event -> openLessonDialog(lesson));
        Button delete = new Button("Obriši");
        delete.getStyleClass().addAll("row-action-button", "delete-action");
        delete.setOnAction(event -> confirmDeleteLesson(lesson));
        actions.getChildren().addAll(details, edit, delete);
        addCell(row, actions, 7, Pos.CENTER_RIGHT);
        return row;
    }

    private void addCell(GridPane row, Node content, int column, Pos alignment) {
        StackPane cell = new StackPane(content);
        cell.setAlignment(alignment);
        GridPane.setColumnIndex(cell, column);
        GridPane.setRowIndex(cell, 0);
        GridPane.setHgrow(cell, Priority.ALWAYS);
        row.getChildren().add(cell);
    }

    private Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClass.split(", "));
        return label;
    }

    private String statusClass(String status) {
        return switch (status) {
            case "Održan" -> "pill-green";
            case "U toku" -> "pill-blue";
            case "Otkazan" -> "pill-red";
            default -> "pill-orange";
        };
    }

    private void updateDailySummary() {
        List<Lesson> daily = lessons.stream().filter(lesson -> lesson.date.equals(selectedDate)).toList();
        long scheduled = daily.stream().filter(lesson -> lesson.status.equals("Zakazan")).count();
        long inProgress = daily.stream().filter(lesson -> lesson.status.equals("U toku")).count();
        long done = daily.stream().filter(lesson -> lesson.status.equals("Održan")).count();
        long cancelled = daily.stream().filter(lesson -> lesson.status.equals("Otkazan")).count();
        scheduledLabel.setText(Long.toString(scheduled));
        inProgressLabel.setText(Long.toString(inProgress));
        doneLabel.setText(Long.toString(done));
        cancelledLabel.setText(Long.toString(cancelled));
        long todayCount = daily.stream().filter(lesson -> !lesson.status.equals("Otkazan")).count();
        todayCountLabel.setText(todayCount + (todayCount == 1 ? " čas" : " časova"));
    }

    @FXML
    private void openNewLessonDialog() { openLessonDialog(null); }

    private void openLessonDetails(Lesson lesson) { openLessonDialog(lesson, true); }

    private void openLessonDialog(Lesson existing) {
        openLessonDialog(existing, false);
    }

    private void openLessonDialog(Lesson existing, boolean readOnly) {
        final boolean creating = existing == null;
        final Lesson target = creating ? new Lesson() : existing;
        DatePicker date = new DatePicker(creating ? selectedDate : target.date);
        TextField time = new TextField(creating ? "09:00" : target.time);
        ComboBox<String> candidate = options("Odaberite kandidata", "Lejla Hadžić", "Emir Hadžić", "Ana Marić");
        ComboBox<String> instructor = options("Odaberite instruktora", "Amila Čehajić", "Adnan Mešić", "Ana Novak");
        ComboBox<String> type = options("Odaberite tip časa", "Vožnja", "Teorija", "Motoristika");
        ComboBox<String> category = options("Kategorija", "B", "A", "C", "C1", "D");
        ComboBox<String> vehicle = options("Odaberite vozilo", "VW Golf", "Škoda Fabia", "Motocikl");
        ComboBox<String> duration = options("Trajanje", "45", "60", "90");
        if (creating) {
            candidate.setValue("Lejla Hadžić"); instructor.setValue("Amila Čehajić");
            type.setValue("Vožnja"); category.setValue("B"); vehicle.setValue("VW Golf"); duration.setValue("60");
        } else {
            candidate.setValue(existing.candidate); instructor.setValue(existing.instructor);
            type.setValue(existing.type); category.setValue(existing.category); vehicle.setValue(existing.vehicle);
            duration.setValue(existing.duration);
        }
        time.setPromptText("npr. 09:30");
        date.setMaxWidth(Double.MAX_VALUE);
        time.getStyleClass().add("form-field");
        date.getStyleClass().add("form-date");
        for (ComboBox<String> combo : List.of(candidate, instructor, type, category, vehicle, duration)) {
            combo.getStyleClass().add("form-combo");
            combo.setMaxWidth(Double.MAX_VALUE);
        }
        if (readOnly) {
            date.setDisable(true);
            time.setDisable(true);
            candidate.setDisable(true);
            instructor.setDisable(true);
            type.setDisable(true);
            category.setDisable(true);
            vehicle.setDisable(true);
            duration.setDisable(true);
        }

        VBox form = new VBox(11);
        form.getStyleClass().add("lesson-form-body");
        form.getChildren().addAll(
                createLessonSection("Termin i učesnici", "M4 4h16v16H4z M8 2v4m8-4v4M4 9h16", 
                        formGrid(new String[]{"Datum *", "Vrijeme *", "Kandidat *", "Instruktor *"},
                                new Node[]{date, time, candidate, instructor})),
                createLessonSection("Detalji časa", "M12 3 2 8l10 5 10-5-10-5zm-7 8v5l7 4 7-4v-5", 
                        formGrid(new String[]{"Tip časa *", "Kategorija *", "Vozilo *", "Trajanje (minute) *"},
                                new Node[]{type, category, vehicle, duration})));

        HBox header = new HBox(11);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("drawer-header");
        StackPane icon = new StackPane();
        icon.getStyleClass().add("drawer-header-icon");
        SVGPath calendar = new SVGPath();
        calendar.setContent("M4 3v3m12-3v3M3 8h14M4 5h12a1 1 0 011 1v10a1 1 0 01-1 1H4a1 1 0 01-1-1V6a1 1 0 011-1zm3 6h2m3 0h2");
        calendar.getStyleClass().add("drawer-header-svg");
        icon.getChildren().add(calendar);
        VBox title = new VBox(3,
                new Label(readOnly ? "Detalji časa" : creating ? "Zakazivanje časa" : "Uređivanje časa"),
                new Label(readOnly ? "Pregled termina, kandidata i detalja obuke" : "Unesite termin, kandidata i detalje obuke"));
        title.getChildren().get(0).getStyleClass().add("drawer-title");
        title.getChildren().get(1).getStyleClass().add("drawer-subtitle");
        HBox.setHgrow(title, Priority.ALWAYS);
        Button close = new Button("×");
        close.getStyleClass().add("drawer-close-button");
        close.setOnAction(event -> closeLessonDialog());
        header.getChildren().addAll(icon, title, close);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("candidate-form-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        HBox footer = new HBox(9);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.getStyleClass().add("drawer-footer");
        Button cancel = new Button(readOnly ? "Zatvori" : "Odustani");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> closeLessonDialog());
        Button save = new Button(creating ? "＋  Sačuvaj čas" : "＋  Sačuvaj promjene");
        save.getStyleClass().add("primary-button");
        save.setVisible(!readOnly);
        save.setManaged(!readOnly);
        save.setOnAction(event -> {
            if (date.getValue() == null || candidate.getValue() == null || instructor.getValue() == null
                    || type.getValue() == null || category.getValue() == null || vehicle.getValue() == null
                    || duration.getValue() == null || !isValidTime(time.getText())) {
                showValidationMessage();
                return;
            }
            if (creating) lessons.add(target);
            target.date = date.getValue(); target.time = time.getText().trim();
            target.duration = duration.getValue(); target.candidate = candidate.getValue();
            target.instructor = instructor.getValue(); target.type = type.getValue();
            target.category = category.getValue(); target.vehicle = vehicle.getValue();
            if (target.status == null || target.status.isBlank()) target.status = "Zakazan";
            closeLessonDialog();
            selectDate(target.date);
        });
        footer.getChildren().addAll(cancel, save);

        lessonDrawer.getChildren().setAll(header, scrollPane, footer);
        lessonOverlay.setManaged(true);
        lessonOverlay.setVisible(true);
        lessonOverlay.setOpacity(0);
        lessonDrawer.setTranslateX(36);
        FadeTransition fade = new FadeTransition(Duration.millis(190), lessonOverlay);
        fade.setFromValue(0); fade.setToValue(1); fade.setInterpolator(Interpolator.EASE_OUT);
        TranslateTransition slide = new TranslateTransition(Duration.millis(260), lessonDrawer);
        slide.setFromX(36); slide.setToX(0); slide.setInterpolator(Interpolator.SPLINE(0.16, 1.0, 0.30, 1.0));
        new ParallelTransition(fade, slide).play();
    }

    private void confirmDeleteLesson(Lesson lesson) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potvrda brisanja");
        confirmation.setHeaderText(null);
        confirmation.setGraphic(null);
        confirmation.getDialogPane().getStyleClass().add("candidate-delete-dialog");
        confirmation.getDialogPane().getStylesheets().add(getClass().getResource(
                "/ba/unze/drivedesk/drivedesk/css/casovi.css").toExternalForm());
        ButtonType cancel = new ButtonType("Odustani", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType delete = new ButtonType("Da, obriši", ButtonBar.ButtonData.OK_DONE);
        confirmation.getButtonTypes().setAll(cancel, delete);
        ((Button) confirmation.getDialogPane().lookupButton(cancel)).getStyleClass().add("delete-dialog-cancel");
        ((Button) confirmation.getDialogPane().lookupButton(delete)).getStyleClass().add("delete-dialog-confirm");
        StackPane icon = new StackPane();
        icon.getStyleClass().add("delete-dialog-icon");
        SVGPath trash = new SVGPath();
        trash.setContent("M3 6h18M8 6V4h8v2m-9 0 1 14h8l1-14M10 10v6m4-6v6");
        trash.getStyleClass().add("delete-dialog-svg");
        icon.getChildren().add(trash);
        Label question = new Label("Da li ste sigurni da želite obrisati čas za " + lesson.candidate + "?");
        question.getStyleClass().add("delete-dialog-question");
        VBox content = new VBox(12, icon, question);
        content.getStyleClass().add("delete-dialog-content");
        confirmation.getDialogPane().setContent(content);
        confirmation.getDialogPane().setMinWidth(390);
        confirmation.showAndWait().filter(delete::equals).ifPresent(result -> {
            lessons.remove(lesson);
            renderLessons();
        });
    }

    @FXML
    private void closeLessonDialog() {
        if (lessonOverlay == null || !lessonOverlay.isVisible()) return;
        FadeTransition fade = new FadeTransition(Duration.millis(150), lessonOverlay);
        fade.setFromValue(lessonOverlay.getOpacity()); fade.setToValue(0);
        TranslateTransition slide = new TranslateTransition(Duration.millis(170), lessonDrawer);
        slide.setToX(36); slide.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition close = new ParallelTransition(fade, slide);
        close.setOnFinished(event -> {
            lessonOverlay.setVisible(false);
            lessonOverlay.setManaged(false);
            lessonDrawer.setTranslateX(0);
        });
        close.play();
    }

    private VBox createLessonSection(String title, String iconPath, GridPane fields) {
        HBox heading = new HBox(8);
        heading.setAlignment(Pos.CENTER_LEFT);
        StackPane icon = new StackPane();
        icon.getStyleClass().add("section-icon-badge");
        SVGPath glyph = new SVGPath(); glyph.setContent(iconPath); glyph.getStyleClass().add("section-icon-svg");
        icon.getChildren().add(glyph);
        Label titleLabel = new Label(title); titleLabel.getStyleClass().add("section-title");
        heading.getChildren().addAll(icon, titleLabel);
        VBox section = new VBox(8, heading, fields);
        section.getStyleClass().add("form-section");
        return section;
    }

    private GridPane formGrid(String[] labels, Node[] fields) {
        GridPane grid = new GridPane();
        grid.setHgap(9); grid.setVgap(7);
        ColumnConstraints first = new ColumnConstraints(); first.setPercentWidth(50); first.setHgrow(Priority.ALWAYS);
        ColumnConstraints second = new ColumnConstraints(); second.setPercentWidth(50); second.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(first, second);
        for (int index = 0; index < fields.length; index++) {
            addFormField(grid, labels[index], fields[index], index / 2, index % 2);
        }
        return grid;
    }

    private ComboBox<String> options(String prompt, String... values) {
        ComboBox<String> combo = new ComboBox<>();
        combo.setPromptText(prompt);
        combo.getItems().addAll(values);
        return combo;
    }

    private void addFormField(GridPane grid, String title, Node field, int row, int column) {
        Label label = new Label(title);
        label.getStyleClass().add("field-label");
        VBox wrapper = new VBox(4, label, field);
        GridPane.setColumnIndex(wrapper, column);
        GridPane.setRowIndex(wrapper, row);
        GridPane.setHgrow(wrapper, Priority.ALWAYS);
        grid.getChildren().add(wrapper);
    }

    private boolean isValidTime(String value) {
        try { LocalTime.parse(value == null ? "" : value.trim(), TIME_FORMAT); return true; }
        catch (RuntimeException ignored) { return false; }
    }

    private void showValidationMessage() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Provjerite podatke");
        alert.setHeaderText("Nedostaju ili nisu ispravni podaci");
        alert.setContentText("Odaberite datum, kandidata, instruktora i tip časa te unesite vrijeme u formatu HH:mm.");
        alert.setGraphic(null);
        alert.getDialogPane().getStylesheets().add(getClass().getResource(
                "/ba/unze/drivedesk/drivedesk/css/casovi.css").toExternalForm());
        alert.getDialogPane().getStyleClass().add("lesson-alert");
        alert.showAndWait();
    }

    private static final class Lesson {
        private LocalDate date;
        private String time;
        private String duration;
        private String candidate;
        private String instructor;
        private String type;
        private String category;
        private String vehicle;
        private String status = "Zakazan";

        private Lesson(LocalDate date, String time, String duration, String candidate, String instructor,
                       String type, String category, String vehicle, String status) {
            this.date = date;
            this.time = time;
            this.duration = duration;
            this.candidate = candidate;
            this.instructor = instructor;
            this.type = type;
            this.category = category;
            this.vehicle = vehicle;
            this.status = status;
        }

        private Lesson() { }
    }
}
