package chessrogue.core;

import chessrogue.board.BoardState;
import chessrogue.pieces.Piece;
import chessrogue.pieces.PieceType;
import chessrogue.pieces.Team;
import chessrogue.pieces.enemies.EnemyKing;
import chessrogue.pieces.enemies.EnemyPawn;
import chessrogue.pieces.player.*;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class GameManager {
    private final BoardState boardState;
    private final Queue<PieceType> playerPieceQueue;
    private Piece activePlayerPiece;
    private final List<Piece> enemyPieces;
    private Queue<Piece> enemyTurnQueue;
    private int turnCount = 1;
    private int abilityCooldown = 0;

    public GameManager(BoardState boardState) {
        this.boardState = boardState;
        this.playerPieceQueue = new LinkedList<>();
        this.enemyPieces = new ArrayList<>();
        this.enemyTurnQueue = new LinkedList<>();
        setupInitialState();
    }

    private void setupInitialState() {
        playerPieceQueue.add(PieceType.KING);
        playerPieceQueue.add(PieceType.ROOK);
        playerPieceQueue.add(PieceType.KNIGHT);
        playerPieceQueue.add(PieceType.BISHOP);
        playerPieceQueue.add(PieceType.QUEEN);

        Point playerStart = boardState.findFirstWalkableTile();
        if (playerStart != null) {
            spawnNextPlayerPiece(playerStart.x, playerStart.y);
        }

        Point enemyStart = boardState.findFurthestWalkableTile(playerStart);
        if (enemyStart != null) {
            EnemyKing enemyKing = new EnemyKing(enemyStart.x, enemyStart.y);
            boardState.addPiece(enemyKing);
            enemyPieces.add(enemyKing);

            if (boardState.isWalkable(enemyStart.x - 1, enemyStart.y - 1)) {
                EnemyPawn enemyPawn = new EnemyPawn(enemyStart.x - 1, enemyStart.y - 1);
                boardState.addPiece(enemyPawn);
                enemyPieces.add(enemyPawn);
            }
        }
        boardState.updateAllVisibility(Team.PLAYER);
    }

    public void startPlayerTurn(Piece movedPiece, int newX, int newY) {
        if (movedPiece.getTeam() != Team.PLAYER || movedPiece != activePlayerPiece) {
            return;
        }

        Piece targetOccupant = boardState.getPieceAt(newX, newY);
        if (targetOccupant != null) {
            boardState.removePiece(targetOccupant);
            enemyPieces.remove(targetOccupant);
        }

        boardState.removePiece(movedPiece);

        spawnNextPlayerPiece(newX, newY);

        enemyTurnQueue.clear();
        enemyTurnQueue.addAll(new ArrayList<>(enemyPieces));
        processAllEnemyTurns();
    }

    public void passTurn() {
        // This method allows the player to pass their turn without making a move.
        enemyTurnQueue.clear();
        enemyTurnQueue.addAll(new ArrayList<>(enemyPieces));
        processAllEnemyTurns();
    }

    private void processAllEnemyTurns() {
        while(!enemyTurnQueue.isEmpty()) {
            processNextEnemyTurn();
        }
        boardState.updateAllVisibility(Team.PLAYER);
        turnCount++;
        if (abilityCooldown > 0) {
            abilityCooldown--;
        }
    }

    public boolean processNextEnemyTurn() {
        if (enemyTurnQueue.isEmpty()) {
            return false;
        }

        Piece enemy = enemyTurnQueue.poll();
        if (boardState.getPieces().contains(enemy)) {
            enemy.takeTurn(boardState, this);
        }
        return true;
    }

    public void triggerPlayerAbility() {
        if (activePlayerPiece != null && abilityCooldown == 0) {
            activePlayerPiece.useAbility(boardState);
            abilityCooldown = 3; // Set cooldown for 3 turns
        }
    }

    private void spawnNextPlayerPiece(int x, int y) {
        PieceType nextType = playerPieceQueue.poll();
        if (nextType == null) return;
        activePlayerPiece = createPiece(nextType, x, y);
        boardState.addPiece(activePlayerPiece);
        playerPieceQueue.add(nextType);
    }

    private Piece createPiece(PieceType type, int x, int y) {
        switch (type) {
            case KING: return new King(x, y);
            case QUEEN: return new Queen(x, y);
            case ROOK: return new Rook(x, y);
            case BISHOP: return new Bishop(x, y);
            case KNIGHT: return new Knight(x, y);
            case PAWN: return new Pawn(x, y);
            default: return null;
        }
    }

    public Piece getActivePlayerPiece() { return activePlayerPiece; }
    public Queue<PieceType> getPlayerPieceQueue() { return playerPieceQueue; }
    public int getTurnCount() { return turnCount; }
    public int getAbilityCooldown() { return abilityCooldown; }
    public List<Piece> getEnemyPieces() { return enemyPieces; }
}
