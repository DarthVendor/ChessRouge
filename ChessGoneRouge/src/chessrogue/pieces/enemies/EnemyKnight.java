package chessrogue.pieces.enemies;

import chessrogue.pieces.PieceType;
import chessrogue.pieces.player.Knight;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.List;

public class EnemyKnight extends EnemyPiece {
    public EnemyKnight(int x, int y) {
        super(PieceType.KNIGHT, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        return new Knight(getX(), getY()).getValidMoves(board);
    }
}
