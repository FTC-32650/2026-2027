package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.teamcode.AprilTagAlignerBlue;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name="Mecanum Drive Robot Centric", group="Iterative Opmode")
public class MecanumDrive extends LinearOpMode {

    /*
    The mecanum drivetrain involves four seperate motors that spin in
    different directions and different speeds to produce the desired
    movement at the desired speed
     */

    // declare and initialize four DcMotors
    private DcMotor frontLeft = null;
    private DcMotor frontRight = null;
    private DcMotor backLeft = null;
    private DcMotor backRight = null;

    private DcMotor intake = null;

    private DcMotor launcher = null;

    private DcMotor transfer = null;

    // Must be programmed to continuous-rotation mode. In standard (position) mode,
    // setPower(0) means "go to center", so the turret snaps back on D-pad release.
    private CRServo turretServo;

    // Turret speed, 0.0 to 1.0. Lower it if the turret turns too fast to aim.
    private static final double TURRET_POWER = 1.0;

    private AprilTagAlignerBlue aprilTagAligner;

    private boolean intakeState = false;
    private int intakeCounter = 0;

    private boolean transferState = false;

    private int transferCounter = 0;

    private boolean launcherState = false;

    private int launcherCounter = 0;

    public void toggleIntake()
    {
        if (gamepad1.square && intakeCounter > 100)
        {
            intakeState = !intakeState;
            intakeCounter = 0;
        }
        intakeCounter++;
        if (intakeState)
        {
            intake.setPower(1.0);
        }
        else
        {
            intake.setPower(0);
        }
    }

    public void toggleTransfer()
    {
        if(gamepad1.cross && transferCounter > 100)
        {
            transferState = !transferState;
            transferCounter = 0;
        }
        transferCounter++;
        if(transferState)
        {
            transfer.setPower(1.0);
        }
        else
        {
            transfer.setPower(0);
        }
    }

    public void toggleLauncher()
    {
        if(gamepad1.circle && launcherCounter > 100)
        {
            launcherState = !launcherState;
            launcherCounter = 0;
        }
        launcherCounter++;
        if(launcherState)
        {
            launcher.setPower(1.0);
        }
        else
        {
            launcher.setPower(0);
        }
    }


    @Override
    public void runOpMode() throws InterruptedException {
        // name strings must match up with the config on the Robot Controller App
        frontLeft = hardwareMap.get(DcMotor.class, "left_front"); // 0
        frontRight = hardwareMap.get(DcMotor.class, "right_front"); // 2
        backLeft = hardwareMap.get(DcMotor.class, "left_back"); // 1
        backRight = hardwareMap.get(DcMotor.class, "right_back"); // 3
        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotor.class, "launcher");
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        turretServo = hardwareMap.get(CRServo.class, "turretServo");

        //aprilTagAligner = new AprilTagAlignerBlue(this);
        //aprilTagAligner.init();

        // Right side is reversed (confirmed on the robot; matches pedro/Constants.java)
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

        if (isStopRequested()) return;
        while (opModeIsActive())
        {
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;

            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);

            toggleIntake();
            toggleTransfer();
            toggleLauncher();

            // Turret: hold D-pad left/right to turn, release to stop
            if (gamepad1.dpad_left) {
                turretServo.setPower(-TURRET_POWER);
            } else if (gamepad1.dpad_right) {
                turretServo.setPower(TURRET_POWER);
            } else {
                turretServo.setPower(0);
            }


            if (gamepad1.dpad_down) {
               // aprilTagAligner.align();
            }
        }
    }
}