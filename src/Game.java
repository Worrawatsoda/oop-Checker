
public class Game {

    private Piece currentPlayer = Piece.RED;

    public Piece getCurrentPlayer() {
        return currentPlayer;
    }

    private boolean captureAvailable = false;

    public boolean isCaptureAvailable() {
        return captureAvailable;
    }

    public void setCaptureAvailable(boolean captureAvailable) {
        this.captureAvailable = captureAvailable;
    }

    public void switchPlayer() {
        currentPlayer = (currentPlayer == Piece.RED) ? Piece.WHITE : Piece.RED;
    }

    private Piece winner = null;

    public Piece getWinner() {
        return winner;
    }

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

    public void reset() {
        currentPlayer = Piece.RED;
        winner = null;
        captureAvailable = false;
        redCaptured = 0;
        whiteCaptured = 0;
    }
}
