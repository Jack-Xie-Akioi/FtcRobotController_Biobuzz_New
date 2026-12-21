package org.firstinspires.ftc.teamcode.testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

// Right trigger = intake
// Left trigger  = open stopper, wait constants.shooter.STOPPER_DELAY, then transfer (shoot)
@TeleOp(name = "Everything Test")
@Configurable
public class EverythingTest extends OpMode {
    public static double Turret_Angle = 0;

    public static boolean Flower_State = false;

    private TelemetryManager panelsTelemetry;

    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    private constants.INTAKE_PRESETS lastIntakeState = null;

    private ElapsedTime stopperTimer = new ElapsedTime();
    private boolean shooting = false;

    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        intake = new Intake();
        intake.init(hardwareMap);

        shooter = new Shooter();
        shooter.init(hardwareMap);

        turret = new Turret();
        turret.init(hardwareMap);
    }

    @Override
    public void start() {
        shooter.flywheelPreset(constants.FLYWHEEL.ON);
    }

    public void loop() {


        shooter.update();

        turret.periodic();

        turret.setTargetAngle(Turret_Angle);

        if(Flower_State){
            intake.setFlower(constants.FLOWER_PRESETS.UP);
        }
        else{
            intake.setFlower(constants.FLOWER_PRESETS.DOWN);
        }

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

        panelsTelemetry.debug("Target RPM", constants.shooter.TARGET_RPM);
        panelsTelemetry.debug("Acutual RPM", shooter.getRPM());
        panelsTelemetry.debug("Caculated Power", shooter.calculate());
        panelsTelemetry.debug("Intake State", intake.getIntakeState());
        panelsTelemetry.debug("Shooting", shooting);
        panelsTelemetry.debug("Transfer Full", intake.isTransferFull());
        // Debug: while shooting, Transfer Full should be false

        panelsTelemetry.addData("Target", constants.shooter.TARGET_RPM);
        panelsTelemetry.addData("Actual", shooter.getRPM());
        panelsTelemetry.addData("Error", constants.shooter.TARGET_RPM - shooter.getRPM());
        panelsTelemetry.addData("Transfer Amps", intake.getTransferAmps());
        panelsTelemetry.addData("Front Amps", intake.getFrontAmps());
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
