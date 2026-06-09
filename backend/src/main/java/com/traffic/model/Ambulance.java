package com.traffic.model;

public class Ambulance extends Vehicle {
    public Ambulance(String id, Position position, String direction, String intent) {
        super(id, position, direction, intent);
        this.speed = 3.5;
        this.type = "AMBULANCE";
    }

    @Override
    public double getSpeed() {
        return 3.5;
    }
}