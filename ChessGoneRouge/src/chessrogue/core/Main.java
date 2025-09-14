package chessrogue.core;

import chessrogue.board.BoardConfig;
import chessrogue.board.BoardState;
import chessrogue.board.BoardGeneration;
import chessrogue.board.Tile;
import chessrogue.ui.BoardUI;
import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        BoardConfig config = new BoardConfig();
        BoardGeneration boardGenerator = new BoardGeneration(config);
        Tile[][] tiles = boardGenerator.generate();
        BoardState boardState = new BoardState(tiles, config.width, config.height);

        GameManager gameManager = new GameManager(boardState);

        JFrame frame = new JFrame("Chess: The Roguelike");
        BoardUI panel = new BoardUI(gameManager, boardState);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
