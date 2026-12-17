package org.firstinspires.ftc.teamcode.subsystems;


import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.util.constants;

public class Intake {

    private DcMotorEx motorL;
    private DcMotorEx motorR;

    public Servo servoR;
    public Servo servoL;
    public Servo servoFlower;

    private String intakeState;

    // ---- Transfer stall detection ----
    private DcMotorEx transfer;                       // which motor is the transfer (set in init)
    private boolean transferFull = false;
    private final ElapsedTime runTimer  = new ElapsedTime(); // how long transfer has been running
    private final ElapsedTime highTimer = new ElapsedTime(); // how long transfer current has been high

    // ---- Front motor (no auto stop, it runs as long as you hold the button) ----
    private DcMotorEx front;                          // which motor is the front (set in init)

    public Intake(){

    }

    public void init(HardwareMap map) {
        motorR = map.get(DcMotorEx.class, "IntakeRight");
        motorL = map.get(DcMotorEx.class, "IntakeLeft");
        motorL.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorR.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE); // was motorL twice
        motorL.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorR.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorR.setDirection(DcMotorSimple.Direction.REVERSE);

        transfer = motorR; // CHANGE to motorL if the left motor is the transfer
        front    = motorL; // CHANGE to motorR if the right motor is the front

        servoR = map.get(Servo.class, "IntakeServoRight");
        servoL = map.get(Servo.class, "IntakeServoLeft");
        servoFlower = map.get(Servo.class, "FlowerEater");

        servoR.setDirection(Servo.Direction.REVERSE);
    }

    // Call this every loop in your OpMode
    public void update() {
        updateTransfer();
    }

    private void updateTransfer() {
        // only check while intaking and not already full
        if (!"ON".equals(intakeState) || transferFull) {
            runTimer.reset();
            highTimer.reset();
            return;
        }

        if (getTransferAmps() < constants.intake.STALL_AMPS) highTimer.reset(); // current normal, restart count

        // skip startup spike, then high current for STALL_CONFIRM_TIME = full
        if (runTimer.seconds() > constants.intake.STALL_START_IGNORE
                && highTimer.seconds() > constants.intake.STALL_CONFIRM_TIME) {
            transferFull = true;
            transfer.setPower(0);
        }
    }

    public void setFlower(constants.FLOWER_PRESETS state) {
        switch (state) {
            case UP:
                Flower_Up();
                break;
            case DOWN:
                Flower_Down();
                break;
        }
    }


    public void setIntake(constants.INTAKE_PRESETS state) {
        switch (state) {
            case ON:
                intakeState = "ON";
                if (transferFull) {
                    transfer.setPower(0); // don't push on full transfer
                }
                else {
                    transfer.setPower(constants.intake.Intakepower);
                }
                front.setPower(constants.intake.Intakepower);
                servoL.setPosition(constants.intake.servo_down-constants.intake.servo_offset);
                servoR.setPosition(constants.intake.servo_down);
                break;
            case TRANSFER:
                intakeState = "TRANSFER";
                resetTransfer();

                if (transferFull) {
                    transfer.setPower(0); // don't push on full transfer
                }
                else{
                    transfer.setPower(constants.intake.Transfer_Back_power);
                }
                front.setPower(constants.intake.Transfer_Front_power);
                servoL.setPosition(constants.intake.servo_up-constants.intake.servo_offset);
                servoR.setPosition(constants.intake.servo_up);
                break;
            case OFF:
                intakeState= "OFF";
                setPower(0);
                servoL.setPosition(constants.intake.servo_up-constants.intake.servo_offset);
                servoR.setPosition(constants.intake.servo_up);
                break;
            case OUT:
                intakeState= "OUT";
                transferFull = false; // spitting balls out, so it's no longer full
                setPower(-1);
                servoL.setPosition(constants.intake.servo_up-constants.intake.servo_offset);
                servoR.setPosition(constants.intake.servo_up);
                break;
        }
    }

    public void setPower(double power) {
        motorR.setPower(power);
        motorL.setPower(power);
    }

    public String getIntakeState() {
        return intakeState;
    }

    // ---- Transfer helpers ----
    public boolean isTransferFull() {
        return transferFull;
    }

    // Call this after shooting so the transfer can run again
    public void resetTransfer() {
        transferFull = false;
    }

    public double getTransferAmps() {
        return transfer.getCurrent(CurrentUnit.AMPS);
    }

    // ---- Front helpers ----
    public double getFrontAmps() {
        return front.getCurrent(CurrentUnit.AMPS);
    }

    public void Flower_Up() {
        servoFlower.setPosition(constants.intake.Flower_Up);
    }

    public void Flower_Down() {
        servoFlower.setPosition(constants.intake.Flower_Down);
    }


}
