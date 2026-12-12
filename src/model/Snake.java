package model;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Snake extends GameEntity {
    private final List<Position> segments;
    private Direction currentDirection;
    private Direction nextDirection;
    private boolean growPending;

    public Snake(Position startPosition, int initialLength, Direction initialDirection) {
        super(startPosition);
        this.segments = new ArrayList<>();
        this.currentDirection = initialDirection;
        this.nextDirection = initialDirection;
        this.growPending = false;
        reset(startPosition, initialLength, initialDirection);
    }

    public void reset(Position startPosition, int initialLength, Direction initialDirection) {
        segments.clear();
        this.position = new Position(startPosition.getX(), startPosition.getY());
        this.currentDirection = initialDirection;
        this.nextDirection = initialDirection;
        this.growPending = false;

        for (int i = 0; i < initialLength; i++) {
            int segX = startPosition.getX() - i * initialDirection.getDx();
            int segY = startPosition.getY() - i * initialDirection.getDy();
            segments.add(new Position(segX, segY));
        }
    }

    public void queueDirection(Direction newDirection) {
        if (newDirection == null) {
            return;
        }
        // Sprečava okretanje za 180 stepeni u istom koraku
        if (!currentDirection.isOpposite(newDirection)) {
            this.nextDirection = newDirection;
        }
    }

    public void move() {
        currentDirection = nextDirection;
        Position head = getHead();
        Position newHead = new Position(
            head.getX() + currentDirection.getDx(),
            head.getY() + currentDirection.getDy()
        );

        segments.add(0, newHead);
        this.position = newHead;

        if (growPending) {
            growPending = false;
        } else {
            segments.remove(segments.size() - 1);
        }
    }

    public void grow() {
        this.growPending = true;
    }

    public Position getHead() {
        return segments.get(0);
    }

    public List<Position> getSegments() {
        return Collections.unmodifiableList(segments);
    }

    public boolean occupies(Position pos) {
        return segments.contains(pos);
    }

    public boolean hasSelfCollision() {
        Position head = getHead();
        for (int i = 1; i < segments.size(); i++) {
            if (segments.get(i).equals(head)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void draw(Graphics2D g2d, int cellSize) {
        for (int i = 0; i < segments.size(); i++) {
            Position seg = segments.get(i);
            g2d.setColor(i == 0 ? new Color(75, 139, 190) : new Color(48, 105, 152));
            g2d.fillRoundRect(
                seg.getX() * cellSize + 1,
                seg.getY() * cellSize + 1,
                cellSize - 2,
                cellSize - 2,
                6,
                6
            );
        }
    }
}