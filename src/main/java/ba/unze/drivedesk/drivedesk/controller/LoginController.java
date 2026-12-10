package ba.unze.drivedesk.drivedesk.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    private HBox mainContainer;

    @FXML
    private StackPane leftPane;

    @FXML
    private ImageView bgImageView;

    @FXML
    private StackPane rightPane;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberMeCheckbox;

    @FXML
    private Hyperlink forgotPasswordLink;

    @FXML
    private Button loginButton;

    // Dodatno polje za prikaz lozinke kada korisnik klikne na ikonu oka
    private TextField passwordVisibleField;
    private boolean isPasswordVisible = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Povezivanje visine lijeve slike sa visinom glavnog kontejnera uz očuvanje omjera
        if (bgImageView != null && mainContainer != null) {
            bgImageView.setPreserveRatio(true);
            bgImageView.setSmooth(true);
            bgImageView.fitHeightProperty().bind(mainContainer.heightProperty());
        }

        // Inicijalizacija pomoćnog TextField-a za prikaz lozinke u čistom tekstu
        passwordVisibleField = new TextField();
        passwordVisibleField.getStyleClass().add("text-field-custom");
        passwordVisibleField.setPromptText("••••••••••");
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        HBox.setHgrow(passwordVisibleField, Priority.ALWAYS);

        // Postavljanje akcija na kontrole
        loginButton.setOnAction(event -> handleLogin());
        forgotPasswordLink.setOnAction(event -> handleForgotPassword());

        // Pronalaženje ikone oka unutar roditeljskog HBox-a od passwordField-a i dodavanje klika
        if (passwordField.getParent() instanceof HBox parentBox) {
            parentBox.getChildren().forEach(node -> {
                if (node instanceof SVGPath svg && svg.getStyleClass().contains("eye-icon")) {
                    svg.setOnMouseClicked(e -> togglePasswordVisibility(parentBox));
                }
            });
        }

        // Prijava pritiskom na Enter u polju za lozinku
        passwordField.setOnAction(event -> handleLogin());
        passwordVisibleField.setOnAction(event -> handleLogin());
    }

    private void togglePasswordVisibility(HBox parentBox) {
        int pwIndex = parentBox.getChildren().indexOf(
                isPasswordVisible ? passwordVisibleField : passwordField
        );
        if (pwIndex == -1) return;

        isPasswordVisible = !isPasswordVisible;
        parentBox.getChildren().remove(pwIndex);

        if (isPasswordVisible) {
            parentBox.getChildren().add(pwIndex, passwordVisibleField);
            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(passwordVisibleField.getText().length());
        } else {
            parentBox.getChildren().add(pwIndex, passwordField);
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Nepotpuni podaci",
                    "Molimo unesite korisničko ime ili e-mail i lozinku.");
            return;
        }

        boolean rememberMe = rememberMeCheckbox.isSelected();

        // TODO: Ovdje spojite vašu servisnu/DAO klasu za autentifikaciju korisnika i uloge (admin / instruktor)
        // Primjer preusmjeravanja nakon uspješne prijave:
        // openDashboard("/ba/unze/drivedesk/drivedesk/dashboard.fxml", "DriveDesk - Kontrolna ploča");
        showAlert(Alert.AlertType.INFORMATION, "Prijava",
                "Korisnik: " + username + "\nZapamti me: " + (rememberMe ? "Da" : "Ne"));
    }

    @FXML
    private void handleForgotPassword() {
        showAlert(Alert.AlertType.INFORMATION, "Zaboravljena lozinka",
                "Za resetovanje lozinke kontaktirajte administratora sistema.");
    }

    private void openDashboard(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Greška pri učitavanju",
                    "Nije moguće otvoriti početni ekran: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}