package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * Aims the turret at a visible AprilTag using the Limelight 3A.
 * Tuning constants live in TurretAimer.java so TeleOp and Auto share them.
 *
 * Controls (Optional manual override):
 * - D-Pad Left / Right : Manually rotate turret
 */
@TeleOp(name = "Turret AprilTag Aim", group = "Test")
public class TurretAprilTagAim extends LinearOpMode {

    // Set to a specific AprilTag ID to lock onto only that tag, or -1 to track the largest visible tag
    private static final int TARGET_TAG_ID = -1;

    // Speed for D-pad manual override
    private static final double MANUAL_POWER = 1.0;

    @Override
    public void runOpMode() throws InterruptedException {
        TurretAimer turretAimer = new TurretAimer(hardwareMap);
        turretAimer.setTargetTagId(TARGET_TAG_ID);
        turretAimer.start();

        telemetry.addLine("Turret AprilTag Aim Initialized");
        telemetry.addData("Pipeline", TurretAimer.APRILTAG_PIPELINE);
        telemetry.addData("Target Tag ID", TARGET_TAG_ID >= 0 ? TARGET_TAG_ID : "Largest Visible");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            turretAimer.stop();
            return;
        }

        while (opModeIsActive()) {
            if (gamepad1.dpad_left) {
                turretAimer.setManualPower(-MANUAL_POWER, "MANUAL LEFT");
            } else if (gamepad1.dpad_right) {
                turretAimer.setManualPower(MANUAL_POWER, "MANUAL RIGHT");
            } else {
                turretAimer.update();
            }

            telemetry.addData("Status", turretAimer.getStatus());
            if (turretAimer.hasTarget()) {
                telemetry.addData("Tag ID", turretAimer.getLastTagId());
                telemetry.addData("TX (deg)", "%.2f", turretAimer.getLastTx());
                telemetry.addData("Area", "%.2f", turretAimer.getLastArea());
            }
            telemetry.addData("Turret Power", "%.3f", turretAimer.getLastPower());
            telemetry.update();

            idle();
        }

        turretAimer.stop();
    }
}
