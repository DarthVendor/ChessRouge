package chessrogue.pieces.player;

import chessrogue.board.BoardState;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;


public class Queen extends Piece {

    public Queen(int x, int y) {
        this(Team.PLAYER, x, y);
    }

    public Queen(Team team, int x, int y) {
        super(PieceType.QUEEN, team, x, y);
    }

    @Override
    public void reveal(BoardState board) {
        super.reveal(board); // Base lighting
        castLineOfSight(board, 1, 0); castLineOfSight(board, -1, 0);
        castLineOfSight(board, 0, 1); castLineOfSight(board, 0, -1);
        castLineOfSight(board, 1, 1); castLineOfSight(board, -1, 1);
        castLineOfSight(board, 1, -1); castLineOfSight(board, -1, -1);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        return calculateValidMoves(board, getX(), getY(), getTeam());
    }

    public static List<Point> calculateValidMoves(BoardState board, int x, int y, Team team) {
        List<Point> moves = new ArrayList<>();
        addMovesInDirection(moves, board, x, y, team, 1, 0); addMovesInDirection(moves, board, x, y, team, -1, 0);
        addMovesInDirection(moves, board, x, y, team, 0, 1); addMovesInDirection(moves, board, x, y, team, 0, -1);
        addMovesInDirection(moves, board, x, y, team, 1, 1); addMovesInDirection(moves, board, x, y, team, -1, 1);
        addMovesInDirection(moves, board, x, y, team, 1, -1); addMovesInDirection(moves, board, x, y, team, -1, -1);
        return moves;
    }


    @Override
    public void useAbility(BoardState board) {
        if (this.team == Team.PLAYER) {
            System.out.println("Queen's Homing ability triggered!");
        }
    }

    @Override
    public void takeTurn(BoardState board, GameManager gameManager) {
        // Player pieces do not take automated turns.
    }
}
