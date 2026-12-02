package com.vacuum.sim.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomCleaning implements CleaningStrategy {
    private final Random rand = new Random();

    @Override
    public Direction nextMove(Robot robot, Room room) {
        Direction currentDir = robot.getDirection();

        // %95 ihtimalle düz git! (Dar mobilya aralarından hızla ve uzun hatlar çizerek çıkması için)
        if (canMove(robot, currentDir, room) && rand.nextDouble() < 0.95) {
            return currentDir;
        }

        // Önü kapalıysa veya %5'lik yön değiştirme tuttuysa YENİ YÖN seç
        List<Direction> validDirections = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (canMove(robot, dir, room)) {
                validDirections.add(dir);
            }
        }

        // Çıkmaz sokaktaysa mecburen geri dön
        if (validDirections.isEmpty()) {
            return getOpposite(currentDir);
        }

        // Birden fazla seçenek varsa, geldiği yöne dönmesini engelle (Ping-pong etkisini sıfırlar)
        if (validDirections.size() > 1) {
            validDirections.remove(getOpposite(currentDir));
        }

        return validDirections.get(rand.nextInt(validDirections.size()));
    }

    private boolean canMove(Robot robot, Direction dir, Room room) {
        int nx = robot.getX();
        int ny = robot.getY();
        switch (dir) {
            case NORTH -> ny--;
            case SOUTH -> ny++;
            case EAST  -> nx++;
            case WEST  -> nx--;
        }
        if (!room.isValidCoordinate(nx, ny)) return false;
        Cell c = room.getCell(nx, ny);
        return c != null && (!c.hasObstacle() || (robot.isReturningToStation() && nx == room.getStationX() && ny == room.getStationY()));
    }

    private Direction getOpposite(Direction dir) {
        return switch (dir) {
            case NORTH -> Direction.SOUTH;
            case SOUTH -> Direction.NORTH;
            case EAST -> Direction.WEST;
            case WEST -> Direction.EAST;
        };
    }
}