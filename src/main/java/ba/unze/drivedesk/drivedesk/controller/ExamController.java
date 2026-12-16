package ba.unze.drivedesk.drivedesk.controller;

import ba.unze.drivedesk.drivedesk.dao.CandidateDAO;
import ba.unze.drivedesk.drivedesk.dao.DAOException;
import ba.unze.drivedesk.drivedesk.dao.ExamDAO;
import ba.unze.drivedesk.drivedesk.dao.InstructorDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLCandidateDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLInstructorDAO;
import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.Exam;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;
import ba.unze.drivedesk.drivedesk.model.Instructor;
import ba.unze.drivedesk.drivedesk.model.User;
import ba.unze.drivedesk.drivedesk.service.ExamService;
import ba.unze.drivedesk.drivedesk.service.UserSession;
import ba.unze.drivedesk.drivedesk.validation.ExamValidator;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ExamController {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
    private static final DateTimeFormatter DATE_ONLY_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy.");
    private static final DateTimeFormatter TIME_ONLY_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale BS_LOCALE = Locale.forLanguageTag("bs-BA");
    private static final int MAX_NOTES_LENGTH = 255;
    private static final Interpolator SPRING_OUT = Interpolator.SPLINE(0.16, 1.0, 0.30, 1.0);
    private static final String[] CONFETTI_COLORS = {
            "#10B981", "#34D399", "#6366F1", "#8B5CF6", "#F59E0B", "#06B6D4"
    };

    private record InstructorOption(Integer instructorId, String displayName) {
        @Override
        public String toString() {
            return displayName;
        }
    }

    private final ExamService examService = new ExamService();
    private final CandidateDAO candidateDAO = new MySQLCandidateDAO();
    private final InstructorDAO instructorDAO = new MySQLInstructorDAO();

    private final ObservableList<Exam> exams = FXCollections.observableArrayList();
    private List<Exam> allExams = List.of();
    private List<Candidate> accessibleCandidates = List.of();
    private Map<Integer, Candidate> candidatesById = Map.of();
    private Map<Integer, Instructor> instructorsById = Map.of();
    private List<ExamDAO.CategoryOption> allCategories = List.of();
    private Map<Integer, List<ExamDAO.CategoryOption>> candidateCategories = Map.of();

    private final Map<Label, Timeline> activeCounters = new HashMap<>();
    private ExamType selectedTypeFilter;
    private Button activeTypeSegmentButton;
    private Timeline segmentedSliderTimeline;
    private ExamStatus selectedFormStatus = ExamStatus.SCHEDULED;
    private Exam editingExam;
    private Exam pendingDeleteExam;
    private Exam activeDetailsExam;
    private Integer highlightedExamId;
    private boolean overlayOpen;
    private boolean initialLoadComplete;

    // Header & Layout
    @FXML private VBox mainPageContent;
    @FXML private StackPane heroBannerCard;
    @FXML private Label pageTitleLabel;
    @FXML private Label roleChipLabel;
    @FXML private Label pageSubtitleLabel;
    @FXML private Button newExamButton;

    // KPI Cards
    @FXML private StackPane kpiTotalCard;
    @FXML private StackPane kpiPassedCard;
    @FXML private StackPane kpiScheduledCard;
    @FXML private StackPane kpiFailedCard;
    @FXML private Label kpiTotalValueLabel;
    @FXML private Label kpiTotalDescLabel;
    @FXML private Label kpiPassedValueLabel;
    @FXML private Label kpiPassedDescLabel;
    @FXML private Label kpiScheduledValueLabel;
    @FXML private Label kpiScheduledDescLabel;
    @FXML private Label kpiFailedValueLabel;
    @FXML private Label kpiFailedDescLabel;

    // Filter Bar
    @FXML private HBox filterCard;
    @FXML private HBox searchInputBox;
    @FXML private TextField searchField;
    @FXML private Region typeSegmentedSlider;
    @FXML private HBox typeSegmentedButtons;
    @FXML private Button typeSegAllBtn;
    @FXML private Button typeSegTheoryBtn;
    @FXML private Button typeSegFirstAidBtn;
    @FXML private Button typeSegPracticalBtn;
    @FXML private ComboBox<String> statusFilter;
    @FXML private VBox instructorFilterBox;
    @FXML private ComboBox<InstructorOption> instructorFilter;
    @FXML private DatePicker dateFromFilter;
    @FXML private DatePicker dateToFilter;

    // Table
    @FXML private VBox tableCard;
    @FXML private Label tableHintLabel;
    @FXML private Label paginationInfo;
    @FXML private TableView<Exam> examsTable;
    @FXML private TableColumn<Exam, Exam> candidateColumn;
    @FXML private TableColumn<Exam, String> instructorColumn;
    @FXML private TableColumn<Exam, ExamType> typeColumn;
    @FXML private TableColumn<Exam, String> dateColumn;
    @FXML private TableColumn<Exam, Integer> attemptColumn;
    @FXML private TableColumn<Exam, String> scoreColumn;
    @FXML private TableColumn<Exam, ExamStatus> statusColumn;
    @FXML private TableColumn<Exam, Void> actionsColumn;

    // Slide-Over Drawer
    @FXML private StackPane drawerOverlay;
    @FXML private Region drawerBackdrop;
    @FXML private StackPane drawerCard;

    // Form Subview
    @FXML private VBox examFormView;
    @FXML private Label drawerTitleLabel;
    @FXML private Label drawerSubtitleLabel;
    @FXML private ComboBox<Candidate> candidateComboBox;
    @FXML private ComboBox<ExamDAO.CategoryOption> categoryComboBox;
    @FXML private ComboBox<ExamType> examTypeComboBox;
    @FXML private DatePicker examDatePicker;
    @FXML private TextField examTimeField;
    @FXML private TextField attemptField;
    @FXML private TextField scoreField;
    @FXML private VBox statusScheduledCard;
    @FXML private VBox statusPassedCard;
    @FXML private VBox statusFailedCard;
    @FXML private VBox statusPostponedCard;
    @FXML private TextArea notesArea;
    @FXML private Label notesCountLabel;
    @FXML private Label formValidationLabel;
    @FXML private Button saveExamButton;

    // Success Subview
    @FXML private VBox successStateView;
    @FXML private Pane confettiLayer;
    @FXML private Circle successBurstRing;
    @FXML private Circle successBurstRingOuter;
    @FXML private StackPane successBadgeContainer;
    @FXML private Circle successCircle;
    @FXML private SVGPath successCheckmark;
    @FXML private Label successTitleLabel;
    @FXML private Label successDetailLabel;

    // Details Subview
    @FXML private VBox detailsView;
    @FXML private Label detailNumberLabel;
    @FXML private Label detailStatusPill;
    @FXML private Label detailTypePill;
    @FXML private Label detailCandidateHeroLabel;
    @FXML private Label detailDateLabel;
    @FXML private Label detailJmbgLabel;
    @FXML private Label detailCategoryLabel;
    @FXML private Label detailInstructorLabel;
    @FXML private Label detailAttemptLabel;
    @FXML private Label detailNotesLabel;
    @FXML private Label detailScoreLabel;
    @FXML private ProgressBar detailScoreBar;
    @FXML private Button detailEditButton;

    // Delete Subview
    @FXML private VBox deleteConfirmView;
    @FXML private Label deleteSummaryLabel;

    @FXML
    private void initialize() {
        applyRoundedClip(heroBannerCard, 28);
        applyRoundedClip(kpiTotalCard, 28);
        applyRoundedClip(kpiPassedCard, 28);
        applyRoundedClip(kpiScheduledCard, 28);
        applyRoundedClip(kpiFailedCard, 28);

        configureKpiCardAnimations();
        configureFilterControls();
        configureTable();
        configureFormControls();
        applyRolePresentation();
        loadExams();
        playStaggeredEntrance();
        initialLoadComplete = true;
    }

    private void applyRoundedClip(Region region, double arc) {
        if (region == null) {
            return;
        }
        Rectangle clip = new Rectangle();
        clip.setArcWidth(arc);
        clip.setArcHeight(arc);
        clip.widthProperty().bind(region.widthProperty());
        clip.heightProperty().bind(region.heightProperty());
        region.setClip(clip);
    }

    private boolean isAdmin() {
        User currentUser = UserSession.getCurrentUser();
        return currentUser != null && "ADMIN".equals(currentUser.getRoleName());
    }

    private Optional<Integer> currentInstructorId() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return Optional.empty();
        }
        return instructorDAO.findByUserId(user.getUserId()).map(Instructor::getInstructorId);
    }

    private void applyRolePresentation() {
        boolean admin = isAdmin();
        if (roleChipLabel != null) {
            roleChipLabel.setText(admin ? "ADMIN" : "INSTRUKTOR");
            roleChipLabel.getStyleClass().remove("role-chip-instructor");
            if (!admin) {
                roleChipLabel.getStyleClass().add("role-chip-instructor");
            }
        }
        if (pageSubtitleLabel != null) {
            pageSubtitleLabel.setText(admin
                    ? "Upravljanje ispitnim rokovima, rezultatima i prolaznošću kandidata"
                    : "Pregled ispita i rezultata za Vaše dodijeljene kandidate (read-only)");
        }
        setVisibleAndManaged(newExamButton, admin);
        setVisibleAndManaged(instructorFilterBox, admin);
        setVisibleAndManaged(detailEditButton, admin);
        if (instructorColumn != null) {
            instructorColumn.setVisible(admin);
        }
        if (tableHintLabel != null) {
            tableHintLabel.setText(admin
                    ? "Kliknite Detalji za pregled ispita, Uredi za unos rezultata ili Obriši za uklanjanje"
                    : "Kliknite Detalji za pregled termina, bodova i statusa ispita");
        }
    }

    private void playStaggeredEntrance() {
        List<Node> nodes = new ArrayList<>();
        if (heroBannerCard != null) nodes.add(heroBannerCard);
        if (kpiTotalCard != null) nodes.add(kpiTotalCard);
        if (kpiPassedCard != null) nodes.add(kpiPassedCard);
        if (kpiScheduledCard != null) nodes.add(kpiScheduledCard);
        if (kpiFailedCard != null) nodes.add(kpiFailedCard);
        if (filterCard != null) nodes.add(filterCard);
        if (tableCard != null) nodes.add(tableCard);

        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            node.setOpacity(0.0);
            node.setTranslateY(16.0);

            FadeTransition fade = new FadeTransition(Duration.millis(280), node);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(280), node);
            slide.setFromY(16.0);
            slide.setToY(0.0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition entrance = new ParallelTransition(fade, slide);
            entrance.setDelay(Duration.millis(i * 50L));
            entrance.play();
        }
    }

    private void configureKpiCardAnimations() {
        attachKpiHover(kpiTotalCard, "kpi-card-indigo-hover");
        attachKpiHover(kpiPassedCard, "kpi-card-emerald-hover");
        attachKpiHover(kpiScheduledCard, "kpi-card-amber-hover");
        attachKpiHover(kpiFailedCard, "kpi-card-rose-hover");
    }

    private void attachKpiHover(StackPane card, String hoverClass) {
        if (card == null) {
            return;
        }
        card.setOnMouseEntered(event -> animateKpiCardHover(card, hoverClass, true));
        card.setOnMouseExited(event -> animateKpiCardHover(card, hoverClass, false));
    }

    private void animateKpiCardHover(StackPane card, String hoverClass, boolean hovered) {
        if (hovered) {
            if (!card.getStyleClass().contains(hoverClass)) {
                card.getStyleClass().add(hoverClass);
            }
        } else {
            card.getStyleClass().remove(hoverClass);
        }

        TranslateTransition lift = new TranslateTransition(Duration.millis(170), card);
        lift.setToY(hovered ? -4.0 : 0.0);
        lift.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scale = new ScaleTransition(Duration.millis(170), card);
        scale.setToX(hovered ? 1.015 : 1.0);
        scale.setToY(hovered ? 1.015 : 1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(lift, scale).play();
    }

    private void animateIntCounter(Label label, int target) {
        if (label == null) {
            return;
        }
        Timeline previous = activeCounters.remove(label);
        if (previous != null) {
            previous.stop();
        }
        int safeTarget = Math.max(0, target);
        if (safeTarget == 0) {
            label.setText("0");
            return;
        }
        IntegerProperty animated = new SimpleIntegerProperty(0);
        animated.addListener((obs, oldVal, newVal) -> label.setText(String.valueOf(newVal.intValue())));

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(animated, 0)),
                new KeyFrame(Duration.millis(650), new KeyValue(animated, safeTarget, Interpolator.EASE_OUT))
        );
        timeline.setOnFinished(e -> label.setText(String.valueOf(safeTarget)));
        activeCounters.put(label, timeline);
        timeline.play();
    }

    private void animatePassedAndRateCounter(Label label, int passedTarget, double passRateTarget) {
        if (label == null) {
            return;
        }
        Timeline previous = activeCounters.remove(label);
        if (previous != null) {
            previous.stop();
        }
        if (passedTarget <= 0 && passRateTarget <= 0.0) {
            label.setText("0 (0,0%)");
            return;
        }
        DoubleProperty progress = new SimpleDoubleProperty(0.0);
        progress.addListener((obs, oldVal, newVal) -> {
            double ratio = newVal.doubleValue();
            int currentCount = (int) Math.round(passedTarget * ratio);
            double currentRate = passRateTarget * ratio;
            label.setText(currentCount + " (" + String.format(BS_LOCALE, "%.1f%%", currentRate) + ")");
        });

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progress, 0.0)),
                new KeyFrame(Duration.millis(650), new KeyValue(progress, 1.0, Interpolator.EASE_OUT))
        );
        timeline.setOnFinished(e ->
                label.setText(passedTarget + " (" + String.format(BS_LOCALE, "%.1f%%", passRateTarget) + ")"));
        activeCounters.put(label, timeline);
        timeline.play();
    }

    private void configureFilterControls() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
            searchField.focusedProperty().addListener((obs, oldVal, focused) ->
                    toggleFocusClass(searchInputBox, focused));
        }
        activeTypeSegmentButton = typeSegAllBtn;
        selectedTypeFilter = null;
        if (typeSegmentedButtons != null) {
            typeSegmentedButtons.layoutBoundsProperty().addListener((obs, oldB, newB) ->
                    Platform.runLater(() -> positionTypeSlider(activeTypeSegmentButton, false)));
        }
        Platform.runLater(() -> positionTypeSlider(activeTypeSegmentButton, false));
        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList(
                    "Svi statusi",
                    ExamStatus.SCHEDULED.getLabel(),
                    ExamStatus.PASSED.getLabel(),
                    ExamStatus.FAILED.getLabel(),
                    ExamStatus.POSTPONED.getLabel()
            ));
            statusFilter.getSelectionModel().selectFirst();
            statusFilter.setOnAction(event -> applyFilters());
        }
        if (instructorFilter != null) {
            instructorFilter.setOnAction(event -> applyFilters());
        }
        if (dateFromFilter != null) {
            dateFromFilter.setOnAction(event -> applyFilters());
        }
        if (dateToFilter != null) {
            dateToFilter.setOnAction(event -> applyFilters());
        }
    }

    @FXML
    private void selectTypeAll() {
        selectTypeSegment(null, typeSegAllBtn, true);
    }

    @FXML
    private void selectTypeTheory() {
        selectTypeSegment(ExamType.THEORY, typeSegTheoryBtn, true);
    }

    @FXML
    private void selectTypeFirstAid() {
        selectTypeSegment(ExamType.FIRST_AID, typeSegFirstAidBtn, true);
    }

    @FXML
    private void selectTypePractical() {
        selectTypeSegment(ExamType.PRACTICAL, typeSegPracticalBtn, true);
    }

    private void selectTypeSegment(ExamType type, Button activeButton, boolean triggerFilter) {
        selectedTypeFilter = type;
        activeTypeSegmentButton = activeButton;
        for (Button btn : List.of(typeSegAllBtn, typeSegTheoryBtn, typeSegFirstAidBtn, typeSegPracticalBtn)) {
            if (btn != null) {
                btn.getStyleClass().remove("segmented-btn-active");
                if (btn == activeButton) {
                    btn.getStyleClass().add("segmented-btn-active");
                }
            }
        }
        positionTypeSlider(activeButton, true);
        if (triggerFilter) {
            applyFilters();
        }
    }

    private void positionTypeSlider(Button targetBtn, boolean animate) {
        if (typeSegmentedSlider == null || targetBtn == null || targetBtn.getWidth() <= 0) {
            return;
        }
        double targetX = targetBtn.getBoundsInParent().getMinX();
        double targetY = targetBtn.getBoundsInParent().getMinY();
        double targetW = targetBtn.getWidth();
        double targetH = targetBtn.getHeight();

        typeSegmentedSlider.setLayoutY(targetY);
        typeSegmentedSlider.setPrefHeight(targetH);

        if (segmentedSliderTimeline != null) {
            segmentedSliderTimeline.stop();
        }
        if (!animate || typeSegmentedSlider.getPrefWidth() <= 0) {
            typeSegmentedSlider.setLayoutX(targetX);
            typeSegmentedSlider.setPrefWidth(targetW);
            return;
        }
        segmentedSliderTimeline = new Timeline(
                new KeyFrame(Duration.millis(220),
                        new KeyValue(typeSegmentedSlider.layoutXProperty(), targetX, SPRING_OUT),
                        new KeyValue(typeSegmentedSlider.prefWidthProperty(), targetW, SPRING_OUT))
        );
        segmentedSliderTimeline.play();
    }

    private void configureTable() {
        if (examsTable == null) {
            return;
        }

        examsTable.setRowFactory(table -> new TableRow<>() {
            private boolean pulseRunning;

            @Override
            protected void updateItem(Exam item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("row-pulse");
                if (empty || item == null) {
                    return;
                }
                if (highlightedExamId != null
                        && item.getExamId() == highlightedExamId
                        && !pulseRunning) {
                    pulseRunning = true;
                    getStyleClass().add("row-pulse");

                    ScaleTransition bump = new ScaleTransition(Duration.millis(200), this);
                    bump.setFromX(1.0);
                    bump.setFromY(1.0);
                    bump.setToX(1.012);
                    bump.setToY(1.035);
                    bump.setAutoReverse(true);
                    bump.setCycleCount(2);

                    FadeTransition flash = new FadeTransition(Duration.millis(220), this);
                    flash.setFromValue(1.0);
                    flash.setToValue(0.62);
                    flash.setAutoReverse(true);
                    flash.setCycleCount(2);

                    PauseTransition hold = new PauseTransition(Duration.millis(1150));
                    SequentialTransition seq = new SequentialTransition(
                            new ParallelTransition(bump, flash),
                            hold
                    );
                    seq.setOnFinished(e -> {
                        getStyleClass().remove("row-pulse");
                        highlightedExamId = null;
                        pulseRunning = false;
                    });
                    seq.play();
                }
            }
        });

        candidateColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue()));
        candidateColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Exam exam, boolean empty) {
                super.updateItem(exam, empty);
                if (empty || exam == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Candidate candidate = candidatesById.get(exam.getCandidateId());
                String name = exam.getCandidateName() != null ? exam.getCandidateName() : "Nepoznat kandidat";
                StackPane avatar = createAvatarCircle(candidate, name);

                Label nameLabel = new Label(name);
                nameLabel.getStyleClass().add("table-candidate-name");
                String jmbg = exam.getCandidateJmbg() != null ? "JMBG " + exam.getCandidateJmbg() : "Kandidat #" + exam.getCandidateId();
                String cat = exam.getCategoryCode() != null ? " • Kat. " + exam.getCategoryCode() : "";
                Label metaLabel = new Label(jmbg + cat);
                metaLabel.getStyleClass().add("table-candidate-meta");

                VBox textBox = new VBox(1, nameLabel, metaLabel);
                textBox.setAlignment(Pos.CENTER_LEFT);
                HBox box = new HBox(10, avatar, textBox);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
                setText(null);
            }
        });

        instructorColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(resolveInstructorName(cell.getValue())));

        typeColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getExamType()));
        typeColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(ExamType type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label pill = new Label(type.getBadgeLabel());
                pill.getStyleClass().addAll("exam-type-pill", type.getPillStyleClass());
                setGraphic(pill);
                setText(null);
            }
        });

        dateColumn.getStyleClass().add("numeric-header");
        dateColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getExamDate() == null ? "—" : DATE_TIME_FORMAT.format(cell.getValue().getExamDate())));
        dateColumn.setCellFactory(col -> createAlignedTextCell("numeric-cell"));

        attemptColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getAttemptNumber()));
        attemptColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer attempt, boolean empty) {
                super.updateItem(attempt, empty);
                if (empty || attempt == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label pill = new Label(attempt + ". pokušaj");
                pill.getStyleClass().add("attempt-pill");
                setGraphic(pill);
                setText(null);
            }
        });

        scoreColumn.getStyleClass().add("numeric-header");
        scoreColumn.setCellValueFactory(cell -> {
            BigDecimal score = cell.getValue().getScore();
            return new SimpleStringProperty(score == null ? "—" : String.format(BS_LOCALE, "%.2f", score));
        });
        scoreColumn.setCellFactory(col -> createAlignedTextCell("score-cell"));

        statusColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getStatus()));
        statusColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(ExamStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(status.getBadgeText());
                badge.getStyleClass().addAll("status-pill", status.getStyleClass());
                setGraphic(badge);
                setText(null);
            }
        });

        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button detailButton = new Button("Detalji");
            private final Button editButton = new Button("Uredi");
            private final Button deleteButton = new Button("Obriši");
            private final HBox actionBox = new HBox(6);

            {
                detailButton.getStyleClass().addAll("row-action-btn", "row-detail-btn");
                editButton.getStyleClass().addAll("row-action-btn", "row-edit-btn");
                deleteButton.getStyleClass().addAll("row-action-btn", "row-delete-btn");
                actionBox.setAlignment(Pos.CENTER_LEFT);

                detailButton.setOnAction(event -> {
                    Exam exam = getRowExam();
                    if (exam != null) {
                        openDetailsDrawer(exam);
                    }
                });
                editButton.setOnAction(event -> {
                    Exam exam = getRowExam();
                    if (exam != null) {
                        openEditExamDrawer(exam);
                    }
                });
                deleteButton.setOnAction(event -> {
                    Exam exam = getRowExam();
                    if (exam != null) {
                        openDeleteConfirmation(exam);
                    }
                });
            }

            private Exam getRowExam() {
                int index = getIndex();
                if (index < 0 || index >= getTableView().getItems().size()) {
                    return null;
                }
                return getTableView().getItems().get(index);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                if (isAdmin()) {
                    actionBox.getChildren().setAll(detailButton, editButton, deleteButton);
                } else {
                    actionBox.getChildren().setAll(detailButton);
                }
                setGraphic(actionBox);
            }
        });

        examsTable.setItems(exams);
    }

    private void configureFormControls() {
        if (candidateComboBox != null) {
            candidateComboBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(Candidate candidate) {
                    if (candidate == null) {
                        return "";
                    }
                    return candidate.getFirstName() + " " + candidate.getLastName()
                            + " (" + candidate.getJmbg() + ")";
                }

                @Override
                public Candidate fromString(String string) {
                    return null;
                }
            });
            candidateComboBox.valueProperty().addListener((obs, oldVal, selected) -> {
                updateCategoryOptionsForCandidate(selected, null);
                suggestNextAttemptNumber();
            });
        }

        if (categoryComboBox != null) {
            categoryComboBox.valueProperty().addListener((obs, oldVal, newVal) -> suggestNextAttemptNumber());
        }

        if (examTypeComboBox != null) {
            examTypeComboBox.setItems(FXCollections.observableArrayList(ExamType.values()));
            examTypeComboBox.getSelectionModel().selectFirst();
            examTypeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> suggestNextAttemptNumber());
        }

        if (notesArea != null) {
            notesArea.textProperty().addListener((obs, oldVal, newVal) -> {
                String text = newVal == null ? "" : newVal;
                if (text.length() > MAX_NOTES_LENGTH) {
                    String clipped = text.substring(0, MAX_NOTES_LENGTH);
                    notesArea.setText(clipped);
                    text = clipped;
                }
                if (notesCountLabel != null) {
                    notesCountLabel.setText(text.length() + " / " + MAX_NOTES_LENGTH);
                }
            });
        }
    }

    private void loadExams() {
        try {
            List<Candidate> allCandidates = candidateDAO.findAll();
            candidatesById = allCandidates.stream()
                    .collect(Collectors.toMap(Candidate::getCandidateId, c -> c, (a, b) -> a));

            List<Instructor> allInstructors = instructorDAO.findAll();
            instructorsById = allInstructors.stream()
                    .collect(Collectors.toMap(Instructor::getInstructorId, i -> i, (a, b) -> a));

            allCategories = examService.findAllCategories();
            candidateCategories = examService.findCandidateCategories();

            if (isAdmin()) {
                accessibleCandidates = List.copyOf(allCandidates);
                allExams = List.copyOf(examService.findAll());
                populateInstructorFilter(allInstructors);
            } else {
                Optional<Integer> instructorId = currentInstructorId();
                if (instructorId.isPresent()) {
                    int id = instructorId.get();
                    accessibleCandidates = allCandidates.stream()
                            .filter(c -> c.getInstructorId() == id)
                            .toList();
                    allExams = List.copyOf(examService.findByInstructorId(id));
                } else {
                    accessibleCandidates = List.of();
                    allExams = List.of();
                }
            }

            if (candidateComboBox != null) {
                candidateComboBox.setItems(FXCollections.observableArrayList(accessibleCandidates));
            }
            applyFilters();
        } catch (DAOException e) {
            allExams = List.of();
            accessibleCandidates = List.of();
            exams.clear();
            updateStatistics(List.of());
            updateCounts();
            if (paginationInfo != null) {
                paginationInfo.setText("Ispiti nisu učitani: " + e.getMessage());
            }
        }
    }

    private void populateInstructorFilter(List<Instructor> instructors) {
        if (instructorFilter == null) {
            return;
        }
        InstructorOption current = instructorFilter.getValue();
        Integer selectedId = current == null ? null : current.instructorId();

        List<InstructorOption> options = new ArrayList<>();
        options.add(new InstructorOption(null, "Svi instruktori"));
        instructors.stream()
                .sorted(Comparator.comparing(Instructor::getLastName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Instructor::getFirstName, String.CASE_INSENSITIVE_ORDER))
                .forEach(inst -> options.add(new InstructorOption(
                        inst.getInstructorId(),
                        inst.getFirstName() + " " + inst.getLastName()
                )));

        instructorFilter.setItems(FXCollections.observableArrayList(options));
        InstructorOption restore = options.stream()
                .filter(opt -> Objects.equals(opt.instructorId(), selectedId))
                .findFirst()
                .orElse(options.get(0));
        instructorFilter.setValue(restore);
    }

    @FXML
    private void applyFilters() {
        String query = searchField == null ? "" : searchField.getText();
        ExamType selectedType = selectedTypeFilter;
        ExamStatus selectedStatus = statusFilter == null
                ? null : ExamStatus.fromLabel(statusFilter.getValue()).orElse(null);
        InstructorOption selectedInstructor = instructorFilter == null ? null : instructorFilter.getValue();
        Integer instructorId = (isAdmin() && selectedInstructor != null) ? selectedInstructor.instructorId() : null;
        LocalDate from = dateFromFilter == null ? null : dateFromFilter.getValue();
        LocalDate to = dateToFilter == null ? null : dateToFilter.getValue();

        List<Exam> filtered = examService.filterExams(
                allExams, query, selectedType, selectedStatus, instructorId, from, to
        );

        exams.setAll(filtered);
        updateStatistics(filtered);
        updateCounts();

        if (initialLoadComplete && examsTable != null) {
            FadeTransition tableRefresh = new FadeTransition(Duration.millis(200), examsTable);
            tableRefresh.setFromValue(0.72);
            tableRefresh.setToValue(1.0);
            tableRefresh.setInterpolator(Interpolator.EASE_OUT);
            tableRefresh.play();
        }
    }

    @FXML
    private void clearFilters() {
        if (searchField != null) {
            searchField.clear();
        }
        selectTypeSegment(null, typeSegAllBtn, false);
        if (statusFilter != null && !statusFilter.getItems().isEmpty()) {
            statusFilter.getSelectionModel().selectFirst();
        }
        if (instructorFilter != null && !instructorFilter.getItems().isEmpty()) {
            instructorFilter.getSelectionModel().selectFirst();
        }
        if (dateFromFilter != null) {
            dateFromFilter.setValue(null);
        }
        if (dateToFilter != null) {
            dateToFilter.setValue(null);
        }
        applyFilters();
    }

    private void updateStatistics(List<Exam> scopedExams) {
        ExamService.ExamSummary summary = examService.computeSummary(scopedExams);

        animateIntCounter(kpiTotalValueLabel, summary.totalExams());
        animatePassedAndRateCounter(kpiPassedValueLabel, summary.passedCount(), summary.passRatePercent());
        animateIntCounter(kpiScheduledValueLabel, summary.scheduledCount());
        animateIntCounter(kpiFailedValueLabel, summary.failedCount());

        if (kpiTotalDescLabel != null) {
            String firstAidText = summary.firstAidCount() > 0 ? " • " + summary.firstAidCount() + " prva pomoć" : "";
            kpiTotalDescLabel.setText(summary.theoryCount() + " teorija • "
                    + summary.practicalCount() + " vožnja" + firstAidText);
        }
        if (kpiPassedDescLabel != null) {
            int evaluated = summary.passedCount() + summary.failedCount();
            kpiPassedDescLabel.setText(evaluated == 0
                    ? "Nema ocijenjenih ispita"
                    : "Od " + evaluated + " ocijenjenih ispita");
        }
        if (kpiScheduledDescLabel != null) {
            kpiScheduledDescLabel.setText(summary.upcomingNext7DaysCount() + " u narednih 7 dana");
        }
        if (kpiFailedDescLabel != null) {
            kpiFailedDescLabel.setText(summary.postponedCount() > 0
                    ? summary.postponedCount() + " odgođenih termina"
                    : "Kandidati za ponovni izlazak");
        }
    }

    @FXML
    private void showNewExamDialog() {
        if (!isAdmin()) {
            return;
        }
        editingExam = null;
        if (drawerTitleLabel != null) {
            drawerTitleLabel.setText("Zakaži ispit");
        }
        if (drawerSubtitleLabel != null) {
            drawerSubtitleLabel.setText("Dodajte novi ispitni rok ili evidentirajte ishod");
        }
        if (saveExamButton != null) {
            saveExamButton.setText("Sačuvaj ispit");
        }
        resetFormFields();
        showDrawerSubview(examFormView);
        openOverlay();
    }

    private void openEditExamDrawer(Exam exam) {
        if (!isAdmin() || exam == null) {
            return;
        }
        editingExam = exam;
        if (drawerTitleLabel != null) {
            drawerTitleLabel.setText("Uredi ispit");
        }
        if (drawerSubtitleLabel != null) {
            drawerSubtitleLabel.setText("Izmjena termina ili rezultata #ISP-"
                    + String.format("%05d", exam.getExamId()));
        }
        if (saveExamButton != null) {
            saveExamButton.setText("Sačuvaj izmjene");
        }

        Candidate matched = candidatesById.get(exam.getCandidateId());
        candidateComboBox.setValue(matched);
        updateCategoryOptionsForCandidate(matched, exam.getCategoryId());
        examTypeComboBox.setValue(exam.getExamType() == null ? ExamType.THEORY : exam.getExamType());

        if (exam.getExamDate() != null) {
            examDatePicker.setValue(exam.getExamDate().toLocalDate());
            examTimeField.setText(TIME_ONLY_FORMAT.format(exam.getExamDate()));
        } else {
            examDatePicker.setValue(LocalDate.now());
            examTimeField.setText("09:00");
        }
        attemptField.setText(String.valueOf(Math.max(1, exam.getAttemptNumber())));
        scoreField.setText(exam.getScore() == null ? ""
                : exam.getScore().setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ','));

        selectFormStatus(exam.getStatus() == null ? ExamStatus.SCHEDULED : exam.getStatus(), false);
        notesArea.setText(exam.getNotes() == null ? "" : exam.getNotes());
        hideValidationError();

        showDrawerSubview(examFormView);
        openOverlay();
    }

    private void openDetailsDrawer(Exam exam) {
        if (exam == null) {
            return;
        }
        activeDetailsExam = exam;

        detailNumberLabel.setText("#ISP-" + String.format("%05d", exam.getExamId()));

        detailStatusPill.getStyleClass().removeAll(
                ExamStatus.SCHEDULED.getStyleClass(),
                ExamStatus.PASSED.getStyleClass(),
                ExamStatus.FAILED.getStyleClass(),
                ExamStatus.POSTPONED.getStyleClass()
        );
        ExamStatus status = exam.getStatus() == null ? ExamStatus.SCHEDULED : exam.getStatus();
        detailStatusPill.setText(status.getBadgeText());
        detailStatusPill.getStyleClass().add(status.getStyleClass());

        detailTypePill.getStyleClass().removeAll(
                ExamType.THEORY.getPillStyleClass(),
                ExamType.FIRST_AID.getPillStyleClass(),
                ExamType.PRACTICAL.getPillStyleClass()
        );
        ExamType type = exam.getExamType() == null ? ExamType.THEORY : exam.getExamType();
        detailTypePill.setText(type.getDisplayName());
        detailTypePill.getStyleClass().add(type.getPillStyleClass());

        detailCandidateHeroLabel.setText(exam.getCandidateName() != null ? exam.getCandidateName() : "—");
        detailDateLabel.setText(exam.getExamDate() != null ? DATE_TIME_FORMAT.format(exam.getExamDate()) : "—");
        detailJmbgLabel.setText(exam.getCandidateJmbg() != null ? exam.getCandidateJmbg() : "—");
        detailCategoryLabel.setText(exam.getCategoryCode() != null ? "Kategorija " + exam.getCategoryCode() : "—");
        detailInstructorLabel.setText(resolveInstructorName(exam));
        detailAttemptLabel.setText(Math.max(1, exam.getAttemptNumber()) + ". pokušaj");
        detailNotesLabel.setText(exam.getNotes() != null && !exam.getNotes().isBlank()
                ? exam.getNotes() : "Nema dodatne napomene");

        if (exam.getScore() != null) {
            detailScoreLabel.setText(String.format(BS_LOCALE, "%.2f / 100 bodova", exam.getScore()));
            detailScoreBar.setProgress(Math.min(1.0, Math.max(0.0, exam.getScore().doubleValue() / 100.0)));
        } else {
            detailScoreLabel.setText("Nije ocijenjeno");
            detailScoreBar.setProgress(0.0);
        }

        showDrawerSubview(detailsView);
        openOverlay();
    }

    @FXML
    private void editFromDetails() {
        if (isAdmin() && activeDetailsExam != null) {
            openEditExamDrawer(activeDetailsExam);
        }
    }

    private void openDeleteConfirmation(Exam exam) {
        if (!isAdmin() || exam == null) {
            return;
        }
        pendingDeleteExam = exam;
        String dateText = exam.getExamDate() != null ? DATE_ONLY_FORMAT.format(exam.getExamDate()) : "";
        deleteSummaryLabel.setText((exam.getCandidateName() != null ? exam.getCandidateName() : "")
                + "\n" + (exam.getExamType() != null ? exam.getExamType().getDisplayName() : "")
                + " • " + dateText);
        showDrawerSubview(deleteConfirmView);
        openOverlay();
    }

    @FXML
    private void confirmDeleteExam() {
        if (!isAdmin() || pendingDeleteExam == null) {
            return;
        }
        try {
            if (examService.deleteExam(pendingDeleteExam.getExamId())) {
                pendingDeleteExam = null;
                closeOverlay();
                loadExams();
            } else {
                closeOverlay();
                if (paginationInfo != null) {
                    paginationInfo.setText("Odabrani ispit više ne postoji.");
                }
            }
        } catch (DAOException | IllegalArgumentException e) {
            closeOverlay();
            if (paginationInfo != null) {
                paginationInfo.setText("Ispit nije obrisan: " + e.getMessage());
            }
        }
    }

    @FXML
    private void selectScheduledStatus() {
        selectFormStatus(ExamStatus.SCHEDULED, true);
    }

    @FXML
    private void selectPassedStatus() {
        selectFormStatus(ExamStatus.PASSED, true);
    }

    @FXML
    private void selectFailedStatus() {
        selectFormStatus(ExamStatus.FAILED, true);
    }

    @FXML
    private void selectPostponedStatus() {
        selectFormStatus(ExamStatus.POSTPONED, true);
    }

    private void selectFormStatus(ExamStatus status, boolean animate) {
        selectedFormStatus = status;
        updateStatusCardStyle(statusScheduledCard, status == ExamStatus.SCHEDULED);
        updateStatusCardStyle(statusPassedCard, status == ExamStatus.PASSED);
        updateStatusCardStyle(statusFailedCard, status == ExamStatus.FAILED);
        updateStatusCardStyle(statusPostponedCard, status == ExamStatus.POSTPONED);

        if (animate) {
            VBox activeCard = switch (status) {
                case SCHEDULED -> statusScheduledCard;
                case PASSED -> statusPassedCard;
                case FAILED -> statusFailedCard;
                case POSTPONED -> statusPostponedCard;
            };
            if (activeCard != null) {
                ScaleTransition up = new ScaleTransition(Duration.millis(110), activeCard);
                up.setFromX(0.95);
                up.setFromY(0.95);
                up.setToX(1.05);
                up.setToY(1.05);
                up.setInterpolator(Interpolator.EASE_OUT);

                ScaleTransition settle = new ScaleTransition(Duration.millis(120), activeCard);
                settle.setToX(1.0);
                settle.setToY(1.0);
                settle.setInterpolator(Interpolator.EASE_OUT);

                new SequentialTransition(up, settle).play();
            }
        }
    }

    private void updateStatusCardStyle(VBox card, boolean active) {
        if (card == null) {
            return;
        }
        card.getStyleClass().remove("status-select-card-active");
        if (active) {
            card.getStyleClass().add("status-select-card-active");
        }
    }

    @FXML
    private void handleSaveExam() {
        if (!isAdmin()) {
            return;
        }
        Candidate candidate = candidateComboBox.getValue();
        ExamDAO.CategoryOption category = categoryComboBox.getValue();
        ExamType type = examTypeComboBox.getValue();
        LocalDate date = examDatePicker.getValue();
        String timeText = examTimeField.getText();
        String attemptText = attemptField.getText();
        String scoreText = scoreField.getText();
        String notes = notesArea.getText();

        String validationError = ExamValidator.validateExam(
                candidate, type, date, timeText, selectedFormStatus, attemptText, scoreText, notes
        );
        if (validationError != null) {
            showValidationError(validationError);
            return;
        }
        if (category == null) {
            showValidationError("Odaberite kategoriju za polaganje ispita.");
            return;
        }

        LocalTime time = ExamValidator.parseTime(timeText);
        int attempt = ExamValidator.parseAttemptNumber(attemptText);
        BigDecimal score = ExamValidator.parseScore(scoreText);

        Exam exam = editingExam != null ? editingExam : new Exam();
        exam.setCandidateId(candidate.getCandidateId());
        exam.setCandidateName(candidate.getFirstName() + " " + candidate.getLastName());
        exam.setCandidateJmbg(candidate.getJmbg());
        exam.setInstructorId(candidate.getInstructorId());
        exam.setCategoryId(category.categoryId());
        exam.setCategoryCode(category.categoryCode());
        exam.setExamType(type);
        exam.setExamDate(LocalDateTime.of(date, time));
        exam.setStatus(selectedFormStatus);
        exam.setAttemptNumber(attempt);
        exam.setScore(score);
        exam.setNotes(notes == null ? null : notes.trim());

        try {
            boolean wasEdit = editingExam != null;
            int savedId;
            if (wasEdit) {
                if (!examService.updateExam(exam)) {
                    showValidationError("Izmjena nije uspjela jer ispit više ne postoji.");
                    return;
                }
                savedId = exam.getExamId();
            } else {
                savedId = examService.createExam(exam);
            }
            playSuccessConfirmationAnimation(exam, wasEdit, savedId);
        } catch (DAOException | IllegalArgumentException e) {
            showValidationError("Ispit nije sačuvan: " + e.getMessage());
        }
    }

    private void playSuccessConfirmationAnimation(Exam savedExam, boolean wasEdit, int savedId) {
        successTitleLabel.setText(wasEdit
                ? "Ispit uspješno ažuriran!"
                : "Ispit uspješno zakazan!");
        successDetailLabel.setText(savedExam.getCandidateName() + " • "
                + savedExam.getExamType().getDisplayName() + " (" + savedExam.getStatus().getLabel() + ")");

        showDrawerSubview(successStateView);

        successCheckmark.getStrokeDashArray().setAll(120.0);
        successCheckmark.setStrokeDashOffset(120.0);
        successBadgeContainer.setScaleX(0.5);
        successBadgeContainer.setScaleY(0.5);
        successTitleLabel.setOpacity(0.0);
        successDetailLabel.setOpacity(0.0);

        prepareBurstRing(successBurstRing, 0.55, 0.9);
        prepareBurstRing(successBurstRingOuter, 0.5, 0.75);

        ParallelTransition innerBurst = createBurstRingAnimation(successBurstRing, 1.68, 520, 40);
        ParallelTransition outerBurst = createBurstRingAnimation(successBurstRingOuter, 2.05, 640, 110);
        ParallelTransition confettiBurst = playConfettiBurst();

        ScaleTransition badgePop = new ScaleTransition(Duration.millis(250), successBadgeContainer);
        badgePop.setToX(1.12);
        badgePop.setToY(1.12);
        badgePop.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition badgeSettle = new ScaleTransition(Duration.millis(140), successBadgeContainer);
        badgeSettle.setToX(1.0);
        badgeSettle.setToY(1.0);
        badgeSettle.setInterpolator(Interpolator.EASE_OUT);

        Timeline drawCheck = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(successCheckmark.strokeDashOffsetProperty(), 120.0)),
                new KeyFrame(Duration.millis(360), new KeyValue(successCheckmark.strokeDashOffsetProperty(), 0.0, Interpolator.EASE_OUT))
        );

        FadeTransition fadeTitle = new FadeTransition(Duration.millis(260), successTitleLabel);
        fadeTitle.setFromValue(0.0);
        fadeTitle.setToValue(1.0);

        FadeTransition fadeDetail = new FadeTransition(Duration.millis(260), successDetailLabel);
        fadeDetail.setFromValue(0.0);
        fadeDetail.setToValue(1.0);

        PauseTransition hold = new PauseTransition(Duration.millis(950));

        SequentialTransition sequence = new SequentialTransition(
                new ParallelTransition(
                        new SequentialTransition(badgePop, badgeSettle),
                        drawCheck,
                        innerBurst,
                        outerBurst,
                        confettiBurst,
                        fadeTitle,
                        fadeDetail
                ),
                hold
        );
        sequence.setOnFinished(event -> closeOverlayAndHighlight(savedId));
        sequence.play();
    }

    private void prepareBurstRing(Circle ring, double initialScale, double initialOpacity) {
        if (ring == null) {
            return;
        }
        ring.setScaleX(initialScale);
        ring.setScaleY(initialScale);
        ring.setOpacity(initialOpacity);
    }

    private ParallelTransition createBurstRingAnimation(Circle ring, double targetScale, long millis, long delayMillis) {
        if (ring == null) {
            return new ParallelTransition();
        }
        ScaleTransition expand = new ScaleTransition(Duration.millis(millis), ring);
        expand.setToX(targetScale);
        expand.setToY(targetScale);
        expand.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fade = new FadeTransition(Duration.millis(millis), ring);
        fade.setFromValue(ring.getOpacity());
        fade.setToValue(0.0);
        fade.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition burst = new ParallelTransition(expand, fade);
        burst.setDelay(Duration.millis(delayMillis));
        return burst;
    }

    private ParallelTransition playConfettiBurst() {
        ParallelTransition all = new ParallelTransition();
        if (confettiLayer == null) {
            return all;
        }
        confettiLayer.getChildren().clear();
        double centerX = 75.0;
        double centerY = 75.0;
        int particleCount = 12;

        for (int i = 0; i < particleCount; i++) {
            double angle = (2.0 * Math.PI * i) / particleCount;
            double distance = (i % 2 == 0) ? 62.0 : 50.0;
            Circle dot = new Circle(i % 2 == 0 ? 4.0 : 3.0);
            dot.setFill(Color.web(CONFETTI_COLORS[i % CONFETTI_COLORS.length]));
            dot.setLayoutX(centerX);
            dot.setLayoutY(centerY);
            dot.setOpacity(0.95);
            confettiLayer.getChildren().add(dot);

            TranslateTransition move = new TranslateTransition(Duration.millis(560), dot);
            move.setByX(Math.cos(angle) * distance);
            move.setByY(Math.sin(angle) * distance);
            move.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition shrink = new ScaleTransition(Duration.millis(560), dot);
            shrink.setFromX(0.4);
            shrink.setFromY(0.4);
            shrink.setToX(1.1);
            shrink.setToY(1.1);

            FadeTransition fade = new FadeTransition(Duration.millis(560), dot);
            fade.setFromValue(0.95);
            fade.setToValue(0.0);

            ParallelTransition particle = new ParallelTransition(move, shrink, fade);
            particle.setDelay(Duration.millis(60));
            all.getChildren().add(particle);
        }
        return all;
    }

    private void closeOverlayAndHighlight(int savedExamId) {
        editingExam = null;
        closeOverlayWithCallback(() -> {
            highlightedExamId = savedExamId;
            loadExams();
            Platform.runLater(() -> exams.stream()
                    .filter(exam -> exam.getExamId() == savedExamId)
                    .findFirst()
                    .ifPresent(target -> {
                        examsTable.scrollTo(target);
                        examsTable.getSelectionModel().select(target);
                        examsTable.refresh();
                    }));
        });
    }

    private void openOverlay() {
        if (drawerOverlay == null) {
            return;
        }
        overlayOpen = true;
        drawerOverlay.setVisible(true);
        drawerOverlay.setManaged(true);
        drawerBackdrop.setOpacity(0.0);
        drawerCard.setOpacity(0.0);
        drawerCard.setTranslateX(72.0);
        drawerCard.setScaleX(0.95);
        drawerCard.setScaleY(0.95);

        FadeTransition backdropFade = new FadeTransition(Duration.millis(230), drawerBackdrop);
        backdropFade.setToValue(1.0);
        backdropFade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), drawerCard);
        slideIn.setToX(0.0);
        slideIn.setInterpolator(SPRING_OUT);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(300), drawerCard);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);
        scaleIn.setInterpolator(SPRING_OUT);

        FadeTransition cardFade = new FadeTransition(Duration.millis(210), drawerCard);
        cardFade.setToValue(1.0);
        cardFade.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(backdropFade, slideIn, scaleIn, cardFade).play();
    }

    @FXML
    private void closeOverlay() {
        closeOverlayWithCallback(null);
    }

    private void closeOverlayWithCallback(Runnable onClosed) {
        if (drawerOverlay == null || !overlayOpen) {
            if (onClosed != null) {
                onClosed.run();
            }
            return;
        }
        overlayOpen = false;

        FadeTransition backdropOut = new FadeTransition(Duration.millis(180), drawerBackdrop);
        backdropOut.setToValue(0.0);

        TranslateTransition slideOut = new TranslateTransition(Duration.millis(200), drawerCard);
        slideOut.setToX(52.0);
        slideOut.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(200), drawerCard);
        scaleOut.setToX(0.96);
        scaleOut.setToY(0.96);

        FadeTransition cardOut = new FadeTransition(Duration.millis(180), drawerCard);
        cardOut.setToValue(0.0);

        ParallelTransition exit = new ParallelTransition(backdropOut, slideOut, scaleOut, cardOut);
        exit.setOnFinished(e -> {
            drawerOverlay.setVisible(false);
            drawerOverlay.setManaged(false);
            if (onClosed != null) {
                onClosed.run();
            }
        });
        exit.play();
    }

    private void showDrawerSubview(VBox target) {
        for (VBox view : List.of(examFormView, successStateView, detailsView, deleteConfirmView)) {
            if (view != null) {
                boolean active = view == target;
                view.setVisible(active);
                view.setManaged(active);
            }
        }
    }

    private void resetFormFields() {
        if (candidateComboBox != null) {
            candidateComboBox.setValue(null);
        }
        updateCategoryOptionsForCandidate(null, null);
        if (examTypeComboBox != null) {
            examTypeComboBox.setValue(ExamType.THEORY);
        }
        if (examDatePicker != null) {
            examDatePicker.setValue(LocalDate.now());
        }
        if (examTimeField != null) {
            examTimeField.setText("09:00");
        }
        if (attemptField != null) {
            attemptField.setText("1");
        }
        if (scoreField != null) {
            scoreField.clear();
        }
        selectFormStatus(ExamStatus.SCHEDULED, false);
        if (notesArea != null) {
            notesArea.clear();
        }
        if (notesCountLabel != null) {
            notesCountLabel.setText("0 / " + MAX_NOTES_LENGTH);
        }
        hideValidationError();
    }

    private void updateCategoryOptionsForCandidate(Candidate candidate, Integer preferredCategoryId) {
        if (categoryComboBox == null) {
            return;
        }
        List<ExamDAO.CategoryOption> options = (candidate != null
                && candidateCategories.containsKey(candidate.getCandidateId())
                && !candidateCategories.get(candidate.getCandidateId()).isEmpty())
                ? candidateCategories.get(candidate.getCandidateId())
                : allCategories;

        categoryComboBox.setItems(FXCollections.observableArrayList(options));
        if (options.isEmpty()) {
            categoryComboBox.setValue(null);
            return;
        }
        ExamDAO.CategoryOption selected = options.stream()
                .filter(opt -> preferredCategoryId != null && opt.categoryId() == preferredCategoryId)
                .findFirst()
                .orElse(options.get(0));
        categoryComboBox.setValue(selected);
    }

    private void suggestNextAttemptNumber() {
        if (editingExam != null || attemptField == null) {
            return;
        }
        Candidate candidate = candidateComboBox == null ? null : candidateComboBox.getValue();
        ExamDAO.CategoryOption category = categoryComboBox == null ? null : categoryComboBox.getValue();
        ExamType type = examTypeComboBox == null ? null : examTypeComboBox.getValue();
        if (candidate == null || category == null || type == null) {
            return;
        }
        long existingCount = allExams.stream()
                .filter(e -> e.getCandidateId() == candidate.getCandidateId()
                        && e.getCategoryId() == category.categoryId()
                        && e.getExamType() == type)
                .count();
        attemptField.setText(String.valueOf(existingCount + 1));
    }

    private void showValidationError(String message) {
        if (formValidationLabel == null) {
            return;
        }
        formValidationLabel.setText(message);
        setVisibleAndManaged(formValidationLabel, true);
        formValidationLabel.setOpacity(0.0);

        FadeTransition fade = new FadeTransition(Duration.millis(180), formValidationLabel);
        fade.setToValue(1.0);

        Timeline shake = new Timeline(
                new KeyFrame(Duration.millis(0), new KeyValue(formValidationLabel.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(55), new KeyValue(formValidationLabel.translateXProperty(), -6)),
                new KeyFrame(Duration.millis(110), new KeyValue(formValidationLabel.translateXProperty(), 6)),
                new KeyFrame(Duration.millis(165), new KeyValue(formValidationLabel.translateXProperty(), -4)),
                new KeyFrame(Duration.millis(220), new KeyValue(formValidationLabel.translateXProperty(), 0))
        );
        new ParallelTransition(fade, shake).play();
    }

    private void hideValidationError() {
        if (formValidationLabel != null) {
            setVisibleAndManaged(formValidationLabel, false);
            formValidationLabel.setText("");
        }
    }

    private StackPane createAvatarCircle(Candidate candidate, String fullName) {
        String initials;
        int colorKey;
        if (candidate != null) {
            initials = buildInitials(candidate.getFirstName(), candidate.getLastName());
            colorKey = Math.abs(candidate.getCandidateId()) % 6;
        } else {
            String[] parts = fullName == null ? new String[0] : fullName.trim().split("\\s+");
            String first = parts.length > 0 ? parts[0] : "?";
            String last = parts.length > 1 ? parts[parts.length - 1] : "";
            initials = buildInitials(first, last);
            colorKey = Math.abs(initials.hashCode()) % 6;
        }
        Label initialsLabel = new Label(initials);
        initialsLabel.getStyleClass().add("avatar-text");
        StackPane avatar = new StackPane(initialsLabel);
        avatar.getStyleClass().addAll("avatar-circle", "avatar-grad-" + colorKey);
        return avatar;
    }

    private TableCell<Exam, String> createAlignedTextCell(String styleClass) {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove(styleClass);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                getStyleClass().add(styleClass);
                setText(item);
            }
        };
    }

    private String resolveInstructorName(Exam exam) {
        if (exam == null) {
            return "—";
        }
        if (exam.getInstructorName() != null && !exam.getInstructorName().isBlank()) {
            return exam.getInstructorName();
        }
        Instructor instructor = instructorsById.get(exam.getInstructorId());
        if (instructor == null) {
            return exam.getInstructorId() > 0 ? "Instruktor #" + exam.getInstructorId() : "—";
        }
        return instructor.getFirstName() + " " + instructor.getLastName();
    }

    private String buildInitials(String firstName, String lastName) {
        String f = firstName == null || firstName.isBlank() ? "?" : firstName.trim().substring(0, 1);
        String l = lastName == null || lastName.isBlank() ? "" : lastName.trim().substring(0, 1);
        return (f + l).toUpperCase(BS_LOCALE);
    }

    private void updateCounts() {
        if (paginationInfo != null) {
            paginationInfo.setText("Prikazano " + exams.size() + " od " + allExams.size() + " ispita");
        }
    }

    private void setVisibleAndManaged(Node node, boolean visible) {
        if (node != null) {
            node.setVisible(visible);
            node.setManaged(visible);
        }
    }

    private void toggleFocusClass(Node node, boolean focused) {
        if (node == null) {
            return;
        }
        node.getStyleClass().remove("focused-input");
        if (focused) {
            node.getStyleClass().add("focused-input");
        }
    }
}
