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

/*
 * Gamepad 1 controls:
 *   Right trigger (hold) = intake ON, stopper closed (stops by itself when full)
 *   Left trigger  (hold) = rapid fire: open stopper, wait TRANSFER_DELAY, then TRANSFER
 *   Nothing held         = intake OFF, stopper closed
 *   Both held            = left trigger (shooting) wins
 */
@TeleOp(name = "Everything Test")
@Configurable
public class EverythingTest extends OpMode {
    public static int m = 0;
    public static double Turret_Angle=0;

    // Tunable on Panels
    public static double TRANSFER_DELAY = 0.5;     // seconds the stopper is open before the transfer starts
    public static double TRIGGER_THRESHOLD = 0.1;  // how far a trigger must be pressed to count

    private TelemetryManager panelsTelemetry;

    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    private constants.INTAKE_PRESETS lastIntakeState = null;

    private final ElapsedTime shootTimer = new ElapsedTime(); // time since left trigger was pressed
    private boolean wasShooting = false;
    private boolean stopperOpen = false;

    // Debug: were the full flags cleared when the transfer started?
    private String fullClearedOnTransfer = "not run yet";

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

        // ---------- Gamepad: pick what the intake and stopper should do ----------
        boolean shooting = gamepad1.left_trigger > TRIGGER_THRESHOLD;
        boolean intaking = gamepad1.right_trigger > TRIGGER_THRESHOLD;

        if (shooting && !wasShooting) {
            shootTimer.reset(); // left trigger just got pressed: start counting
        }
        wasShooting = shooting;

        constants.INTAKE_PRESETS wanted;
        if (shooting) {
            stopperOpen = true; // step 1: open the stopper right away
            if (shootTimer.seconds() >= TRANSFER_DELAY) {
                wanted = constants.INTAKE_PRESETS.TRANSFER; // step 2: after the delay, feed the balls
            } else {
                wanted = constants.INTAKE_PRESETS.OFF;      // still waiting for the stopper to open
            }
        } else if (intaking) {
            stopperOpen = false;
            wanted = constants.INTAKE_PRESETS.ON;
        } else {
            stopperOpen = false;
            wanted = constants.INTAKE_PRESETS.OFF;
        }

        shooter.setStopper(!stopperOpen); // setStopper(true) = blocked, false = passthrough

        // Only call setIntake when the state changes, so a full intake stays stopped
        // (calling ON every loop would restart the motors after the auto stop)
        if (wanted != lastIntakeState) {
            intake.setIntake(wanted);
            lastIntakeState = wanted;

            if (wanted == constants.INTAKE_PRESETS.TRANSFER) {
                // setIntake(TRANSFER) calls resetTransfer(), so both flags should be false now
                boolean cleared = !intake.isTransferFull() && !intake.isFrontFull();
                fullClearedOnTransfer = cleared ? "YES" : "NO - flags still set!";
            }
        }

        intake.update(); // stall detection + auto stop when full

        // ---------- Telemetry ----------
        panelsTelemetry.debug("Target RPM", constants.shooter.TARGET_RPM);
        panelsTelemetry.debug("Acutual RPM", shooter.getRPM());
        panelsTelemetry.debug("Caculated Power", shooter.calculate());
        panelsTelemetry.debug("Intake State", intake.getIntakeState());
        panelsTelemetry.debug("Stopper", stopperOpen ? "OPEN" : "CLOSED");
        panelsTelemetry.debug("Shoot timer (s)", shooting ? shootTimer.seconds() : 0);
        panelsTelemetry.debug("Transfer Full", intake.isTransferFull());
        panelsTelemetry.debug("Front Full", intake.isFrontFull());
        panelsTelemetry.debug("All 4 loaded", intake.isFull());
        panelsTelemetry.debug("Full cleared on transfer", fullClearedOnTransfer);

        panelsTelemetry.addData("Target", constants.shooter.TARGET_RPM);
        panelsTelemetry.addData("Actual", shooter.getRPM());
        panelsTelemetry.addData("Error", constants.shooter.TARGET_RPM - shooter.getRPM());
        panelsTelemetry.addData("Transfer Amps", intake.getTransferAmps());
        panelsTelemetry.addData("Front Amps", intake.getFrontAmps());
        panelsTelemetry.update(telemetry);
    }
}
