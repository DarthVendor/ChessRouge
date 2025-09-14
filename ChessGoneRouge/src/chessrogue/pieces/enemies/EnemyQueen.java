package chessrogue.pieces.enemies;

import chessrogue.pieces.PieceType;
import chessrogue.pieces.player.Queen;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.List;

public class EnemyQueen extends EnemyPiece {
    public EnemyQueen(int x, int y) {
        super(PieceType.QUEEN, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        // Borrows the movement logic from the player's Queen class.
        return new Queen(getX(), getY()).getValidMoves(board);
    }
}
