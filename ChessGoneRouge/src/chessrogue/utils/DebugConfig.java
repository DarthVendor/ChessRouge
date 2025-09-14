package chessrogue.utils;

public class DebugConfig {
    // --- Master Switches ---
    public static boolean IS_DEBUG_MODE = true; // Global toggle for all debug features.

    // --- Visual Overlays ---
    public static boolean SHOW_ROOM_CONNECTIONS = true;
    public static boolean SHOW_ROOM_CENTERS = true;
    public static boolean SHOW_ALL_EDGES = false;
    public static boolean SHOW_TURN_DEBUG_INFO = true;

    // --- Console Logging ---
    public static boolean LOG_TURN_STATUS = true;
    /** If true, logs the UI's internal state when the 'U' key is pressed. */
    public static boolean LOG_UI_STATUS = true;
    public static boolean LOG_AI_DECISIONS = false;
}

