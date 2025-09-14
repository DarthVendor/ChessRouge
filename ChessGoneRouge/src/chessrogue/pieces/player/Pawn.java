package chessrogue.pieces.player;
import chessrogue.board.BoardState;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(int x, int y) {
        super(PieceType.PAWN, Team.PLAYER, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        List<Point> moves = new ArrayList<>();
        int x = getX();
        int y = getY();

        // Cardinal moves to empty tiles
        int[] cardinalDx = {0, 1, 0, -1};
        int[] cardinalDy = {-1, 0, 1, 0};

        for (int i = 0; i < 4; i++) {
            int newX = x + cardinalDx[i];
            int newY = y + cardinalDy[i];

            if (board.isValid(newX, newY) && board.isWalkable(newX, newY) && board.getPieceAt(newX, newY) == null) {
                moves.add(new Point(newX, newY));
            }
        }

        // Diagonal attacks
        int[] diagonalDx = {-1, 1, -1, 1};
        int[] diagonalDy = {-1, -1, 1, 1};
        for (int i = 0; i < 4; i++) {
            int newX = x + diagonalDx[i];
            int newY = y + diagonalDy[i];
            if (board.isValid(newX, newY)) {
                Piece target = board.getPieceAt(newX, newY);
                if (target != null && target.getTeam() != getTeam()) {
                    moves.add(new Point(newX, newY));
                }
            }
        }
        return moves;
    }

    @Override
    public void takeTurn(BoardState board, GameManager gameManager) {
        // Player pieces do not take automated turns.
    }
}
