package ba.unze.drivedesk.drivedesk.controller;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.geometry.Insets;

import java.util.List;

public class CandidatePageController {

    @FXML private VBox pageContent;
    @FXML private StackPane candidateOverlay;
    @FXML private VBox candidateDrawer;
    @FXML private CandidateDialogController candidateDialogController;
    @FXML private VBox candidatesList;
    @FXML private GridPane candidateTableHeader;
    @FXML private VBox emptyState;
    @FXML private Label pageInfoLabel;
    @FXML private Label totalLabel;
    @FXML private Label drivingLabel;
    @FXML private Label theoryLabel;
    @FXML private Label passedLabel;
    @FXML private Label archivedLabel;
    @FXML private StackPane totalStatCard;
    @FXML private StackPane drivingStatCard;
    @FXML private StackPane theoryStatCard;
    @FXML private StackPane passedStatCard;
    @FXML private StackPane archivedStatCard;

    @FXML
    private void initialize() {
        if (candidateDialogController != null) {
            candidateDialogController.setOnClose(this::closeCandidateDialog);
        }
        showDemoCandidate();
        centerTableColumnHeadings();
        addHoverEffect(totalStatCard);
        addHoverEffect(drivingStatCard);
        addHoverEffect(theoryStatCard);
        addHoverEffect(passedStatCard);
        addHoverEffect(archivedStatCard);
        playEntranceAnimation();
    }

    private void centerTableColumnHeadings() {
        if (candidateTableHeader == null) return;
        for (Node node : candidateTableHeader.getChildren()) {
            Integer column = GridPane.getColumnIndex(node);
            if (node instanceof Label label && column != null) {
                label.setMaxWidth(Double.MAX_VALUE);
                GridPane.setHgrow(label, Priority.ALWAYS);
                label.setAlignment(column == 0 ? Pos.CENTER_LEFT : Pos.CENTER);
            }
        }
    }

    private void showDemoCandidate() {
        if (candidatesList == null || emptyState == null) {
            return;
        }
        candidatesList.getChildren().setAll(createDemoCandidateRow());
        setEmptyState(false);
        updateDemoStatistics(true);
        if (pageInfoLabel != null) pageInfoLabel.setText("Prikazano 1 od 1 kandidata");
    }

    private GridPane createDemoCandidateRow() {
        GridPane row = new GridPane();
        row.getStyleClass().add("candidate-table-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setHgap(6);

        double[] widths = {17, 13, 8, 12, 7, 7, 10, 11, 15};
        for (double width : widths) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            column.setMinWidth(0);
            row.getColumnConstraints().add(column);
        }

        HBox identity = new HBox(8);
        identity.setAlignment(Pos.CENTER_LEFT);
        identity.setPadding(new Insets(0, 0, 0, 8));
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("candidate-avatar");
        avatar.getChildren().add(new Label("LH"));
        Label primaryName = new Label("Lejla Hadžić");
        primaryName.getStyleClass().add("candidate-primary-name");
        Label demoCaption = new Label("Demo kandidat");
        demoCaption.getStyleClass().add("candidate-secondary-name");
        VBox name = new VBox(2, primaryName, demoCaption);
        name.getStyleClass().add("candidate-name-cell");
        identity.getChildren().addAll(avatar, name);
        addCell(row, identity, 0, Pos.CENTER_LEFT);

        Label jmbg = new Label("0000000000000");
        Label contractNumber = new Label("UG-2026-001");
        jmbg.setAlignment(Pos.CENTER);
        contractNumber.setAlignment(Pos.CENTER);
        jmbg.setMaxWidth(Double.MAX_VALUE);
        contractNumber.setMaxWidth(Double.MAX_VALUE);
        VBox identifiers = new VBox(2, jmbg, contractNumber);
        identifiers.setAlignment(Pos.CENTER);
        addCell(row, identifiers, 1, Pos.CENTER);
        addCell(row, badge("B", "category-badge"), 2, Pos.CENTER);
        addCell(row, new Label("Amila Čehajić"), 3, Pos.CENTER);
        addCell(row, badge("Završeno", "complete-badge"), 4, Pos.CENTER);
        addCell(row, badge("U toku", "progress-badge"), 5, Pos.CENTER);
        addCell(row, badge("Kompletni", "complete-badge"), 6, Pos.CENTER);
        addCell(row, badge("Aktivan", "status-badge"), 7, Pos.CENTER);

        HBox actions = new HBox(4);
        actions.setAlignment(Pos.CENTER);
        Button details = new Button("Detalji");
        details.getStyleClass().addAll("row-action-button", "details-action");
        details.setOnAction(event -> showDemoDetails());
        Button edit = new Button("Uredi");
        edit.getStyleClass().addAll("row-action-button", "edit-action");
        edit.setOnAction(event -> openEditCandidate());
        Button delete = new Button("Obriši");
        delete.getStyleClass().addAll("row-action-button", "delete-action");
        delete.setOnAction(event -> deleteDemoCandidate());
        actions.getChildren().addAll(details, edit, delete);
        addCell(row, actions, 8, Pos.CENTER);
        return row;
    }

    private void addCell(GridPane row, Node content, int column, Pos alignment) {
        StackPane cell = new StackPane(content);
        cell.setAlignment(alignment);
        cell.getStyleClass().add("candidate-table-cell");
        GridPane.setColumnIndex(cell, column);
        GridPane.setRowIndex(cell, 0);
        GridPane.setHgrow(cell, Priority.ALWAYS);
        row.getChildren().add(cell);
    }

    private Label badge(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private void setEmptyState(boolean empty) {
        if (emptyState == null || candidatesList == null) return;
        emptyState.setVisible(empty);
        emptyState.setManaged(empty);
        if (empty) {
            candidatesList.getChildren().setAll(emptyState);
        } else {
            candidatesList.getChildren().remove(emptyState);
        }
    }

    private void updateDemoStatistics(boolean hasCandidate) {
        String value = hasCandidate ? "1" : "0";
        if (totalLabel != null) totalLabel.setText(value);
        if (drivingLabel != null) drivingLabel.setText(value);
        if (theoryLabel != null) theoryLabel.setText(value);
        if (passedLabel != null) passedLabel.setText("0");
        if (archivedLabel != null) archivedLabel.setText("0");
    }

    private void showDemoDetails() {
        if (candidateDialogController != null) {
            candidateDialogController.prepareDemoDetails();
        }
        showCandidateDialog();
    }

    private void openEditCandidate() {
        if (candidateDialogController != null) {
            candidateDialogController.prepareDemoEdit();
        }
        showCandidateDialog();
    }

    private void showCandidateDialog() {
        if (candidateOverlay == null || candidateDrawer == null) return;
        candidateOverlay.setManaged(true);
        candidateOverlay.setVisible(true);
        candidateOverlay.setOpacity(0);
        candidateDrawer.setTranslateX(36);

        FadeTransition fade = new FadeTransition(Duration.millis(190), candidateOverlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(260), candidateDrawer);
        slide.setFromX(36);
        slide.setToX(0);
        slide.setInterpolator(Interpolator.SPLINE(0.16, 1.0, 0.30, 1.0));
        new ParallelTransition(fade, slide).play();
    }

    private void deleteDemoCandidate() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "", ButtonType.CANCEL, ButtonType.OK);
        confirmation.setTitle("Potvrda brisanja");
        confirmation.setHeaderText(null);
        confirmation.setGraphic(null);
        confirmation.getDialogPane().getStyleClass().add("candidate-delete-dialog");
        confirmation.getDialogPane().getStylesheets().add(
                getClass().getResource("/ba/unze/drivedesk/drivedesk/css/kandidati.css").toExternalForm());
        ButtonType cancelType = new ButtonType("Odustani", ButtonType.CANCEL.getButtonData());
        ButtonType deleteType = new ButtonType("Da, obriši", ButtonType.OK.getButtonData());
        confirmation.getButtonTypes().setAll(cancelType, deleteType);
        Button cancelButton = (Button) confirmation.getDialogPane().lookupButton(cancelType);
        Button deleteButton = (Button) confirmation.getDialogPane().lookupButton(deleteType);
        cancelButton.getStyleClass().add("delete-dialog-cancel");
        deleteButton.getStyleClass().add("delete-dialog-confirm");
        StackPane deleteIcon = new StackPane();
        deleteIcon.getStyleClass().add("delete-dialog-icon");
        javafx.scene.shape.SVGPath trash = new javafx.scene.shape.SVGPath();
        trash.setContent("M3 6h18M8 6V4h8v2m-9 0 1 14h8l1-14M10 10v6m4-6v6");
        trash.getStyleClass().add("delete-dialog-svg");
        deleteIcon.getChildren().add(trash);
        Label question = new Label("Da li ste sigurni da želite obrisati kandidata?");
        question.getStyleClass().add("delete-dialog-question");
        VBox deleteContent = new VBox(12, deleteIcon, question);
        deleteContent.getStyleClass().add("delete-dialog-content");
        confirmation.getDialogPane().setContent(deleteContent);
        confirmation.getDialogPane().setMinWidth(390);
        confirmation.showAndWait().filter(result -> result.getButtonData() == ButtonType.OK.getButtonData()).ifPresent(result -> {
            setEmptyState(true);
            updateDemoStatistics(false);
            if (pageInfoLabel != null) pageInfoLabel.setText("Prikazano 0 od 0 kandidata");
        });
    }

    @FXML
    private void openCandidateDialog() {
        if (candidateOverlay == null || candidateDrawer == null) {
            return;
        }
        if (candidateDialogController != null) candidateDialogController.prepareNewCandidate();
        showCandidateDialog();
    }

    @FXML
    private void closeCandidateDialog() {
        if (candidateOverlay == null || !candidateOverlay.isVisible()) {
            return;
        }
        FadeTransition fade = new FadeTransition(Duration.millis(150), candidateOverlay);
        fade.setFromValue(candidateOverlay.getOpacity());
        fade.setToValue(0);

        TranslateTransition slide = new TranslateTransition(Duration.millis(170), candidateDrawer);
        slide.setToX(36);
        slide.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition close = new ParallelTransition(fade, slide);
        close.setOnFinished(event -> {
            candidateOverlay.setVisible(false);
            candidateOverlay.setManaged(false);
            candidateDrawer.setTranslateX(0);
        });
        close.play();
    }

    private void playEntranceAnimation() {
        if (pageContent == null) {
            return;
        }
        List<Node> children = pageContent.getChildren().stream()
                .filter(node -> node != candidateOverlay)
                .toList();
        for (int i = 0; i < children.size(); i++) {
            Node node = children.get(i);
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
            entrance.setDelay(Duration.millis(i * 55L));
            entrance.play();
        }
    }

    private void addHoverEffect(Node card) {
        if (card == null) {
            return;
        }
        card.setOnMouseEntered(event -> {
            if (!card.getStyleClass().contains("stat-card-hover")) {
                card.getStyleClass().add("stat-card-hover");
            }
            TranslateTransition lift = new TranslateTransition(Duration.millis(150), card);
            lift.setToY(-3);
            lift.setInterpolator(Interpolator.EASE_OUT);
            lift.play();
        });
        card.setOnMouseExited(event -> {
            card.getStyleClass().remove("stat-card-hover");
            TranslateTransition settle = new TranslateTransition(Duration.millis(150), card);
            settle.setToY(0);
            settle.setInterpolator(Interpolator.EASE_OUT);
            settle.play();
        });
    }
}
