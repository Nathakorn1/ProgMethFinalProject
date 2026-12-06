package gui;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import logic.GameEngine;
import logic.Mole;

import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class GamePane extends BorderPane {
    private static final int GRID_SIZE = 3;
    private static final int TOTAL_HOLES = 9;

    private final GameEngine engine;
    private final Label scoreLabel;
    private final Label timeLabel;
    private final Label statusLabel;
    private final Button startButton;
    private final Button restartButton;

    private final StackPane[] holePanes;
    private final ImageView[] moleViews;
    private final StackPane[] vectorHolders;
    private final Label[] popupLabels;

    private final Map<String, Image> imageCache;
    private AudioClip hitSound;
    private AudioClip bombSound;
    private AudioClip crackSound;

    private Thread timerThread;
    private Thread spawnerThread;

    public GamePane() {
        this.engine = new GameEngine();
        this.holePanes = new StackPane[TOTAL_HOLES];
        this.moleViews = new ImageView[TOTAL_HOLES];
        this.vectorHolders = new StackPane[TOTAL_HOLES];
        this.popupLabels = new Label[TOTAL_HOLES];
        this.imageCache = new HashMap<>();

        loadSounds();
        applyBackground();

        // 1. ส่วนบน (Top): แถบป้ายคะแนนและเวลา
        scoreLabel = createHudBadge("SCORE: 0", "#FFD54F");
        timeLabel = createHudBadge("TIME: 60s", "#81D4FA");

        HBox topBar = new HBox(28, scoreLabel, timeLabel);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(22, 20, 14, 20));
        setTop(topBar);

        // 2. ส่วนกลาง (Center): กระดานหลุม 3x3
        GridPane boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(22);
        boardGrid.setVgap(18);
        boardGrid.setPadding(new Insets(10, 24, 10, 24));

        for (int i = 0; i < TOTAL_HOLES; i++) {
            final int holeIndex = i;
            StackPane holeStack = createHolePane(holeIndex);
            holePanes[i] = holeStack;
            boardGrid.add(holeStack, i % GRID_SIZE, i / GRID_SIZE);
        }
        setCenter(boardGrid);

        // 3. ส่วนล่าง (Bottom): ข้อความสถานะ ปุ่ม Start และปุ่ม Restart
        statusLabel = new Label("Press Start to Play!");
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        statusLabel.setTextFill(Color.web("#FFF8E1"));
        statusLabel.setEffect(new DropShadow(3, Color.rgb(0, 0, 0, 0.6)));

        startButton = new Button("START GAME");
        startButton.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 15));
        startButton.setCursor(Cursor.HAND);
        startButton.setStyle(
                "-fx-background-color: linear-gradient(#FF9800, #E65100);" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 24;" +
                        "-fx-background-radius: 24;" +
                        "-fx-border-color: #FFE082;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 24;"
        );
        startButton.setEffect(new DropShadow(6, Color.rgb(0, 0, 0, 0.45)));
        startButton.setOnAction(e -> startGame());

        restartButton = new Button("RESTART");
        restartButton.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 15));
        restartButton.setCursor(Cursor.HAND);
        restartButton.setDisable(true);
        restartButton.setStyle(
                "-fx-background-color: linear-gradient(#26A69A, #00695C);" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 22;" +
                        "-fx-background-radius: 24;" +
                        "-fx-border-color: #80CBC4;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 24;"
        );
        restartButton.setEffect(new DropShadow(6, Color.rgb(0, 0, 0, 0.45)));
        restartButton.setOnAction(e -> restartGame());

        HBox bottomBar = new HBox(16, statusLabel, startButton, restartButton);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(14, 20, 18, 20));
        bottomBar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, rgba(78, 52, 46, 0.92), rgba(46, 29, 24, 0.96));" +
                        "-fx-border-color: #8D6E63;" +
                        "-fx-border-width: 3 0 0 0;"
        );
        setBottom(bottomBar);
    }

    private void applyBackground() {
        Image bgImg = loadImage("background.png");
        if (bgImg != null) {
            BackgroundSize bgSize = new BackgroundSize(100, 100, true, true, false, true);
            setBackground(new Background(new BackgroundImage(
                    bgImg, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize
            )));
        } else {
            setStyle(
                    "-fx-background-color: linear-gradient(to bottom, " +
                            "#4FC3F7 0%, #B3E5FC 22%, " +
                            "#8BC34A 22.5%, #689F38 55%, #33691E 100%);"
            );
        }
    }

    private Label createHudBadge(String text, String borderColor) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 20));
        label.setTextFill(Color.WHITE);
        label.setPadding(new Insets(8, 22, 8, 22));
        label.setStyle(
                "-fx-background-color: rgba(33, 33, 33, 0.72);" +
                        "-fx-background-radius: 22;" +
                        "-fx-border-color: " + borderColor + ";" +
                        "-fx-border-width: 2.5;" +
                        "-fx-border-radius: 22;"
        );
        label.setEffect(new DropShadow(6, Color.rgb(0, 0, 0, 0.4)));
        return label;
    }

    private StackPane createHolePane(int index) {
        StackPane stack = new StackPane();
        stack.setPrefSize(145, 135);
        stack.setCursor(Cursor.HAND);

        Image holeImg = loadImage("hole.png");
        if (holeImg != null) {
            ImageView holeBg = new ImageView(holeImg);
            holeBg.setFitWidth(135);
            holeBg.setFitHeight(135);
            holeBg.setPreserveRatio(true);
            stack.getChildren().add(holeBg);
        } else {
            Ellipse dirtRim = new Ellipse(64, 34);
            dirtRim.setFill(Color.web("#795548"));
            dirtRim.setStroke(Color.web("#4E342E"));
            dirtRim.setStrokeWidth(3);
            dirtRim.setEffect(new DropShadow(6, Color.rgb(0, 0, 0, 0.45)));
            StackPane.setAlignment(dirtRim, Pos.BOTTOM_CENTER);
            StackPane.setMargin(dirtRim, new Insets(0, 0, 8, 0));

            Ellipse innerPit = new Ellipse(52, 24);
            innerPit.setFill(Color.web("#1C110A"));
            StackPane.setAlignment(innerPit, Pos.BOTTOM_CENTER);
            StackPane.setMargin(innerPit, new Insets(0, 0, 13, 0));

            stack.getChildren().addAll(dirtRim, innerPit);
        }

        ImageView moleView = new ImageView();
        moleView.setFitWidth(105);
        moleView.setFitHeight(105);
        moleView.setPreserveRatio(true);
        moleView.setVisible(false);
        StackPane.setAlignment(moleView, Pos.CENTER);
        moleViews[index] = moleView;

        StackPane vectorHolder = new StackPane();
        vectorHolder.setVisible(false);
        vectorHolder.setMouseTransparent(true);
        StackPane.setAlignment(vectorHolder, Pos.CENTER);
        StackPane.setMargin(vectorHolder, new Insets(0, 0, 14, 0));
        vectorHolders[index] = vectorHolder;

        Label popupLabel = new Label();
        popupLabel.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 22));
        popupLabel.setEffect(new DropShadow(4, Color.BLACK));
        popupLabel.setVisible(false);
        popupLabel.setMouseTransparent(true);
        StackPane.setAlignment(popupLabel, Pos.TOP_CENTER);
        popupLabels[index] = popupLabel;

        stack.getChildren().addAll(moleView, vectorHolder, popupLabel);
        stack.setOnMouseClicked(e -> handleHoleClick(index));
        return stack;
    }

    private void handleHoleClick(int index) {
        if (!engine.isRunning()) {
            return;
        }
        Mole mole = engine.getMoleAt(index);
        boolean wasVisible = (mole != null && mole.isVisible());

        int delta = engine.whackHole(index);
        if (!wasVisible) {
            return;
        }

        scoreLabel.setText("SCORE: " + engine.getScore());
        renderHole(index, mole);

        if (mole.isVisible()) {
            playSound(crackSound);
            showPopupText(index, "CRACK!", Color.GOLD);
        } else if (delta > 0) {
            playSound(hitSound);
            showPopupText(index, "+" + delta, Color.web("#76FF03"));
        } else if (delta < 0) {
            playSound(bombSound);
            showPopupText(index, String.valueOf(delta), Color.web("#FF5252"));
        } else {
            playSound(hitSound);
            showPopupText(index, "0", Color.WHITE);
        }
    }

    private void renderHole(int index, Mole mole) {
        ImageView view = moleViews[index];
        StackPane vectorHolder = vectorHolders[index];

        if (mole == null || !mole.isVisible()) {
            view.setVisible(false);
            vectorHolder.setVisible(false);
            return;
        }

        String imageName = mole.getImageName();
        Image img = loadImage(imageName);

        if (img != null) {
            view.setImage(img);
            view.setVisible(true);
            vectorHolder.setVisible(false);
        } else {
            view.setVisible(false);
            vectorHolder.getChildren().setAll(createVectorSprite(imageName));
            vectorHolder.setVisible(true);
        }
    }

    private Node createVectorSprite(String imageName) {
        Group g = new Group();
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 0, 0, 0.45));

        if ("bomb_mole.png".equals(imageName)) {
            Circle bombBody = new Circle(0, 8, 30, Color.web("#263238"));
            bombBody.setStroke(Color.BLACK);
            bombBody.setStrokeWidth(2.5);
            bombBody.setEffect(shadow);

            Circle highlight = new Circle(-10, -2, 6, Color.rgb(255, 255, 255, 0.25));
            Rectangle cap = new Rectangle(-9, -27, 18, 9);
            cap.setFill(Color.web("#546E7A"));
            cap.setArcWidth(4);
            cap.setArcHeight(4);

            Line fuse = new Line(0, -27, 12, -39);
            fuse.setStroke(Color.web("#D7CCC8"));
            fuse.setStrokeWidth(3);

            Circle spark = new Circle(14, -41, 6, Color.web("#FF5722"));
            Circle sparkCore = new Circle(14, -41, 3, Color.YELLOW);

            Label bombIcon = new Label("!");
            bombIcon.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 24));
            bombIcon.setTextFill(Color.web("#FF5252"));
            bombIcon.setLayoutX(-4);
            bombIcon.setLayoutY(-8);

            g.getChildren().addAll(bombBody, highlight, cap, fuse, spark, sparkCore, bombIcon);
            return g;
        }

        Color furColor = "random_mole.png".equals(imageName)
                ? Color.web("#8E24AA")
                : Color.web("#A1887F");

        Ellipse body = new Ellipse(0, 10, 32, 36);
        body.setFill(furColor);
        body.setStroke(Color.web("#4E342E"));
        body.setStrokeWidth(2.5);
        body.setEffect(shadow);

        Ellipse belly = new Ellipse(0, 22, 20, 18);
        belly.setFill("random_mole.png".equals(imageName) ? Color.web("#CE93D8") : Color.web("#D7CCC8"));

        Circle leftEye = new Circle(-11, -3, 4.5, Color.BLACK);
        Circle rightEye = new Circle(11, -3, 4.5, Color.BLACK);
        Circle leftShine = new Circle(-12.5, -4.5, 1.5, Color.WHITE);
        Circle rightShine = new Circle(9.5, -4.5, 1.5, Color.WHITE);

        Ellipse nose = new Ellipse(0, 6, 8, 5.5);
        nose.setFill(Color.web("#F06292"));

        g.getChildren().addAll(body, belly, leftEye, rightEye, leftShine, rightShine, nose);

        if ("helmet_mole.png".equals(imageName) || "helmet_cracked.png".equals(imageName)) {
            Arc helmet = new Arc(0, -14, 33, 24, 0, 180);
            helmet.setType(ArcType.CHORD);
            helmet.setFill(Color.web("#FDD835"));
            helmet.setStroke(Color.web("#F57F17"));
            helmet.setStrokeWidth(2.5);

            Rectangle brim = new Rectangle(-36, -16, 72, 6);
            brim.setArcWidth(6);
            brim.setArcHeight(6);
            brim.setFill(Color.web("#FBC02D"));
            brim.setStroke(Color.web("#F57F17"));
            brim.setStrokeWidth(2);

            g.getChildren().addAll(helmet, brim);

            if ("helmet_cracked.png".equals(imageName)) {
                Polyline crack = new Polyline(-6, -36, 2, -26, -4, -20, 4, -14);
                crack.setStroke(Color.web("#3E2723"));
                crack.setStrokeWidth(2.5);
                g.getChildren().add(crack);
            }
        } else if ("random_mole.png".equals(imageName)) {
            Label qMark = new Label("?");
            qMark.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 20));
            qMark.setTextFill(Color.web("#FFD54F"));
            qMark.setLayoutX(-6);
            qMark.setLayoutY(-44);
            g.getChildren().add(qMark);
        }

        return g;
    }

    private void showPopupText(int index, String text, Color color) {
        Label popup = popupLabels[index];
        popup.setText(text);
        popup.setTextFill(color);
        popup.setVisible(true);

        PauseTransition delay = new PauseTransition(Duration.millis(450));
        delay.setOnFinished(e -> popup.setVisible(false));
        delay.play();
    }

    private void stopGameThreads() {
        if (timerThread != null) {
            timerThread.interrupt();
        }
        if (spawnerThread != null) {
            spawnerThread.interrupt();
        }
    }

    private void restartGame() {
        stopGameThreads();
        engine.resetGame();

        for (int i = 0; i < TOTAL_HOLES; i++) {
            popupLabels[i].setVisible(false);
            renderHole(i, engine.getMoleAt(i));
        }

        scoreLabel.setText("SCORE: 0");
        timeLabel.setText("TIME: 60s");
        statusLabel.setText("Press Start to Play!");
        startButton.setText("START GAME");
        startButton.setDisable(false);
        restartButton.setDisable(true);
    }

    private void startGame() {
        stopGameThreads();

        engine.resetGame();
        engine.setRunning(true);

        for (int i = 0; i < TOTAL_HOLES; i++) {
            popupLabels[i].setVisible(false);
            renderHole(i, engine.getMoleAt(i));
        }

        scoreLabel.setText("SCORE: 0");
        timeLabel.setText("TIME: 60s");
        statusLabel.setText("Whack the moles!");
        startButton.setDisable(true);
        restartButton.setDisable(false);

        // Thread 1: นับเวลาถอยหลังทุก 1 วินาที
        timerThread = new Thread(() -> {
            while (engine.isRunning()) {
                try {
                    Thread.sleep(1000);
                    Platform.runLater(() -> {
                        if (!engine.isRunning()) return;
                        engine.tickSecond();
                        timeLabel.setText("TIME: " + engine.getTimeLeft() + "s");
                        if (!engine.isRunning()) {
                            onGameOver();
                        }
                    });
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();

        // Thread 2: สุ่มปล่อยตัวตุ่นทุก 0.7 วินาที
        spawnerThread = new Thread(() -> {
            Random rand = new Random();
            while (engine.isRunning()) {
                try {
                    Platform.runLater(() -> {
                        if (!engine.isRunning()) return;
                        int holeIdx = rand.nextInt(TOTAL_HOLES);
                        if (!engine.getMoleAt(holeIdx).isVisible()) {
                            Mole spawnedMole = engine.spawnRandomMole(holeIdx);
                            renderHole(holeIdx, spawnedMole);

                            // ตั้งเวลาให้ตัวตุ่นมุดกลับลงหลุมอัตโนมัติ
                            PauseTransition hideTimer = new PauseTransition(Duration.millis(spawnedMole.getShowDurationMs()));
                            hideTimer.setOnFinished(e -> {
                                if (engine.isRunning() && engine.getMoleAt(holeIdx) == spawnedMole && spawnedMole.isVisible()) {
                                    spawnedMole.hide();
                                    renderHole(holeIdx, spawnedMole);
                                }
                            });
                            hideTimer.play();
                        }
                    });
                    Thread.sleep(700);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        spawnerThread.setDaemon(true);
        spawnerThread.start();
    }

    private void onGameOver() {
        stopGameThreads();
        for (int i = 0; i < TOTAL_HOLES; i++) {
            engine.getMoleAt(i).hide();
            renderHole(i, engine.getMoleAt(i));
        }
        statusLabel.setText("Game Over! Final Score: " + engine.getScore());
        startButton.setText("PLAY AGAIN");
        startButton.setDisable(false);
        restartButton.setDisable(true);
    }

    private Image loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }
        InputStream stream = getClass().getResourceAsStream("/images/" + fileName);
        if (stream == null) {
            return null;
        }
        Image img = new Image(stream);
        imageCache.put(fileName, img);
        return img;
    }

    private void loadSounds() {
        hitSound = loadAudioClip("/sounds/hit.wav");
        bombSound = loadAudioClip("/sounds/bomb.wav");
        crackSound = loadAudioClip("/sounds/crack.wav");
    }

    private AudioClip loadAudioClip(String path) {
        URL resource = getClass().getResource(path);
        return (resource != null) ? new AudioClip(resource.toExternalForm()) : null;
    }

    private void playSound(AudioClip clip) {
        if (clip != null) {
            clip.play();
        }
    }
}