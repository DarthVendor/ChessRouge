package chessrogue.pieces;

public enum PieceType {
    KING('♔'),
    QUEEN('♕'),
    ROOK('♖'),
    BISHOP('♗'),
    KNIGHT('♘'),
    PAWN('♙');

    public final char unicode;

    PieceType(char unicode) {
        this.unicode = unicode;
    }
}

