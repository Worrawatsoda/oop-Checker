/*
 * หน้าที่: แสดงผลกราฟิกของตัวหมาก (UI Component)
 * รายละเอียดการทำงาน:
 * - วาดรูปวงกลมแทนตัวหมาก (สืบทอดจาก Circle)
 * - กำหนดสีแดง/ขาว และขอบสีทองสำหรับ King
 * - ดักจับ Event เมื่อผู้เล่นคลิกที่ตัวหมาก
 */

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

// สืบทอดจาก Circle (วงกลม) ใน JavaFX
public class PieceView extends Circle {

    private Piece piece; // ประเภทของหมาก (แดง/ขาว/คิง)

    // เปลี่ยนสถานะของหมาก (เช่น เปลี่ยนเป็น King)
    public void setPiece(Piece piece) {
        this.piece = piece;
        // ถ้าเป็น King ให้เพิ่มขอบสีทอง
        if (piece == Piece.RED_KING || piece == Piece.WHITE_KING) {
            setStroke(Color.GOLD);
            setStrokeWidth(3);
        }
    }
    private final Board board;

    public PieceView(Piece piece, int x, int y, Board board) {
        this.piece = piece;
        this.board = board;
        setRadius(30); // กำหนดขนาดวงกลม
        
        // กำหนดสีของหมาก
        if (piece == Piece.RED || piece == Piece.RED_KING) {
            setFill(Color.RED);
        } else {
            setFill(Color.WHITE);
        }

        // ถ้าเป็น King ให้มีขอบสีทอง
        if (piece == Piece.RED_KING || piece == Piece.WHITE_KING) {
            setStroke(Color.GOLD);
            setStrokeWidth(3);
        }

        // เมื่อคลิกที่ตัวหมาก ให้เรียกเมธอด selectPiece ของ Board
        setOnMouseClicked(event -> {
            board.selectPiece(this);
        });
    }

    public Piece getPiece() {
        return piece;
    }
}