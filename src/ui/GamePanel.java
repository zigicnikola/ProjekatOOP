package ui;

import engine.GameEngine;
import engine.GameState;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import javax.swing.Timer;
import model.Direction;
import model.Food;

public class GamePanel extends JPanel implements ActionListener {
    private static final int CELL_SIZE = 25;
    private static final int GRID_COLS = 24;
    private static final int GRID_ROWS = 24;

    private final GameEngine engine;
    private final Timer timer;

    public GamePanel() {
        this.engine = new GameEngine(GRID_COLS, GRID_ROWS);
        this.setPreferredSize(new Dimension(GRID_COLS * CELL_SIZE, GRID_ROWS * CELL_SIZE));
        this.setBackground(new Color(84, 196, 84));
        this.setFocusable(true);

        this.timer = new Timer(engine.getDifficulty().getDelayMs(), this);
        this.timer.start();

        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e.getKeyCode());
            }
        });
    }

    private void handleKeyPress(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> engine.setDirection(Direction.UP);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> engine.setDirection(Direction.DOWN);
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> engine.setDirection(Direction.LEFT);
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> engine.setDirection(Direction.RIGHT);
            case KeyEvent.VK_P -> engine.togglePause();
            case KeyEvent.VK_T -> {
                if (engine.getState() != GameState.RUNNING) {
                    engine.cycleDifficulty();
                    timer.setDelay(engine.getDifficulty().getDelayMs());
                }
            }
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE, KeyEvent.VK_R -> {
                if (engine.getState() != GameState.RUNNING) {
                    timer.setDelay(engine.getDifficulty().getDelayMs());
                    engine.startNewGame();
                }
            }
            default -> { }
        }
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        timer.setDelay(engine.getDifficulty().getDelayMs());
        engine.update();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2d);
        
        if (engine.getWall() != null) {
            engine.getWall().draw(g2d, CELL_SIZE);
        }

        Food food = engine.getCurrentFood();
        if (food != null) {
            food.draw(g2d, CELL_SIZE);
        }

        engine.getSnake().draw(g2d, CELL_SIZE);
        drawHud(g2d);

        if (engine.getState() == GameState.MENU) {
            drawOverlay(
                g2d,
                "SNAKE OOP",
                "ENTER / SPACE - Start | T - Težina (" + engine.getDifficulty().getLabel() + ")",
                "Strelice / WASD za kretanje | P za pauzu"
            );
        } else if (engine.getState() == GameState.PAUSED) {
            drawOverlay(
                g2d,
                "PAUZA",
                "Pritisni P za nastavak",
                "R za novi početak"
            );
        } else if (engine.getState() == GameState.GAME_OVER) {
            drawOverlay(
                g2d,
                "KRAJ IGRE",
                "Poeni: " + engine.getScore() + " | Rekord: " + engine.getHighScore(),
                "ENTER / R za novu igru | T za promenu težine"
            );
        }
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(new Color(34, 37, 46));
        for (int x = 0; x <= GRID_COLS; x++) {
            g2d.drawLine(x * CELL_SIZE, 0, x * CELL_SIZE, GRID_ROWS * CELL_SIZE);
        }
        for (int y = 0; y <= GRID_ROWS; y++) {
            g2d.drawLine(0, y * CELL_SIZE, GRID_COLS * CELL_SIZE, y * CELL_SIZE);
        }
    }

    private void drawHud(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString(
            "Poeni: " + engine.getScore()
                + "   Rekord: " + engine.getHighScore()
                + "   Težina: " + engine.getDifficulty().getLabel(),
            12,
            22
        );
    }

    private void drawOverlay(Graphics2D g2d, String title, String line1, String line2) {
        g2d.setColor(new Color(0, 0, 0, 165));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 32));
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, getHeight() / 2 - 30);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 15));
        int line1Width = g2d.getFontMetrics().stringWidth(line1);
        g2d.drawString(line1, (getWidth() - line1Width) / 2, getHeight() / 2 + 10);

        int line2Width = g2d.getFontMetrics().stringWidth(line2);
        g2d.drawString(line2, (getWidth() - line2Width) / 2, getHeight() / 2 + 35);
    }
}