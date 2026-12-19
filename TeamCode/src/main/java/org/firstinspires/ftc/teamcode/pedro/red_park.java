package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

@Autonomous(name = "red_park", group = "Autonomous")
public class red_park extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);
    private final Pose parkredteam = poseFactory.of(10.249, 95.2071, 180);

    @Override
    public void runOpMode() {
        follower = Constants.create(hardwareMap);
        follower.holdEnd.set(false);
        follower.setPose(start);
        follower.update();

        // Optional: Telemetry feedback during init state
        while (!isStarted() && !isStopRequested()) {
            follower.update();
            telemetry.addData("Status", "Initialized at X: %.2f Y: %.2f", follower.pose().x(), follower.pose().y());
            telemetry.update();
        }

        waitForStart();

        if (isStopRequested()) return;

        follower.follow(parkredteamPath());

        while (opModeIsActive() && !isStopRequested()) {
            follower.update();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("isBusy", follower.isBusy());

            telemetry.update();
        }
    }

    public Path parkredteamPath() {
        return Paths.line(start, parkredteam).linear(start, parkredteam);
    }
}
