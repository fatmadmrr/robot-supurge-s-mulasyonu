package com.vacuum.sim.model;

public class Cell {
    private final int x;
    private final int y;
    private boolean hasObstacle;
    private String obstacleType; // YENİ: Engelin (mobilyanın) adını tutacak değişken
    private DirtType dirt;
    private boolean isCleaned;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.hasObstacle = false;
        this.obstacleType = "none";
        this.dirt = DirtType.NONE;
        this.isCleaned = false;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public boolean hasObstacle() { return hasObstacle; }
    public String getObstacleType() { return obstacleType; }

    // İŞTE HATAYI ÇÖZEN YENİ METOT: Artık hem engeli hem de adını aynı anda kaydediyor
    public void setObstacle(boolean hasObstacle, String obstacleType) {
        this.hasObstacle = hasObstacle;
        this.obstacleType = obstacleType;
    }

    public DirtType getDirt() { return dirt; }
    public void setDirt(DirtType dirt) { this.dirt = dirt; }

    public boolean isCleaned() { return isCleaned; }
    public void setCleaned(boolean cleaned) { this.isCleaned = cleaned; }

    public void clean() {
        this.dirt = DirtType.NONE;
        this.isCleaned = true;
    }
}