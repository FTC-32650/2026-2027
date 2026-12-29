package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import org.firstinspires.ftc.teamcode.AprilTagAlignerBlue;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name="Mecanum Drive Robot Centric", group="Iterative Opmode")
public class MecanumDrive extends LinearOpMode {

    /*
    The mecanum drivetrain involves four seperate motors that spin in
    different directions and different speeds to produce the desired
    movement at the desired speed
     */
    // Test comment: file edited by Hermes Agent to verify write access.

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

    // Turret startup auto-calibration using the magnetic switch (active-LOW: false = detected).
    // Uses a bounded two-pass sweep so wires/mechanical stops are never over-rotated.
    // Tune sweep times on the robot so the first pass stays well within safe turret travel.
    private DigitalChannel magSwitch;
    private static final double TURRET_HOME_POWER = 0.3;
    private static final double HOME_SWEEP_FIRST_SECONDS = 0.75;  // Pass 1: sweep right
    private static final double HOME_SWEEP_SECOND_SECONDS = 1.5;  // Pass 2: sweep left (2x pass 1)

    private enum TurretHomeState {
        SWEEP_RIGHT,
        SWEEP_LEFT,
        HOMED,
        TIMEOUT,
        MANUAL
    }

    // Launcher ramp servo (REV Smart Robot Servo V2 in standard/position mode).
    // Conservative starting defaults to avoid stalling/stripping the 3D-printed rack —
    // tune on the robot to match your mechanical travel, and swap if reversed.
    private Servo rampServo;
    private static final double RAMP_SMALL_BALL_POS = 0.50; // Forward (closer to flywheel) for small balls
    private static final double RAMP_BIG_BALL_POS = 0.95;   // Back (further from flywheel) for big balls
    private String rampMode = "UNSET (D-pad Up/Down)";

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
        rampServo = hardwareMap.get(Servo.class, "rampServo");
        magSwitch = hardwareMap.get(DigitalChannel.class, "mag_switch");
        magSwitch.setMode(DigitalChannel.Mode.INPUT);
        turretServo.setPower(0);

        //aprilTagAligner = new AprilTagAlignerBlue(this);
        //aprilTagAligner.init();

        // Right side is reversed (confirmed on the robot; matches pedro/Constants.java)
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        telemetry.addLine("Mecanum Drive Ready — turret will auto-home on START");
        telemetry.addData("Turret Magnet", !magSwitch.getState() ? "FORWARD" : "not detected");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        // Start non-blocking turret forward calibration as soon as Play is pressed
        ElapsedTime homeTimer = new ElapsedTime();
        TurretHomeState turretHomeState = !magSwitch.getState()
                ? TurretHomeState.HOMED
                : TurretHomeState.SWEEP_RIGHT;
        homeTimer.reset();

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

                // AndyMark / REV magnetic switches are active LOW (false = magnet detected)
                boolean magnetDetected = !magSwitch.getState();

                // Turret: D-pad left/right overrides and cancels startup homing;
                // otherwise run the bounded two-pass forward calibration until homed/timed out.
                if (gamepad1.dpad_left) {
                    turretHomeState = TurretHomeState.MANUAL;
                    turretServo.setPower(-TURRET_POWER);
                } else if (gamepad1.dpad_right) {
                    turretHomeState = TurretHomeState.MANUAL;
                    turretServo.setPower(TURRET_POWER);
                } else if (turretHomeState == TurretHomeState.SWEEP_RIGHT) {
                    if (magnetDetected) {
                        turretServo.setPower(0);
                        turretHomeState = TurretHomeState.HOMED;
                    } else if (homeTimer.seconds() >= HOME_SWEEP_FIRST_SECONDS) {
                        turretHomeState = TurretHomeState.SWEEP_LEFT;
                        homeTimer.reset();
                        turretServo.setPower(-TURRET_HOME_POWER);
                    } else {
                        turretServo.setPower(TURRET_HOME_POWER);
                    }
                } else if (turretHomeState == TurretHomeState.SWEEP_LEFT) {
                    if (magnetDetected) {
                        turretServo.setPower(0);
                        turretHomeState = TurretHomeState.HOMED;
                    } else if (homeTimer.seconds() >= HOME_SWEEP_SECOND_SECONDS) {
                        turretServo.setPower(0);
                        turretHomeState = TurretHomeState.TIMEOUT;
                    } else {
                        turretServo.setPower(-TURRET_HOME_POWER);
                    }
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

                telemetry.addData("Turret Home", turretHomeState);
                telemetry.addData("Turret Magnet", magnetDetected ? "FORWARD" : "not detected");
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