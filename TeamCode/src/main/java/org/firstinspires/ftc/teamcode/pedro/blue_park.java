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

    private final Pose startPose = poseFactory.of(85.2672, 132.3013, 90);
    private final Pose parkBlueteamPose = poseFactory.of(131.8591, 46.4285, 180);

    @Override
    public void runOpMode() {
        // Instantiate using Pedro Constants factory
        follower = Constants.create(hardwareMap);

        follower.setPose(startPose);
        follower.update();

        // Optional: Telemetry feedback during init state
        while (!isStarted() && !isStopRequested()) {
            follower.update();
            telemetry.addData("Status", "Initialized at X: %.2f Y: %.2f", follower.pose().x(), follower.pose().y());
            telemetry.update();
        }

        waitForStart();

        if (isStopRequested()) return;

        follower.follow(parkBlueteamPath());

        while (opModeIsActive() && !isStopRequested()) {
            follower.update();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("isBusy", follower.isBusy());

            telemetry.update();
        }
    }

    public Path parkBlueteamPath() {
        return Paths.line(startPose, parkBlueteamPose);
    }
}