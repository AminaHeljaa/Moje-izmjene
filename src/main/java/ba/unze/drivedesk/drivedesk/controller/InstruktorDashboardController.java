
package ba.unze.drivedesk.drivedesk.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import ba.unze.drivedesk.drivedesk.service.UserSession;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class InstruktorDashboardController {

    @FXML
    private StackPane contentArea;

    @FXML
    private Parent homeContent;

    // Stavke navigacije
    @FXML
    private HBox navHome;

    @FXML
    private HBox navCandidates;

    @FXML
    private HBox navSchedule;

    @FXML
    private HBox navLessons;

    @FXML
    private HBox navExams;

    @FXML
    private HBox navPayments;

    @FXML
    private HBox navDocuments;

    @FXML
    private HBox navSettings;


    // Označavanje trenutno aktivne stranice
    private void setActive(HBox selectedItem) {

        navHome.getStyleClass().remove("active");
        navCandidates.getStyleClass().remove("active");
        navSchedule.getStyleClass().remove("active");
        navLessons.getStyleClass().remove("active");
        navExams.getStyleClass().remove("active");
        navPayments.getStyleClass().remove("active");
        navDocuments.getStyleClass().remove("active");
        navSettings.getStyleClass().remove("active");

        if (!selectedItem.getStyleClass().contains("active")) {
            selectedItem.getStyleClass().add("active");
        }
    }


    @FXML
    private void showHome() {
        setActive(navHome);
        contentArea.getChildren().setAll(homeContent);
    }

    @FXML
    private void showCandidates() {
        setActive(navCandidates);
        loadPage("moji-kandidati.fxml");
    }

    @FXML
    private void showSchedule() {
        setActive(navSchedule);
        loadPage("raspored-casova.fxml");
    }

    @FXML
    private void showLessons() {
        setActive(navLessons);
        loadPage("evidencija-casova.fxml");
    }

    @FXML
    private void showExams() {
        setActive(navExams);
        loadPage("ispiti.fxml");
    }

    @FXML
    private void showPayments() {
        setActive(navPayments);
        loadPage("/ba/unze/drivedesk/drivedesk/uplate.fxml");
    }

    @FXML
    private void showDocuments() {
        setActive(navDocuments);
        loadPage("dokumentacija.fxml");
    }

    @FXML
    private void showSettings() {
        setActive(navSettings);
        loadPage("postavke.fxml");
    }


    // Učitavanje odabrane stranice
    private void loadPage(String fileName) {

        try {
            String path = fileName.startsWith("/")
                    ? fileName
                    : "/ba/unze/drivedesk/drivedesk/instruktor/pages/" + fileName;

            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent page = loader.load();

            contentArea.getChildren().setAll(page);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleLogout() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/ba/unze/drivedesk/drivedesk/login.fxml"
                    )
            );

            Parent loginRoot = loader.load();

            Stage stage = (Stage) contentArea.getScene().getWindow();

            UserSession.clear();

            stage.setTitle("DriveDesk - Prijava");
            stage.setScene(new Scene(loginRoot));
            stage.show();

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }
}
