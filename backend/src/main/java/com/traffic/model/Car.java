package com.traffic.model;

public class Car extends Vehicle {
    public Car(String id, Position position, String direction, String intent) {
        super(id, position, direction, intent);
        this.speed = 2.0;
        this.type = "CAR";
    }

    @Override
    public double getSpeed() {
        return 2.0;
    }
}