import java.util.ArrayList;
import java.util.List;

public class MoveValidator {

    private final Board board;

    public MoveValidator(Board board) {
        this.board = board;
    }

    public boolean isCaptureAvailable(Piece player) { // 'player' คือ RED หรือ WHITE
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                PieceView piece = board.getPiece(row, col);
                
                if (piece != null) {
                    Piece pieceType = piece.getPiece();
                    // ตรวจสอบว่าหมากบนกระดานเป็นของผู้เล่นปัจจุบันหรือไม่ (รวม King)
                    if ((player == Piece.RED && (pieceType == Piece.RED || pieceType == Piece.RED_KING)) ||
                        (player == Piece.WHITE && (pieceType == Piece.WHITE || pieceType == Piece.WHITE_KING))) {
                        
                        if (!getCaptureMoves(piece).isEmpty()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // --- FIX START: แก้ไขเมธอดนี้ทั้งหมด ---
    public List<Move> getCaptureMoves(PieceView piece) {
        List<Move> captureMoves = new ArrayList<>();
        int row = board.getRow(piece);
        int col = board.getCol(piece);
        Piece pieceType = piece.getPiece();

        // 1. ตรวจสอบว่าศัตรูคือสีอะไร
        Piece enemyPiece1 = (pieceType == Piece.RED || pieceType == Piece.RED_KING) ? Piece.WHITE : Piece.RED;
        Piece enemyPiece2 = (pieceType == Piece.RED || pieceType == Piece.RED_KING) ? Piece.WHITE_KING : Piece.RED_KING;

        // 2. ตรวจสอบการกิน "ลง" (Forward ของ RED, Backward ของ WHITE_KING)
        if (pieceType == Piece.RED || pieceType == Piece.RED_KING || pieceType == Piece.WHITE_KING) {
            if (row < 6) {
                // ตรวจสอบกินลง-ซ้าย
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

        // 3. ตรวจสอบการกิน "ขึ้น" (Forward ของ WHITE, Backward ของ RED_KING)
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
        // --- FIX END ---
        
        return captureMoves;
    }

    public List<Move> getValidMoves(PieceView piece) {
        List<Move> validMoves = new ArrayList<>();
        
        // ดึง "สี" ของผู้เล่นจากหมากที่ถูกเลือก
        Piece pieceType = piece.getPiece();
        Piece playerColor = (pieceType == Piece.RED || pieceType == Piece.RED_KING) ? Piece.RED : Piece.WHITE;

        // ส่ง "สี" ของผู้เล่นไปเช็ค (ไม่ใช่ประเภทหมาก)
        if (isCaptureAvailable(playerColor)) {
            return getCaptureMoves(piece);
        }

        int row = board.getRow(piece);
        int col = board.getCol(piece);

        if (piece.getPiece() == Piece.RED) {
            // Move down
            if (row < 7) {
                if (col > 0 && board.getPiece(row + 1, col - 1) == null) {
                    validMoves.add(new Move(row, col, row + 1, col - 1));
                }
                if (col < 7 && board.getPiece(row + 1, col + 1) == null) {
                    validMoves.add(new Move(row, col, row + 1, col + 1));
                }
            }
        } else if (piece.getPiece() == Piece.WHITE) {
            // Move up
            if (row > 0) {
                if (col > 0 && board.getPiece(row - 1, col - 1) == null) {
                    validMoves.add(new Move(row, col, row - 1, col - 1));
                }
                if (col < 7 && board.getPiece(row - 1, col + 1) == null) {
                    validMoves.add(new Move(row, col, row - 1, col + 1));
                }
            }
        } else { // King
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