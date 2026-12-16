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

import static org.firstinspires.ftc.teamcode.testing.EverythingTest.Turret_Angle;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

@Configurable
@Autonomous(name = "Red 2.5 Tip Solo")
public class Red_V1_Solo extends OpMode {

    private Follower follower;
    private Intake intake;
    private Shooter shooter;
    private Turret turret;
    private int pathState = 0;
    private boolean startPause = false;
    public static constants.ALLIANCE Alliance = constants.ALLIANCE.RED;
    private final PoseFactory p = PoseFactory.degrees();
    private ElapsedTime timer = new ElapsedTime();
    private boolean waitTime = false;

    private final Pose startpose = p.of(30.706878421813485, 6.1, 180);
    private final Pose pickupPose1 = p.of(8.51517804964321, 6.1, 180);
    private final Pose scorePose1 = p.of(26.038671778881643, 121.4066344734252, 90);
    private final Pose flower1 = p.of(47.49365138256643, 127.41666538508859, 90);
    private final Pose flower2 = p.of(14.815016618863805, 48.44121497447097, 180);
    private final Pose scorePose2 = p.of(25.546944685808317, 18.675956425704356, 180);
    private final Pose park = p.of(11.182177406703733, 93.73832391364974, 104);
    private final Pose controlPoint1 = p.of(24.348198198198197, 34.46672297297298, 0);
    private final Pose controlPoint2 = p.of(46.5242718446602, 118.12427184466023, 0);
    private final Pose controlPoint3 = p.of(14.152603231597839, 114.9326750448833, 0);
    private final Pose controlPoint4 = p.of(47.035008976660684, 50.104129263913826, 0);

    private Path pollenPickup() {
        return line(startpose, pickupPose1).linear(startpose, pickupPose1);
    }

    private Path shoot1() {
        return curve(pickupPose1, controlPoint1, scorePose1).linear(pickupPose1
                , scorePose1);
    }

    private Path flower1() {
        return curve(scorePose1, controlPoint2, flower1).linear(scorePose1
                , flower1);
    }

    private Path tip2() {
        return curve(flower1, controlPoint2, scorePose1).linear(flower1
                , scorePose1);
    }

    private Path shoot2() {
        return line(scorePose1, scorePose2).linear(scorePose1, scorePose2);
    }

    private Path flower2() {
        return curve(flower1, controlPoint3,controlPoint4, flower2).linear(scorePose2
                , flower2);
    }

    private Path tip3() {
        return curve(flower2, controlPoint3, scorePose2).linear(flower2
                , scorePose2);
    }

    private Path park() {
        return line(scorePose2, park).linear(scorePose2, park);
    }
    public void autoPathUpdate() {
        switch (pathState) {
            case 0:
                if (timer.seconds() >= 2.0) {
                    timer.reset();
                    setPathState(1);
                }
                break;
            case 1:
                if (timer.seconds() <= 2.0) {
                    intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
                }
                else {
                    intake.setIntake(constants.INTAKE_PRESETS.ON);
                    follower.follow(pollenPickup());
                    setPathState(2);
                }
                break;
            case 2:
                if (!follower.isBusy()) {
                    intake.setIntake(constants.INTAKE_PRESETS.OFF);
                    shooter.setStopper(true);
                    follower.follow(shoot1());
                    setPathState(3);
                }
                break;
            case 3:
                if (!follower.isBusy()) {
                    if (!waitTime) {
                        shooter.setStopper(false);
                        intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
                        timer.reset();
                        waitTime = true;
                    }
                    if (timer.seconds() >= 2.0) {
                        shooter.setStopper(true);
                        intake.setIntake(constants.INTAKE_PRESETS.OFF);
                        follower.follow(flower1());
                        waitTime = false;
                        setPathState(4);
                    }
                }
                break;

            case 4:
                if (!follower.isBusy()) {
                    if (!waitTime) {
                        shooter.setStopper(false);
                        intake.setIntake(constants.INTAKE_PRESETS.ON);
                        timer.reset();
                        waitTime = true;
                    }
                    if (timer.seconds() >= 4.0) {
                        shooter.setStopper(true);
                        intake.setIntake(constants.INTAKE_PRESETS.OFF);
                        follower.follow(tip2());
                        waitTime = false;
                        setPathState(5);
                    }
                }
                break;

            case 5:
                if (!follower.isBusy()) {
                    if (!waitTime) {
                        shooter.setStopper(false);
                        intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
                        timer.reset();
                        waitTime = true;
                    }
                    if (timer.seconds() >= 2.0) {
                        intake.setIntake(constants.INTAKE_PRESETS.OFF);
                        shooter.setStopper(true);
                        follower.follow(shoot2());
                        waitTime = false;
                        setPathState(6);
                    }
                }
                break;

            case 6:
                if (!follower.isBusy()) {
                    if (!waitTime) {
                        shooter.setStopper(false);
                        intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
                        timer.reset();
                        waitTime = true;
                    }
                    if (timer.seconds() >= 2.0) {
                        intake.setIntake(constants.INTAKE_PRESETS.OFF);
                        shooter.setStopper(true);
                        follower.follow(flower2());
                        waitTime = false;
                        setPathState(7);
                    }
                }
                break;

            case 7:
                if (!follower.isBusy()) {
                    if (!waitTime) {
                        shooter.setStopper(false);
                        intake.setIntake(constants.INTAKE_PRESETS.ON);
                        timer.reset();
                        waitTime = true;
                    }
                    if (timer.seconds() >= 4.0) {
                        intake.setIntake(constants.INTAKE_PRESETS.OFF);
                        shooter.setStopper(true);
                        follower.follow(tip3());
                        waitTime = false;
                        setPathState(8);
                    }
                }
                break;

            case 8:
                if (!follower.isBusy()) {
                    if (!waitTime) {
                        shooter.setStopper(false);
                        intake.setIntake(constants.INTAKE_PRESETS.TRANSFER);
                        timer.reset();
                        waitTime = true;
                    }
                    if (timer.seconds() >= 2.0) {
                        intake.setIntake(constants.INTAKE_PRESETS.OFF);
                        shooter.setStopper(true);
                        follower.follow(park());
                        waitTime = false;
                        setPathState(9);
                    }
                }
                break;

            case 9:
                if (!follower.isBusy()) {
                    setPathState(-1);
                }
                break;
            case -1:
                requestOpModeStop();
                break;
        }
    }

    private void setPathState(int state) {
        pathState = state;
        telemetry.addData("Path State", pathState);
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startpose);
        follower.update();

        intake = new Intake();
        intake.init(hardwareMap);

        shooter = new Shooter();
        shooter.init(hardwareMap);

        turret = new Turret();
        turret.init(hardwareMap);
    }

    public void start(){
        timer.reset();
        shooter.setStopper(false);
        shooter.flywheelPreset(constants.FLYWHEEL.ON);
        constants.shooter.TARGET_RPM=2100;
    }

    public void loop() {
        follower.update();
        autoPathUpdate();
        shooter.update();

        turret.periodic();
        turret.aimAtGoal(follower.pose(), Alliance);
    }

}
