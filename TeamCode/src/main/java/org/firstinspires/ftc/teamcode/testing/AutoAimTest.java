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

import org.firstinspires.ftc.teamcode.pedro.Constants; // match where YOUR Constants file is
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

@TeleOp(name = "Auto Aim Test")
@Configurable
public class AutoAimTest extends OpMode {

    public static constants.ALLIANCE Alliance = constants.ALLIANCE.BLUE;

    // FILL IN: where the robot starts (inches, Pedro coordinates, heading in DEGREES)
    public static double Start_X = 141.5/2;
    public static double Start_Y = 141.5/2;
    public static double Start_Heading = 0;

    private final PoseFactory p = PoseFactory.degrees();

    private Follower follower;
    private Turret turret;
    private TelemetryManager panelsTelemetry;

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.create(hardwareMap);
        follower.setPose(p.of(Start_X, Start_Y, Start_Heading));

        turret = new Turret();
        turret.init(hardwareMap);
    }

    @Override
    public void loop() {
        // drive (robot-centric) with auto hold, same as DriveTest
        ManualDrive.driveOrHold(
                follower,
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );
        follower.update();

        // aim
        Pose pose = follower.pose();
        turret.aimAtGoal(pose, Alliance);
        turret.periodic();

        panelsTelemetry.debug("Robot X", pose.x());
        panelsTelemetry.debug("Robot Y", pose.y());
        panelsTelemetry.debug("Robot Heading (deg)", Math.toDegrees(pose.heading()));
        panelsTelemetry.debug("Distance to goal", turret.getDistanceToGoal());
        panelsTelemetry.debug("Aiming upper goal", turret.isAimingUpper());
        panelsTelemetry.debug("Turret servo pos", turret.SERVO_Pose);
        panelsTelemetry.addData("Turret target angle", turret.getTargetAngle());
        panelsTelemetry.update(telemetry);
    }
}
