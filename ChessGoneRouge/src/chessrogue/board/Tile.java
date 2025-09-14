package chessrogue.board;

import chessrogue.pieces.Piece;

public class Tile {
    private final int xCoordinate;
    private final int yCoordinate;
    private TileType tileType;
    private Piece occupant;
    private boolean visible;
    private boolean isBreakable;

    public Tile(int x, int y, TileType tileType) {
        this.xCoordinate = x;
        this.yCoordinate = y;
        this.tileType = tileType;
        this.occupant = null;
        this.visible = false;
        this.isBreakable = false;
    }

    public int getX() { return xCoordinate; }
    public int getY() { return yCoordinate; }
    public TileType getTileType() { return tileType; }
    public Piece getOccupant() { return occupant; }
    public boolean isVisible() { return visible; }
    public boolean isBreakable() { return isBreakable; }

    public void setTileType(TileType tileType) { this.tileType = tileType; }
    public void setOccupant(Piece piece) { this.occupant = piece; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public void setBreakable(boolean breakable) { isBreakable = breakable; }
}

