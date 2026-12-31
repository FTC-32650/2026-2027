package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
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
    private DcMotorEx launcher = null;
    private DcMotor transfer = null;

    // Encoder ticks per 1 flywheel revolution for RPM readout:
    // Set > 0 to override (e.g., 28 for bare REV HD Hex, 560 for 20:1, 1120 for 40:1),
    // or leave 0 to automatically use the motor type configured on the Driver Hub.
    private static final double LAUNCHER_TICKS_PER_REV = 0.0;

    // Must be programmed to continuous-rotation mode. In standard (position) mode,
    // setPower(0) means "go to center", so the turret snaps back on D-pad release.
    private CRServo turretServo;

    // Turret speed, 0.0 to 1.0. Lower it if the turret turns too fast to aim.
    private static final double TURRET_POWER = 1.0;

    // Launcher ramp servo (REV Smart Robot Servo V2 in standard/position mode).
    private Servo rampServo;
    private static final double RAMP_SMALL_BALL_POS = 0.50; // Forward (closer to flywheel) for small balls
    private static final double RAMP_BIG_BALL_POS = 0.95;   // Back (further from flywheel) for big balls
    private String rampMode = "UNSET (D-pad Up/Down)";

    private boolean intakeState = false;
    private boolean lastSquare = false;

    private boolean transferState = false;
    private boolean lastCross = false;

    private boolean launcherState = false;
    private boolean lastCircle = false;

    public void toggleIntake()
    {
        boolean square = gamepad1.square;
        if (square && !lastSquare)
        {
            intakeState = !intakeState;
        }
        lastSquare = square;
        intake.setPower(intakeState ? 1.0 : 0.0);
    }

    public void toggleTransfer()
    {
        boolean cross = gamepad1.cross;
        if (cross && !lastCross)
        {
            transferState = !transferState;
        }
        lastCross = cross;
        transfer.setPower(transferState ? 1.0 : 0.0);
    }

    public void toggleLauncher()
    {
        boolean circle = gamepad1.circle;
        if (circle && !lastCircle)
        {
            launcherState = !launcherState;
        }
        lastCircle = circle;
        launcher.setPower(launcherState ? 1.0 : 0.0);
    }


    @Override
    public void runOpMode() throws InterruptedException {
        // name strings must match up with the config on the Robot Controller App
        frontLeft = hardwareMap.get(DcMotor.class, "left_front"); // 0
        frontRight = hardwareMap.get(DcMotor.class, "right_front"); // 2
        backLeft = hardwareMap.get(DcMotor.class, "left_back"); // 1
        backRight = hardwareMap.get(DcMotor.class, "right_back"); // 3
        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        turretServo = hardwareMap.get(CRServo.class, "turretServo");
        rampServo = hardwareMap.get(Servo.class, "rampServo");
        turretServo.setPower(0);

        // Right side is reversed (confirmed on the robot; matches pedro/Constants.java)
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        telemetry.addLine("Mecanum Drive Ready");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        try {
            while (opModeIsActive()) {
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

                // Launcher ramp: D-pad Up = forward (small balls), D-pad Down = back (big balls)
                if (gamepad1.dpad_up) {
                    rampServo.setPosition(RAMP_SMALL_BALL_POS);
                    rampMode = "SMALL BALLS (Forward)";
                } else if (gamepad1.dpad_down) {
                    rampServo.setPosition(RAMP_BIG_BALL_POS);
                    rampMode = "BIG BALLS (Back)";
                }

                double ticksPerRev = LAUNCHER_TICKS_PER_REV > 0
                        ? LAUNCHER_TICKS_PER_REV
                        : launcher.getMotorType().getTicksPerRev();
                double launcherTicksPerSec = launcher.getVelocity();
                double flywheelRpm = (ticksPerRev > 0)
                        ? (launcherTicksPerSec / ticksPerRev) * 60.0
                        : 0.0;

                telemetry.addData("Launcher (Circle)", launcherState ? "ON" : "OFF");
                telemetry.addData("Flywheel RPM", "%.1f", flywheelRpm);
                telemetry.addData("Launcher Encoder", "%.0f ticks/s (%.0f ticks/rev)", launcherTicksPerSec, ticksPerRev);
                telemetry.addData("Intake (Square)", intakeState ? "ON" : "OFF");
                telemetry.addData("Transfer (Cross)", transferState ? "ON" : "OFF");
                telemetry.addData("Turret Power", "%.2f", turretServo.getPower());
                telemetry.addData("Ramp", rampMode);
                telemetry.update();
            }
        } finally {
            frontLeft.setPower(0);
            backLeft.setPower(0);
            frontRight.setPower(0);
            backRight.setPower(0);
            intake.setPower(0);
            transfer.setPower(0);
            launcher.setPower(0);
            turretServo.setPower(0);
        }
    }
}
