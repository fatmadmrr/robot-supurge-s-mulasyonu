package com.vacuum.sim.model;

public class Robot {
    private int x;
    private int y;
    private Direction direction;
    private double batteryLevel;
    private CleaningStrategy cleaningStrategy;
    private boolean returningToStation;

    public Robot(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.direction = Direction.EAST; // Başlangıç yönü
        this.batteryLevel = 100.0;       // Tam dolu batarya
        this.cleaningStrategy = new RandomCleaning();
        this.returningToStation = false;
    }
    public void step(Room room) {


        if (x == room.getStationX() && y == room.getStationY() && returningToStation) {
            batteryLevel += 5.0;
            if (batteryLevel >= 100.0) {
                batteryLevel = 100.0;
                returningToStation = false;
                this.cleaningStrategy = null;
            }
            return;
        }

        if (batteryLevel <= 0) {
            batteryLevel = 0;
            System.out.println("[UYARI] Robotun şarjı bitti ve yolda kaldı!");
            return;
        }


        if (batteryLevel <= 15.0 && !returningToStation) {
            returningToStation = true;
            this.cleaningStrategy = new GoToStation();
        }


        if (cleaningStrategy != null) {
            Direction nextDir = cleaningStrategy.nextMove(this, room);
            this.direction = nextDir;

            int nextX = x;
            int nextY = y;
            switch (direction) {
                case NORTH -> nextY--;
                case SOUTH -> nextY++;
                case EAST  -> nextX++;
                case WEST  -> nextX--;
            }

            if (room.isValidCoordinate(nextX, nextY)) {
                Cell nextCell = room.getCell(nextX, nextY);

                boolean isTargetStation = (returningToStation && nextX == room.getStationX() && nextY == room.getStationY());

                if (nextCell != null && (!nextCell.hasObstacle() || isTargetStation)) {

                    this.x = nextX;
                    this.y = nextY;

                    if (nextCell.getDirt() != DirtType.NONE) {
                        nextCell.setDirt(DirtType.NONE);
                    }
                    nextCell.setCleaned(true);


                    if (returningToStation) {
                        batteryLevel -= 0.2;
                    } else {
                        batteryLevel -= 0.8;
                    }

                } else {
                    batteryLevel -= 0.1;
                }
            }


            if (batteryLevel < 0) {
                batteryLevel = 0;
            }
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public double getBatteryLevel() { return batteryLevel; }
    public CleaningStrategy getCleaningStrategy() { return cleaningStrategy; }

    public void setReturningToStation(boolean returningToStation) {
        this.returningToStation = returningToStation;
    }

    public void setCleaningStrategy(CleaningStrategy strategy) { this.cleaningStrategy = strategy; }
    public boolean isReturningToStation() { return returningToStation; }
}