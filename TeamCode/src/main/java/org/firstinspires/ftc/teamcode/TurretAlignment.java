package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * OpMode to align the turret using an AndyMark magnetic sensor.
 *
 * Controls (PlayStation DualShock / DualSense Gamepad):
 * - CROSS (✕): Start auto-alignment sequence to align turret forward
 * - CIRCLE (◯): Stop / cancel auto-alignment
 * - D-Pad Left / Right: Manual turret rotation (cancels auto-alignment)
 *
 * Hardware Config Names:
 * - Turret Servo: "turretServo" (Continuous Rotation Servo)
 * - Magnetic Sensor: "mag_switch" (Digital Channel)
 */
@TeleOp(name = "Turret Alignment", group = "Test")
public class TurretAlignment extends LinearOpMode {

    // Hardware configuration names (must match Robot Controller config)
    private static final String TURRET_SERVO_NAME = "turretServo";
    private static final String MAG_SENSOR_NAME = "mag_switch";

    // Power settings
    private static final double MANUAL_TURRET_POWER = 0.5;
    private static final double ALIGN_TURRET_POWER = 0.3; // Slower speed for precise alignment
    private static final double TIMEOUT_SECONDS = 5.0;     // Safety timeout for alignment

    private CRServo turretServo;
    private DigitalChannel magSensor;

    private enum AlignState {
        IDLE,
        ALIGNING,
        ALIGNED,
        TIMEOUT
    }

    @Override
    public void runOpMode() {
        // Initialize hardware
        turretServo = hardwareMap.get(CRServo.class, TURRET_SERVO_NAME);
        magSensor = hardwareMap.get(DigitalChannel.class, MAG_SENSOR_NAME);

        // Configure magnetic switch channel as digital input
        magSensor.setMode(DigitalChannel.Mode.INPUT);

        AlignState alignState = AlignState.IDLE;
        ElapsedTime alignTimer = new ElapsedTime();

        boolean lastCross = false;

        telemetry.addLine("Turret Alignment OpMode Initialized");
        telemetry.addLine("Press CROSS (✕) on PlayStation Controller to start alignment.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // AndyMark / REV magnetic limit switches are active LOW (false = magnet detected)
            boolean magnetDetected = !magSensor.getState();

            // Edge detection for PlayStation CROSS button press
            boolean crossPressed = gamepad1.cross || gamepad1.a;
            if (crossPressed && !lastCross) {
                // Start auto-alignment sequence
                alignState = AlignState.ALIGNING;
                alignTimer.reset();
            }
            lastCross = crossPressed;

            // Manual override: CIRCLE button cancels alignment
            if (gamepad1.circle || gamepad1.b) {
                alignState = AlignState.IDLE;
                turretServo.setPower(0);
            }

            // D-pad manual rotation
            if (gamepad1.dpad_left) {
                alignState = AlignState.IDLE; // Cancel auto-align if active
                turretServo.setPower(-MANUAL_TURRET_POWER);
            } else if (gamepad1.dpad_right) {
                alignState = AlignState.IDLE; // Cancel auto-align if active
                turretServo.setPower(MANUAL_TURRET_POWER);
            } else if (alignState == AlignState.ALIGNING) {
                // State machine for auto-alignment
                if (magnetDetected) {
                    // Magnet detected! Turret is facing forward.
                    turretServo.setPower(0);
                    alignState = AlignState.ALIGNED;
                } else if (alignTimer.seconds() > TIMEOUT_SECONDS) {
                    // Safety timeout exceeded
                    turretServo.setPower(0);
                    alignState = AlignState.TIMEOUT;
                } else {
                    // Turn turret towards center magnet position
                    turretServo.setPower(ALIGN_TURRET_POWER);
                }
            } else {
                // Idle or aligned state with no manual input -> stop servo
                turretServo.setPower(0);
            }

            // Telemetry diagnostics
            telemetry.addData("Turret State", alignState);
            telemetry.addData("Magnet Detected (Forward)", magnetDetected ? "YES (Centered)" : "NO");
            telemetry.addData("Servo Power", "%.2f", turretServo.getPower());
            if (alignState == AlignState.ALIGNING) {
                telemetry.addData("Align Timer", "%.1f / %.1f s", alignTimer.seconds(), TIMEOUT_SECONDS);
            }
            telemetry.addLine();
            telemetry.addLine("PlayStation Controls:");
            telemetry.addLine("  CROSS (✕) : Align Turret Forward");
            telemetry.addLine("  CIRCLE (◯): Stop / Cancel Alignment");
            telemetry.addLine("  D-Pad L/R : Manual Turret Turn");
            telemetry.update();
        }

        // Ensure servo is stopped when OpMode stops
        turretServo.setPower(0);
    }
}
