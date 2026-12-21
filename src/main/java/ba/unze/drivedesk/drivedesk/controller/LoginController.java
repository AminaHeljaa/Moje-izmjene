
package ba.unze.drivedesk.drivedesk.controller;

import ba.unze.drivedesk.drivedesk.dao.DAOException;
import ba.unze.drivedesk.drivedesk.dao.MySQLUserDAO;
import ba.unze.drivedesk.drivedesk.model.User;
import ba.unze.drivedesk.drivedesk.service.AuthenticationService;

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

import ba.unze.drivedesk.drivedesk.service.UserSession;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    private final AuthenticationService authenticationService =
            new AuthenticationService(new MySQLUserDAO());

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

    private TextField passwordVisibleField;
    private boolean isPasswordVisible = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        if (bgImageView != null && mainContainer != null) {
            bgImageView.setPreserveRatio(true);
            bgImageView.setSmooth(true);
            bgImageView.fitHeightProperty().bind(
                    mainContainer.heightProperty()
            );
        }

        passwordVisibleField = new TextField();
        passwordVisibleField.getStyleClass().add("text-field-custom");
        passwordVisibleField.setPromptText("••••••••••");

        passwordVisibleField.textProperty().bindBidirectional(
                passwordField.textProperty()
        );

        HBox.setHgrow(passwordVisibleField, Priority.ALWAYS);

        loginButton.setOnAction(event -> handleLogin());

        forgotPasswordLink.setOnAction(
                event -> handleForgotPassword()
        );

        if (passwordField.getParent() instanceof HBox parentBox) {

            parentBox.getChildren().forEach(node -> {

                if (node instanceof SVGPath svg
                        && svg.getStyleClass().contains("eye-icon")) {

                    svg.setOnMouseClicked(
                            event -> togglePasswordVisibility(parentBox)
                    );
                }
            });
        }

        passwordField.setOnAction(event -> handleLogin());

        passwordVisibleField.setOnAction(
                event -> handleLogin()
        );
    }

    private void togglePasswordVisibility(HBox parentBox) {

        int pwIndex = parentBox.getChildren().indexOf(
                isPasswordVisible ? passwordVisibleField : passwordField
        );

        if (pwIndex == -1) {
            return;
        }

        isPasswordVisible = !isPasswordVisible;

        parentBox.getChildren().remove(pwIndex);

        if (isPasswordVisible) {

            parentBox.getChildren().add(
                    pwIndex,
                    passwordVisibleField
            );

            passwordVisibleField.requestFocus();

            passwordVisibleField.positionCaret(
                    passwordVisibleField.getText().length()
            );

        } else {

            parentBox.getChildren().add(
                    pwIndex,
                    passwordField
            );

            passwordField.requestFocus();

            passwordField.positionCaret(
                    passwordField.getText().length()
            );
        }
    }

    @FXML
    private void handleLogin() {

        String username = usernameField.getText() != null
                ? usernameField.getText().trim()
                : "";

        String password = passwordField.getText() != null
                ? passwordField.getText()
                : "";

        if (username.isEmpty() || password.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Nepotpuni podaci",
                    "Molimo unesite korisničko ime i lozinku."
            );

            return;
        }

        try {

            var authenticatedUser =
                    authenticationService.authenticate(username, password);

            if (authenticatedUser.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Neuspješna prijava",
                        "Korisničko ime ili lozinka nisu ispravni, "
                                + "ili je korisnički račun deaktiviran."
                );

                return;
            }

            User user = authenticatedUser.get();

            String role = user.getRoleName();

            if ("ADMIN".equals(role)) {

                boolean opened = openDashboard(
                        "/ba/unze/drivedesk/drivedesk/dashboard.fxml",
                        "DriveDesk - Administratorska kontrolna ploča"
                );

                if (opened) {
                    UserSession.setCurrentUser(user);
                }

            } else if ("EMPLOYEE".equals(role)) {

                boolean opened = openDashboard(
                        "/ba/unze/drivedesk/drivedesk/instruktor/IDashboard.fxml",
                        "DriveDesk - Instruktorska kontrolna ploča"
                );

                if (opened) {
                    UserSession.setCurrentUser(user);
                }

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Nepoznata korisnička uloga",
                        "Korisnički račun nema podržanu ulogu."
                );
            }

        } catch (DAOException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Greška baze podataka",
                    "Prijava trenutno nije moguća. "
                            + "Provjerite vezu s bazom podataka."
            );
        }
    }

    @FXML
    private void handleForgotPassword() {

        showAlert(
                Alert.AlertType.INFORMATION,
                "Zaboravljena lozinka",
                "Za resetovanje lozinke kontaktirajte administratora sistema."
        );
    }

    private boolean openDashboard(String fxmlPath, String title) {

        URL resource = getClass().getResource(fxmlPath);

        if (resource == null) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Greška pri učitavanju",
                    "FXML datoteka nije pronađena: " + fxmlPath
            );

            return false;        }

        try {

            FXMLLoader loader = new FXMLLoader(resource);

            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();

            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();
            return true;
        } catch (IOException | RuntimeException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Greška pri učitavanju",
                    "Nije moguće otvoriti početni ekran: "
                            + e.getMessage()
            );
            return false;
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    @javafx.fxml.FXML
    private void showFeatureNotice() {
        javafx.scene.control.Alert notice = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING);
        notice.setTitle("Potrebna je prijava");
        notice.setHeaderText("Prvo popunite polja za prijavu.");
        notice.setContentText("Prijavite se da biste pristupili odabranoj stranici.");
        notice.showAndWait();
    }
}
