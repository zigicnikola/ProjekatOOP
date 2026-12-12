package model;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Wall implements Drawable {
    private List<Position> segments;

    public Wall(List<Position> segments) {
        this.segments = new ArrayList<>(segments);
    }

    public void setSegments(List<Position> segments) {
        this.segments = new ArrayList<>(segments);
    }

    public List<Position> getSegments() {
        return Collections.unmodifiableList(segments);
    }

    public boolean occupies(Position pos) {
        return pos != null && segments.contains(pos);
    }

    @Override
    public void draw(Graphics2D g2d, int cellSize) {
        g2d.setColor(new Color(149, 165, 166));
        for (Position seg : segments) {
            g2d.fillRect(
                seg.getX() * cellSize + 1,
                seg.getY() * cellSize + 1,
                cellSize - 2,
                cellSize - 2
            );
            g2d.setColor(new Color(127, 140, 141));
            g2d.drawRect(
                seg.getX() * cellSize + 1,
                seg.getY() * cellSize + 1,
                cellSize - 3,
                cellSize - 3
            );
            g2d.setColor(new Color(149, 165, 166));
        }
    }
}