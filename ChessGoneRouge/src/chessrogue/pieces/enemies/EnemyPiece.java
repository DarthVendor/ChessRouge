package chessrogue.pieces.enemies;

import chessrogue.ai.AIConfig;
import chessrogue.ai.EnemyAI;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import java.awt.Point;
import chessrogue.board.BoardState;

public abstract class EnemyPiece extends Piece {
    private final double aggression;
    private final double defensiveness;

    /**
     * Constructor for any enemy piece.
     * It automatically fetches the aggression and defensiveness values from the AIConfig
     * based on the piece's type.
     */
    public EnemyPiece(PieceType type, int x, int y) {
        super(type, Team.ENEMY, x, y);
        // Automatically set personality from the config file
        this.aggression = AIConfig.getAggression(type);
        this.defensiveness = AIConfig.getDefensiveness(type);
    }

    @Override
    public void takeTurn(BoardState board, GameManager gameManager) {
        Point move = EnemyAI.decideMove(this, board, gameManager);
        if (move != null) {
            board.movePiece(this, move.x, move.y);
        }
    }

    public double getAggression() {
        return aggression;
    }

    public double getDefensiveness() {
        return defensiveness;
    }
}

