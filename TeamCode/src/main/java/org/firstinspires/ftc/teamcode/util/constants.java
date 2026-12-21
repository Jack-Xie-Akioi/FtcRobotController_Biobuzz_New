package org.firstinspires.ftc.teamcode.util;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;


@Configurable
public class constants {

    //General Constants
    public static double NOMINAL_VOLTAGE = 12.0;

    //Intake Constants
    @Configurable
    public static class intake {
        public static double Flower_Up =0.35;
        public static double Flower_Down = 0.7;

        public static double Intakepower=1;
        public static double Transfer_Front_power=1;
        public static double Transfer_Back_power=1;

        public static double servo_up=0.24;//I'm not super used to using enum, lmk if variables like this should go here
        public static double servo_down=0.5;
        public static double servo_offset=0.02;//left and right servo offset

        // Transfer stall detection
        public static double STALL_AMPS = 5;           // TUNE: current above this = balls stuck
        public static double STALL_START_IGNORE = 0.2;   // TUNE: seconds to ignore startup current spike
        public static double STALL_CONFIRM_TIME = 0.1;  // TUNE: seconds current must stay high to count as full

        // Front stall detection
        public static double FRONT_STALL_AMPS = 2.8;           // TUNE: current above this = front balls stuck
        public static double FRONT_STALL_START_IGNORE = 0.2; // TUNE: seconds to ignore startup current spike
        public static double FRONT_STALL_CONFIRM_TIME = 0.1; // TUNE: seconds current must stay high to count as full
    }

    public enum INTAKE_PRESETS {
        //figure out how to add NO and Yes States
        ON,OFF,OUT,TRANSFER;//work out how enum works
    }

    public enum FLOWER_PRESETS{
        UP,DOWN;
    }

    @Configurable
    public enum INTAKE_EXTENSION {
        ON;
    }

    //Shooter Constants
    @Configurable
    public static class shooter {
        // Flywheel targets (set at runtime by shooter.setTarget / far())
        public static double TARGET_RPM = 0;      // actually ticks/sec, since getVelocity() returns ticks/sec
        public static double Target_Hood = 0;  // where the hood should go
        public static double Hood_pos = 0;     // where the hood is currently commanded

        // Flywheel control gains
        public static double kS = 0.065; //0.065              // TUNE: static friction power
        public static double kV = 0.00041;   //0.00039      // TUNE: power per tick/sec (starting guess = 1 / 2800 for a 6000 rpm, 28 tick/rev motor)
        public static double kP = 0.001; //0.0001          // TUNE: proportional gain on velocity error
        public static double CLAMP_NEG_POWER = 0.0; // lowest power allowed (0 = never reverse-brake the flywheel)

        // Hood servo
        public static double MIN_ANGLE = 0.1;
        public static double MAX_ANGLE = 1;

        // Stopper servo
        public static double STOP = 0.6;            // TUNE: stopper blocking the ball
        public static double PASSTHROUGH = 0.45;     // TUNE: stopper open, ball can feed into the flywheel
        public static double STOPPER_DELAY = 0.1;   // TUNE: seconds the stopper is open before the transfer starts
    }

    public enum HOOD {
        RESET, MANUAL, AUTO
    }

    public enum FLYWHEEL {
        ON, OFF
    }

    //Turret Aim Constants
    //Auto Aim Constants
    @Configurable
    public static class aim {
        public static double FIELD_SIZE = 141.5;   // field is 141.5 x 141.5 inches

        // FILL IN: Lower RED goal pose (inches, Pedro coordinates)
        public static double RED_GOAL_X = 58;
        public static double RED_GOAL_Y = 52;

        // FILL IN: turret center measured from robot center (inches)
        // x = forward (+) / back (-), y = left (+) / right (-)
        public static double TURRET_OFFSET_X = -2.0866141732283464566929133858267716535433070866142; //53mm
        public static double TURRET_OFFSET_Y = 0;

        // Dead zone (inches) around the mid line before switching between upper and lower goal.
        // Stops the turret from flipping back and forth when the robot sits near the middle.
        public static double GOAL_SWITCH_BUFFER = 3;
    }

    public enum ALLIANCE {
        RED, BLUE
    }
}
