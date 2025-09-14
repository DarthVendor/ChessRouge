package chessrogue.ui;

import chessrogue.board.BoardConfig;
import chessrogue.board.BoardState;
import chessrogue.board.Tile;
import chessrogue.board.TileType;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.pieces.Team;
import chessrogue.utils.DebugConfig;

import java.awt.*;
import java.util.stream.Collectors;

public class GameRenderer {
    private final BoardUI boardUI;
    private final GameManager gameManager;
    private final BoardState boardState;
    private final BoardConfig boardConfig;

    public GameRenderer(BoardUI boardUI, GameManager gameManager, BoardState boardState, BoardConfig boardConfig) {
        this.boardUI = boardUI;
        this.gameManager = gameManager;
        this.boardState = boardState;
        this.boardConfig = boardConfig;
    }

    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        drawBoard(g2d);
        if (boardUI.isDebugMode()) {
            // Debugging
        }
        drawPieces(g2d);
        drawHighlights(g2d);
        drawTransformationAnimation(g2d);
        drawHUD(g2d);
    }

    private void drawBoard(Graphics2D g2d) {
        for (int y = 0; y < boardState.getHeight(); y++) {
            for (int x = 0; x < boardState.getWidth(); x++) {
                Tile tile = boardState.getTiles()[x][y];
                if (boardUI.isDebugMode() || tile.isVisible()) {
                    switch (tile.getTileType()) {
                        case WALL:
                            g2d.setColor(boardConfig.wallColor);
                            break;
                        case CORRIDOR:
                            g2d.setColor(boardConfig.corridorColor);
                            break;
                        case FLOOR:
                            boolean isLight = (x + y) % 2 == 0;
                            g2d.setColor(isLight ? boardConfig.floorColorLight : boardConfig.floorColorDark);
                            break;
                    }
                    g2d.fillRect(x * boardUI.getTileSize(), y * boardUI.getTileSize(), boardUI.getTileSize(), boardUI.getTileSize());
                }
            }
        }
    }

    private void drawPieces(Graphics2D g2d) {
        Font pieceFont = new Font("SansSerif", Font.PLAIN, (int) (boardUI.getTileSize() * 0.8));
        g2d.setFont(pieceFont);
        Piece activePlayerPiece = gameManager.getActivePlayerPiece();

        for (Piece piece : boardState.getPieces()) {
            Tile tile = boardState.getTiles()[piece.getX()][piece.getY()];
            boolean isActivePiece = piece == activePlayerPiece && boardUI.isPlayerTurn();
            if (boardUI.isDebugMode() || tile.isVisible() || isActivePiece) {
                if (piece.getTeam() == Team.PLAYER) {
                    g2d.setColor(isActivePiece ? Color.GREEN : Color.CYAN);
                } else {
                    g2d.setColor(Color.RED);
                }

                String pieceChar = String.valueOf(piece.getType().unicode);
                FontMetrics fm = g2d.getFontMetrics();
                int charWidth = fm.stringWidth(pieceChar);
                int charHeight = fm.getAscent() - fm.getDescent();
                g2d.drawString(pieceChar, piece.getX() * boardUI.getTileSize() + (boardUI.getTileSize() - charWidth) / 2, piece.getY() * boardUI.getTileSize() + (boardUI.getTileSize() + charHeight) / 2);
            }
        }
    }

    private void drawHighlights(Graphics2D g2d) {
        if (boardUI.getAbilityPathHighlight() != null) {
            g2d.setColor(new Color(0, 100, 255, 150));
            Point move = boardUI.getAbilityPathHighlight();
            g2d.fillRect(move.x * boardUI.getTileSize(), move.y * boardUI.getTileSize(), boardUI.getTileSize(), boardUI.getTileSize());
        }

        if (boardUI.getValidMoveHighlights() != null) {
            g2d.setColor(new Color(0, 250, 0, 80));
            for (Point move : boardUI.getValidMoveHighlights()) {
                if (boardState.getTiles()[move.x][move.y].isVisible()) {
                    g2d.fillRect(move.x * boardUI.getTileSize(), move.y * boardUI.getTileSize(), boardUI.getTileSize(), boardUI.getTileSize());
                }
            }
        }
        if (boardUI.getSelectedPiece() != null) {
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(boardUI.getSelectedPiece().getX() * boardUI.getTileSize(), boardUI.getSelectedPiece().getY() * boardUI.getTileSize(), boardUI.getTileSize(), boardUI.getTileSize());
        }
    }

    private void drawTransformationAnimation(Graphics2D g2d) {
        float progress = boardUI.getAnimationProgress();
        if (progress >= 0) {
            Point pos = boardUI.getAnimationPosition();
            int tileSize = boardUI.getTileSize();
            int centerX = pos.x * tileSize + tileSize / 2;
            int centerY = pos.y * tileSize + tileSize / 2;

            int alpha = (int) (255 * (1 - progress)); // Fade out
            g2d.setColor(new Color(255, 255, 0, alpha));

            int radius = (int) (tileSize * progress);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        }
    }

    private void drawHUD(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, boardState.getHeight() * boardUI.getTileSize(), boardState.getWidth() * boardUI.getTileSize(), 35);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();

        String activePieceStr = "Active: " + (gameManager.getActivePlayerPiece() != null ? gameManager.getActivePlayerPiece().getType().unicode : '-');
        String queueText = "Next: " + gameManager.getPlayerPieceQueue().stream().map(p -> String.valueOf(p.unicode)).collect(Collectors.joining(" "));
        g2d.setColor(Color.WHITE);
        g2d.drawString(activePieceStr, 10, boardState.getHeight() * boardUI.getTileSize() + 22);
        g2d.drawString(queueText, 120, boardState.getHeight() * boardUI.getTileSize() + 22);

        // --- Cooldown Display ---
        int cooldown = gameManager.getAbilityCooldown();
        String abilityStatus;
        if (cooldown == 0) {
            g2d.setColor(Color.GREEN);
            abilityStatus = "Ability: READY";
        } else {
            g2d.setColor(Color.YELLOW);
            abilityStatus = "Ability: " + cooldown + " turn" + (cooldown > 1 ? "s" : "");
        }
        int abilityWidth = fm.stringWidth(abilityStatus);
        g2d.drawString(abilityStatus, 250, boardState.getHeight() * boardUI.getTileSize() + 22);


        String turnStatus;
        if (boardUI.isPlayerTurn()) {
            turnStatus = "Player's Turn (T" + gameManager.getTurnCount() + ")";
            g2d.setColor(Color.CYAN);
        } else {
            turnStatus = "Enemy's Turn...";
            g2d.setColor(Color.RED);
        }
        int statusWidth = fm.stringWidth(turnStatus);
        g2d.drawString(turnStatus, boardUI.getWidth() - statusWidth - 10, boardState.getHeight() * boardUI.getTileSize() + 22);
    }
}
