/*
 * หน้าที่: จัดการกระดานหมากฮอสและ Logic การแสดงผลบนกระดาน
 * รายละเอียดการทำงาน:
 * - สร้างตาราง 8x8 (GridPane) และวาดช่องขาว/ดำ
 * - วางตัวหมาก (PieceView) ลงในตำแหน่งเริ่มต้น
 * - รับ Event การคลิกเลือกหมาก (selectPiece) และสั่งย้ายหมาก (movePiece)
 * - จัดการการกินหมาก (Capture) และเปลี่ยนสถานะเป็น King
 */

import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import java.util.List;

// คลาส Board สืบทอดมาจาก GridPane เพื่อสร้างตาราง 8x8
public class Board extends GridPane {

    // เก็บออบเจกต์ของตัวหมากในอาร์เรย์ 2 มิติ [แถว][คอลัมน์]
    private final PieceView[][] pieces = new PieceView[8][8];

    private final MoveValidator moveValidator;
    private final List<Highlight> highlights = new ArrayList<>(); // เก็บช่องไฮไลท์สีเขียว

    private final Game game;
    private final Checkers checkers;
    private final MoveAnalyzer moveAnalyzer;

    // คอนสตรัคเตอร์: สร้างตารางและวางหมากเริ่มต้น
    public Board(Game game, Checkers checkers, MoveAnalyzer moveAnalyzer) {
        this.game = game;
        this.checkers = checkers;
        this.moveAnalyzer = moveAnalyzer;
        this.moveValidator = new MoveValidator(this);
        
        // วนลูปสร้างช่อง 8x8
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                // สร้างสี่เหลี่ยมพื้นหลัง
                Rectangle square = new Rectangle(75, 75);
                if ((row + col) % 2 == 0) {
                    square.setFill(Color.WHITE); // ช่องขาว
                } else {
                    square.setFill(Color.BLACK); // ช่องดำ
                }
                
                StackPane stackPane = new StackPane();
                stackPane.getChildren().add(square);
                add(stackPane, col, row); // เพิ่มลงใน GridPane

                // วางหมากแดงใน 3 แถวแรก (เฉพาะช่องดำ)
                if (row < 3 && (row + col) % 2 != 0) {
                    PieceView piece = new PieceView(Piece.RED, col, row, this);
                    pieces[row][col] = piece;
                    stackPane.getChildren().add(piece);
                } 
                // วางหมากขาวใน 3 แถวล่าง (เฉพาะช่องดำ)
                else if (row > 4 && (row + col) % 2 != 0) {
                    PieceView piece = new PieceView(Piece.WHITE, col, row, this);
                    pieces[row][col] = piece;
                    stackPane.getChildren().add(piece);
                }
            }
        }
    }

    // เมธอดทำงานเมื่อผู้เล่นคลิกที่ตัวหมาก
    public void selectPiece(PieceView piece) {
        // ตรวจสอบว่าหมากที่เลือกเป็นของผู้เล่นปัจจุบันหรือไม่ (รวม King)
        Piece pieceType = piece.getPiece();
        Piece currentPlayer = game.getCurrentPlayer();

        if (currentPlayer == Piece.RED && (pieceType != Piece.RED && pieceType != Piece.RED_KING)) {
            return; // ไม่ใช่ตาของ Red หรือไม่ได้คลิกหมากของ Red
        }
        if (currentPlayer == Piece.WHITE && (pieceType != Piece.WHITE && pieceType != Piece.WHITE_KING)) {
            return; // ไม่ใช่ตาของ White หรือไม่ได้คลิกหมากของ White
        }
        
        clearHighlights(); // ล้างไฮไลท์เก่าออก
        
        // ดึงรายการท่าเดินที่ถูกต้องจาก MoveValidator
        List<Move> validMoves = moveValidator.getValidMoves(piece);
        for (Move move : validMoves) {
            // สร้างไฮไลท์สีเขียวในช่องที่เดินได้
            Highlight highlight = new Highlight();
            StackPane stackPane = (StackPane) getChildren().get(move.getToRow() * 8 + move.getToCol());
            stackPane.getChildren().add(highlight);
            highlights.add(highlight);
            
            // เมื่อคลิกที่ไฮไลท์ ให้ทำการเดินหมาก
            highlight.setOnMouseClicked(event -> {
                movePiece(piece, move);
            });
        }
    }

    // เมธอดสั่งย้ายหมาก
    private void movePiece(PieceView piece, Move move) {
        int fromRow = getRow(piece);
        int fromCol = getCol(piece);
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        // อัปเดตอาร์เรย์ pieces
        pieces[toRow][toCol] = piece;
        pieces[fromRow][fromCol] = null;

        // ย้ายการแสดงผล (Visual) ใน GridPane
        StackPane fromPane = (StackPane) getChildren().get(fromRow * 8 + fromCol);
        fromPane.getChildren().remove(piece);

        StackPane toPane = (StackPane) getChildren().get(toRow * 8 + toCol);
        toPane.getChildren().add(piece);

        // จัดการกรณีมีการกินหมาก (Capture)
        if (move.isCapture()) {
            int capturedRow = (fromRow + toRow) / 2;
            int capturedCol = (fromCol + toCol) / 2;
            PieceView capturedPiece = pieces[capturedRow][capturedCol];
            
            // เพิ่มคะแนนฝ่ายที่กิน
            if (capturedPiece.getPiece() == Piece.RED || capturedPiece.getPiece() == Piece.RED_KING) {
                game.incrementWhiteCaptured();
            } else {
                game.incrementRedCaptured();
            }
            checkers.updateScoreLabels();
            
            // ลบหมากที่ถูกกินออกจากกระดาน
            pieces[capturedRow][capturedCol] = null;
            StackPane capturedPane = (StackPane) getChildren().get(capturedRow * 8 + capturedCol);
            capturedPane.getChildren().remove(capturedPiece);
        }

        // ตรวจสอบการเลื่อนขั้นเป็น King
        if (toRow == 7 && piece.getPiece() == Piece.RED) {
            piece.setPiece(Piece.RED_KING);
        }
        if (toRow == 0 && piece.getPiece() == Piece.WHITE) {
            piece.setPiece(Piece.WHITE_KING);
        }

        clearHighlights(); // ล้างไฮไลท์
        
        // วิเคราะห์การเดินและแสดงข้อความ
        String analysis = moveAnalyzer.analyze(move);
        checkers.updateAnalysisArea(analysis);
        
        // สลับตาผู้เล่น
        game.switchPlayer();
        
        // ตรวจสอบว่าตานี้ต้องบังคับกินหรือไม่
        game.setCaptureAvailable(moveValidator.isCaptureAvailable(game.getCurrentPlayer()));
        checkers.updateTurnLabel();

        // ตรวจสอบว่าจบเกมหรือยัง
        if (game.isGameOver(this)) {
            checkers.updateAnalysisArea("Game over! " + game.getWinner() + " wins!");
        }
    }

    // ลบไฮไลท์สีเขียวทั้งหมดออกจากกระดาน
    private void clearHighlights() {
        for (Highlight highlight : highlights) {
            StackPane stackPane = (StackPane) highlight.getParent();
            stackPane.getChildren().remove(highlight);
        }
        highlights.clear();
    }

    // หาแถวของหมากตัวนั้น
    public int getRow(PieceView piece) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (pieces[row][col] == piece) {
                    return row;
                }
            }
        }
        return -1;
    }

    // หาคอลัมน์ของหมากตัวนั้น
    public int getCol(PieceView piece) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (pieces[row][col] == piece) {
                    return col;
                }
            }
        }
        return -1;
    }

    // ดึงตัวหมากจากพิกัด
    public PieceView getPiece(int row, int col) {
        return pieces[row][col];
    }

    // นับจำนวนหมากที่เหลืออยู่ของฝ่ายนั้น
    public int getPieceCount(Piece piece) {
        int count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                PieceView p = pieces[row][col];
                if (p != null && (p.getPiece() == piece || (p.getPiece() == Piece.RED_KING && piece == Piece.RED) || (p.getPiece() == Piece.WHITE_KING && piece == Piece.WHITE))) {
                    count++;
                }
            }
        }
        return count;
    }
}