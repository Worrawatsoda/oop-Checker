
public class MoveAnalyzer {

    public String analyze(Move move) {
        if (move.isCapture()) {
            return "Excellent move! You captured a piece.";
        }
        if (move.getToRow() > move.getFromRow()) {
            return "Good move! Advancing forward.";
        } else {
            return "Moving backward. Be careful!";
        }
    }
}
