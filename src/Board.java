import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class Board extends GridPane {

    private final PieceView[][] pieces = new PieceView[8][8];

    private final MoveValidator moveValidator;
    private final List<Highlight> highlights = new ArrayList<>();

    private final Game game;
    private final Checkers checkers;

    private final MoveAnalyzer moveAnalyzer;

    public Board(Game game, Checkers checkers, MoveAnalyzer moveAnalyzer) {
        this.game = game;
        this.checkers = checkers;
        this.moveAnalyzer = moveAnalyzer;
        this.moveValidator = new MoveValidator(this);
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Rectangle square = new Rectangle(75, 75);
                if ((row + col) % 2 == 0) {
                    square.setFill(Color.WHITE);
                } else {
                    square.setFill(Color.BLACK);
                }
                StackPane stackPane = new StackPane();
                stackPane.getChildren().add(square);
                add(stackPane, col, row);

                if (row < 3 && (row + col) % 2 != 0) {
                    PieceView piece = new PieceView(Piece.RED, col, row, this);
                    pieces[row][col] = piece;
                    stackPane.getChildren().add(piece);
                } else if (row > 4 && (row + col) % 2 != 0) {
                    PieceView piece = new PieceView(Piece.WHITE, col, row, this);
                    pieces[row][col] = piece;
                    stackPane.getChildren().add(piece);
                }
            }
        }
    }

    public void selectPiece(PieceView piece) {
        // --- FIX START ---
        // ตรวจสอบว่าหมากที่เลือกเป็นของผู้เล่นปัจจุบันหรือไม่ (รวม King)
        Piece pieceType = piece.getPiece();
        Piece currentPlayer = game.getCurrentPlayer();

        if (currentPlayer == Piece.RED && (pieceType != Piece.RED && pieceType != Piece.RED_KING)) {
            return; // ไม่ใช่ตาของ Red หรือไม่ได้คลิกหมากของ Red
        }
        if (currentPlayer == Piece.WHITE && (pieceType != Piece.WHITE && pieceType != Piece.WHITE_KING)) {
            return; // ไม่ใช่ตาของ White หรือไม่ได้คลิกหมากของ White
        }
        // --- FIX END ---
        
        clearHighlights();
        List<Move> validMoves = moveValidator.getValidMoves(piece);
        for (Move move : validMoves) {
            Highlight highlight = new Highlight();
            StackPane stackPane = (StackPane) getChildren().get(move.getToRow() * 8 + move.getToCol());
            stackPane.getChildren().add(highlight);
            highlights.add(highlight);
            highlight.setOnMouseClicked(event -> {
                movePiece(piece, move);
            });
        }
    }

    private void movePiece(PieceView piece, Move move) {
        int fromRow = getRow(piece);
        int fromCol = getCol(piece);
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        pieces[toRow][toCol] = piece;
        pieces[fromRow][fromCol] = null;

        StackPane fromPane = (StackPane) getChildren().get(fromRow * 8 + fromCol);
        fromPane.getChildren().remove(piece);

        StackPane toPane = (StackPane) getChildren().get(toRow * 8 + toCol);
        toPane.getChildren().add(piece);

        if (move.isCapture()) {
            int capturedRow = (fromRow + toRow) / 2;
            int capturedCol = (fromCol + toCol) / 2;
            PieceView capturedPiece = pieces[capturedRow][capturedCol];
            if (capturedPiece.getPiece() == Piece.RED || capturedPiece.getPiece() == Piece.RED_KING) {
                game.incrementWhiteCaptured();
            } else {
                game.incrementRedCaptured();
            }
            checkers.updateScoreLabels();
            pieces[capturedRow][capturedCol] = null;
            StackPane capturedPane = (StackPane) getChildren().get(capturedRow * 8 + capturedCol);
            capturedPane.getChildren().remove(capturedPiece);
        }

        if (toRow == 7 && piece.getPiece() == Piece.RED) {
            piece.setPiece(Piece.RED_KING);
        }
        if (toRow == 0 && piece.getPiece() == Piece.WHITE) {
            piece.setPiece(Piece.WHITE_KING);
        }

        clearHighlights();
        String analysis = moveAnalyzer.analyze(move);
        checkers.updateAnalysisArea(analysis);
        game.switchPlayer();
        game.setCaptureAvailable(moveValidator.isCaptureAvailable(game.getCurrentPlayer()));
        checkers.updateTurnLabel();

        if (game.isGameOver(this)) {
            checkers.updateAnalysisArea("Game over! " + game.getWinner() + " wins!");
        }
    }

    private void clearHighlights() {
        for (Highlight highlight : highlights) {
            StackPane stackPane = (StackPane) highlight.getParent();
            stackPane.getChildren().remove(highlight);
        }
        highlights.clear();
    }

    public int getRow(PieceView piece) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (pieces[row][col] == piece) {
                    return row;
                }
            }
        }
        return -1;
    }

    public int getCol(PieceView piece) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (pieces[row][col] == piece) {
                    return col;
                }
            }
        }
        return -1;
    }

    public PieceView getPiece(int row, int col) {
        return pieces[row][col];
    }

    public int getPieceCount(Piece piece) {
        int count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                PieceView p = pieces[row][col];
                if (p != null && (p.getPiece() == piece || (p.getPiece() == Piece.RED_KING && piece == Piece.RED) || (p.getPiece() == Piece.WHITE_KING && piece == Piece.WHITE))) {
                    count++;
                }
            }
        }
        return count;
    }
}