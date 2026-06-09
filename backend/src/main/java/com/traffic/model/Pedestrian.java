package com.traffic.model;

public class Pedestrian {
    private String id;
    private Position position;
    private String direction; // "NORTH", "SOUTH", "EAST", "WEST"
    private boolean walking;

    public Pedestrian(String id, Position position, String direction) {
        this.id = id;
        this.position = position;
        this.direction = direction;
        this.walking = true;
    }

    public void move() {
        double speed = 0.8;
        if (walking) {
            switch (direction) {
                case "NORTH": position.setY(position.getY() - speed); break;
                case "SOUTH": position.setY(position.getY() + speed); break;
                case "EAST":  position.setX(position.getX() + speed); break;
                case "WEST":  position.setX(position.getX() - speed); break;
            }
        }
    }

    // Getters
    public String getId() { return id; }
    public Position getPosition() { return position; }
    public String getDirection() { return direction; }
}
