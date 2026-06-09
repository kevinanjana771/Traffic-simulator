package com.traffic.model;

public abstract class Vehicle {
    protected String id;
    protected Position position;
    protected double speed;
    protected String direction; // "NORTH", "SOUTH", "EAST", "WEST"
    protected boolean stopped;
    protected String type;
    protected String intent; // "STRAIGHT", "LEFT", "RIGHT"
    protected boolean turning = false;
    protected double turnAngle = 0;
    protected Position turnCenter;
    protected double turnRadius;
    protected double startAngle;
    protected boolean turningLeft = false;
    protected boolean turningRight = false;
    protected double angle = 0;

    public Vehicle(String id, Position position, String direction, String intent) {
        this.id = id;
        this.position = position;
        this.direction = direction;
        this.intent = intent;
        this.stopped = false;
    }

    public abstract double getSpeed();
    
    public void move() {
        if (!stopped) {
            double s = getSpeed();
            
            if (!turning && isAtIntersection()) {
                if ("LEFT".equals(intent) || "RIGHT".equals(intent)) {
                    startTurning();
                } else {
                    turning = true; // Mark as processed to prevent re-triggering
                    // STRAIGHT vehicles don't turn; they continue in the 'else' block
                }
            }

            if (turning && (turningLeft || turningRight)) {
                double rSpeed = s / turnRadius;
                double currentHeading = getDegreesForDirection(direction);
                double angleDelta = Math.toDegrees(Math.abs(turnAngle - startAngle));
                
                // Rotation during turn
                if (turningLeft) angle = currentHeading + (90 - angleDelta);
                else angle = currentHeading - (90 - angleDelta);

                if (turningLeft) turnAngle -= rSpeed;
                else turnAngle += rSpeed;

                position.setX(turnCenter.getX() + turnRadius * Math.cos(turnAngle));
                position.setY(turnCenter.getY() + turnRadius * Math.sin(turnAngle));

                if (Math.abs(turnAngle - startAngle) >= Math.PI / 2) {
                    turning = false;
                    turningLeft = false;
                    turningRight = false;
                    angle = currentHeading;
                    
                    // Snap to exact lane centers to prevent drift
                    if ("NORTH".equals(direction) || "SOUTH".equals(direction)) {
                        if (position.getX() < 420) position.setX(400);
                        else if (position.getX() < 460) position.setX(440);
                        else if (position.getX() < 500) position.setX(480);
                        else if (position.getX() < 540) position.setX(520);
                        else if (position.getX() < 580) position.setX(560);
                        else position.setX(600);
                    } else { // EAST or WEST
                        if (position.getY() < 420) position.setY(400);
                        else if (position.getY() < 460) position.setY(440);
                        else if (position.getY() < 500) position.setY(480);
                        else if (position.getY() < 540) position.setY(520);
                        else if (position.getY() < 580) position.setY(560);
                        else position.setY(600);
                    }
                }
            } else {
                angle = getDegreesForDirection(direction);
                switch (direction) {
                    case "NORTH": position.setY(position.getY() - s); break;
                    case "SOUTH": position.setY(position.getY() + s); break;
                    case "EAST":  position.setX(position.getX() + s); break;
                    case "WEST":  position.setX(position.getX() - s); break;
                }
            }
        }
    }

    private double getDegreesForDirection(String dir) {
        switch(dir) {
            case "NORTH": return 0;
            case "SOUTH": return 180;
            case "EAST": return 90;
            case "WEST": return 270;
            default: return 0;
        }
    }

    public double getAngle() { return angle; }

    private void startTurning() {
        turning = true;
        // RIGHT turns: Slip lanes Inner-to-Inner (R=140). LEFT turns: Short (R=20). STRAIGHT: Middle.
        double r = ("RIGHT".equals(intent)) ? 140 : 20; 
        this.turnRadius = r;
        
        double currentX = position.getX();
        double currentY = position.getY();

        if ("NORTH".equals(direction)) {
            if ("RIGHT".equals(intent)) {
                turningRight = true;
                turnCenter = new Position(620, 620);
                startAngle = Math.PI;
                turnAngle = Math.PI;
                direction = "EAST";
            } else {
                turningLeft = true;
                turnCenter = new Position(currentX - r, currentY);
                startAngle = 0; 
                turnAngle = 0;
                direction = "WEST";
            }
        } else if ("SOUTH".equals(direction)) {
            if ("RIGHT".equals(intent)) {
                turningRight = true;
                turnCenter = new Position(380, 380);
                startAngle = 0;
                turnAngle = 0;
                direction = "WEST";
            } else {
                turningLeft = true;
                turnCenter = new Position(currentX + r, currentY);
                startAngle = Math.PI;
                turnAngle = Math.PI;
                direction = "EAST";
            }
        } else if ("EAST".equals(direction)) {
            if ("RIGHT".equals(intent)) {
                turningRight = true;
                turnCenter = new Position(380, 380);
                startAngle = Math.PI / 2;
                turnAngle = Math.PI / 2;
                direction = "SOUTH";
            } else {
                turningLeft = true;
                turnCenter = new Position(currentX, currentY - r);
                startAngle = Math.PI/2;
                turnAngle = Math.PI/2;
                direction = "NORTH";
            }
        } else if ("WEST".equals(direction)) {
            if ("RIGHT".equals(intent)) {
                turningRight = true;
                turnCenter = new Position(620, 620);
                startAngle = -Math.PI / 2;
                turnAngle = -Math.PI / 2;
                direction = "NORTH";
            } else {
                turningLeft = true;
                turnCenter = new Position(currentX, currentY + r);
                startAngle = -Math.PI/2;
                turnAngle = -Math.PI/2;
                direction = "SOUTH";
            }
        }
    }

    private boolean isAtIntersection() {
        double x = position.getX();
        double y = position.getY();
        
        if ("NORTH".equals(direction)) {
            double target = ("RIGHT".equals(intent)) ? (620 + 140) : 620;
            return y < (target + 10) && y > (target - 5);
        }
        if ("SOUTH".equals(direction)) {
            double target = ("RIGHT".equals(intent)) ? (380 - 140) : 380;
            return y > (target - 10) && y < (target + 5);
        }
        if ("EAST".equals(direction)) {
            double target = ("RIGHT".equals(intent)) ? (380 - 140) : 380;
            return x > (target - 10) && x < (target + 5);
        }
        if ("WEST".equals(direction)) {
            double target = ("RIGHT".equals(intent)) ? (620 + 140) : 620;
            return x < (target + 10) && x > (target - 5);
        }
        return false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public Position getPosition() { return position; }
    public String getDirection() { return direction; }
    public void setStopped(boolean stopped) { this.stopped = stopped; }
    public String getType() { return type; }
    public String getIntent() { return intent; }
    public void setTurning(boolean turning) { this.turning = turning; }
}