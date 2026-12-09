package org.firstinspires.ftc.teamcode.CaptainsCup;

import com.bylazar.telemetry.PanelsTelemetry;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.Paths;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayList;
import java.util.List;

@Autonomous
public class RickysAuto extends OpMode{
    private ElapsedTime timer = new ElapsedTime();
    private int state=0;

    public double y=0;
    public double x=0;
    public double rx=0;

    private DcMotorEx FrontLeft;
    private DcMotorEx FrontRight;
    private DcMotorEx BackLeft;
    private DcMotorEx BackRight;

    private DcMotorEx Intake1;
    private DcMotorEx Intake2;
    private DcMotorEx Shooter;

    public void init(){
        FrontLeft = hardwareMap.get(DcMotorEx.class, "FL");
        FrontRight = hardwareMap.get(DcMotorEx.class, "FR");
        BackLeft = hardwareMap.get(DcMotorEx.class, "BL");
        BackRight = hardwareMap.get(DcMotorEx.class, "BR");
        Intake1 = hardwareMap.get(DcMotorEx.class, "Intake1");
        Intake2 = hardwareMap.get(DcMotorEx.class, "Intake2");
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");

        FrontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FrontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BackLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BackRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Intake1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Intake2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        FrontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        FrontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        BackLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        BackRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Intake1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Intake2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        FrontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop(){
        switch(state){
            case 0:
                Intake1.setPower(-1);
                Intake2.setPower(1);
                Shooter.setPower(0.9);
                if (timer.seconds() >= 1.0) {
                    state = 1;
                    timer.reset();
                }
                break;
            case 1:
                x=-1;
                FrontLeft.setPower((x+y+rx));
                FrontRight.setPower((y-x-rx));
                BackLeft.setPower((y-x+rx));
                BackRight.setPower((y+x-rx));
                if (timer.seconds() >= 1.0) {
                    state = 1;
                    timer.reset();
                }
                break;
            case 2:
                x=0;
                y=1;
                FrontLeft.setPower((x+y+rx));
                FrontRight.setPower((y-x-rx));
                BackLeft.setPower((y-x+rx));
                BackRight.setPower((y+x-rx));
                if (timer.seconds() >= 1.0) {
                    state = 1;
                    timer.reset();
                }
                break;
            case 3:
                FrontLeft.setPower(0);
                FrontRight.setPower(0);
                BackLeft.setPower(0);
                BackRight.setPower(0);
                Intake1.setPower(0);
                Intake2.setPower(0);
                Shooter.setPower(0);
        }
    }
}
