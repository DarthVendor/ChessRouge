package chessrogue.pieces.player;

import chessrogue.board.BoardState;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;


public class King extends Piece {

    public King(int x, int y) {
        this(Team.PLAYER, x, y);
    }

    public King(Team team, int x, int y) {
        super(PieceType.KING, team, x, y);
    }

    @Override
    public List<Point> getValidMoves(BoardState board) {
        return calculateValidMoves(board, getX(), getY(), getTeam());
    }

    public static List<Point> calculateValidMoves(BoardState board, int x, int y, Team team) {
        List<Point> moves = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int newX = x + dx;
                int newY = y + dy;
                if (board.isWalkableAndUnoccupiedByAlly(newX, newY, team)) {
                    moves.add(new Point(newX, newY));
                }
            }
        }
        return moves;
    }

    @Override
    public void useAbility(BoardState board) {
        if (this.team == Team.PLAYER) {
            System.out.println("King's Thirds Sense ability triggered!");
        }
    }

    @Override
    public void takeTurn(BoardState board, GameManager gameManager) {
        // Player pieces do not take automated turns.
    }
}
