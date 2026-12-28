package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Reusable helper that aims the turret CRServo at an AprilTag using the Limelight 3A.
 * Share this between TeleOp and Pedro Pathing Autonomous OpModes so tuning constants
 * stay in one place.
 */
public class TurretAimer {

    // Hardware configuration names (must match Robot Controller config)
    public static final String LIMELIGHT_NAME = "limelight";
    public static final String TURRET_SERVO_NAME = "turretServo";

    // Limelight pipeline (matches LimelightTest.java & AprilTagTrackerBlue.java)
    public static final int APRILTAG_PIPELINE = 2;

    // Tuning constants (shared by TeleOp and Autonomous)
    public static double KP = 0.03;             // Proportional gain (power per degree of tx error)
    public static double DEAD_BAND = 1.5;       // Degrees: stop turning when within +/- DEAD_BAND
    public static double MAX_POWER = 1.0;       // Maximum turret CRServo power (0.0 to 1.0)
    public static double MIN_POWER = 0.08;      // Minimum power to overcome friction outside deadband
    public static boolean REVERSE_TURRET = false; // Flip to true if turret spins AWAY from the tag

    private final Limelight3A limelight3A;
    private final CRServo turretServo;

    // -1 tracks the largest visible AprilTag; set >= 0 to lock onto a specific tag ID
    private int targetTagId = -1;

    private String status = "IDLE";
    private boolean hasTarget = false;
    private boolean aimed = false;
    private int lastTagId = -1;
    private double lastTx = 0.0;
    private double lastArea = 0.0;
    private double lastPower = 0.0;

    public TurretAimer(HardwareMap hardwareMap) {
        limelight3A = hardwareMap.get(Limelight3A.class, LIMELIGHT_NAME);
        turretServo = hardwareMap.get(CRServo.class, TURRET_SERVO_NAME);
        turretServo.setPower(0);
    }

    /**
     * Switches to the AprilTag pipeline and starts Limelight streaming.
     * Call during OpMode init so results are ready when START is pressed.
     */
    public void start() {
        turretServo.setPower(0);
        limelight3A.pipelineSwitch(APRILTAG_PIPELINE);
        limelight3A.start();
    }

    /**
     * Non-blocking update. Call once per loop (e.g., right after follower.update()).
     */
    public void update() {
        LLResult result = limelight3A.getLatestResult();
        if (result == null || !result.isValid()) {
            setIdleState("NO TARGET");
            return;
        }

        LLResultTypes.FiducialResult target = findTargetTag(result);
        if (target == null) {
            setIdleState("NO MATCHING APRILTAG");
            return;
        }

        double tx = target.getTargetXDegrees();
        double area = target.getTargetArea();
        double power;

        if (Math.abs(tx) <= DEAD_BAND) {
            power = 0.0;
            aimed = true;
            status = "AIMED";
        } else {
            power = tx * KP;

            if (Math.abs(power) < MIN_POWER) {
                power = Math.copySign(MIN_POWER, power);
            }

            power = Math.max(-MAX_POWER, Math.min(MAX_POWER, power));

            if (REVERSE_TURRET) {
                power = -power;
            }

            aimed = false;
            status = "AIMING";
        }

        turretServo.setPower(power);
        hasTarget = true;
        lastTagId = target.getFiducialId();
        lastTx = tx;
        lastArea = area;
        lastPower = power;
    }

    /**
     * Manual override power for TeleOp testing.
     */
    public void setManualPower(double power, String label) {
        turretServo.setPower(power);
        hasTarget = false;
        aimed = false;
        lastPower = power;
        status = label;
    }

    /**
     * Stops the turret servo and Limelight streaming.
     */
    public void stop() {
        turretServo.setPower(0);
        lastPower = 0.0;
        aimed = false;
        hasTarget = false;
        status = "STOPPED";
        limelight3A.stop();
    }

    public void setTargetTagId(int targetTagId) {
        this.targetTagId = targetTagId;
    }

    public int getTargetTagId() {
        return targetTagId;
    }

    public String getStatus() {
        return status;
    }

    public boolean hasTarget() {
        return hasTarget;
    }

    public boolean isAimed() {
        return aimed;
    }

    public int getLastTagId() {
        return lastTagId;
    }

    public double getLastTx() {
        return lastTx;
    }

    public double getLastArea() {
        return lastArea;
    }

    public double getLastPower() {
        return lastPower;
    }

    private void setIdleState(String reason) {
        turretServo.setPower(0);
        hasTarget = false;
        aimed = false;
        lastTagId = -1;
        lastTx = 0.0;
        lastArea = 0.0;
        lastPower = 0.0;
        status = reason;
    }

    private LLResultTypes.FiducialResult findTargetTag(LLResult result) {
        LLResultTypes.FiducialResult bestTag = null;
        double largestArea = -1.0;

        for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
            if (targetTagId >= 0) {
                if (tag.getFiducialId() == targetTagId) {
                    return tag;
                }
            } else if (tag.getTargetArea() > largestArea) {
                largestArea = tag.getTargetArea();
                bestTag = tag;
            }
        }
        return bestTag;
    }
}
