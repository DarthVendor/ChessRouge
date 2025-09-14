package chessrogue.pieces.enemies;

import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import chessrogue.pieces.player.King;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.List;

public class EnemyKing extends EnemyPiece {
    public EnemyKing(int x, int y) {
        super(PieceType.KING, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        // Borrows the movement logic from the player's King class.
        return new King(Team.ENEMY, getX(), getY()).getValidMoves(board);
    }
}
