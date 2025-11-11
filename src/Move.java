
public class Move {
    private final int fromRow, fromCol, toRow, toCol;

    private final boolean isCapture;

    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this(fromRow, fromCol, toRow, toCol, false);
    }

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
