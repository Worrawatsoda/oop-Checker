/*
 * หน้าที่: เก็บสถานะข้อมูลของเกม (State Management)
 * รายละเอียดการทำงาน:
 * - เก็บข้อมูลว่าตาใครเดิน (Current Player)
 * - เก็บจำนวนคะแนน/หมากที่ถูกกิน (Captured Count)
 * - ตรวจสอบเงื่อนไขจบเกม (Win/Loss Condition)
 */

public class Game {

    // ตัวแปรเก็บผู้เล่นปัจจุบัน (เริ่มที่ RED)
    private Piece currentPlayer = Piece.RED;

    public Piece getCurrentPlayer() {
        return currentPlayer;
    }

    // ตัวแปรเช็คว่าตานี้มีการบังคับกินหรือไม่
    private boolean captureAvailable = false;

    public boolean isCaptureAvailable() {
        return captureAvailable;
    }

    public void setCaptureAvailable(boolean captureAvailable) {
        this.captureAvailable = captureAvailable;
    }

    // สลับตาผู้เล่น
    public void switchPlayer() {
        currentPlayer = (currentPlayer == Piece.RED) ? Piece.WHITE : Piece.RED;
    }

    private Piece winner = null;

    public Piece getWinner() {
        return winner;
    }

    // ตรวจสอบว่าจบเกมหรือยัง (ฝ่ายใดฝ่ายหนึ่งหมดตัวเดิน)
    public boolean isGameOver(Board board) {
        if (board.getPieceCount(Piece.RED) == 0) {
            winner = Piece.WHITE;
            return true;
        }
        if (board.getPieceCount(Piece.WHITE) == 0) {
            winner = Piece.RED;
            return true;
        }
        return false;
    }

    // เก็บจำนวนหมากที่ถูกกิน
    private int redCaptured = 0;
    private int whiteCaptured = 0;

    public int getRedCaptured() {
        return redCaptured;
    }

    public int getWhiteCaptured() {
        return whiteCaptured;
    }

    public void incrementRedCaptured() {
        redCaptured++;
    }

    public void incrementWhiteCaptured() {
        whiteCaptured++;
    }

    // รีเซ็ตเกมเพื่อเริ่มใหม่
    public void reset() {
        currentPlayer = Piece.RED;
        winner = null;
        captureAvailable = false;
        redCaptured = 0;
        whiteCaptured = 0;
    }
}