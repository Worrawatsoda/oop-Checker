/*
 * หน้าที่: เป็นคลาสหลัก (Main Class) ของโปรแกรม
 * รายละเอียดการทำงาน:
 * - เริ่มต้นการทำงานของ JavaFX (start method)
 * - สร้างหน้าต่างเกม (Stage) และจัดวาง Layout หลัก (Board ไว้ตรงกลาง, เมนูด้านขวา)
 * - จัดการปุ่ม "New Game" และการแสดงผลคะแนน/ข้อความวิเคราะห์เกม
 */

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

    // ตัวแปรสำหรับจัดการ Thread (ถ้าจำเป็น)
    private static final CountDownLatch latch = new CountDownLatch(1);
    
    // สร้างออบเจกต์ Game เพื่อเก็บสถานะของเกม
    private final Game game = new Game();
    // สร้างออบเจกต์วิเคราะห์การเดิน
    private final MoveAnalyzer moveAnalyzer = new MoveAnalyzer();
    
    // ส่วนแสดงผล UI
    private Label turnLabel;
    private TextArea analysisArea;
    private BorderPane root;

    // ตัวแปรแสดงคะแนน
    private Label redScoreLabel;
    private Label whiteScoreLabel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Checkers"); // ตั้งชื่อหน้าต่าง

        root = new BorderPane();
        
        // สร้างกระดานหมากฮอส (Board) และนำไปใส่ตรงกลางหน้าต่าง
        Board board = new Board(game, this, moveAnalyzer);
        root.setCenter(board);

        // สร้างแถบเมนูทางขวา
        VBox navigator = createNavigator();
        root.setRight(navigator);

        // กำหนดขนาดหน้าต่างโปรแกรม
        Scene scene = new Scene(root, 800, 600);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // เมธอดสำหรับสร้างแผงควบคุมด้านขวา (Navigator)
    private VBox createNavigator() {
        VBox navigator = new VBox();
        navigator.setPadding(new Insets(10));
        navigator.setSpacing(10);

        // ป้ายแสดงตาเดินปัจจุบัน
        turnLabel = new Label("Turn: " + game.getCurrentPlayer());
        
        // ป้ายแสดงจำนวนหมากที่ถูกกิน
        redScoreLabel = new Label("Red captured: 0");
        whiteScoreLabel = new Label("White captured: 0");
        
        // พื้นที่ข้อความสำหรับแสดงผลวิเคราะห์เกม
        analysisArea = new TextArea();
        analysisArea.setEditable(false); // ห้ามพิมพ์แก้ไขเอง

        // ปุ่มเริ่มเกมใหม่
        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(event -> {
            game.reset(); // รีเซ็ตสถานะเกม
            Board board = new Board(game, this, moveAnalyzer); // สร้างกระดานใหม่
            root.setCenter(board); // แสดงกระดานใหม่
            updateTurnLabel(); // อัปเดตป้ายบอกตา
            updateScoreLabels(); // อัปเดตคะแนน
            analysisArea.clear(); // ล้างช่องข้อความ
        });

        // นำปุ่มและป้ายต่างๆ ใส่ลงใน VBox
        navigator.getChildren().addAll(turnLabel, redScoreLabel, whiteScoreLabel, analysisArea, newGameButton);
        return navigator;
    }

    // อัปเดตข้อความแสดงคะแนนหมากที่กินได้
    public void updateScoreLabels() {
        redScoreLabel.setText("Red captured: " + game.getWhiteCaptured());
        whiteScoreLabel.setText("White captured: " + game.getRedCaptured());
    }

    // อัปเดตข้อความบอกว่าตาใครเดิน
    public void updateTurnLabel() {
        turnLabel.setText("Turn: " + game.getCurrentPlayer());
        if (game.isCaptureAvailable()) {
            analysisArea.setText("Capture available!"); // แจ้งเตือนถ้ามีจังหวะบังคับกิน
        }
    }

    // แสดงข้อความวิเคราะห์ใน TextArea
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

    // จุดเริ่มต้นโปรแกรม (Main Method)
    public static void main(String[] args) {
        launch(args);
        awaitShutdown();
    }
}