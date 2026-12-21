package ba.unze.drivedesk.drivedesk.controller;

import javafx.animation.ScaleTransition;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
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

    @FXML private HBox dashboardStatsRow;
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
        configureDashboardStatHover();
    }

    private void configureDashboardStatHover() {
        if (dashboardStatsRow == null) return;
        for (Node card : dashboardStatsRow.getChildren()) {
            ScaleTransition scale = new ScaleTransition(Duration.millis(170), card);
            scale.setInterpolator(Interpolator.EASE_OUT);
            card.setOnMouseEntered(event -> {
                card.setViewOrder(-1);
                scale.stop();
                scale.setOnFinished(null);
                scale.setToX(1.035);
                scale.setToY(1.035);
                scale.play();
            });
            card.setOnMouseExited(event -> {
                scale.stop();
                scale.setToX(1);
                scale.setToY(1);
                scale.setOnFinished(finished -> card.setViewOrder(0));
                scale.play();
            });
        }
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

    private static void decoratePageHeader(Node node) {
        if (node instanceof StackPane header
                && (header.getStyleClass().contains("candidate-hero")
                || header.getStyleClass().contains("lesson-hero")
                || header.getStyleClass().contains("hero-banner"))) {
            addHeaderDecoration(header);
            return;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                decoratePageHeader(child);
            }
        }
    }

    private static void addHeaderDecoration(StackPane header) {
        Pane decoration = new Pane();
        decoration.setMouseTransparent(true);
        decoration.setMinSize(0, 0);
        decoration.setPrefSize(0, 0);
        decoration.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Circle ambient = new Circle(135, Color.rgb(129, 140, 248, 0.16));
        ambient.layoutXProperty().bind(decoration.widthProperty().multiply(0.23));
        ambient.setLayoutY(34);

        Circle light = new Circle(95, Color.rgb(255, 255, 255, 0.06));
        light.layoutXProperty().bind(decoration.widthProperty().multiply(0.78));
        light.setLayoutY(-10);
        Circle violet = new Circle(58, Color.rgb(124, 58, 237, 0.24));
        violet.layoutXProperty().bind(decoration.widthProperty().multiply(0.91));
        violet.setLayoutY(72);
        Circle blue = new Circle(42, Color.rgb(56, 189, 248, 0.10));
        blue.layoutXProperty().bind(decoration.widthProperty().multiply(0.12));
        blue.setLayoutY(88);
        decoration.getChildren().addAll(ambient, light, violet, blue);

        Rectangle clip = new Rectangle();
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        clip.widthProperty().bind(decoration.widthProperty());
        clip.heightProperty().bind(decoration.heightProperty());
        decoration.setClip(clip);
        header.getChildren().add(0, decoration);

        Timeline motion = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(ambient.translateXProperty(), -20.0, Interpolator.EASE_BOTH),
                        new KeyValue(ambient.opacityProperty(), 0.45, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(4.5),
                        new KeyValue(ambient.translateXProperty(), 360.0, Interpolator.EASE_BOTH),
                        new KeyValue(ambient.opacityProperty(), 0.85, Interpolator.EASE_BOTH)));
        motion.setAutoReverse(true);
        motion.setCycleCount(Animation.INDEFINITE);
        header.sceneProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                motion.stop();
            } else {
                motion.play();
            }
        });
        if (header.getScene() != null) {
            motion.play();
        }
    }

    private void loadPageIntoContentArea(String pageName, Node navItem) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/ba/unze/drivedesk/drivedesk/" + pageName + ".fxml"));
            Node page = loader.load();
            if (List.of("kandidati", "instruktori", "casovi", "uplate", "ispiti").contains(pageName)) {
                decoratePageHeader(page);
            }
            if (page instanceof javafx.scene.layout.Region region) {
                region.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                VBox.setVgrow(region, Priority.ALWAYS);
            }
            contentArea.setPadding("kandidati".equals(pageName) || "instruktori".equals(pageName)
                    || "casovi".equals(pageName)
                    || "uplate".equals(pageName) || "ispiti".equals(pageName)
                    || "statistika".equals(pageName)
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
