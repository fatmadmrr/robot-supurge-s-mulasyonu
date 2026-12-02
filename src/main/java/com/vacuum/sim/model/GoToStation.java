package com.vacuum.sim.model;

import java.util.List;

public class GoToStation implements CleaningStrategy {

    @Override
    public Direction nextMove(Robot robot, Room room) {
        int currentX = robot.getX();
        int currentY = robot.getY();
        int stationX = room.getStationX();
        int stationY = room.getStationY();

        // Robot zaten şarj istasyonuna ulaştıysa mevcut yönünü korusun (veya dursun)
        if (currentX == stationX && currentY == stationY) {
            return robot.getDirection();
        }

        // BFS / A* ile en kısa yolu buluyoruz
        List<Cell> path = room.findShortestPath(currentX, currentY, stationX, stationY);

        if (path != null && !path.isEmpty()) {
            // Güvenli hücre seçimi: Eğer ilk hücre robotun şu anki hücesiyse bir sonrakini al
            Cell nextCell = path.get(0);
            if (nextCell.getX() == currentX && nextCell.getY() == currentY && path.size() > 1) {
                nextCell = path.get(1);
            }

            int nextX = nextCell.getX();
            int nextY = nextCell.getY();

            // Koordinat kıyaslaması ile yön tayini
            if (nextY < currentY) return Direction.NORTH;
            if (nextY > currentY) return Direction.SOUTH;
            if (nextX > currentX) return Direction.EAST;
            if (nextX < currentX) return Direction.WEST;
        }

        // Yol bulunamazsa robotun şu anki yönünü döndür (Duvara çarpmayı önlemek için)
        return robot.getDirection();
    }
}