package chessrogue.ui;

import chessrogue.core.GameManager;
import chessrogue.utils.DebugConfig;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Point;

public class InputHandler {
    private final BoardUI boardUI;
    private final GameManager gameManager;

    public InputHandler(BoardUI boardUI, GameManager gameManager) {
        this.boardUI = boardUI;
        this.gameManager = gameManager;
    }

    public MouseAdapter getMouseAdapter() {
        return new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!boardUI.isPlayerTurn()) return;

                int x = e.getX() / boardUI.getTileSize();
                int y = e.getY() / boardUI.getTileSize();
                Point clickedPoint = new Point(x, y);

                if (SwingUtilities.isLeftMouseButton(e)) {
                    boardUI.handlePlayerMove(clickedPoint);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    boardUI.handlePlayerAbility(clickedPoint);
                }
            }
        };
    }

    public KeyAdapter getKeyAdapter() {
        return new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_D) {
                    boardUI.toggleDebugMode();
                }

                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    gameManager.passTurn();
                    boardUI.repaint();
                }

                if (boardUI.isDebugMode()) {
                    handleDebugKeys(e);
                }
            }
        };
    }

    private void handleDebugKeys(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_P) {
            boardUI.forcePlayerTurn();
        }
        if (e.getKeyCode() == KeyEvent.VK_T) {
            dumpGameManagerStatus();
        }
        if (e.getKeyCode() == KeyEvent.VK_U) {
            dumpUIStatus();
        }
    }

    private void dumpGameManagerStatus() {
        if (DebugConfig.LOG_TURN_STATUS) {
            System.out.println("[DEBUG] GM Turn Status Dump:");
            System.out.println("  - isPlayerTurn Flag (in UI): " + boardUI.isPlayerTurn());
            System.out.println("  - Turn Count: " + gameManager.getTurnCount());
            System.out.println("  - GM Active Piece: " + (gameManager.getActivePlayerPiece() != null ? gameManager.getActivePlayerPiece().getType() : "None"));
        }
    }

    private void dumpUIStatus() {
        if (DebugConfig.LOG_UI_STATUS) {
            System.out.println("[DEBUG] UI Status Dump:");
            System.out.println("  - UI Selected Piece: " + (boardUI.getSelectedPiece() != null ? boardUI.getSelectedPiece().getType() : "None"));
            if (boardUI.getSelectedPiece() != null) {
                System.out.println("    at (" + boardUI.getSelectedPiece().getX() + "," + boardUI.getSelectedPiece().getY() + ")");
            }
            System.out.println("  - Highlighted Moves: " + (boardUI.getValidMoveHighlights() != null ? boardUI.getValidMoveHighlights().size() : "0"));
        }
    }
}
