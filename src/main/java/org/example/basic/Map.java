package org.example.basic;

import java.util.List;
import java.util.Random;

public class Map {
    private int width;
    private int height;
    private char[][] grid;
    private static final char OBSTACLE = '#';
    private static final char EMPTY = '.';

    public Map(int width, int height){
        this.width = width;
        this.height = height;
        this.grid = new char[width][height];
        initializedGrid();
    }

    public void initializedGrid(){
        for(int y = 0; y < height; y++){
            for (int x = 0; x < width; x++){
                grid[y][x] = EMPTY;
            }
        }
    }



    public void addObstacles(List<Drone> drones){
        Random random = new Random();
        int obstacleCount = (int)(width * height * 0.15); // 15% coverage
        int placed = 0;
        while(placed < obstacleCount){
            int x = random.nextInt(width);
            int y = random.nextInt(height);

            boolean isDronePosition = false;
            for(Drone drone: drones){
                if(drone.getX() == x && drone.getY() == y){
                    isDronePosition = true;
                    break;
                }
            }

            if(!isDronePosition && grid[y][x] == EMPTY){
                grid[y][x] = OBSTACLE;
                placed++;
            }
        }

    }

    public void displayMap(List<Drone> drones){
        //Create Temporary grid for display
        char[][] display = new char[height][width];
        for(int y=0; y<height; y++){
            for(int x=0; x<width; x++){
                display[y][x] = grid[y][x];
            }
        }
        //Place drones on display grid
        for(Drone drone: drones){
            display[drone.getY()][drone.getX()] = drone.getDisplayChar();
        }
        //Print grid (top to bottom)
        for(int y=0; y<height; y++){
            for(int x=0; x<width; x++){
                System.out.print(display[y][x]);
            }
            System.out.println();
        }
    }

    public Boolean isBlocked(int x, int y){
        return  grid[y][x] == OBSTACLE;
    }

    public int wrapX(int x){
        return ((x%width) + width) % width;
    }

    public int wrapY(int y){
        return ((y%height) + height) % height;
    }

    public void placeDrone(Drone drone){
        int x = drone.getX();
        int y = drone.getY();

        if(grid[y][x] == OBSTACLE){
            grid[y][x] = EMPTY; // remove Obstacle if drone placed there
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
