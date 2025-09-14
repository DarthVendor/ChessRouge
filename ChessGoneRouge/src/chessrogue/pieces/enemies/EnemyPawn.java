package chessrogue.pieces.enemies;

import chessrogue.pieces.PieceType;
import chessrogue.pieces.player.Pawn;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.List;

public class EnemyPawn extends EnemyPiece {
    public EnemyPawn(int x, int y) {
        super(PieceType.PAWN, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        return new Pawn(getX(), getY()).getValidMoves(board);
    }
}
