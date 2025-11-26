/*
 * หน้าที่: ตรวจสอบความถูกต้องของท่าเดิน (Game Logic Validator)
 * รายละเอียดการทำงาน:
 * - คำนวณท่าเดินที่เป็นไปได้ทั้งหมด (Valid Moves) ของหมากตัวที่เลือก
 * - ตรวจสอบกฎ "บังคับกิน" (Forced Capture) ถ้ามีท่ากินต้องกินก่อน
 * - แยกแยะทิศทางการเดินของหมากธรรมดาและ King
 */

import java.util.ArrayList;
import java.util.List;

public class MoveValidator {

    private final Board board;

    public MoveValidator(Board board) {
        this.board = board;
    }

    // ตรวจสอบว่าผู้เล่นฝ่ายนี้ "มีโอกาสกิน" หรือไม่ (เพื่อใช้กฎบังคับกิน)
    public boolean isCaptureAvailable(Piece player) { // 'player' คือ RED หรือ WHITE
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                PieceView piece = board.getPiece(row, col);
                
                if (piece != null) {
                    Piece pieceType = piece.getPiece();
                    // ตรวจสอบว่าเป็นหมากของผู้เล่นนั้นหรือไม่ (เช็คทั้งหมากธรรมดาและ King)
                    if ((player == Piece.RED && (pieceType == Piece.RED || pieceType == Piece.RED_KING)) ||
                        (player == Piece.WHITE && (pieceType == Piece.WHITE || pieceType == Piece.WHITE_KING))) {
                        
                        // ถ้าหมากตัวนี้มีท่ากินได้ ให้ return true ทันที
                        if (!getCaptureMoves(piece).isEmpty()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // คืนค่ารายการท่าเดินที่เป็นการ "กิน" หมากศัตรู
    public List<Move> getCaptureMoves(PieceView piece) {
        List<Move> captureMoves = new ArrayList<>();
        int row = board.getRow(piece);
        int col = board.getCol(piece);
        Piece pieceType = piece.getPiece();

        // 1. ระบุว่าศัตรูคือสีอะไร
        Piece enemyPiece1 = (pieceType == Piece.RED || pieceType == Piece.RED_KING) ? Piece.WHITE : Piece.RED;
        Piece enemyPiece2 = (pieceType == Piece.RED || pieceType == Piece.RED_KING) ? Piece.WHITE_KING : Piece.RED_KING;

        // 2. ตรวจสอบการกิน "ลงด้านล่าง" (สำหรับ RED หรือ WHITE_KING)
        if (pieceType == Piece.RED || pieceType == Piece.RED_KING || pieceType == Piece.WHITE_KING) {
            if (row < 6) {
                // ตรวจสอบกินลง-ซ้าย (กระโดดข้าม)
                if (col > 1 && board.getPiece(row + 1, col - 1) != null && 
                    (board.getPiece(row + 1, col - 1).getPiece() == enemyPiece1 || board.getPiece(row + 1, col - 1).getPiece() == enemyPiece2) && 
                    board.getPiece(row + 2, col - 2) == null) {
                    captureMoves.add(new Move(row, col, row + 2, col - 2, true));
                }
                // ตรวจสอบกินลง-ขวา
                if (col < 6 && board.getPiece(row + 1, col + 1) != null && 
                    (board.getPiece(row + 1, col + 1).getPiece() == enemyPiece1 || board.getPiece(row + 1, col + 1).getPiece() == enemyPiece2) && 
                    board.getPiece(row + 2, col + 2) == null) {
                    captureMoves.add(new Move(row, col, row + 2, col + 2, true));
                }
            }
        }

        // 3. ตรวจสอบการกิน "ขึ้นด้านบน" (สำหรับ WHITE หรือ RED_KING)
        if (pieceType == Piece.WHITE || pieceType == Piece.WHITE_KING || pieceType == Piece.RED_KING) {
            if (row > 1) {
                // ตรวจสอบกินขึ้น-ซ้าย
                if (col > 1 && board.getPiece(row - 1, col - 1) != null && 
                    (board.getPiece(row - 1, col - 1).getPiece() == enemyPiece1 || board.getPiece(row - 1, col - 1).getPiece() == enemyPiece2) && 
                    board.getPiece(row - 2, col - 2) == null) {
                    captureMoves.add(new Move(row, col, row - 2, col - 2, true));
                }
                // ตรวจสอบกินขึ้น-ขวา
                if (col < 6 && board.getPiece(row - 1, col + 1) != null && 
                    (board.getPiece(row - 1, col + 1).getPiece() == enemyPiece1 || board.getPiece(row - 1, col + 1).getPiece() == enemyPiece2) && 
                    board.getPiece(row - 2, col + 2) == null) {
                    captureMoves.add(new Move(row, col, row - 2, col + 2, true));
                }
            }
        }
        
        return captureMoves;
    }

    // คืนค่ารายการท่าเดินทั้งหมดที่ทำได้
    public List<Move> getValidMoves(PieceView piece) {
        List<Move> validMoves = new ArrayList<>();
        
        // ดึง "สี" ของผู้เล่นจากหมากที่ถูกเลือก
        Piece pieceType = piece.getPiece();
        Piece playerColor = (pieceType == Piece.RED || pieceType == Piece.RED_KING) ? Piece.RED : Piece.WHITE;

        // ถ้ามีจังหวะบังคับกิน ต้องส่งคืนเฉพาะท่ากินเท่านั้น (กฎบังคับกิน)
        if (isCaptureAvailable(playerColor)) {
            return getCaptureMoves(piece);
        }

        int row = board.getRow(piece);
        int col = board.getCol(piece);

        // กรณีเดินปกติ (ไม่ได้กิน)
        if (piece.getPiece() == Piece.RED) {
            // เดินลง (Down)
            if (row < 7) {
                if (col > 0 && board.getPiece(row + 1, col - 1) == null) {
                    validMoves.add(new Move(row, col, row + 1, col - 1));
                }
                if (col < 7 && board.getPiece(row + 1, col + 1) == null) {
                    validMoves.add(new Move(row, col, row + 1, col + 1));
                }
            }
        } else if (piece.getPiece() == Piece.WHITE) {
            // เดินขึ้น (Up)
            if (row > 0) {
                if (col > 0 && board.getPiece(row - 1, col - 1) == null) {
                    validMoves.add(new Move(row, col, row - 1, col - 1));
                }
                if (col < 7 && board.getPiece(row - 1, col + 1) == null) {
                    validMoves.add(new Move(row, col, row - 1, col + 1));
                }
            }
        } else { // King (เดินได้ทั้งขึ้นและลง)
            // Move down
            if (row < 7) {
                if (col > 0 && board.getPiece(row + 1, col - 1) == null) {
                    validMoves.add(new Move(row, col, row + 1, col - 1));
                }
                if (col < 7 && board.getPiece(row + 1, col + 1) == null) {
                    validMoves.add(new Move(row, col, row + 1, col + 1));
                }
            }
            // Move up
            if (row > 0) {
                if (col > 0 && board.getPiece(row - 1, col - 1) == null) {
                    validMoves.add(new Move(row, col, row - 1, col - 1));
                }
                if (col < 7 && board.getPiece(row - 1, col + 1) == null) {
                    validMoves.add(new Move(row, col, row - 1, col + 1));
                }
            }
        }
        return validMoves;
    }
}