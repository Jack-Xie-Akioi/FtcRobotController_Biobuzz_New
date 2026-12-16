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
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

// Full TeleOp: drive + auto aim + intake + shooter
// Sticks        = drive (holds position when you let go)
// Right trigger = intake (transfer stops by itself when full, front keeps running)
// Left trigger  = open stopper, wait constants.shooter.STOPPER_DELAY, then transfer (shoot)
// Right bumper  = spit balls out
// Flywheel runs the whole match at constants.shooter.TARGET_RPM (same variable as Everything Test)
@TeleOp(name = "Eric's Training Session")
@Configurable
public class DriveTest extends OpMode {

    public static constants.ALLIANCE Alliance = constants.ALLIANCE.RED;

    // Where the robot starts (inches, Pedro coordinates, heading in DEGREES)
    public static double Start_X = 141.5/2;
    public static double Start_Y = 141.5/2;
    public static double Start_Heading = 0;

    // Flywheel speed used ONLY if constants.shooter.TARGET_RPM is still 0 when you press PLAY.
    // To change the speed while driving, change constants.shooter.TARGET_RPM on Panels
    // (the same box you use in Everything Test).
    public static double DEFAULT_SHOOTER_RPM = 2000;

    private final PoseFactory p = PoseFactory.degrees();

    private TelemetryManager panelsTelemetry;

    private Follower follower;
    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    private constants.INTAKE_PRESETS lastIntakeState = null;

    private ElapsedTime stopperTimer = new ElapsedTime();
    private boolean shooting = false;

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
        if (constants.shooter.TARGET_RPM == 0) {
            shooter.setTargetRPM(DEFAULT_SHOOTER_RPM);
        }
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
        // Do NOT set the target here every loop, or it would erase what you type on Panels
        shooter.update();

        // ---------- INTAKE ----------
        if (gamepad1.left_trigger > 0) {
            // SHOOT: open the stopper first, wait, then transfer
            if (!shooting) {
                shooting = true;
                stopperTimer.reset(); // start the timer when the trigger is first pressed
            }
            shooter.setStopper(false); // open stopper

            if (stopperTimer.seconds() > constants.shooter.STOPPER_DELAY) {
                setIntake(constants.INTAKE_PRESETS.TRANSFER); // also clears the full flag
            } else {
                setIntake(constants.INTAKE_PRESETS.OFF); // wait for the stopper to open
            }
        }
        else if (gamepad1.right_bumper) {
            // SPIT OUT (reverse everything, also clears the full flag)
            shooting = false;
            setIntake(constants.INTAKE_PRESETS.OUT);
        }
        else if (gamepad1.right_trigger > 0) {
            // INTAKE
            shooting = false;
            shooter.setStopper(true); // close stopper
            setIntake(constants.INTAKE_PRESETS.ON);
        }
        else {
            // NOTHING PRESSED
            shooting = false;
            setIntake(constants.INTAKE_PRESETS.OFF);
        }

        intake.update(); // stops the transfer by itself when it is full

        // ---------- TELEMETRY ----------
        panelsTelemetry.debug("Robot X", pose.x());
        panelsTelemetry.debug("Robot Y", pose.y());
        panelsTelemetry.debug("Robot Heading (deg)", Math.toDegrees(pose.heading()));
        panelsTelemetry.debug("Distance to goal", turret.getDistanceToGoal());
        panelsTelemetry.debug("Aiming upper goal", turret.isAimingUpper());
        panelsTelemetry.debug("Turret target angle", turret.getTargetAngle());

        // addData (not debug) so these also show up on the Panels GRAPH, same as Everything Test
        panelsTelemetry.addData("Target", constants.shooter.TARGET_RPM);
        panelsTelemetry.addData("Actual", shooter.getRPM());
        panelsTelemetry.addData("Error", constants.shooter.TARGET_RPM - shooter.getRPM());
        panelsTelemetry.addData("Shooter Power", shooter.getPower());

        panelsTelemetry.debug("Intake State", intake.getIntakeState());
        panelsTelemetry.debug("Shooting", shooting);
        panelsTelemetry.debug("Transfer Full", intake.isTransferFull());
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
