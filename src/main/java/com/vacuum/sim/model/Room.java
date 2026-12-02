package com.vacuum.sim.model;

import java.util.*;

public class Room {
    private final int width;
    private final int height;
    private final Cell[][] grid;
    private int stationX;
    private int stationY;
    private String roomType;

    public Room(int width, int height, String roomType) {
        this.width = width;
        this.height = height;
        this.roomType = roomType;
        this.grid = new Cell[width][height];
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                grid[i][j] = new Cell(i, j);

                if (i == 0 || i == width - 1 || j == 0 || j == height - 1) {
                    grid[i][j].setObstacle(true, "duvar");
                }
            }
        }

        if ("Yatak Odası".equals(roomType)) {
            buildYatakOdasi();
        } else {
            buildSalon();
        }
    }

    private void buildSalon() {
        this.setChargingStation(1, 12);
        this.addFurnitureRect(7, 1, 6, 3, "Büyük Kanepe");
        this.addFurnitureRect(3, 4, 3, 3, "Sağa Dönük Berjer"); // Solda durup sağa (sehpaya) bakacak
        this.addFurnitureRect(14, 4, 3, 3, "Sola Dönük Berjer"); // Sağda durup sola (sehpaya) bakacak
        this.addFurnitureRect(8, 5, 4, 2, "Orta Sehpa / Masa");
        this.addFurnitureRect(14, 9, 4, 4, "Yemek Masası & Sandalye");
        this.addFurnitureRect(7, 12, 5, 1, "Konsol / Kitaplık");
        this.addFurnitureRect(18, 1, 1, 4, "Konsol / Kitaplık");
        this.addFurnitureRect(1, 1, 1, 1, "Saksı Bitkisi");
        this.addFurnitureRect(18, 12, 1, 1, "Saksı Bitkisi");
    }

    private void buildYatakOdasi() {
        this.setChargingStation(1, 1);
        this.addFurnitureRect(4, 1, 3, 2, "Makyaj Masası");
        this.addFurnitureRect(13, 1, 5, 2, "Gardırop");
        this.addFurnitureRect(8, 5, 5, 6, "Çift Kişilik Yatak");
        this.addFurnitureRect(5, 5, 2, 2, "Komodin");
        this.addFurnitureRect(14, 5, 2, 2, "Komodin");
        this.addFurnitureRect(18, 12, 1, 1, "Saksı Bitkisi");
    }
    private void addFurnitureRect(int startX, int startY, int w, int h, String type) {
        for (int i = startX; i < startX + w; i++) {
            for (int j = startY; j < startY + h; j++) {
                if (isValidCoordinate(i, j)) {
                    grid[i][j].setObstacle(true, type);
                }
            }
        }
    }

    public void setChargingStation(int x, int y) {
        this.stationX = x;
        this.stationY = y;
        if (this.isValidCoordinate(x, y)) {
            // BURASI FALSE İDİ, TRUE YAPIYORUZ
            this.grid[x][y].setObstacle(true, "istasyon");
        }
    }

    public int getStationX() { return stationX; }
    public int getStationY() { return stationY; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public Cell getCell(int x, int y) {
        if (isValidCoordinate(x, y)) return grid[x][y];
        return null;
    }

    public boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    // --- İŞTE YANLIŞLIKLA SİLİNEN O HARİKA METOT BURADA ---
    public List<Cell> findShortestPath(int startX, int startY, int targetX, int targetY) {
        Cell startCell = getCell(startX, startY);
        Cell targetCell = getCell(targetX, targetY);

        if (startCell == null || targetCell == null) {
            return new ArrayList<>();
        }

        Queue<Cell> queue = new LinkedList<>();
        Set<Cell> visited = new HashSet<>();
        Map<Cell, Cell> parentMap = new HashMap<>();

        queue.add(startCell);
        visited.add(startCell);
        boolean found = false;

        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            if (current == targetCell) {
                found = true;
                break;
            }

            int[][] directions = {{0, -1}, {0, 1}, {1, 0}, {-1, 0}};
            for (int[] dir : directions) {
                int nextX = current.getX() + dir[0];
                int nextY = current.getY() + dir[1];

                if (isValidCoordinate(nextX, nextY)) {
                    Cell neighbor = getCell(nextX, nextY);
                    // Hedef nokta engel olsa bile (örneğin istasyonun kendisi), rotaya dahil et
                    if (neighbor != null && (!neighbor.hasObstacle() || (nextX == targetX && nextY == targetY)) && !visited.contains(neighbor)) {
                        queue.add(neighbor);
                        visited.add(neighbor);
                        parentMap.put(neighbor, current);
                    }
                }
            }
        }

        if (!found) {
            return new ArrayList<>();
        }

        List<Cell> path = new ArrayList<>();
        Cell curr = targetCell;
        while (curr != startCell && curr != null) {
            path.add(curr);
            curr = parentMap.get(curr);
        }
        Collections.reverse(path);
        return path;
    }
}