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

@Configurable
@Autonomous(name = "Red 2.5 Tip Solo")
public class Red_V1_Solo extends OpMode {

    private Follower follower;
    private int pathState = 0;
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose startpose = p.of(38.17214436745878, 7.513554247280345, 180);
    private final Pose pickupPose1 = p.of(10.501133892000933, 7.108315819325161, 180);
    private final Pose scorePose1 = p.of(30.722072072072073, 119.62167792792793, 90);
    private final Pose flower1 = p.of(46.927184466019426, 128.28647748862667, 90);
    private final Pose flower2 = p.of(14.496635931045306, 46.94240644227919, 180);
    private final Pose scorePose2 = p.of(27.52573103530004, 21.750763973621655, 104);
    private final Pose park = p.of(10.166019417475725, 91.19792894057971, 104);
    private final Pose controlPoint1 = p.of(24.348198198198197, 34.46672297297298, 0);
    private final Pose controlPoint2 = p.of(46.5242718446602, 118.12427184466023, 0);
    private final Pose controlPoint3 = p.of(21.080048063548144, 41.08221946853805, 0);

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
        return curve(scorePose2, controlPoint3, flower2).linear(scorePose2
                , flower2);
    }

    private Path tip3() {
        return curve(flower2, controlPoint3, scorePose2).linear(flower2
                , scorePose2);
    }

    private Path park() {
        return line(scorePose2, park).linear(scorePose2, park);
    }
    private ElapsedTime timer = new ElapsedTime();
    public void autoPathUpdate() {
        switch (pathState) {
            case 0:
                follower.follow(pollenPickup());
                setPathState(1);
                break;

            case 1:
                if (!follower.isBusy()) {
                    follower.follow(shoot1());
                    //setPathState(2);
                }
                if (timer.seconds() >= 2.0){
                    setPathState(2);
                    timer.reset();
                    break;
                }

            case 2:
                if (!follower.isBusy()) {
                    follower.follow(flower1());
                    //setPathState(3);
                }
                if (timer.seconds() >= 4.0) {
                    setPathState(3);
                    timer.reset();
                    break;
                }

            case 3:
                if (!follower.isBusy()) {
                    follower.follow(tip2());
                    //setPathState(4);
                }
                if (timer.seconds() >= 2.0) {
                    setPathState(4);
                    timer.reset();
                    break;
                }

            case 4:
                if (!follower.isBusy()) {
                    follower.follow(shoot2());
                    //setPathState(5);
                }
                if (timer.seconds() >= 2.0) {
                    setPathState(5);
                    timer.reset();
                    break;
                }

            case 5:
                if (!follower.isBusy()) {
                    follower.follow(flower2());
                    //setPathState(6);
                }
                if (timer.seconds() >= 4.0) {
                    setPathState(6);
                    timer.reset();
                    break;
                }

            case 6:
                if (!follower.isBusy()) {
                    follower.follow(tip3());
                    //setPathState(7);
                }
                if (timer.seconds() >= 2.0) {
                    setPathState(7);
                    timer.reset();
                    break;
                }

            case 7:
                if (!follower.isBusy()) {
                    follower.follow(park());
                    setPathState(8);
                    break;
                }

            case 8:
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
    }

    public void loop() {
        follower.update();
        autoPathUpdate();
    }

}
