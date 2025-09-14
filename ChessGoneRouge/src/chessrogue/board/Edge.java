package chessrogue.board;

import java.awt.Point;

public class Edge {
    public Point from, to;
    public double distance;
    public Edge(Point from, Point to, double distance) {
        this.from = from;
        this.to = to;
        this.distance = distance;
    }
}
