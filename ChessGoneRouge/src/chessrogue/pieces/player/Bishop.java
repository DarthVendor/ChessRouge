package chessrogue.pieces.player;

import chessrogue.board.BoardState;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {

    public Bishop(int x, int y) {
        super(PieceType.BISHOP, Team.PLAYER, x, y);
    }

    @Override
    public void reveal(BoardState board) {
        super.reveal(board);
        castLineOfSight(board, 1, 1); castLineOfSight(board, -1, 1);
        castLineOfSight(board, 1, -1); castLineOfSight(board, -1, -1);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        return calculateValidMoves(board, getX(), getY(), getTeam());
    }

    public static List<Point> calculateValidMoves(BoardState board, int x, int y, Team team) {
        List<Point> moves = new ArrayList<>();
        addMovesInDirection(moves, board, x, y, team, 1, 1);
        addMovesInDirection(moves, board, x, y, team, -1, 1);
        addMovesInDirection(moves, board, x, y, team, 1, -1);
        addMovesInDirection(moves, board, x, y, team, -1, -1);
        return moves;
    }

    @Override
    public void takeTurn(BoardState board, GameManager gameManager) {
        // Player pieces do not take automated turns.
    }
}
