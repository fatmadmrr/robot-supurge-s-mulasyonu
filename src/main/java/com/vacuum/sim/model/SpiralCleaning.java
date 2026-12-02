package com.vacuum.sim.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpiralCleaning implements CleaningStrategy {
    private int currentTargetLength = 1;
    private int stepsMovedInCurrentDir = 0;
    private int consecutiveTurns = 0;
    private final Random rand = new Random();

    @Override
    public Direction nextMove(Robot robot, Room room) {
        Direction currentDir = robot.getDirection();

        // 1. Düz gitme hakkımız var mı kontrol et
        if (stepsMovedInCurrentDir < currentTargetLength && canMove(robot, currentDir, room)) {
            stepsMovedInCurrentDir++;
            return currentDir;
        }

        // 2. Hedefe ulaştıysak sağa dön
        if (stepsMovedInCurrentDir >= currentTargetLength) {
            Direction rightDir = getRight(currentDir);
            if (canMove(robot, rightDir, room)) {
                consecutiveTurns++;
                if (consecutiveTurns % 2 == 0) {
                    currentTargetLength++;
                }
                stepsMovedInCurrentDir = 1;
                return rightDir;
            }
        }

        // 3. Önümüz VEYA sağımız tıkalıysa (Sarmal bozulduysa)
        currentTargetLength = 1;
        stepsMovedInCurrentDir = 1;
        consecutiveTurns = 0;

        List<Direction> validDirs = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (canMove(robot, dir, room)) {
                validDirs.add(dir);
            }
        }

        // Kilitlendiyse geri dön
        if (validDirs.isEmpty()) {
            return getOpposite(currentDir);
        }

        // Mobilya etrafında dolanabilmesi için girdiği yoldan geri çıkmasını engelle
        Direction opposite = getOpposite(currentDir);
        if (validDirs.size() > 1) {
            validDirs.remove(opposite);
        }

        return validDirs.get(rand.nextInt(validDirs.size()));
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
        return c != null && !c.hasObstacle();
    }

    private Direction getRight(Direction dir) {
        return switch (dir) {
            case NORTH -> Direction.EAST;
            case EAST  -> Direction.SOUTH;
            case SOUTH -> Direction.WEST;
            case WEST  -> Direction.NORTH;
        };
    }

    private Direction getOpposite(Direction dir) {
        return switch (dir) {
            case NORTH -> Direction.SOUTH;
            case SOUTH -> Direction.NORTH;
            case EAST  -> Direction.WEST;
            case WEST  -> Direction.EAST;
        };
    }
}