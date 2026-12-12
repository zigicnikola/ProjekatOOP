package model;

public abstract class Food extends GameEntity {
    protected int points;

    protected Food(Position position, int points) {
        super(position);
        this.points = points;
    }

    public int getPoints() {
        return points;
    }
}