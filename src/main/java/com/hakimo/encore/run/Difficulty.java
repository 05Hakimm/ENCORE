package com.hakimo.encore.run;

public enum Difficulty {
    EASY(46, 204, 64),
    NORMAL(52, 120, 246),
    HARD(155, 48, 210),
    VERY_HARD(210, 30, 30),
    ENDGAME(20, 20, 20);

    private final int red;
    private final int green;
    private final int blue;

    Difficulty(int red, int green, int blue) {
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    public int getRed() { return red; }
    public int getGreen() { return green; }
    public int getBlue() { return blue; }
}