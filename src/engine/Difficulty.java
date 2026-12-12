package engine;

public enum Difficulty {
    EASY("Lako", 140, 0.5),
    NORMAL("Srednje", 100, 1),
    HARD("Teško", 70, 2);

    private final String label;
    private final int delayMs;
    private final double scoreMultiplier;

    Difficulty(String label, int delayMs, double scoreMultiplier) {
        this.label = label;
        this.delayMs = delayMs;
        this.scoreMultiplier = scoreMultiplier;
    }

    public String getLabel() {
        return label;
    }

    public int getDelayMs() {
        return delayMs;
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }

    public Difficulty next() {
        Difficulty[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}