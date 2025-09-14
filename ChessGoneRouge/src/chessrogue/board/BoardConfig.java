package chessrogue.board;

import java.awt.Color;

public class BoardConfig {
    // --- Basic Board Setup ---
    public int width = 40;
    public int height = 40;
    public double targetCoverage = 0.65; // Percentage of the map to be filled with rooms

    // --- Room Properties ---
    public int minRoomSize = 3;
    public int maxRoomSize = 7;
    /** Sets an absolute maximum on the number of rooms that can be generated. */
    public int maxTotalRooms = 10;

    // --- Generation Algorithm Tuning ---
    /** Max times the generator tries to place a new room before stopping. */
    public int maxRoomGenerationAttempts = 100;
    /** For each room, max random positions to try before failing. */
    public int maxRoomPlacementAttempts = 25;
    /** Number of samples to take when finding a weighted position for a new room. */
    public int weightedPositionSamples = 20;
    /** Percentage of extra connections to add to the main path to create loops. 0.1 = 10% */
    public double extraConnectionPercentage = 0.15;

    // --- Room Placement Weights (Optional) ---
    public double horizontalWeight = 1.0;
    public double verticalWeight = 1.0;
    public double diagonalWeight = 1.0;

    // --- Visuals ---
    public Color wallColor = new Color(50, 50, 50);
    public Color corridorColor = new Color(100, 80, 50);
    public Color floorColorLight = new Color(180, 180, 180);
    public Color floorColorDark = new Color(160, 160, 160);
}

