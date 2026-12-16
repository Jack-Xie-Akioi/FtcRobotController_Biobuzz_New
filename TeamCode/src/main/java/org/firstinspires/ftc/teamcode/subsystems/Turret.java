package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;


import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.util.constants;


@Configurable
public class Turret {

    public double SERVO_Pose =0;

    //Hardware
    private Servo left;
    private Servo right;

    //Constants
    public static double SERVO_TO_TURRET_RATIO = 1.2;

    public static double SERVO_DELTA = 0.0;

    public static int DIRECTION = -1;//determiend by Axon Servo Behavior
    public static double SERVO_MAX = 0.8;
    public static double SERVO_MIN = 0.2;
    public static double SERVO_ZERO = 0.5;

    // Which way the turret points at SERVO_ZERO, in degrees from the robot's FRONT.
    // 0 = turret faces the front of the robot, 180 = turret faces the back.
    public static double TURRET_ZERO_FACING = 180;

    private double target;//angle in degrees
    private int lastPos;
    private double pos;//servo pos value

    private boolean aimed;
    private boolean correcting;

    private double distanceToGoal; // inches, updated by aimAtGoal
    private boolean aimingUpper; // true = upper goal, false = lower goal


    public void init(HardwareMap map) {
        left = map.get(Servo.class, "turretLeft");
        left.setDirection(Servo.Direction.REVERSE);
        right = map.get(Servo.class, "turretRight");
        right.setDirection(Servo.Direction.REVERSE);
    }

    public void reset() {
        setTargetAngle(0);
    }




    public void update(double a) {
        setTargetAngle(a);
    }

    public void periodic() {
        correcting = false;
        pos = angleToServoPosition(target);
        pos = clamp(pos, SERVO_MIN, SERVO_MAX);
        hardwareUpdate(pos);
    }

    public void hardwareUpdate(double pos) {
        left.setPosition(pos + SERVO_DELTA);
        right.setPosition(pos - SERVO_DELTA);
        SERVO_Pose=pos;
    }

    public double normalizeAngle(double angle) {
        angle = angle % 360;
        if (angle > 180) {
            angle -= 360;
        } else if (angle <= -180) {
            angle += 360;
        }
        return angle;
    }

    public void setTargetAngle(double angle) {
        target = angle;
    }

    public void setManualAngle(double angle) {
        left.setPosition(angleToServoPosition(angle));
        right.setPosition(angleToServoPosition(angle));
    }

    public double angleToServoPosition(double angle) {
        return SERVO_ZERO + (angle / SERVO_TO_TURRET_RATIO) / (350);
    }

    private double clamp(double pos, double low, double high) {
        return (Math.max(low, Math.min(high, pos)));
    }

    // ================= AUTO AIM =================

    // Goal poses are made with PoseFactory (degrees for heading; goal heading isn't used).
    // All 4 goals come from ONE typed goal in constants (the LOWER RED goal):
    //   - upper goal: mirrorY (flip across y = FIELD_SIZE / 2, bottom -> top)
    //   - blue goals: mirrorX (flip across x = FIELD_SIZE / 2, right <-> left)
    // Built each time so changes on Panels apply right away.
    private Pose goalPose(constants.ALLIANCE alliance, boolean upper) {
        PoseFactory factory = PoseFactory.degrees();
        double center = constants.aim.FIELD_SIZE / 2;
        if (alliance == constants.ALLIANCE.BLUE) {
            factory = factory.mirrorX(center);
        }
        if (upper) {
            factory = factory.mirrorY(center);
        }
        return factory.of(constants.aim.RED_GOAL_X, constants.aim.RED_GOAL_Y, 0);
    }

    /*
     * Call every loop with follower.pose(), then call periodic().
     *
     * Steps:
     *   1. Turret position on the field = robot pose composed with the turret offset
     *      (compose rotates the offset by the robot heading for us)
     *   2. dx, dy = goal minus turret position
     *   3. atan2(dy, dx) = direction to goal on the FIELD
     *   4. minus robot heading = direction to goal compared to the ROBOT'S FRONT
     *   5. normalize into -180..180
     */
    public void aimAtGoal(Pose robot, constants.ALLIANCE alliance) {
        // offset measured on the robot: x = forward, y = left (inches)
        Pose offset = new Pose(constants.aim.TURRET_OFFSET_X, constants.aim.TURRET_OFFSET_Y, 0);
        Pose turretPose = robot.compose(offset);

        // The typed goal is the LOWER one; its mirrored partner is the UPPER one
        // Robot clearly above the mid line -> aim at upper goal
        // Robot clearly below the mid line -> aim at lower goal
        // Inside the dead zone -> keep the goal we already had (hysteresis),
        // so small pose errors near the middle don't make the turret twitch
        double midLine = constants.aim.FIELD_SIZE / 2;
        double buffer = constants.aim.GOAL_SWITCH_BUFFER;
        if (robot.y() > midLine + buffer) {
            aimingUpper = true;
        } else if (robot.y() < midLine - buffer) {
            aimingUpper = false;
        }
        Pose goal = goalPose(alliance, aimingUpper);

        double dx = goal.x() - turretPose.x();
        double dy = goal.y() - turretPose.y();
        distanceToGoal = turretPose.distance(goal);

        double fieldAngle = Math.toDegrees(Math.atan2(dy, dx));
        double robotAngle = fieldAngle - Math.toDegrees(robot.heading()); // pose heading is radians

        // robotAngle is measured from the robot's FRONT, but the turret's 0 points
        // TURRET_ZERO_FACING degrees away, so subtract it to get the turret's own angle
        double turretAngle = robotAngle - TURRET_ZERO_FACING;

        setTargetAngle(DIRECTION * normalizeAngle(turretAngle));
    }

    public double getTargetAngle() {
        return target;
    }

    // true = aiming at the upper goal, false = the lower goal
    public boolean isAimingUpper() {
        return aimingUpper;
    }

    public double getDistanceToGoal() {
        return distanceToGoal;
    }
}
