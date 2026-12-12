package model;

public abstract class GameEntity implements Drawable {
    protected Position position;

    protected GameEntity(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }
}