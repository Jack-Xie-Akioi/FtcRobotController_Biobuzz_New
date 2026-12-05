package org.firstinspires.ftc.teamcode.testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.constants;

@TeleOp(name = "Everything Test")
@Configurable
public class EverythingTest extends OpMode {
    public static int m = 0;
    public static double Turret_Angle=0;
    public static boolean Stopper_State=false;

    // Intake controls (change on Panels)
    public static constants.INTAKE_PRESETS Intake_State = constants.INTAKE_PRESETS.OFF;
    public static boolean Reset_Transfer = false;   // set true after shooting (clears transfer + front); goes back to false by itself

    private TelemetryManager panelsTelemetry;

    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    private constants.INTAKE_PRESETS lastIntakeState = null;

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
        shooter.setStopper(Stopper_State);

        turret.periodic();
        turret.setTargetAngle(Turret_Angle);

        // Only call setIntake when the state changes, so a full transfer stays stopped
        if (Intake_State != lastIntakeState) {
            intake.setIntake(Intake_State);
            lastIntakeState = Intake_State;
        }

        if (Reset_Transfer) {
            intake.resetTransfer();
            intake.setIntake(Intake_State); // restart both motors
            Reset_Transfer = false;
        }

        intake.update(); // stall detection

        panelsTelemetry.debug("Target RPM", constants.shooter.TARGET_RPM);
        panelsTelemetry.debug("Acutual RPM", shooter.getRPM());
        panelsTelemetry.debug("Caculated Power", shooter.calculate());
        panelsTelemetry.debug("Intake State", intake.getIntakeState());
        panelsTelemetry.debug("Transfer Full", intake.isTransferFull());
        panelsTelemetry.debug("Front Full", intake.isFrontFull());

        panelsTelemetry.addData("Target", constants.shooter.TARGET_RPM);
        panelsTelemetry.addData("Actual", shooter.getRPM());
        panelsTelemetry.addData("Error", constants.shooter.TARGET_RPM - shooter.getRPM());
        panelsTelemetry.addData("Transfer Amps", intake.getTransferAmps());
        panelsTelemetry.addData("Front Amps", intake.getFrontAmps());
        panelsTelemetry.update(telemetry);
    }
}