package chessrogue.ai;

import chessrogue.pieces.PieceType;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class AIConfig {

    // A simple class to hold a min/max range for personality traits.
    private static class Range {
        final double min;
        final double max;
        Range(double min, double max) {
            this.min = min;
            this.max = max;
        }
    }

    // Explicitly define the types for the EnumMap to prevent inference errors.
    private static final Map<PieceType, Range> aggressionRanges = new EnumMap<PieceType, Range>(PieceType.class);
    private static final Map<PieceType, Range> defensivenessRanges = new EnumMap<PieceType, Range>(PieceType.class);

    // Static initializer block to populate the personality maps.
    static {
        // --- Aggression Values (Higher is more likely to attack) ---
        aggressionRanges.put(PieceType.QUEEN, new Range(0.9, 1.0));  // Very aggressive
        aggressionRanges.put(PieceType.KNIGHT, new Range(0.8, 1.0)); // Aggressive flanker
        aggressionRanges.put(PieceType.PAWN, new Range(0.6, 0.9));   // Expendable, pushes forward
        aggressionRanges.put(PieceType.BISHOP, new Range(0.4, 0.7)); // Balanced
        aggressionRanges.put(PieceType.ROOK, new Range(0.2, 0.5));   // Prefers holding position
        aggressionRanges.put(PieceType.KING, new Range(0.1, 0.3));   // Cautious

        // --- Defensiveness Values (Higher is more likely to protect the king) ---
        defensivenessRanges.put(PieceType.KING, new Range(0.8, 1.0));   // Top priority is self-preservation
        defensivenessRanges.put(PieceType.ROOK, new Range(0.8, 1.0)); // Staunch defender
        defensivenessRanges.put(PieceType.BISHOP, new Range(0.4, 0.7)); // Balanced
        defensivenessRanges.put(PieceType.QUEEN, new Range(0.2, 0.5));  // Prefers attacking
        defensivenessRanges.put(PieceType.PAWN, new Range(0.1, 0.4));   // Low priority for defense
        defensivenessRanges.put(PieceType.KNIGHT, new Range(0.0, 0.3)); // Rarely defensive
    }

    /**
     * Gets a random value from a given range.
     */
    private static double getRandomInRange(Range range) {
        if (range == null) return 0.5; // Default value if a piece isn't in the map
        // Ensure min is less than max to avoid crashing ThreadLocalRandom
        if (range.min >= range.max) return range.min;
        return ThreadLocalRandom.current().nextDouble(range.min, range.max);
    }

    /**
     * Gets a randomized aggression value for a given piece type.
     * @param type The type of the piece.
     * @return A double representing the piece's aggression for this turn.
     */
    public static double getAggression(PieceType type) {
        return getRandomInRange(aggressionRanges.get(type));
    }

    /**
     * Gets a randomized defensiveness value for a given piece type.
     * @param type The type of the piece.
     * @return A double representing the piece's defensiveness for this turn.
     */
    public static double getDefensiveness(PieceType type) {
        return getRandomInRange(defensivenessRanges.get(type));
    }
}

