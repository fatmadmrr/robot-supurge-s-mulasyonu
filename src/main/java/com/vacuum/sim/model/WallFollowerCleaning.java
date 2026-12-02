package com.vacuum.sim.model;

public class WallFollowerCleaning implements CleaningStrategy {

    @Override
    public Direction nextMove(Robot robot, Room room) {
        Direction forward = robot.getDirection();
        Direction right = getRight(forward);
        Direction left = getLeft(forward);
        Direction backward = getOpposite(forward);


        if (!hasAdjacentObstacle(robot, room)) {
            if (canMove(robot, forward, room)) {
                return forward;
            }
        }


        if (canMove(robot, right, room)) {
            return right;
        } else if (canMove(robot, forward, room)) {
            return forward;
        } else if (canMove(robot, left, room)) {
            return left;
        } else {
            return backward;
        }
    }

    private boolean canMove(Robot robot, Direction dir, Room room) {
        int nx = robot.getX();
        int ny = robot.getY();
        switch (dir) {
            case NORTH -> ny--;
            case EAST -> nx++;
            case SOUTH -> ny++;
            case WEST -> nx--;
        }
        if (!room.isValidCoordinate(nx, ny)) return false;
        Cell c = room.getCell(nx, ny);
        return c != null && (!c.hasObstacle() || (robot.isReturningToStation() && nx == room.getStationX() && ny == room.getStationY()));
    }

    private boolean hasAdjacentObstacle(Robot robot, Room room) {

        int[] dx = {0, 0, 1, -1, 1, 1, -1, -1};
        int[] dy = {1, -1, 0, 0, 1, -1, 1, -1};
        for (int i = 0; i < 8; i++) {
            int nx = robot.getX() + dx[i];
            int ny = robot.getY() + dy[i];
            if (!room.isValidCoordinate(nx, ny)) return true;
            Cell c = room.getCell(nx, ny);
            if (c != null && c.hasObstacle() && !(robot.isReturningToStation() && nx == room.getStationX() && ny == room.getStationY())) return true;
        }
        return false;
    }

    private Direction getRight(Direction dir) {
        return switch (dir) {
            case NORTH -> Direction.EAST;
            case EAST -> Direction.SOUTH;
            case SOUTH -> Direction.WEST;
            case WEST -> Direction.NORTH;
        };
    }

    private Direction getLeft(Direction dir) {
        return switch (dir) {
            case NORTH -> Direction.WEST;
            case EAST -> Direction.NORTH;
            case SOUTH -> Direction.EAST;
            case WEST -> Direction.SOUTH;
        };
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