package org.example.basic;

public class Drone {
    private int x;
    private int y;
    private char orientation; // N, S, E, W
    private String commands;

    public Drone(int x, int y, char orientation, String commands) {
        this.x = x;
        this.y = y;
        this.orientation = orientation;
        this.commands = commands;
    }

    public void move(char command, Map map){
        switch (command){
            case 'L' :
                turnLeft();
                break;
            case 'R' :
                turnRight();
                break;
            case 'M' :
                moveForward(map);
                break;
            case 'B' :
                moveBackward(map);
                break;
        }
    }

    public void turnLeft(){
        switch (orientation){
            case 'N' :
                this.orientation = 'W';
                break;
            case 'W' :
                this.orientation = 'S';
                break;
            case 'S' :
                this.orientation = 'E';
                break;
            case 'E' :
                this.orientation = 'N';
                break;
        }
    }

    public void turnRight(){
        switch (orientation){
            case 'N' :
                this.orientation = 'E';
                break;
            case 'E' :
                this.orientation = 'S';
                break;
            case 'S' :
                this.orientation = 'W';
                break;
            case 'W' :
                this.orientation = 'N';
                break;
        }
    }

    public void moveForward(Map map){
        int newX = x;
        int newY = y;

        switch(orientation){
            case 'N' :
                newY++;
                break;
            case 'S' :
                newY--;
                break;
            case 'E' :
                newX++;
                break;
            case 'W' :
                newX--;
                break;
        }

        newX = map.wrapX(newX);
        newY = map.wrapY(newY);

        if(!map.isBlocked(newX, newY)){
            this.x = newX;
            this.y = newY;
        }

    }

    public void moveBackward(Map map){
        int newX = x;
        int newY = y;

        switch(orientation){
            case 'N' :
                newY--;
                break;
            case 'S' :
                newY++;
                break;
            case 'E' :
                newX--;
                break;
            case 'W' :
                newX++;
                break;
        }

        newX = map.wrapX(newX);
        newY = map.wrapY(newY);

        if(!map.isBlocked(newX, newY)){
            this.x = newX;
            this.y = newY;
        }
    }

    public String getPosition(){
        return x + " " + " " + y + " " + orientation;
    }

    public char getDisplayChar(){
        switch(orientation){
            case 'N' :
                return '^';
            case 'S' :
                return 'v';
            case 'E' :
                return '>';
            case 'W' :
                return '<';
            default:
                return ' ';
        }
    }

    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    public char getOrientation(){
        return orientation;
    }
    public String getCommands(){
        return commands;
    }
}
