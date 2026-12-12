package model;

import java.awt.Color;
import java.awt.Graphics2D;

public class NormalFood extends Food {

    public NormalFood(Position position) {
        super(position, 10);
    }

    @Override
    public void draw(Graphics2D g2d, int cellSize) {
        g2d.setColor(new Color(231, 76, 60));
        g2d.fillOval(
            position.getX() * cellSize + 3,
            position.getY() * cellSize + 3,
            cellSize - 6,
            cellSize - 6
        );
    }
}