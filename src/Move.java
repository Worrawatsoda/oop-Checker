/*
 * หน้าที่: โมเดลข้อมูลสำหรับเก็บรายละเอียดการเดิน 1 ครั้ง
 * รายละเอียดการทำงาน:
 * - เก็บพิกัดเริ่มต้น (Row, Col) และพิกัดปลายทาง
 * - ระบุว่าท่าเดินนี้เป็นการกินหมากหรือไม่ (isCapture) เพื่อใช้คำนวณคะแนน
 */

public class Move {
    // พิกัดเริ่มต้นและพิกัดปลายทาง
    private final int fromRow, fromCol, toRow, toCol;

    // ตัวแปรบอกว่าท่าเดินนี้เป็นการกินหรือไม่
    private final boolean isCapture;

    // คอนสตรัคเตอร์สำหรับเดินปกติ
    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this(fromRow, fromCol, toRow, toCol, false);
    }

    // คอนสตรัคเตอร์แบบกำหนดว่ากินหรือไม่
    public Move(int fromRow, int fromCol, int toRow, int toCol, boolean isCapture) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.isCapture = isCapture;
    }

    public boolean isCapture() {
        return isCapture;
    }

    public int getFromRow() {
        return fromRow;
    }

    public int getFromCol() {
        return fromCol;
    }

    public int getToRow() {
        return toRow;
    }

    public int getToCol() {
        return toCol;
    }
}