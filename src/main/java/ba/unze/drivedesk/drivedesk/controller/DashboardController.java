package ba.unze.drivedesk.drivedesk.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ba.unze.drivedesk.drivedesk.service.UserSession;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class DashboardController {

    private static final Insets DEFAULT_CONTENT_PADDING = new Insets(24, 30, 40, 30);

    @FXML private VBox reminderForm;
    @FXML private TextField reminderField;
    @FXML private VBox reminderList;
    @FXML private Label emptyReminders;
    @FXML private VBox contentArea;
    @FXML private HBox statistikaNav;

    private List<Node> homeContent;

    @FXML
    private void initialize() {
        homeContent = new ArrayList<>(contentArea.getChildren());
    }

    @FXML
    private void openPage(MouseEvent event) {
        Node clickedItem = (Node) event.getSource();
        String id = clickedItem.getId();

        if ("pocetnaNav".equals(id)) {
            contentArea.setPadding(DEFAULT_CONTENT_PADDING);
            contentArea.getChildren().setAll(homeContent);
            setActiveNavigation(clickedItem);
            return;
        }

        String pageName = switch (id) {
            case "kandidatiNav" -> "kandidati";
            case "instruktoriNav" -> "instruktori";
            case "casoviNav" -> "casovi";
            case "uplateNav" -> "uplate";
            case "ispitiNav" -> "ispiti";
            case "izvjestajiNav" -> "izvjestaji";
            case "statistikaNav" -> "statistika";
            case "dokumentacijaNav" -> "dokumentacija";
            case "korisniciNav" -> "korisnici";
            case "postavkeNav" -> "postavke";
            default -> null;
        };

        if (pageName == null) return;
        loadPageIntoContentArea(pageName, clickedItem);
    }

    @FXML
    private void openStatisticsFromHome() {
        loadPageIntoContentArea("statistika", statistikaNav);
    }

    private void loadPageIntoContentArea(String pageName, Node navItem) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/ba/unze/drivedesk/drivedesk/" + pageName + ".fxml"));
            Node page = loader.load();
            if (page instanceof javafx.scene.layout.Region region) {
                region.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                VBox.setVgrow(region, Priority.ALWAYS);
            }
            contentArea.setPadding("kandidati".equals(pageName) || "instruktori".equals(pageName)
                    || "casovi".equals(pageName)
                    ? new Insets(18, 28, 18, 28)
                    : DEFAULT_CONTENT_PADDING);
            contentArea.getChildren().setAll(page);
            if (navItem != null) {
                setActiveNavigation(navItem);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveNavigation(Node selected) {
        // Ukloni aktivnu klasu sa svih stavki, pa je dodaj odabranoj.
        for (Node node : selected.getParent().getChildrenUnmodifiable()) {
            node.getStyleClass().remove("active");
        }
        selected.getStyleClass().add("active");
    }

    @FXML
    private void showReminderForm() {
        setVisible(reminderForm, true);
        reminderField.clear();
        reminderField.requestFocus();
    }

    @FXML
    private void cancelReminder() {
        reminderField.clear();
        setVisible(reminderForm, false);
    }

    @FXML
    private void saveReminder() {
        String text = reminderField.getText().trim();
        if (text.isEmpty()) return;
        reminderList.getChildren().add(0, createReminderRow(text));
        updateEmptyState();
        reminderField.clear();
        setVisible(reminderForm, false);
    }

    private HBox createReminderRow(String text) {
        Label label = new Label("•  " + text);
        label.setWrapText(true);
        label.getStyleClass().add("reminder-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button delete = new Button("✕");
        delete.getStyleClass().add("reminder-delete-button");
        HBox row = new HBox(8, label, spacer, delete);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("reminder-row");
        delete.setOnAction(e -> {
            reminderList.getChildren().remove(row);
            updateEmptyState();
        });
        return row;
    }

    private void updateEmptyState() {
        setVisible(emptyReminders, reminderList.getChildren().isEmpty());
    }

    private void setVisible(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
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
