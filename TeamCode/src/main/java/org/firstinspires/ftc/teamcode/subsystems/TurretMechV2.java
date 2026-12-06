package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class TurretMechV2 {

    private DcMotorEx turret;

    // Magnetic limit switches
    private TouchSensor leftLimit;
    private TouchSensor rightLimit;

    // Keep false if positive motor power moves the turret RIGHT.
    private static final boolean POSITIVE_POWER_MOVES_LEFT = false;

    // PD controller settings
    private double kP = 0.017;
    private double kD = 0.0005;

    private double goalX = 0;
    private double lastError = 0;
    private double angleTolerance = 0.2;

    // Reduced power for initial testing
    private final double MAX_POWER = 0.35;

    private double power = 0;

    private final ElapsedTime timer = new ElapsedTime();

    private boolean firstDetection = true;

    private Telemetry telemetry;

    // Initialize hardware
    public void init(HardwareMap hwMap, Telemetry telemetry) {

        this.telemetry = telemetry;

        turret = hwMap.get(DcMotorEx.class, "turret");

        leftLimit = hwMap.get(TouchSensor.class, "leftLimit");
        rightLimit = hwMap.get(TouchSensor.class, "rightLimit");

        turret.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setPower(0);

        timer.reset();
    }

    // KP controls
    public void setkP(double newKP) {
        kP = newKP;
    }

    public double getkP() {
        return kP;
    }

    // KD controls
    public void setkD(double newKD) {
        kD = newKD;
    }

    public double getkD() {
        return kD;
    }

    // Reset controller timing
    public void resetTimer() {
        timer.reset();
        firstDetection = true;
    }

    // Update turret using Limelight horizontal TX
    public void update(Double curTX) {

        double deltaTime = timer.seconds();
        timer.reset();

        // Read limit switches
        boolean leftTriggered = leftLimit.isPressed();
        boolean rightTriggered = rightLimit.isPressed();

        telemetry.addData("Left Limit", leftTriggered);
        telemetry.addData("Right Limit", rightTriggered);

        // Stop turret if no AprilTag is detected
        if (curTX == null) {

            power = 0;
            turret.setPower(0);

            lastError = 0;
            firstDetection = true;

            telemetry.addData("Turret Status", "No AprilTag detected");
            telemetry.addData("Motor Power", 0);
            return;
        }

        // PD controller
        double error = goalX - curTX;

        double pTerm = error * kP;

        double dTerm = 0;

        if (!firstDetection && deltaTime > 0.001) {
            dTerm = ((error - lastError) / deltaTime) * kD;
        }

        if (Math.abs(error) < angleTolerance) {
            power = 0;
        } else {
            power = Range.clip(
                    pTerm + dTerm,
                    -MAX_POWER,
                    MAX_POWER
            );
        }

        // Determine direction of turret movement
        boolean movingLeft =
                (power > 0 && POSITIVE_POWER_MOVES_LEFT) ||
                        (power < 0 && !POSITIVE_POWER_MOVES_LEFT);

        // Prevent movement past physical endpoints
        if (leftTriggered && rightTriggered) {
            power = 0;
        }
        else if (leftTriggered && movingLeft) {
            power = 0;
        }
        else if (rightTriggered && !movingLeft) {
            power = 0;
        }

        // Telemetry
        telemetry.addData("Turret Status", "Tracking AprilTag");
        telemetry.addData("TX", curTX);
        telemetry.addData("Error", error);
        telemetry.addData("P Term", pTerm);
        telemetry.addData("D Term", dTerm);
        telemetry.addData("Motor Power", power);

        // Apply motor power
        turret.setPower(power);

        lastError = error;
        firstDetection = false;
    }

    // Stop turret when OpMode ends
    public void stop() {
        if (turret != null) {
            turret.setPower(0);
        }
    }
}