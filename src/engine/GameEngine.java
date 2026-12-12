package engine;

import java.util.Random;
import model.BonusFood;
import model.Direction;
import model.Food;
import model.NormalFood;
import model.Position;
import model.Snake;
import model.Wall;
import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private final int gridCols;
    private final int gridRows;
    private final Snake snake;
    private final Random random;

    private Food currentFood;
    private GameState state;
    private Difficulty difficulty;
    private int score;
    private int highScore;
    private int foodsEaten;
    
 // --- Nova polja u GameEngine ---
    private static final long DEFAULT_WALL_MOVE_INTERVAL_MS = 5000L; // t = 5 sekundi
    private final Wall wall;
    private final long wallMoveIntervalMs;
    private long lastWallMoveTimeMs;

    public GameEngine(int gridCols, int gridRows) {
        this.gridCols = gridCols;
        this.gridRows = gridRows;
        this.random = new Random();
        this.difficulty = Difficulty.NORMAL;
        this.state = GameState.MENU;
        this.wall = new Wall(List.of());
        this.wallMoveIntervalMs = DEFAULT_WALL_MOVE_INTERVAL_MS;
        this.lastWallMoveTimeMs = System.currentTimeMillis();

        Position start = new Position(gridCols / 2, gridRows / 2);
        this.snake = new Snake(start, 3, Direction.RIGHT);
        spawnFood();
        relocateWall();
    }

    public void startNewGame() {
        Position start = new Position(gridCols / 2, gridRows / 2);
        snake.reset(start, 3, Direction.RIGHT);
        score = 0;
        foodsEaten = 0;
        spawnFood();
        relocateWall();
        lastWallMoveTimeMs = System.currentTimeMillis();
        state = GameState.RUNNING;
    }

    public void togglePause() {
        if (state == GameState.RUNNING) {
            state = GameState.PAUSED;
        } else if (state == GameState.PAUSED) {
            lastWallMoveTimeMs = System.currentTimeMillis();
            state = GameState.RUNNING;
        }
    }

    public void cycleDifficulty() {
        difficulty = difficulty.next();
    }

    public void setDirection(Direction dir) {
        if (state == GameState.RUNNING) {
            snake.queueDirection(dir);
        }
    }

    public void update() {
        if (state != GameState.RUNNING) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastWallMoveTimeMs >= wallMoveIntervalMs) {
            relocateWall();
            lastWallMoveTimeMs = now;
        }

        snake.move();
        Position head = snake.getHead();

        // Sudar sa ivicama mreže
        if (head.getX() < 0 || head.getX() >= gridCols || head.getY() < 0 || head.getY() >= gridRows) {
            finishGame();
            return;
        }

        // Sudar sa zidom
        if (wall.occupies(head)) {
            finishGame();
            return;
        }

        // Sudar sa samim sobom
        if (snake.hasSelfCollision()) {
            finishGame();
            return;
        }

        // Provera da li je pojedena hrana
        if (currentFood != null && head.equals(currentFood.getPosition())) {
            snake.grow();
            foodsEaten++;
            int earned = (int) Math.round(currentFood.getPoints() * difficulty.getScoreMultiplier());
            score += earned;
            if (score > highScore) {
                highScore = score;
            }
            spawnFood();
        }
    }

    private void finishGame() {
        state = GameState.GAME_OVER;
    }

    private void spawnFood() {
        Position pos;
        do {
            pos = new Position(random.nextInt(gridCols), random.nextInt(gridRows));
        } while (snake.occupies(pos) || wall.occupies(pos));
        
        int x = random.nextInt(1, 10);
        
        if (x < 7) {
        	currentFood = new NormalFood(pos);
        	}
        else {
        	currentFood = new BonusFood(pos);
        	}
        

        
        /*if (foodsEaten > 0 && foodsEaten % x == 0) {
            currentFood = new BonusFood(pos);
        } else {
            currentFood = new NormalFood(pos);
        }*/
    }

    public int getGridCols() {
        return gridCols;
    }

    public int getGridRows() {
        return gridRows;
    }

    public Snake getSnake() {
        return snake;
    }

    public Food getCurrentFood() {
        return currentFood;
    }

    public GameState getState() {
        return state;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }
    
    private void relocateWall() {
        int minLength = 3;
        int maxLength = 6;
        int maxAttempts = 100;

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int length = minLength + random.nextInt(maxLength - minLength + 1);
            boolean horizontal = random.nextBoolean();

            int maxStartX = horizontal ? gridCols - length : gridCols - 1;
            int maxStartY = horizontal ? gridRows - 1 : gridRows - length;
            if (maxStartX < 0 || maxStartY < 0) {
                continue;
            }

            int startX = random.nextInt(maxStartX + 1);
            int startY = random.nextInt(maxStartY + 1);

            List<Position> candidate = new ArrayList<>();
            boolean valid = true;

            for (int i = 0; i < length; i++) {
                int px = horizontal ? startX + i : startX;
                int py = horizontal ? startY : startY + i;
                Position pos = new Position(px, py);

                if (isPositionBlockedForWall(pos)) {
                    valid = false;
                    break;
                }
                candidate.add(pos);
            }

            if (valid) {
                wall.setSegments(candidate);
                return;
            }
        }
    }

    private boolean isPositionBlockedForWall(Position pos) {
        if (snake.occupies(pos)) {
            return true;
        }
        if (currentFood != null && pos.equals(currentFood.getPosition())) {
            return true;
        }
        // Mali sigurnosni razmak oko glave zmije (2 polja) da se zid ne stvori tik ispred nosa
        Position head = snake.getHead();
        int manhattanDist = Math.abs(head.getX() - pos.getX()) + Math.abs(head.getY() - pos.getY());
        return manhattanDist <= 2;
    }

    public Wall getWall() {
        return wall;
    }
}