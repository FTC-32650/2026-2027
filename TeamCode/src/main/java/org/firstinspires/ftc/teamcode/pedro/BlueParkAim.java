package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.TurretAimer;

/**
 * Pedro Pathing autonomous that runs the blue park path while continuously aiming
 * the turret-mounted Limelight 3A at a visible AprilTag.
 *
 * Uses the exact same path as blue_park.java without modifying the working parking test.
 */
@Autonomous(name = "Blue Park + Turret Aim", group = "Autonomous")
public class BlueParkAim extends LinearOpMode {

    // Set to a specific blue alliance AprilTag ID to lock onto it, or -1 for largest visible tag
    private static final int TARGET_TAG_ID = -1;

    private Follower follower;
    private TurretAimer turretAimer;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(85.2672, 132.3013, 270);
    private final Pose parkBlueteam = poseFactory.of(131.8591, 46.4285, 180);

    @Override
    public void runOpMode() {
        follower = Constants.create(hardwareMap);
        follower.holdEnd.set(false);
        follower.setPose(start);
        follower.update();

        turretAimer = new TurretAimer(hardwareMap);
        turretAimer.setTargetTagId(TARGET_TAG_ID);
        turretAimer.start();

        while (!isStarted() && !isStopRequested()) {
            follower.update();
            telemetry.addData("Status", "Initialized at X: %.2f Y: %.2f", follower.pose().x(), follower.pose().y());
            telemetry.addData("Target Tag ID", TARGET_TAG_ID >= 0 ? TARGET_TAG_ID : "Largest Visible");
            telemetry.update();
        }

        waitForStart();

        if (isStopRequested()) {
            turretAimer.stop();
            return;
        }

        follower.follow(parkBlueteam());

        try {
            while (opModeIsActive() && !isStopRequested()) {
                // 1. Update Pedro Pathing follower every loop
                follower.update();

                // 2. Non-blocking Limelight turret aiming alongside path following
                turretAimer.update();

                telemetry.addData("x", follower.pose().x());
                telemetry.addData("y", follower.pose().y());
                telemetry.addData("heading", follower.pose().heading());
                telemetry.addData("isBusy", follower.isBusy());
                if (follower.currentPath() != null) {
                    telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                    telemetry.addData("Path number", follower.pathIndex());
                }

                telemetry.addData("Turret Status", turretAimer.getStatus());
                telemetry.addData("Turret Aimed", turretAimer.isAimed());
                if (turretAimer.hasTarget()) {
                    telemetry.addData("Tag ID", turretAimer.getLastTagId());
                    telemetry.addData("TX (deg)", "%.2f", turretAimer.getLastTx());
                }
                telemetry.addData("Turret Power", "%.3f", turretAimer.getLastPower());

                telemetry.update();
            }
        } finally {
            follower.stop();
            turretAimer.stop();
        }
    }

    public Path parkBlueteam() {
        return Paths.line(start, parkBlueteam).linear(start, parkBlueteam);
    }
}
