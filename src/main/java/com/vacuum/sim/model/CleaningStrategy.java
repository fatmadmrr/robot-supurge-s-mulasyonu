package com.vacuum.sim.model;

public interface CleaningStrategy {
    Direction nextMove(Robot robot, Room room);
}
