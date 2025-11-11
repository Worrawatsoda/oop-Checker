
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class PieceView extends Circle {

    private Piece piece;

    public void setPiece(Piece piece) {
        this.piece = piece;
        if (piece == Piece.RED_KING || piece == Piece.WHITE_KING) {
            setStroke(Color.GOLD);
            setStrokeWidth(3);
        }
    }
    private final Board board;

    public PieceView(Piece piece, int x, int y, Board board) {
        this.piece = piece;
        this.board = board;
        setRadius(30);
        if (piece == Piece.RED || piece == Piece.RED_KING) {
            setFill(Color.RED);
        } else {
            setFill(Color.WHITE);
        }

        if (piece == Piece.RED_KING || piece == Piece.WHITE_KING) {
            setStroke(Color.GOLD);
            setStrokeWidth(3);
        }

        setOnMouseClicked(event -> {
            board.selectPiece(this);
        });
    }

    public Piece getPiece() {
        return piece;
    }
}
