
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.concurrent.CountDownLatch;

public class Checkers extends Application {

    private static final CountDownLatch latch = new CountDownLatch(1);
    private final Game game = new Game();
    private final MoveAnalyzer moveAnalyzer = new MoveAnalyzer();
    private Label turnLabel;
    private TextArea analysisArea;

    private BorderPane root;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Checkers");

        root = new BorderPane();
        Board board = new Board(game, this, moveAnalyzer);
        root.setCenter(board);

        VBox navigator = createNavigator();
        root.setRight(navigator);

        Scene scene = new Scene(root, 800, 600);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Label redScoreLabel;
    private Label whiteScoreLabel;

    private VBox createNavigator() {
        VBox navigator = new VBox();
        navigator.setPadding(new Insets(10));
        navigator.setSpacing(10);

        turnLabel = new Label("Turn: " + game.getCurrentPlayer());
        redScoreLabel = new Label("Red captured: 0");
        whiteScoreLabel = new Label("White captured: 0");
        analysisArea = new TextArea();
        analysisArea.setEditable(false);

        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(event -> {
            game.reset();
            Board board = new Board(game, this, moveAnalyzer);
            root.setCenter(board);
            updateTurnLabel();
            updateScoreLabels();
            analysisArea.clear();
        });

        navigator.getChildren().addAll(turnLabel, redScoreLabel, whiteScoreLabel, analysisArea, newGameButton);
        return navigator;
    }

    public void updateScoreLabels() {
        redScoreLabel.setText("Red captured: " + game.getWhiteCaptured());
        whiteScoreLabel.setText("White captured: " + game.getRedCaptured());
    }

    public void updateTurnLabel() {
        turnLabel.setText("Turn: " + game.getCurrentPlayer());
        if (game.isCaptureAvailable()) {
            analysisArea.setText("Capture available!");
        }
    }

    public void updateAnalysisArea(String analysis) {
        analysisArea.setText(analysis);
    }

    public static void awaitShutdown() {
        try {
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        latch.countDown();
    }

    public static void main(String[] args) {
        launch(args);
        awaitShutdown();
    }
}
