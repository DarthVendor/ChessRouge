package chessrogue.pieces;

import chessrogue.core.GameManager;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.Collections;
import java.util.List;

/**
 * The abstract base class for all pieces in the game.
 * It handles common properties like position, team, and type,
 * and defines the core methods that all pieces must implement.
 */
public abstract class Piece {
    protected final PieceType type;
    protected final Team team;
    protected int x;
    protected int y;
    protected int visionRadius = 2; // Base lighting radius for all pieces

    public Piece(PieceType type, Team team, int x, int y) {
        this.type = type;
        this.team = team;
        this.x = x;
        this.y = y;
    }

    /**
     * Calculates all valid moves for this piece from its current position.
     * @param boardState The game board state to check for valid moves.
     * @return A list of Points representing valid destination coordinates.
     */
    public abstract List<Point> getValidMoves(BoardState boardState);

    /**
     * A placeholder for activating a player piece's special ability.
     * @param boardState The game board state, in case the ability affects it.
     */
    public void useAbility(BoardState boardState) {
        // Default player ability logic.
    }

    /**
     * Contains the logic for a piece to take its turn.
     * By default, this is only implemented for simple enemy AI.
     * Player pieces will have this method overridden to do nothing.
     * @param boardState The game board state to interact with.
     * @param gameManager The game manager instance.
     */
    public void takeTurn(BoardState boardState, GameManager gameManager) {
        if (this.team == Team.ENEMY) {
            List<Point> validMoves = getValidMoves(boardState);
            if (!validMoves.isEmpty()) {
                Collections.shuffle(validMoves);
                Point move = validMoves.get(0);
                boardState.movePiece(this, move.x, move.y);
            }
        }
    }

    /**
     * Updates the piece's coordinates.
     * @param newX The new x-coordinate.
     * @param newY The new y-coordinate.
     */
    public void moveTo(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    /**
     * Reveals tiles on the board based on the piece's vision.
     * @param boardState The game board state to update tile visibility on.
     */
    public void reveal(BoardState boardState) {
        // Circular base lighting
        for (int dy = -visionRadius; dy <= visionRadius; dy++) {
            for (int dx = -visionRadius; dx <= visionRadius; dx++) {
                if (dx * dx + dy * dy <= visionRadius * visionRadius) {
                    int tx = x + dx;
                    int ty = y + dy;
                    if (boardState.isValid(tx, ty)) {
                        boardState.getTiles()[tx][ty].setVisible(true);
                    }
                }
            }
        }
    }

    /**
     * Instance-level helper for sliding pieces.
     */
    protected void addMovesInDirection(List<Point> moves, BoardState boardState, int dx, int dy) {
        addMovesInDirection(moves, boardState, x, y, getTeam(), dx, dy);
    }

    /**
     * Static helper to find all valid moves in a straight line (for Rooks, Bishops, Queens).
     * This can be shared by both player and enemy pieces.
     */
    protected static void addMovesInDirection(List<Point> moves, BoardState boardState, int startX, int startY, Team team, int dx, int dy) {
        int nextX = startX + dx;
        int nextY = startY + dy;
        while (boardState.isValid(nextX, nextY)) {
            if (!boardState.isWalkable(nextX, nextY)) break;
            Piece occupant = boardState.getPieceAt(nextX, nextY);
            if (occupant != null) {
                if (occupant.getTeam() != team) {
                    moves.add(new Point(nextX, nextY)); // Add capture move
                }
                break; // Stop, path is blocked by either ally or enemy
            }
            moves.add(new Point(nextX, nextY)); // Add empty square move
            nextX += dx;
            nextY += dy;
        }
    }

    /**
     * Helper method to reveal tiles in a straight line of sight.
     */
    protected void castLineOfSight(BoardState boardState, int dx, int dy) {
        int nextX = x;
        int nextY = y;
        while (boardState.isValid(nextX, nextY) && boardState.isWalkable(nextX, nextY)) {
            boardState.getTiles()[nextX][nextY].setVisible(true);
            nextX += dx;
            nextY += dy;
        }
    }

    // --- Getters ---
    public int getX() { return x; }
    public int getY() { return y; }
    public PieceType getType() { return type; }
    public Team getTeam() { return team; }
}
