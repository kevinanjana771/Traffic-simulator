package com.traffic.service;

import com.traffic.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class SimulationService {
    private List<Vehicle> vehicles = new ArrayList<>();
    private List<TrafficLight> lights = new ArrayList<>();
    private ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private int tickCount = 0;
    private int phase = 1;
    private List<Pedestrian> pedestrians = new ArrayList<>();

    public SimulationService() {
        // Initialize 12 Lights: 3 for each of 4 directions
        String[] directions = {"NORTH", "SOUTH", "EAST", "WEST"};
        String[] types = {"STRAIGHT", "LEFT", "RIGHT"};
        for (String dir : directions) {
            for (String type : types) {
                lights.add(new TrafficLight("L_" + dir + "_" + type, dir, type));
            }
        }
        
        applyPhasing();
        startSimulationLoop();
    }

    private void applyPhasing() {
        for (TrafficLight l : lights) {
            String dir = l.getControlsDirection();
            String type = l.getType();
            l.setState("RED");

            if (phase == 1) { // North-South Straight + Left (Short)
                if ((dir.equals("NORTH") || dir.equals("SOUTH")) && (type.equals("STRAIGHT") || type.equals("LEFT"))) {
                    l.setState("GREEN");
                }
            } else if (phase == 2) { // North-South Right Turn (Cross)
                if ((dir.equals("NORTH") || dir.equals("SOUTH")) && type.equals("RIGHT")) {
                    l.setState("GREEN");
                }
            } else if (phase == 3) { // East-West Straight + Left (Short)
                if ((dir.equals("EAST") || dir.equals("WEST")) && (type.equals("STRAIGHT") || type.equals("LEFT"))) {
                    l.setState("GREEN");
                }
            } else if (phase == 4) { // East-West Right Turn (Cross)
                if ((dir.equals("EAST") || dir.equals("WEST")) && type.equals("RIGHT")) {
                    l.setState("GREEN");
                }
            }
            
            if (phase == 1 || phase == 3) l.setTimer(15);
            else l.setTimer(10);
        }
    }

    private void nextPhase() {
        phase = phase % 4 + 1;
        applyPhasing();
    }

    private void startSimulationLoop() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tick();
                spawnVehicleRandomly();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 50, TimeUnit.MILLISECONDS);
    }

    private double getDistToCenter(Vehicle v) {
        if ("NORTH".equals(v.getDirection())) return v.getPosition().getY() - 500;
        if ("SOUTH".equals(v.getDirection())) return 500 - v.getPosition().getY();
        if ("EAST".equals(v.getDirection())) return 500 - v.getPosition().getX();
        if ("WEST".equals(v.getDirection())) return v.getPosition().getX() - 500;
        return 999;
    }

    private void tick() {
        tickCount++;

        if (tickCount % 20 == 0) {
            boolean phaseEnded = false;
            for (TrafficLight light : lights) {
                int t = light.getTimer();
                if (t > 0) light.setTimer(t - 1);
                else phaseEnded = true;
            }
            if (phaseEnded) nextPhase();
        }

        Vehicle emergencyVehicle = null;
        for (Vehicle v : vehicles) {
            if (v instanceof Ambulance) {
                double d = getDistToCenter(v);
                if (d > -150 && d < 500) {
                    emergencyVehicle = v;
                    break;
                }
            }
        }

        List<Vehicle> toRemove = new ArrayList<>();
        for (Vehicle v : vehicles) {
            boolean shouldStop = false;

            if (emergencyVehicle != null && v != emergencyVehicle) {
                double d = getDistToCenter(v);
                if (d > 0 && d < 200) {
                    shouldStop = true;
                }
            }

            if (!shouldStop && v != emergencyVehicle) {
                for (TrafficLight light : lights) {
                    if (light.getControlsDirection().equals(v.getDirection()) && light.getType().equals(v.getIntent())) {
                        boolean isRed = "RED".equals(light.getState());
                        boolean isYellow = "YELLOW".equals(light.getState());
                        
                        if (isRed || isYellow) {
                            double d = getDistToCenter(v);
                            // Standard stop line is at d=120. Right-turn bypass entry is at d=240.
                            double stopThreshold = ("RIGHT".equals(v.getIntent())) ? 240 : 120;
                            if (d > (stopThreshold - 10) && d < (stopThreshold + 20)) {
                                shouldStop = true;
                                break;
                            }
                        }
                    }
                }
            }

            for (Vehicle other : vehicles) {
                if (v != other && v.getDirection().equals(other.getDirection())) {
                    double dist = getDistance(v, other);
                    if (dist < 50 && isAhead(v, other)) shouldStop = true;
                }
            }

            if (!shouldStop) {
                for (Pedestrian p : pedestrians) {
                    double dist = Math.sqrt(Math.pow(v.getPosition().getX() - p.getPosition().getX(), 2) + Math.pow(v.getPosition().getY() - p.getPosition().getY(), 2));
                    if (dist < 50) {
                        shouldStop = true;
                        break;
                    }
                }
            }

            // if (phase == 1 || phase == 3) spawnPedestrians();
            // Vehicles logic ends here
            v.setStopped(shouldStop);
            v.move();

            if (v.getPosition().getX() < -150 || v.getPosition().getX() > 950 ||
                v.getPosition().getY() < -150 || v.getPosition().getY() > 950) {
                toRemove.add(v);
            }
        }
        vehicles.removeAll(toRemove);
    }

    private void spawnVehicleRandomly() {
        if (vehicles.size() < 15 && Math.random() < 0.08) {
            Random r = new Random();
            int dir = r.nextInt(4);
            int intentChoice = r.nextInt(3);
            String[] intents = {"STRAIGHT", "LEFT", "RIGHT"};
            String[] directions = {"NORTH", "SOUTH", "EAST", "WEST"};
            String direction = directions[dir];
            String intent = intents[intentChoice];
            String id = "V-" + System.currentTimeMillis();
            Position pos = getLanePosition(direction, intent);
            Vehicle v = (r.nextDouble() > 0.85) ? new Ambulance(id, pos, direction, intent) : new Car(id, pos, direction, intent);
            vehicles.add(v);
        }
    }

    private Position getLanePosition(String direction, String intent) {
        if ("NORTH".equals(direction)) {
            if ("RIGHT".equals(intent)) return new Position(480, 950);
            if ("STRAIGHT".equals(intent)) return new Position(440, 950);
            return new Position(400, 950); // LEFT
        }
        if ("SOUTH".equals(direction)) {
            if ("RIGHT".equals(intent)) return new Position(520, 50);
            if ("STRAIGHT".equals(intent)) return new Position(560, 50);
            return new Position(600, 50); // LEFT
        }
        if ("EAST".equals(direction)) {
            if ("RIGHT".equals(intent)) return new Position(50, 480);
            if ("STRAIGHT".equals(intent)) return new Position(50, 440);
            return new Position(50, 400); // LEFT
        }
        if ("WEST".equals(direction)) {
            if ("RIGHT".equals(intent)) return new Position(950, 520);
            if ("STRAIGHT".equals(intent)) return new Position(950, 560);
            return new Position(950, 600); // LEFT
        }
        return new Position(0, 0);
    }

    private double getDistance(Vehicle v1, Vehicle v2) {
        return Math.sqrt(Math.pow(v1.getPosition().getX() - v2.getPosition().getX(), 2) + 
                         Math.pow(v1.getPosition().getY() - v2.getPosition().getY(), 2));
    }

    private boolean isAhead(Vehicle v1, Vehicle v2) {
        switch(v1.getDirection()) {
            case "NORTH": return v2.getPosition().getY() < v1.getPosition().getY();
            case "SOUTH": return v2.getPosition().getY() > v1.getPosition().getY();
            case "EAST":  return v2.getPosition().getX() > v1.getPosition().getX();
            case "WEST":  return v2.getPosition().getX() < v1.getPosition().getX();
            default: return false;
        }
    }

    public List<Vehicle> getVehicles() { return vehicles; }
    public List<TrafficLight> getLights() { return lights; }
    public List<Pedestrian> getPedestrians() { return pedestrians; }
}