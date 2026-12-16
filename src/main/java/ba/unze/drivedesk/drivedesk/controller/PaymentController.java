package ba.unze.drivedesk.drivedesk.controller;

import ba.unze.drivedesk.drivedesk.dao.CandidateDAO;
import ba.unze.drivedesk.drivedesk.dao.DAOException;
import ba.unze.drivedesk.drivedesk.dao.InstructorDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLCandidateDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLInstructorDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLPaymentDAO;
import ba.unze.drivedesk.drivedesk.dao.PaymentDAO;
import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.Instructor;
import ba.unze.drivedesk.drivedesk.model.Payment;
import ba.unze.drivedesk.drivedesk.model.TrainingStatus;
import ba.unze.drivedesk.drivedesk.model.User;
import ba.unze.drivedesk.drivedesk.service.UserSession;
import ba.unze.drivedesk.drivedesk.validation.PaymentValidator;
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
import javafx.beans.property.SimpleDoubleProperty;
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
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class PaymentController {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
    private static final DateTimeFormatter DATE_ONLY_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy.");
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM");
    private static final Locale BS_LOCALE = Locale.forLanguageTag("bs-BA");
    private static final int MAX_DESCRIPTION_LENGTH = 240;
    private static final Interpolator SPRING_OUT = Interpolator.SPLINE(0.16, 1.0, 0.30, 1.0);
    private static final String[] CONFETTI_COLORS = {
            "#10B981", "#34D399", "#6366F1", "#8B5CF6", "#F59E0B", "#06B6D4"
    };

    private enum PaymentStatus {
        PAID("● Uplaćeno", "Uplaćeno", "status-paid"),
        PENDING("● Na čekanju", "Na čekanju", "status-pending"),
        OVERDUE("● Kasni", "Kasni", "status-overdue");

        final String badgeText;
        final String filterLabel;
        final String styleClass;

        PaymentStatus(String badgeText, String filterLabel, String styleClass) {
            this.badgeText = badgeText;
            this.filterLabel = filterLabel;
            this.styleClass = styleClass;
        }
    }

    private enum PaymentMethod {
        CASH("Gotovina", "[Gotovina]", "method-pill-cash"),
        BANK("Žiralno", "[Žiralno]", "method-pill-bank"),
        CARD("Kartica", "[Kartica]", "method-pill-card");

        final String label;
        final String tag;
        final String pillClass;

        PaymentMethod(String label, String tag, String pillClass) {
            this.label = label;
            this.tag = tag;
            this.pillClass = pillClass;
        }

        static PaymentMethod fromDescription(String rawDescription) {
            if (rawDescription == null) {
                return CASH;
            }
            String trimmed = rawDescription.trim();
            for (PaymentMethod method : values()) {
                if (trimmed.startsWith(method.tag)) {
                    return method;
                }
            }
            return CASH;
        }

        static String stripTag(String rawDescription) {
            if (rawDescription == null) {
                return "";
            }
            String trimmed = rawDescription.trim();
            for (PaymentMethod method : values()) {
                if (trimmed.startsWith(method.tag)) {
                    return trimmed.substring(method.tag.length()).trim();
                }
            }
            return trimmed;
        }
    }

    private record InstructorOption(Integer instructorId, String displayName) {
        @Override
        public String toString() {
            return displayName;
        }
    }

    private final PaymentDAO paymentDAO = new MySQLPaymentDAO();
    private final CandidateDAO candidateDAO = new MySQLCandidateDAO();
    private final InstructorDAO instructorDAO = new MySQLInstructorDAO();

    private final ObservableList<Payment> payments = FXCollections.observableArrayList();
    private List<Payment> allPayments = List.of();
    private List<Candidate> accessibleCandidates = List.of();
    private Map<Integer, Candidate> candidatesById = Map.of();
    private Map<Integer, Instructor> instructorsById = Map.of();
    private Map<Integer, BigDecimal> paidByCandidate = Map.of();
    private Map<Integer, LocalDateTime> lastPaymentDateByCandidate = Map.of();

    private final Map<Label, Timeline> activeCounters = new HashMap<>();
    private final Map<Integer, VBox> candidateCarouselCards = new HashMap<>();
    private PaymentMethod selectedMethod = PaymentMethod.CASH;
    private Payment editingPayment;
    private Payment pendingDeletePayment;
    private Payment activeReceiptPayment;
    private Integer highlightedPaymentId;
    private Integer selectedInstructorCandidateId;
    private boolean updatingAmountField;
    private boolean overlayOpen;
    private boolean initialLoadComplete;

    // Header & Layout Containers
    @FXML private VBox mainPageContent;
    @FXML private StackPane heroBannerCard;
    @FXML private Label pageTitleLabel;
    @FXML private Label roleChipLabel;
    @FXML private Label pageSubtitleLabel;
    @FXML private Button newPaymentButton;

    // KPI Cards
    @FXML private StackPane kpiTotalCard;
    @FXML private StackPane kpiPendingCard;
    @FXML private StackPane kpiMonthCard;
    @FXML private Label totalAmountLabel;
    @FXML private Label paymentsCountLabel;
    @FXML private Label pendingAmountLabel;
    @FXML private Label pendingDescriptionLabel;
    @FXML private Label monthAmountLabel;
    @FXML private Label monthDescriptionLabel;

    // Instruktor Progress Section (Horizontal Carousel)
    @FXML private VBox instructorProgressSection;
    @FXML private Label instructorProgressSubtitle;
    @FXML private Label instructorCollectionPill;
    @FXML private Button resetCandidateFilterButton;
    @FXML private Button carouselPrevButton;
    @FXML private Button carouselNextButton;
    @FXML private ScrollPane candidateProgressScroll;
    @FXML private HBox candidateProgressList;

    // Filters & Table Containers
    @FXML private HBox filterCard;
    @FXML private HBox searchInputBox;
    @FXML private TextField searchField;
    @FXML private VBox instructorFilterBox;
    @FXML private ComboBox<InstructorOption> instructorFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private DatePicker dateFromFilter;
    @FXML private DatePicker dateToFilter;

    @FXML private VBox tableCard;
    @FXML private Label tableHintLabel;
    @FXML private Label paginationInfo;
    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Payment> candidateColumn;
    @FXML private TableColumn<Payment, String> instructorColumn;
    @FXML private TableColumn<Payment, PaymentMethod> methodColumn;
    @FXML private TableColumn<Payment, PaymentStatus> statusColumn;
    @FXML private TableColumn<Payment, String> dateColumn;
    @FXML private TableColumn<Payment, String> amountColumn;
    @FXML private TableColumn<Payment, String> descriptionColumn;
    @FXML private TableColumn<Payment, Void> actionsColumn;

    // Animated Slide-Over Drawer / Overlay
    @FXML private StackPane drawerOverlay;
    @FXML private Region drawerBackdrop;
    @FXML private StackPane drawerCard;

    // Drawer subviews
    @FXML private VBox paymentFormView;
    @FXML private Label drawerTitleLabel;
    @FXML private Label drawerSubtitleLabel;
    @FXML private ComboBox<Candidate> candidateComboBox;
    @FXML private HBox candidateBalanceBox;
    @FXML private Label candidateBalanceHint;
    @FXML private Button fillRemainingButton;
    @FXML private HBox amountInputBox;
    @FXML private TextField amountField;
    @FXML private Label formattedAmountPreview;
    @FXML private VBox methodCashCard;
    @FXML private VBox methodBankCard;
    @FXML private VBox methodCardCard;
    @FXML private DatePicker paymentDatePicker;
    @FXML private TextArea descriptionArea;
    @FXML private Label descriptionCountLabel;
    @FXML private Label formValidationLabel;
    @FXML private Button savePaymentButton;

    // Success State + Burst Ring + Confetti
    @FXML private VBox successStateView;
    @FXML private Pane confettiLayer;
    @FXML private Circle successBurstRing;
    @FXML private Circle successBurstRingOuter;
    @FXML private StackPane successBadgeContainer;
    @FXML private Circle successCircle;
    @FXML private SVGPath successCheckmark;
    @FXML private Label successTitleLabel;
    @FXML private Label successDetailLabel;

    // Receipt / Details View
    @FXML private VBox receiptView;
    @FXML private Label receiptNumberLabel;
    @FXML private Label receiptStatusPill;
    @FXML private Label receiptMethodPill;
    @FXML private Label receiptAmountLabel;
    @FXML private Label receiptDateLabel;
    @FXML private Label receiptCandidateLabel;
    @FXML private Label receiptJmbgLabel;
    @FXML private Label receiptInstructorLabel;
    @FXML private Label receiptDescriptionLabel;
    @FXML private Label receiptProgressPercentLabel;
    @FXML private ProgressBar receiptProgressBar;
    @FXML private Label receiptProgressSummaryLabel;
    @FXML private Button receiptEditButton;

    // Delete Confirm View
    @FXML private VBox deleteConfirmView;
    @FXML private Label deleteSummaryLabel;

    @FXML
    private void initialize() {
        applyRoundedClip(heroBannerCard, 28);
        applyRoundedClip(kpiTotalCard, 28);
        applyRoundedClip(kpiPendingCard, 28);
        applyRoundedClip(kpiMonthCard, 28);

        configureKpiCardAnimations();
        configureFilterControls();
        configureTable();
        configureFormControls();
        applyRolePresentation();
        loadPayments();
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

    private Set<Integer> instructorCandidateIds() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return Set.of();
        }
        Optional<Instructor> instructor = instructorDAO.findByUserId(user.getUserId());
        if (instructor.isEmpty()) {
            return Set.of();
        }
        int instructorId = instructor.get().getInstructorId();
        return candidatesById.values().stream()
                .filter(candidate -> candidate.getInstructorId() == instructorId)
                .map(Candidate::getCandidateId)
                .collect(Collectors.toSet());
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
                    ? "Finansijski pregled svih transakcija, naplate školarina i statusa kandidata"
                    : "Pregled uplata i napretka školarine za Vaše dodijeljene kandidate");
        }
        setVisibleAndManaged(instructorFilterBox, admin);
        setVisibleAndManaged(instructorProgressSection, !admin);
        if (instructorColumn != null) {
            instructorColumn.setVisible(admin);
        }
        if (receiptEditButton != null) {
            setVisibleAndManaged(receiptEditButton, admin);
        }
        if (newPaymentButton != null) {
            setVisibleAndManaged(newPaymentButton, admin);
        }
        if (tableHintLabel != null) {
            tableHintLabel.setText(admin
                    ? "Kliknite Detalji za račun, Uredi za izmjenu ili Obriši za uklanjanje transakcije"
                    : "Kliknite Detalji za pregled računa i stanja školarine kandidata");
        }
    }

    private void playStaggeredEntrance() {
        List<Node> nodes = new ArrayList<>();
        if (heroBannerCard != null) nodes.add(heroBannerCard);
        if (kpiTotalCard != null) nodes.add(kpiTotalCard);
        if (kpiPendingCard != null) nodes.add(kpiPendingCard);
        if (kpiMonthCard != null) nodes.add(kpiMonthCard);
        if (instructorProgressSection != null && instructorProgressSection.isVisible()) {
            nodes.add(instructorProgressSection);
        }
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
        attachKpiHover(kpiTotalCard, "kpi-card-emerald-hover");
        attachKpiHover(kpiPendingCard, "kpi-card-amber-hover");
        attachKpiHover(kpiMonthCard, "kpi-card-indigo-hover");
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
        scale.setToX(hovered ? 1.018 : 1.0);
        scale.setToY(hovered ? 1.018 : 1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(lift, scale).play();
    }

    private void animateCurrencyCounter(Label label, BigDecimal targetAmount) {
        if (label == null) {
            return;
        }
        Timeline previous = activeCounters.remove(label);
        if (previous != null) {
            previous.stop();
        }
        BigDecimal safeTarget = targetAmount == null ? BigDecimal.ZERO : targetAmount;
        if (safeTarget.compareTo(BigDecimal.ZERO) <= 0) {
            label.setText(formatMoney(BigDecimal.ZERO));
            return;
        }

        DoubleProperty animatedValue = new SimpleDoubleProperty(0.0);
        animatedValue.addListener((obs, oldVal, newVal) -> {
            BigDecimal current = BigDecimal.valueOf(newVal.doubleValue())
                    .setScale(2, RoundingMode.HALF_UP);
            label.setText(formatMoney(current));
        });

        Timeline counterTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(animatedValue, 0.0)),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(animatedValue, safeTarget.doubleValue(), Interpolator.EASE_OUT))
        );
        counterTimeline.setOnFinished(event -> label.setText(formatMoney(safeTarget)));
        activeCounters.put(label, counterTimeline);
        counterTimeline.play();
    }

    private void configureFilterControls() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
            searchField.focusedProperty().addListener((obs, oldVal, focused) ->
                    toggleFocusClass(searchInputBox, focused));
        }
        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList(
                    "Svi statusi",
                    PaymentStatus.PAID.filterLabel,
                    PaymentStatus.PENDING.filterLabel,
                    PaymentStatus.OVERDUE.filterLabel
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

    private void configureTable() {
        if (paymentsTable == null) {
            return;
        }

        paymentsTable.setRowFactory(table -> new TableRow<>() {
            private boolean pulseRunning;

            @Override
            protected void updateItem(Payment item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("row-pulse");
                if (empty || item == null) {
                    return;
                }
                if (highlightedPaymentId != null
                        && item.getPaymentId() == highlightedPaymentId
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
                        highlightedPaymentId = null;
                        pulseRunning = false;
                    });
                    seq.play();
                }
            }
        });

        candidateColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue()));
        candidateColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Payment payment, boolean empty) {
                super.updateItem(payment, empty);
                if (empty || payment == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Candidate candidate = candidatesById.get(payment.getCandidateId());
                String name = payment.getCandidateName() != null
                        ? payment.getCandidateName() : "Nepoznat kandidat";

                StackPane avatar = createAvatarCircle(candidate, name, false);

                Label nameLabel = new Label(name);
                nameLabel.getStyleClass().add("table-candidate-name");
                String meta = candidate != null && candidate.getJmbg() != null
                        ? "JMBG " + candidate.getJmbg() : "Kandidat #" + payment.getCandidateId();
                Label metaLabel = new Label(meta);
                metaLabel.getStyleClass().add("table-candidate-meta");
                VBox textBox = new VBox(1, nameLabel, metaLabel);
                textBox.setAlignment(Pos.CENTER_LEFT);

                HBox cellBox = new HBox(10, avatar, textBox);
                cellBox.setAlignment(Pos.CENTER_LEFT);
                setGraphic(cellBox);
                setText(null);
            }
        });

        instructorColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(resolveInstructorName(cell.getValue().getCandidateId())));

        methodColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(PaymentMethod.fromDescription(cell.getValue().getDescription())));
        methodColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(PaymentMethod method, boolean empty) {
                super.updateItem(method, empty);
                if (empty || method == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label pill = new Label(method.label);
                pill.getStyleClass().addAll("method-pill", method.pillClass);
                setGraphic(pill);
                setText(null);
            }
        });

        statusColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(resolveCandidateStatus(cell.getValue().getCandidateId())));
        statusColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(PaymentStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(status.badgeText);
                badge.getStyleClass().addAll("status-pill", status.styleClass);
                setGraphic(badge);
                setText(null);
            }
        });

        dateColumn.getStyleClass().add("numeric-header");
        dateColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPaymentDate() == null
                        ? "—" : DATE_TIME_FORMAT.format(cell.getValue().getPaymentDate())));
        dateColumn.setCellFactory(col -> createAlignedTextCell("numeric-cell"));

        amountColumn.getStyleClass().add("numeric-header");
        amountColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(formatMoney(cell.getValue().getAmount())));
        amountColumn.setCellFactory(col -> createAlignedTextCell("amount-cell"));

        descriptionColumn.setCellValueFactory(cell -> {
            String clean = PaymentMethod.stripTag(cell.getValue().getDescription());
            return new SimpleStringProperty(clean.isEmpty() ? "—" : clean);
        });

        actionsColumn.setCellFactory(column -> new TableCell<>() {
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
                    Payment payment = getRowPayment();
                    if (payment != null) {
                        openReceiptDrawer(payment);
                    }
                });
                editButton.setOnAction(event -> {
                    Payment payment = getRowPayment();
                    if (payment != null) {
                        openEditPaymentDrawer(payment);
                    }
                });
                deleteButton.setOnAction(event -> {
                    Payment payment = getRowPayment();
                    if (payment != null) {
                        openDeleteConfirmation(payment);
                    }
                });
            }

            private Payment getRowPayment() {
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

        paymentsTable.setItems(payments);
    }

    private StackPane createAvatarCircle(Candidate candidate, String fullName, boolean large) {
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
        if (large) {
            avatar.getStyleClass().add("avatar-circle-lg");
        }
        return avatar;
    }

    private TableCell<Payment, String> createAlignedTextCell(String styleClass) {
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
            candidateComboBox.valueProperty().addListener((obs, oldVal, selected) ->
                    updateCandidateBalanceHint(selected));
        }

        if (amountField != null) {
            amountField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (updatingAmountField) {
                    return;
                }
                String sanitized = sanitizeCurrencyInput(newVal);
                if (!Objects.equals(sanitized, newVal)) {
                    updatingAmountField = true;
                    amountField.setText(sanitized);
                    amountField.positionCaret(sanitized.length());
                    updatingAmountField = false;
                }
                updateAmountPreview(sanitized);
            });
            amountField.focusedProperty().addListener((obs, oldVal, focused) -> {
                toggleFocusClass(amountInputBox, focused);
                if (!focused) {
                    formatAmountOnBlur();
                }
            });
        }

        if (descriptionArea != null) {
            descriptionArea.textProperty().addListener((obs, oldVal, newVal) -> {
                String text = newVal == null ? "" : newVal;
                if (text.length() > MAX_DESCRIPTION_LENGTH) {
                    String clipped = text.substring(0, MAX_DESCRIPTION_LENGTH);
                    descriptionArea.setText(clipped);
                    text = clipped;
                }
                if (descriptionCountLabel != null) {
                    descriptionCountLabel.setText(text.length() + " / " + MAX_DESCRIPTION_LENGTH);
                }
            });
        }

        if (paymentDatePicker != null) {
            paymentDatePicker.setValue(LocalDate.now());
        }
    }

    private void loadPayments() {
        try {
            List<Candidate> allCandidates = candidateDAO.findAll();
            candidatesById = allCandidates.stream()
                    .collect(Collectors.toMap(Candidate::getCandidateId, c -> c, (a, b) -> a));

            List<Instructor> allInstructors = instructorDAO.findAll();
            instructorsById = allInstructors.stream()
                    .collect(Collectors.toMap(Instructor::getInstructorId, i -> i, (a, b) -> a));

            List<Payment> loaded = paymentDAO.findAll();

            Map<Integer, BigDecimal> paidMap = new HashMap<>();
            Map<Integer, LocalDateTime> lastDateMap = new HashMap<>();
            for (Payment p : loaded) {
                BigDecimal amount = p.getAmount() == null ? BigDecimal.ZERO : p.getAmount();
                paidMap.merge(p.getCandidateId(), amount, BigDecimal::add);
                if (p.getPaymentDate() != null) {
                    lastDateMap.merge(p.getCandidateId(), p.getPaymentDate(),
                            (existing, incoming) -> incoming.isAfter(existing) ? incoming : existing);
                }
            }
            paidByCandidate = Map.copyOf(paidMap);
            lastPaymentDateByCandidate = Map.copyOf(lastDateMap);

            if (isAdmin()) {
                accessibleCandidates = List.copyOf(allCandidates);
                allPayments = List.copyOf(loaded);
                populateInstructorFilter(allInstructors);
            } else {
                Set<Integer> allowedIds = instructorCandidateIds();
                accessibleCandidates = allCandidates.stream()
                        .filter(c -> allowedIds.contains(c.getCandidateId()))
                        .toList();
                allPayments = loaded.stream()
                        .filter(p -> allowedIds.contains(p.getCandidateId()))
                        .toList();
            }

            if (candidateComboBox != null) {
                candidateComboBox.setItems(FXCollections.observableArrayList(accessibleCandidates));
            }

            renderInstructorProgressCards();
            applyFilters();
        } catch (DAOException e) {
            allPayments = List.of();
            accessibleCandidates = List.of();
            payments.clear();
            updateStatistics(List.of(), List.of());
            renderInstructorProgressCards();
            updateCounts();
            showInlineBannerError("Uplate nisu učitane: " + e.getMessage());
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
                .forEach(instructor -> options.add(new InstructorOption(
                        instructor.getInstructorId(),
                        instructor.getFirstName() + " " + instructor.getLastName()
                )));

        instructorFilter.setItems(FXCollections.observableArrayList(options));
        InstructorOption restore = options.stream()
                .filter(opt -> Objects.equals(opt.instructorId(), selectedId))
                .findFirst()
                .orElse(options.get(0));
        instructorFilter.setValue(restore);
    }

    private void updateStatistics(List<Payment> scopedPayments, List<Candidate> scopedCandidates) {
        BigDecimal totalPaid = scopedPayments.stream()
                .map(Payment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String currentMonth = LocalDate.now().format(MONTH_FORMAT);
        List<Payment> monthPayments = scopedPayments.stream()
                .filter(p -> p.getPaymentDate() != null
                        && p.getPaymentDate().toLocalDate().format(MONTH_FORMAT).equals(currentMonth))
                .toList();
        BigDecimal thisMonth = monthPayments.stream()
                .map(Payment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPending = BigDecimal.ZERO;
        int candidatesWithBalance = 0;
        int overdueCandidates = 0;
        for (Candidate candidate : scopedCandidates) {
            BigDecimal remaining = resolveRemainingAmount(candidate);
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                totalPending = totalPending.add(remaining);
                candidatesWithBalance++;
                if (resolveCandidateStatus(candidate.getCandidateId()) == PaymentStatus.OVERDUE) {
                    overdueCandidates++;
                }
            }
        }

        animateCurrencyCounter(totalAmountLabel, totalPaid);
        animateCurrencyCounter(pendingAmountLabel, totalPending);
        animateCurrencyCounter(monthAmountLabel, thisMonth);

        if (paymentsCountLabel != null) {
            paymentsCountLabel.setText(scopedPayments.size() + " evidentiranih uplata");
        }
        if (pendingDescriptionLabel != null) {
            String desc = candidatesWithBalance == 0
                    ? "Sve školarine su u potpunosti izmirene"
                    : candidatesWithBalance + " kandidata sa preostalim dugom"
                    + (overdueCandidates > 0 ? " (" + overdueCandidates + " kasni)" : "");
            pendingDescriptionLabel.setText(desc);
        }
        if (monthDescriptionLabel != null) {
            monthDescriptionLabel.setText(monthPayments.size() + " transakcija u tekućem mjesecu");
        }
    }

    private void renderInstructorProgressCards() {
        if (candidateProgressList == null || isAdmin()) {
            return;
        }
        candidateProgressList.getChildren().clear();
        candidateCarouselCards.clear();

        if (selectedInstructorCandidateId != null && accessibleCandidates.stream()
                .noneMatch(c -> c.getCandidateId() == selectedInstructorCandidateId)) {
            selectedInstructorCandidateId = null;
        }

        if (accessibleCandidates.isEmpty()) {
            Label empty = new Label("Trenutno nemate dodijeljenih kandidata.");
            empty.getStyleClass().add("empty-description");
            candidateProgressList.getChildren().add(empty);
            if (instructorCollectionPill != null) {
                instructorCollectionPill.setText("Naplata: 0%");
            }
            updateCarouselSelectionVisuals();
            return;
        }

        BigDecimal totalExpected = BigDecimal.ZERO;
        BigDecimal totalCollected = BigDecimal.ZERO;

        for (int idx = 0; idx < accessibleCandidates.size(); idx++) {
            Candidate candidate = accessibleCandidates.get(idx);
            BigDecimal totalPrice = safeAmount(candidate.getTotalPrice());
            BigDecimal paid = paidByCandidate.getOrDefault(candidate.getCandidateId(), BigDecimal.ZERO);
            BigDecimal remaining = resolveRemainingAmount(candidate);
            totalExpected = totalExpected.add(totalPrice);
            totalCollected = totalCollected.add(
                    paid.min(totalPrice.compareTo(BigDecimal.ZERO) > 0 ? totalPrice : paid));

            double progress = totalPrice.compareTo(BigDecimal.ZERO) > 0
                    ? Math.min(1.0, paid.divide(totalPrice, 4, RoundingMode.HALF_UP).doubleValue())
                    : (paid.compareTo(BigDecimal.ZERO) > 0 ? 1.0 : 0.0);
            PaymentStatus status = resolveCandidateStatus(candidate.getCandidateId());

            VBox card = new VBox(8);
            card.setPrefWidth(260);
            card.setMinWidth(260);
            card.setMaxWidth(260);
            card.getStyleClass().add("candidate-carousel-card");

            // Top row: avatar + name + compact status badge
            HBox topRow = new HBox(9);
            topRow.setAlignment(Pos.CENTER_LEFT);
            StackPane avatar = createAvatarCircle(
                    candidate,
                    candidate.getFirstName() + " " + candidate.getLastName(),
                    false
            );

            VBox nameBox = new VBox(2);
            HBox.setHgrow(nameBox, Priority.ALWAYS);
            Label nameLabel = new Label(candidate.getFirstName() + " " + candidate.getLastName());
            nameLabel.getStyleClass().add("candidate-progress-name");
            nameLabel.setMaxWidth(122);

            Label statusBadge = new Label(status.badgeText);
            statusBadge.getStyleClass().addAll("status-pill", "status-pill-compact", status.styleClass);
            nameBox.getChildren().add(nameLabel);

            topRow.getChildren().addAll(avatar, nameBox, statusBadge);

            // Middle row: paid / total + remaining pill
            HBox midRow = new HBox(6);
            midRow.setAlignment(Pos.CENTER_LEFT);
            Label numbersLabel = new Label(formatCompactMoney(paid) + " / " + formatCompactMoney(totalPrice) + " KM");
            numbersLabel.getStyleClass().add("candidate-progress-numbers");
            Region midSpacer = new Region();
            HBox.setHgrow(midSpacer, Priority.ALWAYS);

            Label remainingPill = new Label(remaining.compareTo(BigDecimal.ZERO) > 0
                    ? "Ostalo " + formatCompactMoney(remaining) + " KM"
                    : "Izmireno");
            remainingPill.getStyleClass().add("remaining-mini-pill");
            if (status == PaymentStatus.PAID) {
                remainingPill.getStyleClass().add("remaining-mini-pill-paid");
            } else if (status == PaymentStatus.OVERDUE) {
                remainingPill.getStyleClass().add("remaining-mini-pill-overdue");
            }
            midRow.getChildren().addAll(numbersLabel, midSpacer, remainingPill);

            // Bottom row: gradient ProgressBar
            ProgressBar bar = new ProgressBar(progress);
            bar.setMaxWidth(Double.MAX_VALUE);
            applyProgressBarStyle(bar, status, progress);

            card.getChildren().addAll(topRow, midRow, bar);

            int candidateId = candidate.getCandidateId();
            card.setOnMouseClicked(event -> toggleInstructorCandidateFilter(candidateId));
            card.setOnMouseEntered(event -> animateCarouselCardHover(card, true));
            card.setOnMouseExited(event -> animateCarouselCardHover(card, false));

            candidateCarouselCards.put(candidateId, card);
            candidateProgressList.getChildren().add(card);

            if (!initialLoadComplete) {
                card.setOpacity(0.0);
                card.setTranslateY(10.0);
                FadeTransition fade = new FadeTransition(Duration.millis(240), card);
                fade.setToValue(1.0);
                TranslateTransition slide = new TranslateTransition(Duration.millis(240), card);
                slide.setToY(0.0);
                ParallelTransition pt = new ParallelTransition(fade, slide);
                pt.setDelay(Duration.millis(180 + idx * 50L));
                pt.play();
            }
        }

        int overallPct = totalExpected.compareTo(BigDecimal.ZERO) > 0
                ? (int) Math.round(totalCollected.divide(totalExpected, 4, RoundingMode.HALF_UP).doubleValue() * 100)
                : 0;
        if (instructorCollectionPill != null) {
            instructorCollectionPill.setText("Naplata: " + overallPct + "%");
        }
        if (instructorProgressSubtitle != null) {
            instructorProgressSubtitle.setText(accessibleCandidates.size()
                    + " kandidata • Kliknite karticu za filtriranje ("
                    + formatMoney(totalCollected) + " / " + formatMoney(totalExpected) + ")");
        }
        updateCarouselSelectionVisuals();
    }

    private void animateCarouselCardHover(VBox card, boolean hovered) {
        TranslateTransition lift = new TranslateTransition(Duration.millis(140), card);
        lift.setToY(hovered ? -3.0 : 0.0);
        lift.setInterpolator(Interpolator.EASE_OUT);
        lift.play();
    }

    private void toggleInstructorCandidateFilter(int candidateId) {
        if (isAdmin()) {
            return;
        }
        selectedInstructorCandidateId = Objects.equals(selectedInstructorCandidateId, candidateId)
                ? null : candidateId;
        updateCarouselSelectionVisuals();
        applyFilters();
    }

    @FXML
    private void resetCandidateCarouselFilter() {
        selectedInstructorCandidateId = null;
        updateCarouselSelectionVisuals();
        applyFilters();
    }

    private void updateCarouselSelectionVisuals() {
        for (Map.Entry<Integer, VBox> entry : candidateCarouselCards.entrySet()) {
            VBox card = entry.getValue();
            card.getStyleClass().remove("candidate-carousel-card-active");
            if (Objects.equals(selectedInstructorCandidateId, entry.getKey())) {
                card.getStyleClass().add("candidate-carousel-card-active");
            }
        }
        if (resetCandidateFilterButton != null) {
            resetCandidateFilterButton.getStyleClass().remove("reset-candidate-pill-active");
            if (selectedInstructorCandidateId == null) {
                resetCandidateFilterButton.setText("Svi kandidati");
                resetCandidateFilterButton.getStyleClass().add("reset-candidate-pill-active");
            } else {
                resetCandidateFilterButton.setText("Svi kandidati ✕");
            }
        }
    }

    @FXML
    private void scrollCarouselLeft() {
        animateCarouselScroll(-1.0);
    }

    @FXML
    private void scrollCarouselRight() {
        animateCarouselScroll(1.0);
    }

    private void animateCarouselScroll(double direction) {
        if (candidateProgressScroll == null || candidateProgressList == null) {
            return;
        }
        double contentWidth = candidateProgressList.getWidth();
        double viewportWidth = candidateProgressScroll.getViewportBounds().getWidth();
        double scrollable = contentWidth - viewportWidth;
        if (scrollable <= 1.0) {
            return;
        }
        double stepFraction = Math.min(1.0, 272.0 / scrollable);
        double target = Math.max(0.0, Math.min(1.0,
                candidateProgressScroll.getHvalue() + direction * stepFraction));
        Timeline scrollTimeline = new Timeline(
                new KeyFrame(Duration.millis(260),
                        new KeyValue(candidateProgressScroll.hvalueProperty(), target, Interpolator.EASE_OUT))
        );
        scrollTimeline.play();
    }

    private String formatCompactMoney(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.stripTrailingZeros().scale() <= 0) {
            return String.format(BS_LOCALE, "%,.0f", scaled);
        }
        return String.format(BS_LOCALE, "%,.2f", scaled);
    }

    private void applyProgressBarStyle(ProgressBar bar, PaymentStatus status, double progress) {
        if (bar == null) {
            return;
        }
        bar.getStyleClass().removeAll(
                "tuition-progress",
                "tuition-progress-near",
                "tuition-progress-complete",
                "tuition-progress-overdue"
        );
        bar.getStyleClass().add("tuition-progress");
        if (status == PaymentStatus.PAID || progress >= 1.0) {
            bar.getStyleClass().add("tuition-progress-complete");
        } else if (status == PaymentStatus.OVERDUE) {
            bar.getStyleClass().add("tuition-progress-overdue");
        } else if (progress >= 0.70) {
            bar.getStyleClass().add("tuition-progress-near");
        }
    }

    @FXML
    private void applyFilters() {
        String query = searchField == null || searchField.getText() == null
                ? "" : searchField.getText().trim().toLowerCase(BS_LOCALE);
        LocalDate from = dateFromFilter == null ? null : dateFromFilter.getValue();
        LocalDate to = dateToFilter == null ? null : dateToFilter.getValue();
        InstructorOption selectedInstructor = instructorFilter == null ? null : instructorFilter.getValue();
        Integer filterInstructorId = selectedInstructor == null ? null : selectedInstructor.instructorId();
        String selectedStatusLabel = statusFilter == null ? null : statusFilter.getValue();

        List<Payment> filtered = allPayments.stream()
                .filter(payment -> {
                    if (query.isEmpty()) {
                        return true;
                    }
                    Candidate candidate = candidatesById.get(payment.getCandidateId());
                    String jmbg = candidate == null ? "" : candidate.getJmbg();
                    return containsIgnoreCase(payment.getCandidateName(), query)
                            || containsIgnoreCase(payment.getDescription(), query)
                            || containsIgnoreCase(jmbg, query);
                })
                .filter(payment -> {
                    if (isAdmin() || selectedInstructorCandidateId == null) {
                        return true;
                    }
                    return payment.getCandidateId() == selectedInstructorCandidateId;
                })
                .filter(payment -> {
                    if (!isAdmin() || filterInstructorId == null) {
                        return true;
                    }
                    Candidate candidate = candidatesById.get(payment.getCandidateId());
                    return candidate != null && candidate.getInstructorId() == filterInstructorId;
                })
                .filter(payment -> {
                    if (selectedStatusLabel == null || "Svi statusi".equals(selectedStatusLabel)) {
                        return true;
                    }
                    PaymentStatus status = resolveCandidateStatus(payment.getCandidateId());
                    return status.filterLabel.equals(selectedStatusLabel);
                })
                .filter(payment -> from == null || (payment.getPaymentDate() != null
                        && !payment.getPaymentDate().toLocalDate().isBefore(from)))
                .filter(payment -> to == null || (payment.getPaymentDate() != null
                        && !payment.getPaymentDate().toLocalDate().isAfter(to)))
                .toList();

        boolean hasActiveFilters = !query.isEmpty()
                || from != null
                || to != null
                || (!isAdmin() && selectedInstructorCandidateId != null)
                || (isAdmin() && filterInstructorId != null)
                || (selectedStatusLabel != null && !"Svi statusi".equals(selectedStatusLabel));

        List<Candidate> scopedCandidates = hasActiveFilters
                ? accessibleCandidates.stream()
                .filter(c -> isAdmin() || selectedInstructorCandidateId == null
                        || c.getCandidateId() == selectedInstructorCandidateId)
                .filter(c -> !isAdmin() || filterInstructorId == null || c.getInstructorId() == filterInstructorId)
                .filter(c -> query.isEmpty()
                        || containsIgnoreCase(c.getFirstName() + " " + c.getLastName(), query)
                        || containsIgnoreCase(c.getJmbg(), query)
                        || filtered.stream().anyMatch(p -> p.getCandidateId() == c.getCandidateId()))
                .filter(c -> selectedStatusLabel == null || "Svi statusi".equals(selectedStatusLabel)
                        || resolveCandidateStatus(c.getCandidateId()).filterLabel.equals(selectedStatusLabel))
                .toList()
                : accessibleCandidates;

        payments.setAll(filtered);
        updateStatistics(filtered, scopedCandidates);
        updateCounts();

        if (initialLoadComplete && paymentsTable != null) {
            FadeTransition tableRefresh = new FadeTransition(Duration.millis(200), paymentsTable);
            tableRefresh.setFromValue(0.72);
            tableRefresh.setToValue(1.0);
            tableRefresh.setInterpolator(Interpolator.EASE_OUT);
            tableRefresh.play();
        }
    }

    @FXML
    private void clearFilters() {
        selectedInstructorCandidateId = null;
        updateCarouselSelectionVisuals();
        if (searchField != null) {
            searchField.clear();
        }
        if (instructorFilter != null && !instructorFilter.getItems().isEmpty()) {
            instructorFilter.getSelectionModel().selectFirst();
        }
        if (statusFilter != null && !statusFilter.getItems().isEmpty()) {
            statusFilter.getSelectionModel().selectFirst();
        }
        if (dateFromFilter != null) {
            dateFromFilter.setValue(null);
        }
        if (dateToFilter != null) {
            dateToFilter.setValue(null);
        }
        applyFilters();
    }

    @FXML
    private void showNewPaymentDialog() {
        if (!isAdmin()) {
            return;
        }
        openNewPaymentForCandidate(null);
    }

    private void openNewPaymentForCandidate(Candidate preselectedCandidate) {
        if (!isAdmin()) {
            return;
        }
        if (accessibleCandidates.isEmpty()) {
            showInlineBannerError("Nema dostupnih kandidata za evidentiranje uplate.");
            return;
        }
        editingPayment = null;
        if (drawerTitleLabel != null) {
            drawerTitleLabel.setText("Nova uplata");
        }
        if (drawerSubtitleLabel != null) {
            drawerSubtitleLabel.setText("Evidentirajte novu transakciju u sistem");
        }
        if (savePaymentButton != null) {
            savePaymentButton.setText("Sačuvaj uplatu");
        }
        resetFormFields(preselectedCandidate);
        showDrawerSubview(paymentFormView);
        openOverlay();
    }

    private void openEditPaymentDrawer(Payment payment) {
        if (!isAdmin() || payment == null) {
            return;
        }
        editingPayment = payment;
        if (drawerTitleLabel != null) {
            drawerTitleLabel.setText("Uredi uplatu");
        }
        if (drawerSubtitleLabel != null) {
            drawerSubtitleLabel.setText("Izmjena postojeće transakcije #UPL-"
                    + String.format("%05d", payment.getPaymentId()));
        }
        if (savePaymentButton != null) {
            savePaymentButton.setText("Sačuvaj izmjene");
        }

        Candidate matched = candidatesById.get(payment.getCandidateId());
        candidateComboBox.setValue(matched);
        updateCandidateBalanceHint(matched);

        updatingAmountField = true;
        String formatted = payment.getAmount() == null ? ""
                : payment.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
        amountField.setText(formatted);
        updatingAmountField = false;
        updateAmountPreview(formatted);

        PaymentMethod method = PaymentMethod.fromDescription(payment.getDescription());
        selectPaymentMethod(method, false);

        paymentDatePicker.setValue(payment.getPaymentDate() != null
                ? payment.getPaymentDate().toLocalDate() : LocalDate.now());
        descriptionArea.setText(PaymentMethod.stripTag(payment.getDescription()));
        hideValidationError();

        showDrawerSubview(paymentFormView);
        openOverlay();
    }

    private void openReceiptDrawer(Payment payment) {
        if (payment == null) {
            return;
        }
        activeReceiptPayment = payment;
        Candidate candidate = candidatesById.get(payment.getCandidateId());
        PaymentStatus status = resolveCandidateStatus(payment.getCandidateId());
        PaymentMethod method = PaymentMethod.fromDescription(payment.getDescription());

        receiptNumberLabel.setText("#UPL-" + String.format("%05d", payment.getPaymentId()));

        receiptStatusPill.getStyleClass().removeAll(
                PaymentStatus.PAID.styleClass,
                PaymentStatus.PENDING.styleClass,
                PaymentStatus.OVERDUE.styleClass
        );
        receiptStatusPill.setText(status.badgeText);
        receiptStatusPill.getStyleClass().add(status.styleClass);

        receiptMethodPill.getStyleClass().removeAll(
                PaymentMethod.CASH.pillClass,
                PaymentMethod.BANK.pillClass,
                PaymentMethod.CARD.pillClass
        );
        receiptMethodPill.setText(method.label);
        receiptMethodPill.getStyleClass().add(method.pillClass);

        receiptAmountLabel.setText(formatMoney(payment.getAmount()));
        receiptDateLabel.setText(payment.getPaymentDate() != null
                ? DATE_TIME_FORMAT.format(payment.getPaymentDate()) : "—");

        receiptCandidateLabel.setText(payment.getCandidateName() != null
                ? payment.getCandidateName() : "—");
        receiptJmbgLabel.setText(candidate != null && candidate.getJmbg() != null
                ? candidate.getJmbg() : "—");
        receiptInstructorLabel.setText(resolveInstructorName(payment.getCandidateId()));

        String cleanDesc = PaymentMethod.stripTag(payment.getDescription());
        receiptDescriptionLabel.setText(cleanDesc.isEmpty() ? "Nema dodatnog opisa" : cleanDesc);

        BigDecimal totalPrice = candidate == null ? BigDecimal.ZERO : safeAmount(candidate.getTotalPrice());
        BigDecimal paid = paidByCandidate.getOrDefault(payment.getCandidateId(), BigDecimal.ZERO);
        BigDecimal remaining = candidate == null ? BigDecimal.ZERO : resolveRemainingAmount(candidate);
        double progress = totalPrice.compareTo(BigDecimal.ZERO) > 0
                ? Math.min(1.0, paid.divide(totalPrice, 4, RoundingMode.HALF_UP).doubleValue())
                : (paid.compareTo(BigDecimal.ZERO) > 0 ? 1.0 : 0.0);
        int pct = (int) Math.round(progress * 100);

        receiptProgressPercentLabel.setText(pct + "%");
        receiptProgressBar.setProgress(progress);
        applyProgressBarStyle(receiptProgressBar, status, progress);
        receiptProgressSummaryLabel.setText("Uplaćeno " + formatMoney(paid)
                + " od " + formatMoney(totalPrice)
                + (remaining.compareTo(BigDecimal.ZERO) > 0
                ? " • Preostalo " + formatMoney(remaining) : " • Izmireno"));

        showDrawerSubview(receiptView);
        openOverlay();
    }

    @FXML
    private void editFromReceipt() {
        if (activeReceiptPayment != null && isAdmin()) {
            openEditPaymentDrawer(activeReceiptPayment);
        }
    }

    private void openDeleteConfirmation(Payment payment) {
        if (!isAdmin() || payment == null) {
            return;
        }
        pendingDeletePayment = payment;
        deleteSummaryLabel.setText(payment.getCandidateName() + "\n"
                + formatMoney(payment.getAmount()) + " • "
                + (payment.getPaymentDate() != null
                ? DATE_ONLY_FORMAT.format(payment.getPaymentDate()) : ""));
        showDrawerSubview(deleteConfirmView);
        openOverlay();
    }

    @FXML
    private void confirmDeletePayment() {
        if (!isAdmin() || pendingDeletePayment == null) {
            return;
        }
        try {
            if (paymentDAO.deleteById(pendingDeletePayment.getPaymentId())) {
                pendingDeletePayment = null;
                closeOverlay();
                loadPayments();
            } else {
                closeOverlay();
                showInlineBannerError("Odabrana uplata više ne postoji.");
            }
        } catch (DAOException | IllegalArgumentException e) {
            closeOverlay();
            showInlineBannerError("Uplata nije obrisana: " + e.getMessage());
        }
    }

    @FXML
    private void selectCashMethod() {
        selectPaymentMethod(PaymentMethod.CASH, true);
    }

    @FXML
    private void selectBankMethod() {
        selectPaymentMethod(PaymentMethod.BANK, true);
    }

    @FXML
    private void selectCardMethod() {
        selectPaymentMethod(PaymentMethod.CARD, true);
    }

    private void selectPaymentMethod(PaymentMethod method, boolean animate) {
        selectedMethod = method;
        updateMethodCardStyle(methodCashCard, method == PaymentMethod.CASH);
        updateMethodCardStyle(methodBankCard, method == PaymentMethod.BANK);
        updateMethodCardStyle(methodCardCard, method == PaymentMethod.CARD);

        if (animate) {
            VBox activeCard = switch (method) {
                case CASH -> methodCashCard;
                case BANK -> methodBankCard;
                case CARD -> methodCardCard;
            };
            if (activeCard != null) {
                ScaleTransition bounceUp = new ScaleTransition(Duration.millis(110), activeCard);
                bounceUp.setFromX(0.95);
                bounceUp.setFromY(0.95);
                bounceUp.setToX(1.05);
                bounceUp.setToY(1.05);
                bounceUp.setInterpolator(Interpolator.EASE_OUT);

                ScaleTransition settle = new ScaleTransition(Duration.millis(120), activeCard);
                settle.setToX(1.0);
                settle.setToY(1.0);
                settle.setInterpolator(Interpolator.EASE_OUT);

                new SequentialTransition(bounceUp, settle).play();
            }
        }
    }

    private void updateMethodCardStyle(VBox card, boolean active) {
        if (card == null) {
            return;
        }
        card.getStyleClass().remove("method-card-active");
        if (active) {
            card.getStyleClass().add("method-card-active");
        }
    }

    @FXML
    private void fillRemainingAmount() {
        Candidate selected = candidateComboBox.getValue();
        if (selected == null) {
            return;
        }
        BigDecimal remaining = resolveRemainingAmount(selected);
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        String formatted = remaining.setScale(2, RoundingMode.HALF_UP)
                .toPlainString().replace('.', ',');
        updatingAmountField = true;
        amountField.setText(formatted);
        updatingAmountField = false;
        updateAmountPreview(formatted);

        ScaleTransition pop = new ScaleTransition(Duration.millis(150), amountInputBox);
        pop.setFromX(0.97);
        pop.setFromY(0.97);
        pop.setToX(1.0);
        pop.setToY(1.0);
        pop.play();
    }

    @FXML
    private void handleSavePayment() {
        if (!isAdmin()) {
            return;
        }
        Candidate candidate = candidateComboBox.getValue();

        String rawAmount = amountField.getText();
        LocalDate date = paymentDatePicker.getValue();
        String userDesc = descriptionArea.getText() == null ? "" : descriptionArea.getText().trim();
        String encodedDesc = userDesc.isEmpty()
                ? selectedMethod.tag
                : selectedMethod.tag + " " + userDesc;

        String validationError = PaymentValidator.validatePayment(
                candidate, rawAmount, date, encodedDesc);
        if (validationError != null) {
            showValidationError(validationError);
            return;
        }

        Payment newPayment = new Payment();
        newPayment.setCandidateId(candidate.getCandidateId());
        newPayment.setCandidateName(candidate.getFirstName() + " " + candidate.getLastName());
        newPayment.setAmount(PaymentValidator.parseAmount(rawAmount));
        LocalDateTime paymentDateTime = (editingPayment != null && editingPayment.getPaymentDate() != null
                && editingPayment.getPaymentDate().toLocalDate().equals(date))
                ? editingPayment.getPaymentDate()
                : date.atTime(LocalDateTime.now().toLocalTime().withSecond(0).withNano(0));
        newPayment.setPaymentDate(paymentDateTime);
        newPayment.setDescription(encodedDesc);

        try {
            int savedId;
            boolean wasEdit = editingPayment != null;
            if (wasEdit) {
                if (!isAdmin()) {
                    return;
                }
                int oldId = editingPayment.getPaymentId();
                savedId = paymentDAO.insert(newPayment);
                if (!paymentDAO.deleteById(oldId)) {
                    paymentDAO.deleteById(savedId);
                    showValidationError("Izmjena nije uspjela jer originalna uplata više ne postoji.");
                    return;
                }
            } else {
                savedId = paymentDAO.insert(newPayment);
            }

            playSuccessConfirmationAnimation(newPayment, wasEdit, savedId);
        } catch (DAOException | IllegalArgumentException e) {
            showValidationError("Uplata nije sačuvana: " + e.getMessage());
        }
    }

    private void playSuccessConfirmationAnimation(Payment savedPayment, boolean wasEdit, int savedId) {
        successTitleLabel.setText(wasEdit
                ? "Uplata uspješno ažurirana!"
                : "Uplata uspješno evidentirana!");
        successDetailLabel.setText(formatMoney(savedPayment.getAmount()) + " • "
                + savedPayment.getCandidateName() + " (" + selectedMethod.label + ")");

        showDrawerSubview(successStateView);

        successCheckmark.getStrokeDashArray().setAll(120.0);
        successCheckmark.setStrokeDashOffset(120.0);
        successBadgeContainer.setScaleX(0.5);
        successBadgeContainer.setScaleY(0.5);
        successTitleLabel.setOpacity(0.0);
        successDetailLabel.setOpacity(0.0);

        // Reset burst rings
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

    private void closeOverlayAndHighlight(int savedPaymentId) {
        editingPayment = null;
        closeOverlayWithCallback(() -> {
            highlightedPaymentId = savedPaymentId;
            loadPayments();
            Platform.runLater(() -> {
                payments.stream()
                        .filter(p -> p.getPaymentId() == savedPaymentId)
                        .findFirst()
                        .ifPresent(target -> {
                            paymentsTable.scrollTo(target);
                            paymentsTable.getSelectionModel().select(target);
                            paymentsTable.refresh();
                        });
            });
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
        for (VBox view : List.of(paymentFormView, successStateView, receiptView, deleteConfirmView)) {
            if (view != null) {
                boolean active = view == target;
                view.setVisible(active);
                view.setManaged(active);
            }
        }
    }

    private void resetFormFields(Candidate preselectedCandidate) {
        if (candidateComboBox != null) {
            candidateComboBox.setValue(preselectedCandidate);
            updateCandidateBalanceHint(preselectedCandidate);
        }
        if (amountField != null) {
            updatingAmountField = true;
            amountField.clear();
            updatingAmountField = false;
            updateAmountPreview("");
        }
        selectPaymentMethod(PaymentMethod.CASH, false);
        if (paymentDatePicker != null) {
            paymentDatePicker.setValue(LocalDate.now());
        }
        if (descriptionArea != null) {
            descriptionArea.clear();
        }
        if (descriptionCountLabel != null) {
            descriptionCountLabel.setText("0 / " + MAX_DESCRIPTION_LENGTH);
        }
        hideValidationError();
    }

    private void updateCandidateBalanceHint(Candidate candidate) {
        if (candidateBalanceBox == null) {
            return;
        }
        if (candidate == null) {
            setVisibleAndManaged(candidateBalanceBox, false);
            return;
        }
        BigDecimal totalPrice = safeAmount(candidate.getTotalPrice());
        BigDecimal remaining = resolveRemainingAmount(candidate);
        candidateBalanceHint.setText("Školarina: " + formatMoney(totalPrice)
                + " • Preostalo: " + formatMoney(remaining));
        setVisibleAndManaged(fillRemainingButton, remaining.compareTo(BigDecimal.ZERO) > 0);
        setVisibleAndManaged(candidateBalanceBox, true);
    }

    private String sanitizeCurrencyInput(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean hasSeparator = false;
        int decimals = 0;
        int integers = 0;
        for (char ch : input.toCharArray()) {
            if (Character.isDigit(ch)) {
                if (hasSeparator) {
                    if (decimals < 2) {
                        sb.append(ch);
                        decimals++;
                    }
                } else if (integers < 8) {
                    sb.append(ch);
                    integers++;
                }
            } else if ((ch == ',' || ch == '.') && !hasSeparator) {
                if (sb.isEmpty()) {
                    sb.append('0');
                    integers = 1;
                }
                sb.append(',');
                hasSeparator = true;
            }
        }
        return sb.toString();
    }

    private void updateAmountPreview(String raw) {
        if (formattedAmountPreview == null) {
            return;
        }
        if (raw == null || raw.isBlank()) {
            formattedAmountPreview.setText("0,00 KM");
            return;
        }
        try {
            BigDecimal parsed = PaymentValidator.parseAmount(raw);
            formattedAmountPreview.setText(formatMoney(parsed));
        } catch (NumberFormatException | ArithmeticException e) {
            formattedAmountPreview.setText("Neispravan iznos");
        }
    }

    private void formatAmountOnBlur() {
        String text = amountField.getText();
        if (text == null || text.isBlank()) {
            return;
        }
        try {
            BigDecimal parsed = PaymentValidator.parseAmount(text);
            updatingAmountField = true;
            amountField.setText(parsed.setScale(2, RoundingMode.HALF_UP)
                    .toPlainString().replace('.', ','));
            updatingAmountField = false;
            updateAmountPreview(amountField.getText());
        } catch (NumberFormatException | ArithmeticException ignored) {
            // Ostavi korisnikov unos kako bi validacija prikazala jasnu poruku
        }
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

    private void showInlineBannerError(String message) {
        if (paginationInfo != null) {
            paginationInfo.setText(message);
        }
    }

    private PaymentStatus resolveCandidateStatus(int candidateId) {
        Candidate candidate = candidatesById.get(candidateId);
        if (candidate == null) {
            return PaymentStatus.PAID;
        }
        BigDecimal totalPrice = safeAmount(candidate.getTotalPrice());
        BigDecimal paid = paidByCandidate.getOrDefault(candidateId, BigDecimal.ZERO);

        if (totalPrice.compareTo(BigDecimal.ZERO) > 0 && paid.compareTo(totalPrice) >= 0) {
            return PaymentStatus.PAID;
        }
        if (totalPrice.compareTo(BigDecimal.ZERO) == 0 && paid.compareTo(BigDecimal.ZERO) > 0) {
            return PaymentStatus.PAID;
        }

        LocalDateTime lastDate = lastPaymentDateByCandidate.get(candidateId);
        LocalDate referenceDate = lastDate != null
                ? lastDate.toLocalDate()
                : (candidate.getCreatedAt() != null ? candidate.getCreatedAt().toLocalDate() : null);
        if (candidate.getTrainingStatus() == TrainingStatus.DROPPED
                || (referenceDate != null && referenceDate.isBefore(LocalDate.now().minusDays(30)))) {
            return PaymentStatus.OVERDUE;
        }
        return PaymentStatus.PENDING;
    }

    private BigDecimal resolveRemainingAmount(Candidate candidate) {
        if (candidate == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalPrice = safeAmount(candidate.getTotalPrice());
        BigDecimal paid = paidByCandidate.getOrDefault(candidate.getCandidateId(), BigDecimal.ZERO);
        BigDecimal remaining = totalPrice.subtract(paid);
        return remaining.compareTo(BigDecimal.ZERO) > 0 ? remaining : BigDecimal.ZERO;
    }

    private String resolveInstructorName(int candidateId) {
        Candidate candidate = candidatesById.get(candidateId);
        if (candidate == null) {
            return "—";
        }
        Instructor instructor = instructorsById.get(candidate.getInstructorId());
        if (instructor == null) {
            return "Instruktor #" + candidate.getInstructorId();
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
            paginationInfo.setText("Prikazano " + payments.size() + " od " + allPayments.size() + " uplata");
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

    private BigDecimal safeAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(BS_LOCALE).contains(query);
    }

    private String formatMoney(BigDecimal amount) {
        return amount == null ? "0,00 KM" : String.format(BS_LOCALE, "%,.2f KM", amount);
    }
}
