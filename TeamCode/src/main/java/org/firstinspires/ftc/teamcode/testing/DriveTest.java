package org.firstinspires.ftc.teamcode.testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

// Full TeleOp: drive + auto aim + intake + shooter
// Sticks        = drive (holds position when you let go)
// Right trigger = intake (stops by itself when all 4 balls are loaded)
// Left trigger  = transfer (shoot)
// Right bumper  = spit balls out
// Stopper opens by itself when all 4 balls are loaded
// Flywheel runs the whole match at SHOOTER_RPM
@TeleOp(name = "Eric's Training Session")
@Configurable
public class DriveTest extends OpMode {

    public static constants.ALLIANCE Alliance = constants.ALLIANCE.RED;

    // Where the robot starts (inches, Pedro coordinates, heading in DEGREES)
    public static double Start_X = 141.5/2;
    public static double Start_Y = 141.5/2;
    public static double Start_Heading = 0;

    public static double SHOOTER_RPM = 2000; // flywheel speed (same units as constants.shooter.TARGET_RPM)

    private final PoseFactory p = PoseFactory.degrees();

    private TelemetryManager panelsTelemetry;

    private Follower follower;
    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    private constants.INTAKE_PRESETS lastIntakeState = null;

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.create(hardwareMap);
        follower.setPose(p.of(Start_X, Start_Y, Start_Heading));

        intake = new Intake();
        intake.init(hardwareMap);

        shooter = new Shooter();
        shooter.init(hardwareMap);

        turret = new Turret();
        turret.init(hardwareMap);
    }

    @Override
    public void start() {
        // Flywheel starts when you press PLAY and keeps running
        shooter.setTargetRPM(SHOOTER_RPM);
        shooter.flywheelPreset(constants.FLYWHEEL.ON);
    }

    @Override
    public void loop() {
        // ---------- DRIVE ----------
        ManualDrive.driveOrHold(
                follower,
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );
        follower.update();

        // ---------- AUTO AIM ----------
        Pose pose = follower.pose();
        turret.aimAtGoal(pose, Alliance);
        turret.periodic();

        // ---------- SHOOTER ----------
        shooter.setTargetRPM(SHOOTER_RPM); // so changing SHOOTER_RPM on Panels works right away
        shooter.update();

        // ---------- INTAKE ----------
        if (gamepad1.left_trigger > 0) {
            // SHOOT (stopper is already open because the intake is full)
            setIntake(constants.INTAKE_PRESETS.TRANSFER); // also clears the full flags
        }
        else if (gamepad1.right_bumper) {
            // SPIT OUT (reverse everything, also clears the full flags)
            shooter.setStopper(true);
            setIntake(constants.INTAKE_PRESETS.OUT);
        }
        else if (!intake.isFull() && gamepad1.right_trigger > 0) {
            // INTAKE
            shooter.setStopper(true);
            setIntake(constants.INTAKE_PRESETS.ON);
        }
        else {
            // NOTHING PRESSED
            setIntake(constants.INTAKE_PRESETS.OFF);
        }

        intake.update(); // stops the intake by itself when full

        // Stopper: open when all 4 balls are loaded, or while shooting
        if (intake.isFull() || gamepad1.left_trigger > 0) {
            shooter.setStopper(false); // open
        }

        // ---------- TELEMETRY ----------
        panelsTelemetry.debug("Robot X", pose.x());
        panelsTelemetry.debug("Robot Y", pose.y());
        panelsTelemetry.debug("Robot Heading (deg)", Math.toDegrees(pose.heading()));
        panelsTelemetry.debug("Distance to goal", turret.getDistanceToGoal());
        panelsTelemetry.debug("Aiming upper goal", turret.isAimingUpper());
        panelsTelemetry.debug("Turret target angle", turret.getTargetAngle());

        panelsTelemetry.debug("Target RPM", constants.shooter.TARGET_RPM);
        panelsTelemetry.debug("Actual RPM", shooter.getRPM());

        panelsTelemetry.debug("Intake State", intake.getIntakeState());
        panelsTelemetry.debug("All 4 loaded (stopper open)", intake.isFull());
        panelsTelemetry.debug("Transfer Full", intake.isTransferFull());
        panelsTelemetry.debug("Front Full", intake.isFrontFull());
        panelsTelemetry.update(telemetry);
    }

    // Only change the intake when the state is different from last time.
    // If we called setIntake(ON) every loop, it would turn the motors back on after the auto stop.
    private void setIntake(constants.INTAKE_PRESETS state) {
        if (state != lastIntakeState) {
            intake.setIntake(state);
            lastIntakeState = state;
        }
    }
}
