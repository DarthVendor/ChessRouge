package chessrogue.board;

import java.awt.Point;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class BoardGeneration {

    private final BoardConfig config;
    private final int width;
    private final int height;
    private Tile[][] tiles;
    private int roomCount;
    private int coveredTiles;

    public BoardGeneration(BoardConfig config) {
        this.config = config;
        this.width = config.width;
        this.height = config.height;
        this.tiles = new Tile[width][height];
        this.roomCount = 0;
        this.coveredTiles = 0;

        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                tiles[x][y] = new Tile(x, y, TileType.WALL);
    }

    public Tile[][] generate() {
        generateRoomsUntilCoverage(config.targetCoverage, config.minRoomSize, config.maxRoomSize);
        fillEmptyChunks(config.minRoomSize, config.maxRoomSize);
        connectRoomsWithMST();
        return tiles;
    }

    private void generateRoomsUntilCoverage(double targetCoverage, int minRoomSize, int maxRoomSize) {
        int totalTiles = width * height;
        int maxFailedAttempts = config.maxRoomGenerationAttempts;
        int failedAttempts = 0;
        while ((double) coveredTiles / totalTiles < targetCoverage
                && failedAttempts < maxFailedAttempts
                && roomCount < config.maxTotalRooms) {
            int roomWidth = ThreadLocalRandom.current().nextInt(minRoomSize, maxRoomSize + 1);
            int roomHeight = ThreadLocalRandom.current().nextInt(minRoomSize, maxRoomSize + 1);
            boolean placed = generateRandomRoom(roomWidth, roomHeight, 1);
            if (!placed) failedAttempts++;
            else failedAttempts = 0;
        }
    }

    private boolean generateRandomRoom(int roomWidth, int roomHeight, int clearance) {
        if (roomCount >= config.maxTotalRooms) return false;
        int maxAttempts = config.maxRoomPlacementAttempts;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int centerX, centerY;
            if (roomCount == 0) {
                centerX = ThreadLocalRandom.current().nextInt(roomWidth / 2 + clearance, width - roomWidth / 2 - clearance);
                centerY = ThreadLocalRandom.current().nextInt(roomHeight / 2 + clearance, height - roomHeight / 2 - clearance);
            } else {
                int[] pos = getWeightedRoomPosition(roomWidth, roomHeight, clearance);
                centerX = pos[0];
                centerY = pos[1];
            }
            if (!checkRoomCollision(centerX, centerY, roomWidth, roomHeight, clearance)) {
                placeRoom(centerX, centerY, roomWidth, roomHeight);
                roomCount++;
                return true;
            }
        }
        return false;
    }

    private int[] getWeightedRoomPosition(int roomWidth, int roomHeight, int clearance) {
        int bestX = 0, bestY = 0;
        double bestWeight = -1;
        for (int i = 0; i < config.weightedPositionSamples; i++) {
            int x = ThreadLocalRandom.current().nextInt(roomWidth / 2 + clearance, width - roomWidth / 2 - clearance);
            int y = ThreadLocalRandom.current().nextInt(roomHeight / 2 + clearance, height - roomHeight / 2 - clearance);
            double weight = ThreadLocalRandom.current().nextDouble(0, 1);
            for (int rx = 0; rx < width; rx++) {
                for (int ry = 0; ry < height; ry++) {
                    Tile t = tiles[rx][ry];
                    if (t.getTileType() != TileType.WALL) {
                        int dx = x - t.getX();
                        int dy = y - t.getY();
                        if (dy == 0) weight += config.horizontalWeight;
                        if (dx == 0) weight += config.verticalWeight;
                        if (Math.abs(dx) == Math.abs(dy)) weight += config.diagonalWeight;
                    }
                }
            }
            int emptyNeighbors = 0;
            for (int ny = y - clearance; ny <= y + clearance; ny++)
                for (int nx = x - clearance; nx <= x + clearance; nx++)
                    if (isValid(nx, ny) && tiles[nx][ny].getTileType() == TileType.WALL)
                        emptyNeighbors++;
            weight += emptyNeighbors * 2.5;
            if (weight > bestWeight) {
                bestWeight = weight;
                bestX = x;
                bestY = y;
            }
        }
        return new int[]{bestX, bestY};
    }

    private boolean checkRoomCollision(int centerX, int centerY, int roomWidth, int roomHeight, int clearance) {
        int startX = centerX - roomWidth / 2 - clearance;
        int startY = centerY - roomHeight / 2 - clearance;
        int endX = centerX + (roomWidth - 1) / 2 + clearance;
        int endY = centerY + (roomHeight - 1) / 2 + clearance;
        for (int y = startY; y <= endY; y++)
            for (int x = startX; x <= endX; x++)
                if (isValid(x,y) && tiles[x][y].getTileType() != TileType.WALL)
                    return true;
        return false;
    }

    private void placeRoom(int centerX, int centerY, int roomWidth, int roomHeight) {
        int startX = centerX - roomWidth / 2;
        int startY = centerY - roomHeight / 2;
        for (int y = startY; y < startY + roomHeight; y++)
            for (int x = startX; x < startX + roomWidth; x++)
                if (isValid(x,y) && tiles[x][y].getTileType() == TileType.WALL) {
                    tiles[x][y].setTileType(TileType.FLOOR);
                    coveredTiles++;
                }
    }

    private void fillEmptyChunks(int minRoomSize, int maxRoomSize) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (tiles[x][y].getTileType() != TileType.WALL || roomCount >= config.maxTotalRooms) continue;
                int maxWidth = 0;
                for (int wx = x; wx < width && tiles[wx][y].getTileType() == TileType.WALL; wx++) maxWidth++;
                int maxHeight = 0;
                for (int hy = y; hy < height; hy++) {
                    boolean emptyRow = true;
                    for (int hx = x; hx < x + maxWidth; hx++) {
                        if (!isValid(hx, hy) || tiles[hx][hy].getTileType() != TileType.WALL) {
                            emptyRow = false;
                            break;
                        }
                    }
                    if (!emptyRow) break;
                    maxHeight++;
                }
                if (maxWidth >= minRoomSize && maxHeight >= minRoomSize) {
                    int roomWidth = Math.min(ThreadLocalRandom.current().nextInt(minRoomSize, Math.min(maxWidth, maxRoomSize) + 1), maxWidth);
                    int roomHeight = Math.min(ThreadLocalRandom.current().nextInt(minRoomSize, Math.min(maxHeight, maxRoomSize) + 1), maxHeight);
                    placeRoom(x + roomWidth / 2, y + roomHeight / 2, roomWidth, roomHeight);
                    roomCount++;
                }
            }
        }
    }

    private void connectRoomsWithMST() {
        if (roomCount <= 1) return;
        List<Point> roomCenters = findRoomCenters();
        if (roomCenters.size() <= 1) return;
        List<Edge> allEdges = new ArrayList<>();
        for (int i = 0; i < roomCenters.size(); i++) {
            for (int j = i + 1; j < roomCenters.size(); j++) {
                Point p1 = roomCenters.get(i);
                Point p2 = roomCenters.get(j);
                allEdges.add(new Edge(p1, p2, p1.distanceSq(p2)));
            }
        }
        List<Edge> mstEdges = new ArrayList<>();
        Set<Point> visited = new HashSet<>();
        if (!roomCenters.isEmpty()) {
            visited.add(roomCenters.get(0));
        }
        while (visited.size() < roomCenters.size()) {
            Edge shortestEdge = allEdges.stream()
                    .filter(edge -> (visited.contains(edge.from) && !visited.contains(edge.to)) ||
                            (!visited.contains(edge.from) && visited.contains(edge.to)))
                    .min(Comparator.comparingDouble(e -> e.distance))
                    .orElse(null);
            if (shortestEdge == null) break;
            mstEdges.add(shortestEdge);
            allEdges.remove(shortestEdge);
            visited.add(shortestEdge.from);
            visited.add(shortestEdge.to);
        }
        int extraConnections = (int)(roomCount * config.extraConnectionPercentage);
        Collections.shuffle(allEdges);
        for (int i = 0; i < extraConnections && i < allEdges.size(); i++) {
            mstEdges.add(allEdges.get(i));
        }
        for (Edge edge : mstEdges) {
            carvePath(edge.from, edge.to);
        }
    }

    private List<Point> findRoomCenters() {
        List<Point> centers = new ArrayList<>();
        boolean[][] visited = new boolean[width][height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (tiles[x][y].getTileType() == TileType.FLOOR && !visited[x][y]) {
                    List<Point> roomTiles = new ArrayList<>();
                    Queue<Point> queue = new LinkedList<>();
                    queue.add(new Point(x, y));
                    visited[x][y] = true;

                    int sumX = 0;
                    int sumY = 0;
                    int count = 0;

                    while (!queue.isEmpty()) {
                        Point current = queue.poll();
                        roomTiles.add(current);
                        sumX += current.x;
                        sumY += current.y;
                        count++;

                        int[] dx = {-1, 1, 0, 0};
                        int[] dy = {0, 0, -1, 1};

                        for (int i = 0; i < 4; i++) {
                            int newX = current.x + dx[i];
                            int newY = current.y + dy[i];

                            if (isValid(newX, newY) && !visited[newX][newY] && tiles[newX][newY].getTileType() == TileType.FLOOR) {
                                visited[newX][newY] = true;
                                queue.add(new Point(newX, newY));
                            }
                        }
                    }

                    if (count > 0) {
                        centers.add(new Point(sumX / count, sumY / count));
                    }
                }
            }
        }
        return centers;
    }

    private void carvePath(Point start, Point end) {
        int x1 = start.x;
        int y1 = start.y;
        int x2 = end.x;
        int y2 = end.y;
        int pathWidth = 2;

        int currentX = x1;
        while (currentX != x2) {
            for (int i = 0; i < pathWidth; i++) {
                carveTile(currentX, y1 + i);
            }
            currentX += Integer.compare(x2, currentX);
        }

        int currentY = y1;
        while (currentY != y2) {
            for (int i = 0; i < pathWidth; i++) {
                carveTile(x2 + i, currentY);
            }
            currentY += Integer.compare(y2, currentY);
        }

        for (int i = 0; i < pathWidth; i++) {
            carveTile(x2, y2 + i);
            carveTile(x2 + i, y2);
        }
    }

    private void carveTile(int x, int y) {
        if (isValid(x, y) && tiles[x][y].getTileType() == TileType.WALL) {
            tiles[x][y].setTileType(TileType.CORRIDOR);
        }
    }

    private boolean isValid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
