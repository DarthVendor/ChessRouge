package chessrogue.ai;

import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import chessrogue.pieces.enemies.EnemyPiece;
import chessrogue.board.BoardState;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EnemyAI {

    /**
     * The main decision-making method for an enemy piece.
     * It calculates weights for all possible moves and selects one based on a normalized probability.
     * @param piece The enemy piece making the decision.
     * @param board The current game board.
     * @param gameManager The game manager, providing context like turn count and player position.
     * @return The chosen Point to move to, or null if no move is possible.
     */
    public static Point decideMove(EnemyPiece piece, BoardState board, GameManager gameManager) {
        List<Point> validMoves = piece.getValidMoves(board);
        if (validMoves.isEmpty()) {
            return null;
        }

        // --- Find Key Pieces for Context ---
        Piece playerPiece = gameManager.getActivePlayerPiece();
        Piece enemyKing = findKing(board, Team.ENEMY);

        // --- Calculate Weights for Each Move ---
        List<Double> moveWeights = new ArrayList<>();
        double totalWeight = 0;

        for (Point move : validMoves) {
            double weight = 1.0; // Base weight for any move (wandering)

            // 1. Aggressive Weight: Prioritize capturing the player
            if (board.getPieceAt(move.x, move.y) == playerPiece) {
                weight += 50.0 * piece.getAggression();
            }

            // 2. Player Proximity Weight: Get closer to the player over time
            if (playerPiece != null) {
                double distToPlayer = move.distanceSq(playerPiece.getX(), playerPiece.getY());
                // Inversely proportional to distance, scaled by turn count
                weight += (gameManager.getTurnCount() * piece.getAggression()) / (distToPlayer + 1);
            }

            // 3. Defensive Weight: Protect the king
            if (enemyKing != null && piece.getType() != PieceType.KING) {
                double distToKing = move.distanceSq(enemyKing.getX(), enemyKing.getY());
                // Inversely proportional to distance, moves closer to king are better
                weight += (20.0 * piece.getDefensiveness()) / (distToKing + 1);
            }

            moveWeights.add(weight);
            totalWeight += weight;
        }

        // --- Normalize Weights and Select a Move ---
        if (totalWeight == 0) { // Should not happen if there are valid moves
            return validMoves.get(ThreadLocalRandom.current().nextInt(validMoves.size()));
        }

        // Create a probability distribution
        double randomChoice = ThreadLocalRandom.current().nextDouble(totalWeight);
        double cumulativeWeight = 0;
        for (int i = 0; i < validMoves.size(); i++) {
            cumulativeWeight += moveWeights.get(i);
            if (randomChoice < cumulativeWeight) {
                return validMoves.get(i);
            }
        }

        // Fallback to a random move if something goes wrong
        return validMoves.get(validMoves.size() - 1);
    }

    /**
     * Helper method to find the king of a specific team.
     * @param board The game board.
     * @param team The team to find the king for.
     * @return The Piece object representing the king, or null if not found.
     */
    private static Piece findKing(BoardState board, Team team) {
        for (Piece p : board.getPieces()) {
            if (p.getType() == PieceType.KING && p.getTeam() == team) {
                return p;
            }
        }
        return null;
    }
}

