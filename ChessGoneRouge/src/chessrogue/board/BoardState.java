package chessrogue.board;

import chessrogue.pieces.Piece;
import chessrogue.pieces.Team;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class BoardState {
    private final int width;
    private final int height;
    private final Tile[][] tiles;
    private final List<Piece> pieces;

    public static class Edge {
        public Point from, to;
        public double distance;
        Edge(Point from, Point to, double distance) {
            this.from = from;
            this.to = to;
            this.distance = distance;
        }
    }

    public BoardState(Tile[][] tiles, int width, int height) {
        this.tiles = tiles;
        this.width = width;
        this.height = height;
        this.pieces = new ArrayList<>();
    }

    public void addPiece(Piece piece) {
        if (isValid(piece.getX(), piece.getY()) && getPieceAt(piece.getX(), piece.getY()) == null) {
            pieces.add(piece);
            tiles[piece.getX()][piece.getY()].setOccupant(piece);
        }
    }

    public void removePiece(Piece piece) {
        if (piece == null) return;
        pieces.remove(piece);
        if (isValid(piece.getX(), piece.getY()) && tiles[piece.getX()][piece.getY()].getOccupant() == piece) {
            tiles[piece.getX()][piece.getY()].setOccupant(null);
        }
    }

    public Piece getPieceAt(int x, int y) {
        if (!isValid(x, y)) return null;
        return tiles[x][y].getOccupant();
    }

    public void movePiece(Piece piece, int newX, int newY) {
        if (piece == null || !isValid(newX, newY)) return;

        Piece targetOccupant = getPieceAt(newX, newY);
        if (targetOccupant != null) {
            removePiece(targetOccupant);
        }

        tiles[piece.getX()][piece.getY()].setOccupant(null);
        piece.moveTo(newX, newY);
        tiles[newX][newY].setOccupant(piece);
    }

    public void updateAllVisibility(Team team) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[x][y].setVisible(false);
            }
        }
        for (Piece piece : pieces) {
            if (piece.getTeam() == team) {
                piece.reveal(this);
            }
        }
    }

    public boolean isValid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public boolean isWalkable(int x, int y) {
        return isValid(x, y) && tiles[x][y].getTileType() != TileType.WALL;
    }

    public boolean isWalkableAndUnoccupiedByAlly(int x, int y, Team movingPieceTeam) {
        if (!isWalkable(x,y)) return false;
        Piece occupant = getPieceAt(x, y);
        return occupant == null || occupant.getTeam() != movingPieceTeam;
    }

    public Point findFirstWalkableTile() {
        for (int y = 0; y < getHeight(); y++) {
            for (int x = 0; x < getWidth(); x++) {
                if (isWalkable(x, y)) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    public Point findFurthestWalkableTile(Point from) {
        if (from == null) return findFirstWalkableTile();
        Point furthest = null;
        double maxDist = -1;
        for (int y = 0; y < getHeight(); y++) {
            for (int x = 0; x < getWidth(); x++) {
                if (isWalkable(x, y)) {
                    double dist = from.distanceSq(x, y);
                    if (dist > maxDist) {
                        maxDist = dist;
                        furthest = new Point(x, y);
                    }
                }
            }
        }
        return furthest;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Tile[][] getTiles() { return tiles; }
    public List<Piece> getPieces() { return pieces; }
}
