package com.traffic.model;

public class TrafficLight {
    private String id;
    private String state; // "RED", "GREEN", "YELLOW"
    private String controlsDirection; // "NORTH", "SOUTH", "EAST", "WEST"
    private String type; // "STRAIGHT", "LEFT", "RIGHT"
    private int timer;

    public TrafficLight(String id, String controlsDirection, String type) {
        this.id = id;
        this.controlsDirection = controlsDirection;
        this.type = type;
        this.state = "RED";
        this.timer = 20;
    }

    public TrafficLight(String id, String controlsDirection) {
        this(id, controlsDirection, "STRAIGHT");
    }

    public void cycle() {
        switch (state) {
            case "RED":
                state = "GREEN";
                timer = 20;
                break;
            case "GREEN":
                state = "YELLOW";
                timer = 3;
                break;
            case "YELLOW":
            default:
                state = "RED";
                timer = 23; // Adjusted for better intersection safety
                break;
        }
    }

    public void cycle(String newState, int newTimer) {
        this.state = newState;
        this.timer = newTimer;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getState() { return state; }
    public String getControlsDirection() { return controlsDirection; }
    public String getType() { return type; }
    public int getTimer() { return timer; }
    public void setState(String state) { this.state = state; }
    public void setTimer(int timer) { this.timer = timer; }
    public void setType(String type) { this.type = type; }
}