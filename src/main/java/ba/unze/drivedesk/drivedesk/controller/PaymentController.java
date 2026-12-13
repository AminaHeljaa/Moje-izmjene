package ba.unze.drivedesk.drivedesk.controller;

import ba.unze.drivedesk.drivedesk.dao.CandidateDAO;
import ba.unze.drivedesk.drivedesk.dao.DAOException;
import ba.unze.drivedesk.drivedesk.dao.MySQLCandidateDAO;
import ba.unze.drivedesk.drivedesk.dao.InstructorDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLInstructorDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLPaymentDAO;
import ba.unze.drivedesk.drivedesk.dao.PaymentDAO;
import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.Instructor;
import ba.unze.drivedesk.drivedesk.model.Payment;
import ba.unze.drivedesk.drivedesk.model.User;
import ba.unze.drivedesk.drivedesk.service.UserSession;
import ba.unze.drivedesk.drivedesk.validation.PaymentValidator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class PaymentController {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM");

    private final PaymentDAO paymentDAO = new MySQLPaymentDAO();
    private final CandidateDAO candidateDAO = new MySQLCandidateDAO();
    private final InstructorDAO instructorDAO = new MySQLInstructorDAO();
    private final ObservableList<Payment> payments = FXCollections.observableArrayList();
    private List<Payment> allPayments = List.of();

    private boolean isAdmin() {
        return UserSession.getCurrentUser() != null
                && "ADMIN".equals(UserSession.getCurrentUser().getRoleName());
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
        return candidateDAO.findAll().stream()
                .filter(candidate -> candidate.getInstructorId() == instructorId)
                .map(Candidate::getCandidateId)
                .collect(Collectors.toSet());
    }

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, String> candidateColumn;
    @FXML private TableColumn<Payment, String> amountColumn;
    @FXML private TableColumn<Payment, String> dateColumn;
    @FXML private TableColumn<Payment, String> descriptionColumn;
    @FXML private TableColumn<Payment, Void> actionsColumn;
    @FXML private TextField searchField;
    @FXML private DatePicker dateFromFilter;
    @FXML private DatePicker dateToFilter;
    @FXML private Label paymentsCountLabel;
    @FXML private Label totalAmountLabel;
    @FXML private Label monthAmountLabel;
    @FXML private Label paginationInfo;
    @FXML private Button newPaymentButton;

    @FXML
    private void initialize() {
        configureTable();
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) ->
                    applyFilters());
        }
        if (dateFromFilter != null) {
            dateFromFilter.setOnAction(event -> applyFilters());
        }
        if (dateToFilter != null) {
            dateToFilter.setOnAction(event -> applyFilters());
        }
        loadPayments();
        applyRoleRestrictions();
    }

    private void applyRoleRestrictions() {
        boolean canManagePayments = isAdmin();
        if (newPaymentButton != null) {
            newPaymentButton.setVisible(canManagePayments);
            newPaymentButton.setManaged(canManagePayments);
        }
        if (actionsColumn != null) {
            actionsColumn.setVisible(canManagePayments);
        }
    }

    private void configureTable() {
        if (paymentsTable == null) {
            return;
        }
        candidateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCandidateName()));
        amountColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(formatMoney(cell.getValue().getAmount())));
        dateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPaymentDate() == null
                        ? "" : DATE_FORMAT.format(cell.getValue().getPaymentDate())));
        descriptionColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDescription() == null
                        ? "" : cell.getValue().getDescription()));
        actionsColumn.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            private final Button deleteButton = new Button("Obriši");

            {
                deleteButton.getStyleClass().add("delete-button");
                deleteButton.setOnAction(event -> {
                    Payment payment = getTableView().getItems().get(getIndex());
                    deletePayment(payment);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
        paymentsTable.setItems(payments);
    }

    private void loadPayments() {
        try {
            List<Payment> loaded = paymentDAO.findAll();
            if (!isAdmin()) {
                Set<Integer> candidateIds = instructorCandidateIds();
                loaded = loaded.stream()
                        .filter(payment -> candidateIds.contains(payment.getCandidateId()))
                        .toList();
            }
            allPayments = List.copyOf(loaded);
            updateStatistics();
            applyFilters();
        } catch (DAOException e) {
            allPayments = List.of();
            payments.clear();
            updateStatistics();
            updateCounts();
            showError("Uplate nisu učitane.", e.getMessage());
        }
    }

    private void updateStatistics() {
        BigDecimal total = allPayments.stream()
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String currentMonth = LocalDate.now().format(MONTH_FORMAT);
        BigDecimal thisMonth = allPayments.stream()
                .filter(payment -> payment.getPaymentDate() != null
                        && payment.getPaymentDate().toLocalDate().format(MONTH_FORMAT)
                        .equals(currentMonth))
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalAmountLabel != null) {
            totalAmountLabel.setText(formatMoney(total));
        }
        if (monthAmountLabel != null) {
            monthAmountLabel.setText(formatMoney(thisMonth));
        }
    }

    @FXML
    private void applyFilters() {
        String query = searchField == null || searchField.getText() == null
                ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        LocalDate from = dateFromFilter == null ? null : dateFromFilter.getValue();
        LocalDate to = dateToFilter == null ? null : dateToFilter.getValue();

        List<Payment> filtered = allPayments.stream()
                .filter(payment -> query.isEmpty()
                        || containsIgnoreCase(payment.getCandidateName(), query)
                        || containsIgnoreCase(payment.getDescription(), query))
                .filter(payment -> from == null || payment.getPaymentDate() != null
                        && !payment.getPaymentDate().toLocalDate().isBefore(from))
                .filter(payment -> to == null || payment.getPaymentDate() != null
                        && !payment.getPaymentDate().toLocalDate().isAfter(to))
                .toList();
        payments.setAll(filtered);
        updateCounts();
    }

    @FXML
    private void clearFilters() {
        if (searchField != null) {
            searchField.clear();
        }
        if (dateFromFilter != null) {
            dateFromFilter.setValue(null);
        }
        if (dateToFilter != null) {
            dateToFilter.setValue(null);
        }
        payments.setAll(allPayments);
        updateCounts();
    }

    @FXML
    private void showNewPaymentDialog() {
        if (!isAdmin()) {
            return;
        }
        final List<Candidate> candidates;
        try {
            candidates = candidateDAO.findAll();
        } catch (DAOException e) {
            showError("Kandidati nisu učitani.", e.getMessage());
            return;
        }
        if (candidates.isEmpty()) {
            showError("Nema kandidata.", "Prije evidentiranja uplate dodajte kandidata.");
            return;
        }

        Dialog<Payment> dialog = new Dialog<>();
        dialog.setTitle("Nova uplata");
        dialog.setHeaderText("Unesite podatke o uplati kandidata");
        Window owner = paymentsTable.getScene() == null
                ? null : paymentsTable.getScene().getWindow();
        if (owner != null) {
            dialog.initOwner(owner);
        }

        ComboBox<Candidate> candidateBox = new ComboBox<>(
                FXCollections.observableArrayList(candidates));
        candidateBox.setMaxWidth(Double.MAX_VALUE);
        candidateBox.setPromptText("Odaberite kandidata");
        candidateBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Candidate candidate) {
                return candidate == null ? "" : candidate.getFirstName() + " "
                        + candidate.getLastName() + " (" + candidate.getJmbg() + ")";
            }

            @Override
            public Candidate fromString(String value) {
                return null;
            }
        });

        TextField amountField = new TextField();
        amountField.setPromptText("npr. 250.00");
        DatePicker paymentDatePicker = new DatePicker(LocalDate.now());
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Opis ili broj rate (opcionalno)");
        descriptionArea.setPrefRowCount(3);
        Label validationLabel = new Label();
        validationLabel.getStyleClass().add("validation-error");
        validationLabel.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(10, 0, 0, 0));
        form.addRow(0, new Label("Kandidat *"), candidateBox);
        form.addRow(1, new Label("Iznos (KM) *"), amountField);
        form.addRow(2, new Label("Datum uplate *"), paymentDatePicker);
        form.addRow(3, new Label("Opis"), descriptionArea);
        form.add(validationLabel, 0, 4, 2, 1);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        saveButton.setText("Sačuvaj uplatu");
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String validationError = PaymentValidator.validatePayment(
                    candidateBox.getValue(), amountField.getText(),
                    paymentDatePicker.getValue(), descriptionArea.getText());
            if (validationError != null) {
                validationLabel.setText(validationError);
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) {
                return null;
            }
            Payment payment = new Payment();
            payment.setCandidateId(candidateBox.getValue().getCandidateId());
            payment.setCandidateName(candidateBox.getValue().getFirstName() + " "
                    + candidateBox.getValue().getLastName());
            payment.setAmount(PaymentValidator.parseAmount(amountField.getText()));
            payment.setPaymentDate(paymentDatePicker.getValue().atStartOfDay());
            String description = descriptionArea.getText().trim();
            payment.setDescription(description.isEmpty() ? null : description);
            return payment;
        });

        Optional<Payment> result = dialog.showAndWait();
        result.ifPresent(this::savePayment);
    }

    private void savePayment(Payment payment) {
        if (!isAdmin()) {
            return;
        }
        try {
            paymentDAO.insert(payment);
            loadPayments();
            showInformation("Uplata je uspješno evidentirana.");
        } catch (DAOException | IllegalArgumentException e) {
            showError("Uplata nije sačuvana.", e.getMessage());
        }
    }

    private void deletePayment(Payment payment) {
        if (!isAdmin()) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Brisanje uplate");
        confirmation.setHeaderText("Obrisati ovu uplatu?");
        confirmation.setContentText(payment.getCandidateName() + " — "
                + formatMoney(payment.getAmount()));
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            if (paymentDAO.deleteById(payment.getPaymentId())) {
                loadPayments();
            } else {
                showError("Uplata nije obrisana.", "Odabrana uplata više ne postoji.");
            }
        } catch (DAOException | IllegalArgumentException e) {
            showError("Uplata nije obrisana.", e.getMessage());
        }
    }

    private void updateCounts() {
        if (paymentsCountLabel != null) {
            paymentsCountLabel.setText(payments.size() + " uplata");
        }
        if (paginationInfo != null) {
            paginationInfo.setText("Prikazano " + payments.size() + " od "
                    + allPayments.size() + " uplata");
        }
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private String formatMoney(BigDecimal amount) {
        return amount == null ? "0,00 KM"
                : String.format(Locale.forLanguageTag("bs-BA"), "%,.2f KM", amount);
    }

    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Greška");
        alert.setHeaderText(header);
        alert.setContentText(message == null ? "" : message);
        alert.show();
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Uspješno");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}
