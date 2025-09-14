package chessrogue.pieces.enemies;

import chessrogue.pieces.PieceType;
import chessrogue.pieces.player.Bishop;
import chessrogue.board.BoardState;
import java.awt.Point;
import java.util.List;

public class EnemyBishop extends EnemyPiece {
    public EnemyBishop(int x, int y) {
        // Bishops are moderately aggressive and defensive
        super(PieceType.BISHOP, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        // Borrows the movement logic from the player's Bishop class.
        return new Bishop(getX(), getY()).getValidMoves(board);
    }
}
