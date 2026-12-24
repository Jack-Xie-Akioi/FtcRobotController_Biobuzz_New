package org.firstinspires.ftc.teamcode.OpModes.Auto;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.api.Paths.*;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

/**
 * How this file is organized:
 *   1. OpMode methods  - init, start, loop
 *   2. Auto steps      - the plan, in order
 *   3. Robot actions   - what the shooter and intake do
 *   4. Helpers         - arrived, waiting, changing step
 *   5. Poses and paths - where the robot drives
 *
 * To tune positions or wait times, go to RedAutoSettings.java.
 */
@Configurable
@Autonomous(name = "Red 2.5 Tip Solo")
public class Red_V1_Solo extends OpMode {

    /** Every step of the auto, in the order it happens. */
    private enum Step {
        SPIN_UP,
        SHOOT_PRELOAD,
        COLLECT_POLLEN,
        SHOOT_UPPER,
        COLLECT_UPPER_FLOWER,
        COLLECT_LOWER_FLOWER,
        SHOOT_LOWER,
        PARK,
        DONE
    }

    public static constants.ALLIANCE Alliance = constants.ALLIANCE.RED;

    // Robot parts
    private Follower follower;
    private Intake intake;
    private Shooter shooter;
    private Turret turret;
    private TelemetryManager panelsTelemetry;

    // Keeps track of where we are in the auto
    private Step step = Step.SPIN_UP;
    private final ElapsedTime timer = new ElapsedTime();
    private boolean actionStarted = false; // true = we arrived and already started shooting/collecting

    // Places the robot stops (filled in by buildPoses)
    private final PoseFactory p = PoseFactory.degrees();
    private Pose start;
    private Pose pollen;
    private Pose upperScore;
    private Pose upperFlower;
    private Pose lowerFlower;
    private Pose lowerScore;
    private Pose parking;

    // Points that only bend a path
    private Pose curveToUpperScore;
    private Pose curveToUpperFlower;
    private Pose curveToLowerFlowerA;
    private Pose curveToLowerFlowerB;

    // ================= 1. OPMODE METHODS =================

    @Override
    public void init() {
        buildPoses();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        intake = new Intake();
        intake.init(hardwareMap);

        shooter = new Shooter();
        shooter.init(hardwareMap);

        turret = new Turret();
        turret.init(hardwareMap);

        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    }

    @Override
    public void start() {
        timer.reset();
        shooter.setStopper(false);
        shooter.flywheelPreset(constants.FLYWHEEL.ON);
        shooter.setTargetRPM(RedAutoSettings.flywheel.TARGET_RPM);
        updateTurret();
    }

    @Override
    public void loop() {
        follower.update();
        runCurrentStep();
        shooter.update();
        updateTurret();
        showTelemetry();
    }

    // ================= 2. AUTO STEPS =================

    /** Runs only the step we are on. Each step decides when to go to the next one. */
    private void runCurrentStep() {
        switch (step) {
            case SPIN_UP:
                spinUp();
                break;
            case SHOOT_PRELOAD:
                shootPreload();
                break;
            case COLLECT_POLLEN:
                collectPollen();
                break;
            case SHOOT_UPPER:
                shootUpper();
                break;
            case COLLECT_UPPER_FLOWER:
                collectUpperFlower();
                break;
            case COLLECT_LOWER_FLOWER:
                collectLowerFlower();
                break;
            case SHOOT_LOWER:
                shootLower();
                break;
            case PARK:
                park();
                break;
            case DONE:
                requestOpModeStop();
                break;
        }
    }

    /** Wait at the start for the flywheel to get up to speed. */
    private void spinUp() {
        if (waited(RedAutoSettings.times.SPIN_UP)) {
            timer.reset();
            goToStep(Step.SHOOT_PRELOAD);
        }
    }

    /** Shoot the balls we started with, then drive to the pollen with the intake on. */
    private void shootPreload() {
        if (timer.seconds() <= RedAutoSettings.times.SHOOT_PRELOAD) {
            intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
        } else {
            intake.setIntake(constants.INTAKE_PRESETS.ON);
            follower.follow(startToPollen());
            goToStep(Step.COLLECT_POLLEN);
        }
    }

    /** When we reach the pollen, close up and drive to the upper score spot. */
    private void collectPollen() {
        if (arrived()) {
            stopFeeding();
            follower.follow(pollenToUpperScore());
            goToStep(Step.SHOOT_UPPER);
        }
    }

    /** When we reach the upper score spot, shoot, then drive to the upper flower. */
    private void shootUpper() {
        if (arrived()) {
            if (!actionStarted) {
                startShooting();
            }
            if (waited(RedAutoSettings.times.SHOOT)) {
                stopFeeding();
                follower.follow(upperScoreToUpperFlower());
                goToStep(Step.COLLECT_UPPER_FLOWER);
            }
        }
    }

    /** When we reach the upper flower, collect, then drive to the lower flower. */
    private void collectUpperFlower() {
        if (arrived()) {
            if (!actionStarted) {
                startCollecting();
            }
            if (waited(RedAutoSettings.times.COLLECT_FLOWER)) {
                stopFeeding();
                follower.follow(upperFlowerToLowerFlower());
                goToStep(Step.COLLECT_LOWER_FLOWER);
            }
        }
    }

    /** When we reach the lower flower, collect, then drive to the lower score spot. */
    private void collectLowerFlower() {
        if (arrived()) {
            if (!actionStarted) {
                startCollecting();
            }
            if (waited(RedAutoSettings.times.COLLECT_FLOWER)) {
                stopFeeding();
                follower.follow(lowerFlowerToLowerScore());
                goToStep(Step.SHOOT_LOWER);
            }
        }
    }

    /** When we reach the lower score spot, shoot, then drive to parking. */
    private void shootLower() {
        if (arrived()) {
            if (!actionStarted) {
                startShooting();
            }
            if (waited(RedAutoSettings.times.SHOOT)) {
                stopFeeding();
                follower.follow(lowerScoreToParking());
                goToStep(Step.PARK);
            }
        }
    }

    /** When we reach parking, the auto is finished. */
    private void park() {
        if (arrived()) {
            goToStep(Step.DONE);
        }
    }

    // ================= 3. ROBOT ACTIONS =================

    /** Open the stopper and push balls into the flywheel. */
    private void startShooting() {
        shooter.setStopper(false);
        intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
        startWaiting();
    }

    /** Run the intake to pick up balls. The stopper is open here too. */
    private void startCollecting() {
        shooter.setStopper(false);
        intake.setIntake(constants.INTAKE_PRESETS.ON);
        startWaiting();
    }

    /** Close the stopper and turn the intake off. The flywheel keeps spinning. */
    private void stopFeeding() {
        shooter.setStopper(true);
        intake.setIntake(constants.INTAKE_PRESETS.OFF);
    }

    /** Keep the turret pointed at the goal. */
    private void updateTurret() {
        turret.periodic();
        turret.aimAtGoal(follower.pose(), Alliance);
    }

    // ================= 4. HELPERS =================

    /** True when the robot has finished driving its path. */
    private boolean arrived() {
        return !follower.isBusy();
    }

    /** Restart the timer and remember that the action has started. */
    private void startWaiting() {
        timer.reset();
        actionStarted = true;
    }

    /** True when this many seconds have passed since the timer was reset. */
    private boolean waited(double seconds) {
        return timer.seconds() >= seconds;
    }

    private void goToStep(Step next) {
        step = next;
        actionStarted = false;
        telemetry.addData("Auto Step", step);
    }

    private void showTelemetry() {
        panelsTelemetry.debug("Target RPM", constants.shooter.TARGET_RPM);
        panelsTelemetry.debug("Acutual RPM", shooter.getRPM());
        panelsTelemetry.debug("Caculated Power", shooter.calculate());

        panelsTelemetry.update(telemetry);
    }

    // ================= 5. POSES AND PATHS =================

    /** Turns the numbers in RedAutoSettings into poses. Runs every time you press INIT. */
    private void buildPoses() {
        start = p.of(RedAutoSettings.start.X, RedAutoSettings.start.Y, RedAutoSettings.start.HEADING);
        pollen = p.of(RedAutoSettings.pollen.X, RedAutoSettings.pollen.Y, RedAutoSettings.pollen.HEADING);
        upperScore = p.of(RedAutoSettings.upperScore.X, RedAutoSettings.upperScore.Y, RedAutoSettings.upperScore.HEADING);
        upperFlower = p.of(RedAutoSettings.upperFlower.X, RedAutoSettings.upperFlower.Y, RedAutoSettings.upperFlower.HEADING);
        lowerFlower = p.of(RedAutoSettings.lowerFlower.X, RedAutoSettings.lowerFlower.Y, RedAutoSettings.lowerFlower.HEADING);
        lowerScore = p.of(RedAutoSettings.lowerScore.X, RedAutoSettings.lowerScore.Y, RedAutoSettings.lowerScore.HEADING);
        parking = p.of(RedAutoSettings.parking.X, RedAutoSettings.parking.Y, RedAutoSettings.parking.HEADING);

        // Heading does not matter for curve points, so it is 0
        curveToUpperScore = p.of(RedAutoSettings.curveToUpperScore.X, RedAutoSettings.curveToUpperScore.Y, 0);
        curveToUpperFlower = p.of(RedAutoSettings.curveToUpperFlower.X, RedAutoSettings.curveToUpperFlower.Y, 0);
        curveToLowerFlowerA = p.of(RedAutoSettings.curveToLowerFlowerA.X, RedAutoSettings.curveToLowerFlowerA.Y, 0);
        curveToLowerFlowerB = p.of(RedAutoSettings.curveToLowerFlowerB.X, RedAutoSettings.curveToLowerFlowerB.Y, 0);
    }

    // line/curve = where the robot drives. linear = which way it faces, from -> to.

    private Path startToPollen() {
        return line(start, pollen)
                .linear(start, pollen);
    }

    private Path pollenToUpperScore() {
        return curve(pollen, curveToUpperScore, upperScore)
                .linear(pollen, upperScore);
    }

    private Path upperScoreToUpperFlower() {
        return curve(upperScore, curveToUpperFlower, upperFlower)
                .linear(upperScore, upperFlower);
    }

    private Path upperFlowerToLowerFlower() {
        // The heading starts from lowerScore (180), not upperFlower (90),
        // so the robot is told to face 180 right away.
        return curve(upperFlower, curveToLowerFlowerA, curveToLowerFlowerB, lowerFlower)
                .linear(lowerScore, lowerFlower);
    }

    private Path lowerFlowerToLowerScore() {
        return line(lowerFlower, lowerScore)
                .linear(lowerFlower, lowerScore);
    }

    private Path lowerScoreToParking() {
        return line(lowerScore, parking)
                .linear(lowerScore, parking);
    }

    // ----- Not used right now, kept for later -----

    private Path upperFlowerToUpperScore() {
        return curve(upperFlower, curveToUpperFlower, upperScore)
                .linear(upperFlower, upperScore);
    }

    private Path upperScoreToLowerScore() {
        return line(upperScore, lowerScore)
                .linear(upperScore, lowerScore);
    }
}
