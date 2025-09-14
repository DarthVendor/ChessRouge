package chessrogue.ui;

import chessrogue.board.BoardState;
import chessrogue.board.BoardConfig;
import chessrogue.board.BoardState;
import chessrogue.core.GameManager;
import chessrogue.pieces.Piece;
import chessrogue.utils.DebugConfig;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class BoardUI extends JPanel {
    private final GameManager gameManager;
    private final BoardState boardState;
    private final GameRenderer renderer;
    private final InputHandler inputHandler;

    private final int tileSize = 24;
    private Piece selectedPiece = null;
    private List<Point> validMoveHighlights = null;
    private Point abilityPathHighlight = null;
    private boolean debugMode = DebugConfig.IS_DEBUG_MODE;
    private boolean isPlayerTurn = true;
    private Timer enemyTurnTimer;
    private Timer transformationAnimationTimer;
    private float animationProgress = -1;
    private Point animationPosition = null;

    public BoardUI(GameManager gameManager, BoardState boardState) {
        this.gameManager = gameManager;
        this.boardState = boardState;
        BoardConfig boardconfig = new BoardConfig();
        this.enemyTurnTimer = new Timer();
        this.transformationAnimationTimer = new Timer();
        this.renderer = new GameRenderer(this, gameManager, boardState, boardconfig);
        this.inputHandler = new InputHandler(this, gameManager);

        setPreferredSize(new Dimension(boardState.getWidth() * tileSize, boardState.getHeight() * tileSize + 35));
        setBackground(Color.BLACK);

        setFocusable(true);
        addMouseListener(inputHandler.getMouseAdapter());
        addKeyListener(inputHandler.getKeyAdapter());

        updateUIStateForPlayerTurn();
    }

    public void handlePlayerMove(Point clickedPoint) {
        if (selectedPiece != null && validMoveHighlights != null && validMoveHighlights.contains(clickedPoint)) {
            Point startPos = new Point(selectedPiece.getX(), selectedPiece.getY());
            gameManager.startPlayerTurn(selectedPiece, clickedPoint.x, clickedPoint.y);
            startTransformationAnimation(startPos);
            startEnemyTurnSequence();
        }
    }

    public void handlePlayerAbility(Point clickedPoint) {
        if (selectedPiece != null && selectedPiece.getX() == clickedPoint.x && selectedPiece.getY() == clickedPoint.y) {
            gameManager.triggerPlayerAbility();
            repaint();
        }
    }

    private void startEnemyTurnSequence() {
        isPlayerTurn = false;
        selectedPiece = null;
        validMoveHighlights = null;
        abilityPathHighlight = null;
        repaint();

        enemyTurnTimer.cancel();
        enemyTurnTimer = new Timer();
        TimerTask enemyMoveTask = new TimerTask() {
            @Override
            public void run() {
                if (!gameManager.processNextEnemyTurn()) {
                    SwingUtilities.invokeLater(() -> startPlayerTurn());
                    this.cancel();
                }
                repaint();
            }
        };
        enemyTurnTimer.schedule(enemyMoveTask, 250, 250);
    }

    private void startPlayerTurn() {
        isPlayerTurn = true;
        updateUIStateForPlayerTurn();
    }

    private void updateUIStateForPlayerTurn() {
        selectedPiece = gameManager.getActivePlayerPiece();
        if (selectedPiece != null) {
            validMoveHighlights = selectedPiece.getValidMoves(boardState);
        } else {
            validMoveHighlights = null;
        }
        repaint();
    }

    private void startTransformationAnimation(Point position) {
        animationPosition = position;
        animationProgress = 0;
        transformationAnimationTimer.cancel();
        transformationAnimationTimer = new Timer();
        TimerTask animationTask = new TimerTask() {
            @Override
            public void run() {
                animationProgress += 0.05f;
                if (animationProgress >= 1.0f) {
                    animationProgress = -1;
                    this.cancel();
                }
                repaint();
            }
        };
        transformationAnimationTimer.schedule(animationTask, 0, 16);
    }

    public void forcePlayerTurn() {
        if (!isPlayerTurn) {
            enemyTurnTimer.cancel();
            startPlayerTurn();
            if (DebugConfig.LOG_TURN_STATUS) System.out.println("[DEBUG] Forced Player Turn Start");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.paint(g);
    }

    public int getTileSize() { return tileSize; }
    public boolean isPlayerTurn() { return isPlayerTurn; }
    public boolean isDebugMode() { return debugMode; }
    public Piece getSelectedPiece() { return selectedPiece; }
    public List<Point> getValidMoveHighlights() { return validMoveHighlights; }
    public Point getAbilityPathHighlight() { return abilityPathHighlight; }
    public void setAbilityPathHighlight(Point point) { this.abilityPathHighlight = point; }
    public float getAnimationProgress() { return animationProgress; }
    public Point getAnimationPosition() { return animationPosition; }
    public void toggleDebugMode() {
        this.debugMode = !this.debugMode;
        repaint();
    }
}
