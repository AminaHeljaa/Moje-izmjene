package ba.unze.drivedesk.drivedesk.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class CandidateDialogController {

    private Runnable onClose;

    @FXML private Label dialogTitleLabel;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField jmbgField;
    @FXML private TextField contractNumberField;
    @FXML private DatePicker birthDatePicker;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ComboBox<String> instructorComboBox;
    @FXML private DatePicker enrollmentDatePicker;
    @FXML private TextField priceField;
    @FXML private ComboBox<String> theoryStatusComboBox;
    @FXML private ComboBox<String> drivingStatusComboBox;
    @FXML private ComboBox<String> documentsStatusComboBox;
    @FXML private ComboBox<String> trainingStatusComboBox;
    @FXML private Button dialogSaveButton;
    @FXML private Button dialogCancelButton;

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void prepareNewCandidate() {
        setReadOnly(false);
        if (dialogTitleLabel != null) dialogTitleLabel.setText("Novi kandidat");
        if (dialogSaveButton != null) {
            dialogSaveButton.setVisible(true);
            dialogSaveButton.setManaged(true);
            dialogSaveButton.setText("＋  Sačuvaj kandidata");
        }
        if (dialogCancelButton != null) dialogCancelButton.setText("Odustani");
        firstNameField.clear();
        lastNameField.clear();
        jmbgField.clear();
        contractNumberField.clear();
        birthDatePicker.setValue(null);
        phoneField.clear();
        emailField.clear();
        addressField.clear();
        categoryComboBox.setValue(null);
        instructorComboBox.setValue(null);
        enrollmentDatePicker.setValue(null);
        priceField.clear();
        theoryStatusComboBox.setValue("Nije počela");
        drivingStatusComboBox.setValue("Nije počela");
        documentsStatusComboBox.setValue("Nedostaju dokumenti");
        trainingStatusComboBox.setValue("Aktivan");
    }

    public void prepareDemoEdit() {
        populateDemoCandidate();
        setReadOnly(false);
        dialogTitleLabel.setText("Uredi kandidata");
        dialogSaveButton.setVisible(true);
        dialogSaveButton.setManaged(true);
        dialogSaveButton.setText("Sačuvaj promjene");
        dialogCancelButton.setText("Odustani");
    }

    public void prepareDemoDetails() {
        populateDemoCandidate();
        setReadOnly(true);
        dialogTitleLabel.setText("Detalji kandidata");
        dialogSaveButton.setVisible(false);
        dialogSaveButton.setManaged(false);
        dialogCancelButton.setText("Zatvori");
    }

    private void populateDemoCandidate() {
        dialogTitleLabel.setText("Uredi kandidata");
        firstNameField.setText("Lejla");
        lastNameField.setText("Hadžić");
        jmbgField.setText("0000000000000");
        contractNumberField.setText("UG-2026-001");
        birthDatePicker.setValue(LocalDate.of(2000, 4, 15));
        phoneField.setText("060 000 000");
        emailField.setText("lejla.demo@example.com");
        addressField.setText("Ulica Demo 1, Zenica");
        categoryComboBox.setValue("B");
        instructorComboBox.setValue("Amila Čehajić");
        enrollmentDatePicker.setValue(LocalDate.of(2026, 1, 10));
        priceField.setText("1400");
        theoryStatusComboBox.setValue("Završena");
        drivingStatusComboBox.setValue("U toku");
        documentsStatusComboBox.setValue("Kompletna");
        trainingStatusComboBox.setValue("Aktivan");
    }

    private void setReadOnly(boolean readOnly) {
        firstNameField.setDisable(readOnly);
        lastNameField.setDisable(readOnly);
        jmbgField.setDisable(readOnly);
        contractNumberField.setDisable(readOnly);
        birthDatePicker.setDisable(readOnly);
        phoneField.setDisable(readOnly);
        emailField.setDisable(readOnly);
        addressField.setDisable(readOnly);
        categoryComboBox.setDisable(readOnly);
        instructorComboBox.setDisable(readOnly);
        enrollmentDatePicker.setDisable(readOnly);
        priceField.setDisable(readOnly);
        theoryStatusComboBox.setDisable(readOnly);
        drivingStatusComboBox.setDisable(readOnly);
        documentsStatusComboBox.setDisable(readOnly);
        trainingStatusComboBox.setDisable(readOnly);
    }

    @FXML
    private void closeDialog(ActionEvent event) {
        if (onClose != null) {
            onClose.run();
        }
    }
}
