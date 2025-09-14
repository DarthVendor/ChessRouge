package chessrogue.pieces.enemies;

import chessrogue.pieces.PieceType;
import chessrogue.pieces.player.Rook;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.List;

public class EnemyRook extends EnemyPiece {
    public EnemyRook(int x, int y) {
        // Rooks are highly defensive, territorial pieces
        super(PieceType.ROOK, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        // Borrows the movement logic from the player's Rook class.
        return new Rook(getX(), getY()).getValidMoves(board);
    }
}
