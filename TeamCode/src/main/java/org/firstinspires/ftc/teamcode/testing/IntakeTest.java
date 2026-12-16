package org.firstinspires.ftc.teamcode.testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.util.constants;

// Intake test, controlled from Panels (no gamepad)
// Change Intake_State on Panels:
//   ON       = close stopper, run intake
//   TRANSFER = open stopper, wait STOPPER_DELAY, then transfer
//   OUT      = open stopper, wait STOPPER_DELAY, then spit out
//   OFF      = close stopper, everything off
// The flywheel is NOT turned on. The Shooter is only used for the stopper servo.
@TeleOp(name = "Intake Test")
@Configurable
public class IntakeTest extends OpMode {

    public static constants.INTAKE_PRESETS Intake_State = constants.INTAKE_PRESETS.OFF; // change this on Panels
    public static double STOPPER_DELAY = 0.1; // seconds the stopper is open before TRANSFER / OUT starts

    private TelemetryManager panelsTelemetry;

    private Intake intake;
    private Shooter shooter;

    private constants.INTAKE_PRESETS lastPanelState = null;  // what Panels said last loop
    private constants.INTAKE_PRESETS lastIntakeState = null; // what we actually sent to the intake last

    private final ElapsedTime stopperTimer = new ElapsedTime();

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        intake = new Intake();
        intake.init(hardwareMap);

        shooter = new Shooter();
        shooter.init(hardwareMap); // only for the stopper servo
    }

    @Override
    public void start() {
        shooter.setStopper(true); // start with the stopper closed
    }

    @Override
    public void loop() {
        // When the state on Panels changes, restart the stopper timer
        if (Intake_State != lastPanelState) {
            stopperTimer.reset();
            lastPanelState = Intake_State;
        }

        switch (Intake_State) {
            case ON:
                shooter.setStopper(true); // close stopper so balls stay in
                setIntake(constants.INTAKE_PRESETS.ON);
                break;

            case TRANSFER:
            case OUT:
                shooter.setStopper(false); // open stopper first
                if (stopperTimer.seconds() > STOPPER_DELAY) {
                    setIntake(Intake_State); // stopper is open now, run TRANSFER or OUT
                } else {
                    setIntake(constants.INTAKE_PRESETS.OFF); // wait for the stopper to open
                }
                break;

            case OFF:
            default:
                shooter.setStopper(true);
                setIntake(constants.INTAKE_PRESETS.OFF);
                break;
        }

        intake.update(); // stops the transfer by itself when it is full

        panelsTelemetry.debug("Panel State", Intake_State);
        panelsTelemetry.debug("Intake State", intake.getIntakeState());
        panelsTelemetry.debug("Stopper Timer", stopperTimer.seconds());
        panelsTelemetry.debug("Transfer Full", intake.isTransferFull());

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
