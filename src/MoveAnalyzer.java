// MoveAnalyzer.java
public class MoveAnalyzer {

    // วิเคราะห์ท่าเดินแล้วคืนค่าเป็นข้อความ
    public String analyze(Move move) {
        if (move.isCapture()) {
            return "Excellent move! You captured a piece."; // กินได้ เยี่ยมมาก
        }
        if (move.getToRow() > move.getFromRow()) {
            return "Good move! Advancing forward."; // เดินหน้า
        } else {
            return "Moving backward. Be careful!"; // เดินถอยหลัง
        }
    }
}