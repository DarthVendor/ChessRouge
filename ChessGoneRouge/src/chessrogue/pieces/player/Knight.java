package chessrogue.pieces.player;

import chessrogue.board.BoardState;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;


public class Knight extends Piece {

    private static final int[] MOVES_X = {1, 2, 2, 1, -1, -2, -2, -1};
    private static final int[] MOVES_Y = {2, 1, -1, -2, -2, -1, 1, 2};

    public Knight(int x, int y) {
        this(Team.PLAYER, x, y);
    }

    public Knight(Team team, int x, int y) {
        super(PieceType.KNIGHT, team, x, y);
    }

    @Override
    public void reveal(BoardState board) {
        super.reveal(board); // Base lighting
        for (int i = 0; i < MOVES_X.length; i++) {
            int tx = x + MOVES_X[i];
            int ty = y + MOVES_Y[i];
            if (board.isValid(tx, ty)) {
                board.getTiles()[tx][ty].setVisible(true);
            }
        }
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        return calculateValidMoves(board, getX(), getY(), getTeam());
    }

    public static List<Point> calculateValidMoves(BoardState board, int x, int y, Team team) {
        List<Point> moves = new ArrayList<>();
        for (int i = 0; i < MOVES_X.length; i++) {
            int newX = x + MOVES_X[i];
            int newY = y + MOVES_Y[i];
            if (board.isWalkableAndUnoccupiedByAlly(newX, newY, team)) {
                moves.add(new Point(newX, newY));
            }
        }
        return moves;
    }

    @Override
    public void useAbility(BoardState board) {
        if (this.team == Team.PLAYER) {
            System.out.println("Knight's Striking ability triggered!");
        }
    }

    @Override
    public void takeTurn(BoardState board, GameManager gameManager) {
        // Player pieces do not take automated turns.
    }
}
