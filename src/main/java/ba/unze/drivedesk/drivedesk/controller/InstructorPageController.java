package ba.unze.drivedesk.drivedesk.controller;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.util.List;

public class InstructorPageController {
    @FXML private VBox pageContent;
    @FXML private GridPane tableHeader;
    @FXML private VBox instructorsList;
    @FXML private VBox emptyState;
    @FXML private StackPane instructorOverlay;
    @FXML private VBox instructorDrawer;
    @FXML private VBox instructorDialog;
    @FXML private Label dialogTitle;
    @FXML private TextField nameField;
    @FXML private TextField jmbgField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField categoriesField;
    @FXML private TextField vehicleField;
    @FXML private TextField candidatesField;
    @FXML private ComboBox<String> statusField;
    @FXML private Button dialogSaveButton;
    @FXML private Button dialogCancelButton;
    @FXML private Label totalLabel;
    @FXML private Label activeLabel;
    @FXML private Label inactiveLabel;
    @FXML private Label candidatesLabel;
    @FXML private Label lessonsLabel;
    @FXML private Label pageInfoLabel;

    @FXML private void initialize() {
        instructorOverlay.setManaged(false);
        centerHeaders();
        showDemoInstructor();
        playEntranceAnimation();
        nameField.setText("");
        jmbgField.setText("");
        phoneField.setText("");
        emailField.setText("");
        categoriesField.setText("");
        vehicleField.setText("");
        candidatesField.setText("");
    }

    private void playEntranceAnimation() {
        if (pageContent == null) return;
        List<Node> children = pageContent.getChildren().stream().toList();
        for (int index = 0; index < children.size(); index++) {
            Node node = children.get(index);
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
            entrance.setDelay(Duration.millis(index * 55L));
            entrance.play();
        }
    }

    private void centerHeaders() {
        for (Node node : tableHeader.getChildren()) {
            Integer column = GridPane.getColumnIndex(node);
            if (node instanceof Label label && column != null) {
                label.setMaxWidth(Double.MAX_VALUE);
                GridPane.setHgrow(label, Priority.ALWAYS);
                label.setAlignment(column == 0 ? Pos.CENTER_LEFT : Pos.CENTER);
            }
        }
    }

    private void showDemoInstructor() {
        instructorsList.getChildren().setAll(createDemoRow());
        emptyState.setVisible(false);
        emptyState.setManaged(false);
        totalLabel.setText("1");
        activeLabel.setText("1");
        inactiveLabel.setText("0");
        candidatesLabel.setText("5");
        lessonsLabel.setText("24");
        pageInfoLabel.setText("Prikazano 1 od 1 instruktora");
    }

    private GridPane createDemoRow() {
        GridPane row = new GridPane();
        row.getStyleClass().add("instructor-table-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setHgap(7);
        double[] widths = {19, 14, 11, 11, 10, 7, 10, 18};
        for (double width : widths) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            column.setMinWidth(0);
            row.getColumnConstraints().add(column);
        }

        StackPane avatar = new StackPane(new Label("AČ"));
        avatar.getStyleClass().add("instructor-avatar");
        VBox personName = new VBox(2, styledLabel("Amila Čehajić", "candidate-primary-name"),
                styledLabel("Demo instruktorica", "candidate-secondary-name"));
        HBox identity = new HBox(9, avatar, personName);
        identity.setAlignment(Pos.CENTER_LEFT);
        identity.setPadding(new javafx.geometry.Insets(0, 0, 0, 9));
        addCell(row, identity, 0, Pos.CENTER_LEFT);

        VBox contact = new VBox(2, styledLabel("061 234 567", "instructor-cell-label"),
                styledLabel("amila.demo@example.com", "candidate-secondary-name"));
        contact.setAlignment(Pos.CENTER);
        addCell(row, contact, 1, Pos.CENTER);
        addCell(row, chip("B", "category-badge"), 2, Pos.CENTER);
        addCell(row, styledLabel("VW Golf", "instructor-cell-label"), 3, Pos.CENTER);
        addCell(row, styledLabel("5", "instructor-cell-label"), 4, Pos.CENTER);
        addCell(row, styledLabel("24", "instructor-cell-label"), 5, Pos.CENTER);
        addCell(row, chip("Aktivan", "status-badge"), 6, Pos.CENTER);

        HBox actions = new HBox(5);
        actions.setAlignment(Pos.CENTER);
        Button details = action("Detalji", "details-action", this::showDetails);
        Button edit = action("Uredi", "edit-action", this::showEdit);
        Button delete = action("Obriši", "delete-action", this::confirmDelete);
        actions.getChildren().addAll(details, edit, delete);
        addCell(row, actions, 7, Pos.CENTER);
        return row;
    }

    private Label styledLabel(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private Label chip(String text, String style) {
        Label label = styledLabel(text, style);
        return label;
    }

    private Button action(String text, String style, Runnable operation) {
        Button button = new Button(text);
        button.getStyleClass().addAll("row-action-button", style);
        button.setOnAction(event -> operation.run());
        return button;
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

    @FXML private void openNewInstructor() {
        clearForm();
        dialogTitle.setText("Novi instruktor");
        dialogSaveButton.setText("Sačuvaj instruktora");
        dialogSaveButton.setVisible(true);
        dialogSaveButton.setManaged(true);
        dialogCancelButton.setText("Odustani");
        setReadOnly(false);
        showDialog();
    }

    private void showDetails() {
        populateDemo();
        dialogTitle.setText("Detalji instruktora");
        dialogSaveButton.setVisible(false);
        dialogSaveButton.setManaged(false);
        dialogCancelButton.setText("Zatvori");
        setReadOnly(true);
        showDialog();
    }

    private void showEdit() {
        populateDemo();
        dialogTitle.setText("Uredi instruktora");
        dialogSaveButton.setText("Sačuvaj promjene");
        dialogSaveButton.setVisible(true);
        dialogSaveButton.setManaged(true);
        dialogCancelButton.setText("Odustani");
        setReadOnly(false);
        showDialog();
    }

    private void populateDemo() {
        nameField.setText("Amila Čehajić");
        jmbgField.setText("0000000000000");
        phoneField.setText("061 234 567");
        emailField.setText("amila.demo@example.com");
        categoriesField.setText("B");
        vehicleField.setText("VW Golf");
        candidatesField.setText("5");
        statusField.setValue("Aktivan");
    }

    private void clearForm() {
        nameField.clear(); jmbgField.clear(); phoneField.clear(); emailField.clear();
        categoriesField.clear(); vehicleField.clear(); candidatesField.clear();
        statusField.setValue("Aktivan");
    }

    private void setReadOnly(boolean readOnly) {
        nameField.setDisable(readOnly); jmbgField.setDisable(readOnly); phoneField.setDisable(readOnly);
        emailField.setDisable(readOnly); categoriesField.setDisable(readOnly); vehicleField.setDisable(readOnly);
        candidatesField.setDisable(readOnly); statusField.setDisable(readOnly);
    }

    private void showDialog() {
        instructorOverlay.setManaged(true);
        instructorOverlay.setOpacity(0);
        instructorOverlay.setVisible(true);
        instructorDrawer.setTranslateX(36);
        FadeTransition fade = new FadeTransition(Duration.millis(190), instructorOverlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);
        TranslateTransition slide = new TranslateTransition(Duration.millis(260), instructorDrawer);
        slide.setFromX(36);
        slide.setToX(0);
        slide.setInterpolator(Interpolator.SPLINE(0.16, 1.0, 0.30, 1.0));
        new ParallelTransition(fade, slide).play();
    }

    @FXML private void closeDialog() {
        if (!instructorOverlay.isVisible()) return;
        FadeTransition fade = new FadeTransition(Duration.millis(150), instructorOverlay);
        fade.setFromValue(instructorOverlay.getOpacity());
        fade.setToValue(0);
        TranslateTransition slide = new TranslateTransition(Duration.millis(170), instructorDrawer);
        slide.setToX(36);
        slide.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition close = new ParallelTransition(fade, slide);
        close.setOnFinished(event -> {
            instructorOverlay.setVisible(false);
            instructorOverlay.setManaged(false);
            instructorDrawer.setTranslateX(0);
        });
        close.play();
    }

    @FXML private void saveDialog() { closeDialog(); }

    private void confirmDelete() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "", ButtonType.CANCEL, ButtonType.OK);
        confirmation.setTitle("Potvrda brisanja");
        confirmation.setHeaderText(null);
        confirmation.setGraphic(null);
        confirmation.getDialogPane().getStyleClass().add("candidate-delete-dialog");
        confirmation.getDialogPane().getStylesheets().add(getClass().getResource(
                "/ba/unze/drivedesk/drivedesk/css/kandidati.css").toExternalForm());
        ButtonType cancel = new ButtonType("Odustani", ButtonType.CANCEL.getButtonData());
        ButtonType delete = new ButtonType("Da, obriši", ButtonType.OK.getButtonData());
        confirmation.getButtonTypes().setAll(cancel, delete);
        ((Button) confirmation.getDialogPane().lookupButton(cancel)).getStyleClass().add("delete-dialog-cancel");
        ((Button) confirmation.getDialogPane().lookupButton(delete)).getStyleClass().add("delete-dialog-confirm");
        StackPane icon = new StackPane();
        icon.getStyleClass().add("delete-dialog-icon");
        SVGPath trash = new SVGPath();
        trash.setContent("M3 6h18M8 6V4h8v2m-9 0 1 14h8l1-14M10 10v6m4-6v6");
        trash.getStyleClass().add("delete-dialog-svg");
        icon.getChildren().add(trash);
        Label question = styledLabel("Da li ste sigurni da želite obrisati instruktoricu?", "delete-dialog-question");
        VBox content = new VBox(12, icon, question);
        content.getStyleClass().add("delete-dialog-content");
        confirmation.getDialogPane().setContent(content);
        confirmation.getDialogPane().setMinWidth(390);
        confirmation.showAndWait().filter(result -> result.getButtonData() == ButtonType.OK.getButtonData()).ifPresent(result -> {
            instructorsList.getChildren().setAll(emptyState);
            emptyState.setVisible(true); emptyState.setManaged(true);
            totalLabel.setText("0"); activeLabel.setText("0"); inactiveLabel.setText("0");
            candidatesLabel.setText("0"); lessonsLabel.setText("0");
            pageInfoLabel.setText("Prikazano 0 od 0 instruktora");
        });
    }
}
