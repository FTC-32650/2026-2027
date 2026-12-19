package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

@Autonomous(name = "Blue Park", group = "Autonomous")
public class blue_park extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(85.2672, 132.3013, 270);
    private final Pose parkBlueteam = poseFactory.of(131.8591, 46.4285, 180);

    @Override
    public void runOpMode() {
        follower = Constants.create(hardwareMap);
        follower.holdEnd.set(false);
        follower.setPose(start);
        follower.update();

        while (!isStarted() && !isStopRequested()) {
            follower.update();
            telemetry.addData("Status", "Initialized at X: %.2f Y: %.2f", follower.pose().x(), follower.pose().y());
            telemetry.update();
        }

        waitForStart();

        if (isStopRequested()) return;

        follower.follow(parkBlueteam());

        while (opModeIsActive() && !isStopRequested()) {
            follower.update();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("isBusy", follower.isBusy());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path parkBlueteam() {
        return Paths.line(start, parkBlueteam).linear(start, parkBlueteam);
    }
}
