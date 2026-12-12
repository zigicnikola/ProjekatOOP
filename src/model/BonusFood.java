package model;

import java.awt.Color;
import java.awt.Graphics2D;

public class BonusFood extends Food {

    public BonusFood(Position position) {
        super(position, 100);
    }

    @Override
    public void draw(Graphics2D g2d, int cellSize) {
        g2d.setColor(new Color(241, 196, 15));
        g2d.fillOval(
            position.getX() * cellSize + 2,
            position.getY() * cellSize + 2,
            cellSize - 4,
            cellSize - 4
        );
    }
}