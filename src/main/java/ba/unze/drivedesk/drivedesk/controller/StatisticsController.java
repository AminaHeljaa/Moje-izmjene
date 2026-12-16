package ba.unze.drivedesk.drivedesk.controller;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Čisti UI/dizajn kontroler za Admin ekran Statistika (bez vezanja na bazu/DAO i bez izmišljenih podataka).
 */
public class StatisticsController {

    @FXML private VBox bentoRoot;
    @FXML private StackPane heroBannerCard;
    @FXML private Circle heroAmbientOrb;
    @FXML private Button periodMonthButton;
    @FXML private Button periodQuarterButton;
    @FXML private Button periodYearButton;
    @FXML private Button periodAllButton;

    @FXML private StackPane kpiRevenueCard;
    @FXML private StackPane kpiCandidatesCard;
    @FXML private StackPane kpiLessonsCard;
    @FXML private StackPane kpiPassRateCard;

    @FXML private GridPane chartsRow;
    @FXML private VBox revenueChartCard;
    @FXML private VBox examChartCard;
    @FXML private GridPane bottomRow;
    @FXML private VBox instructorSectionCard;
    @FXML private VBox financialSectionCard;

    private Timeline heroAmbientTimeline;

    @FXML
    private void initialize() {
        applyRoundedClip(heroBannerCard, 28);
        applyRoundedClip(kpiRevenueCard, 28);
        applyRoundedClip(kpiCandidatesCard, 28);
        applyRoundedClip(kpiLessonsCard, 28);
        applyRoundedClip(kpiPassRateCard, 28);

        configureHoverInteractions();
        playHeroAmbientGlow();
        playEntranceAnimations();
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

    @FXML
    private void selectThisMonth() {
        setActivePeriodPill(periodMonthButton);
    }

    @FXML
    private void selectLast3Months() {
        setActivePeriodPill(periodQuarterButton);
    }

    @FXML
    private void selectThisYear() {
        setActivePeriodPill(periodYearButton);
    }

    @FXML
    private void selectAllTime() {
        setActivePeriodPill(periodAllButton);
    }

    private void setActivePeriodPill(Button activeButton) {
        for (Button btn : List.of(periodMonthButton, periodQuarterButton, periodYearButton, periodAllButton)) {
            if (btn != null) {
                btn.getStyleClass().remove("period-pill-active");
            }
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("period-pill-active")) {
            activeButton.getStyleClass().add("period-pill-active");
        }
    }

    private void playHeroAmbientGlow() {
        if (heroAmbientOrb == null) {
            return;
        }
        if (heroAmbientTimeline != null) {
            heroAmbientTimeline.stop();
        }
        heroAmbientTimeline = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(heroAmbientOrb.translateXProperty(), -20.0, Interpolator.EASE_BOTH),
                        new KeyValue(heroAmbientOrb.opacityProperty(), 0.45, Interpolator.EASE_BOTH)
                ),
                new KeyFrame(
                        Duration.seconds(4.5),
                        new KeyValue(heroAmbientOrb.translateXProperty(), 360.0, Interpolator.EASE_BOTH),
                        new KeyValue(heroAmbientOrb.opacityProperty(), 0.85, Interpolator.EASE_BOTH)
                )
        );
        heroAmbientTimeline.setAutoReverse(true);
        heroAmbientTimeline.setCycleCount(Animation.INDEFINITE);
        heroAmbientTimeline.play();
    }

    private void configureHoverInteractions() {
        for (StackPane card : List.of(kpiRevenueCard, kpiCandidatesCard, kpiLessonsCard, kpiPassRateCard)) {
            if (card != null) {
                attachHoverLift(card, "kpi-card-hover", -4.0, 1.015);
            }
        }
        for (VBox bento : List.of(revenueChartCard, examChartCard, instructorSectionCard, financialSectionCard)) {
            if (bento != null) {
                attachHoverLift(bento, "bento-card-hover", -3.0, 1.005);
            }
        }
    }

    private void attachHoverLift(Region node, String hoverClass, double liftY, double scaleTo) {
        node.setOnMouseEntered(event -> {
            if (!node.getStyleClass().contains(hoverClass)) {
                node.getStyleClass().add(hoverClass);
            }
            TranslateTransition lift = new TranslateTransition(Duration.millis(170), node);
            lift.setToY(liftY);
            lift.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(170), node);
            scale.setToX(scaleTo);
            scale.setToY(scaleTo);
            scale.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(lift, scale).play();
        });
        node.setOnMouseExited(event -> {
            node.getStyleClass().remove(hoverClass);
            TranslateTransition lift = new TranslateTransition(Duration.millis(170), node);
            lift.setToY(0.0);
            lift.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(170), node);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(lift, scale).play();
        });
    }

    private void playEntranceAnimations() {
        List<Node> nodes = new ArrayList<>();
        if (heroBannerCard != null) nodes.add(heroBannerCard);
        if (kpiRevenueCard != null) nodes.add(kpiRevenueCard);
        if (kpiCandidatesCard != null) nodes.add(kpiCandidatesCard);
        if (kpiLessonsCard != null) nodes.add(kpiLessonsCard);
        if (kpiPassRateCard != null) nodes.add(kpiPassRateCard);
        if (chartsRow != null) nodes.add(chartsRow);
        if (bottomRow != null) nodes.add(bottomRow);

        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            node.setOpacity(0.0);
            node.setTranslateY(16.0);

            FadeTransition fade = new FadeTransition(Duration.millis(290), node);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(290), node);
            slide.setFromY(16.0);
            slide.setToY(0.0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition intro = new ParallelTransition(fade, slide);
            intro.setDelay(Duration.millis(i * 48L));
            intro.play();
        }
    }
}
