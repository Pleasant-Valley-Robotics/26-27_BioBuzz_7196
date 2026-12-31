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

    // Positive motor power moves RIGHT
    private static final boolean POSITIVE_POWER_MOVES_LEFT = false;

    // PD controller
    private double kP = 0.01200;
    private double kD = 0.0006;

    private double goalX = 0;
    private double lastError = 0;
    private double angleTolerance = 0.2;

    // Power limits
    private final double MAX_POWER = 0.35;
    private final double MANUAL_POWER = 0.30;
    private final double SEARCH_POWER = 0.18;

    private final double JOYSTICK_DEADBAND = 0.08;

    private double power = 0;

    private final ElapsedTime timer = new ElapsedTime();

    private boolean firstDetection = true;

    // Search direction: 1 = positive, -1 = negative
    // Initially searches toward the RIGHT
    private int searchDirection = 1;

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

    // P controls
    public void setkP(double newKP) {
        kP = newKP;
    }

    public double getkP() {
        return kP;
    }

    // D controls
    public void setkD(double newKD) {
        kD = newKD;
    }

    public double getkD() {
        return kD;
    }

    // Reset PD controller
    public void resetTimer() {
        timer.reset();
        lastError = 0;
        firstDetection = true;
    }

    // Read limit switches and protect endpoints
    private boolean applySafePower(double requestedPower) {

        boolean leftTriggered = leftLimit.isPressed();
        boolean rightTriggered = rightLimit.isPressed();

        telemetry.addData("Left Limit", leftTriggered);
        telemetry.addData("Right Limit", rightTriggered);

        // Both switches triggered: stop
        if (leftTriggered && rightTriggered) {
            power = 0;
            turret.setPower(0);
            telemetry.addData("Limit Warning", "Both switches active");
            return false;
        }

        boolean movingLeft =
                (requestedPower > 0 && POSITIVE_POWER_MOVES_LEFT) ||
                        (requestedPower < 0 && !POSITIVE_POWER_MOVES_LEFT);

        // Stop movement toward the left endpoint
        if (leftTriggered && movingLeft) {
            requestedPower = 0;
        }

        // Stop movement toward the right endpoint
        if (rightTriggered && !movingLeft && requestedPower != 0) {
            requestedPower = 0;
        }

        power = requestedPower;
        turret.setPower(power);

        return true;
    }

    // AUTOMATIC TRACKING
    public void update(Double curTX) {

        if (curTX == null) {
            hold();
            telemetry.addData("Turret Status", "No AprilTag detected");
            return;
        }

        double deltaTime = timer.seconds();
        timer.reset();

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

        applySafePower(power);

        telemetry.addData("Turret Status", "Automatic Tracking");
        telemetry.addData("TX", curTX);
        telemetry.addData("Error", error);
        telemetry.addData("P Term", pTerm);
        telemetry.addData("D Term", dTerm);
        telemetry.addData("Motor Power", power);

        lastError = error;
        firstDetection = false;
    }

    // MANUAL JOYSTICK CONTROL
    public void manualControl(double joystickX) {

        resetTimer();

        if (Math.abs(joystickX) < JOYSTICK_DEADBAND) {
            hold();
            return;
        }

        // Positive joystick X = move turret RIGHT
        double manualPower = joystickX * MANUAL_POWER;

        applySafePower(manualPower);

        telemetry.addData("Turret Status", "MANUAL OVERRIDE");
        telemetry.addData("Joystick X", joystickX);
        telemetry.addData("Motor Power", power);
    }

    // AUTOMATIC BACK-AND-FORTH SEARCH
    public void search() {

        resetTimer();

        boolean leftTriggered = leftLimit.isPressed();
        boolean rightTriggered = rightLimit.isPressed();

        // Reverse direction at endpoints
        if (rightTriggered && searchDirection == 1) {
            searchDirection = -1;
        }

        if (leftTriggered && searchDirection == -1) {
            searchDirection = 1;
        }

        // Apply slow search power
        double searchPower = searchDirection * SEARCH_POWER;

        applySafePower(searchPower);

        telemetry.addData("Turret Status", "SEARCHING");
        telemetry.addData("Search Direction",
                searchDirection == 1 ? "RIGHT" : "LEFT");
        telemetry.addData("Motor Power", power);
    }

    // Limit switch getters
    public boolean isLeftLimitPressed() {
        return leftLimit != null && leftLimit.isPressed();
    }

    public boolean isRightLimitPressed() {
        return rightLimit != null && rightLimit.isPressed();
    }

    //STOP MOTOR
    public void hold() {

        resetTimer();

        applySafePower(0);
        telemetry.addData("Turret Status", "HOLDING");
    }

    // Stop turret when Opmode ends
    public void stop() {

        if (turret != null) {
            turret.setPower(0);
        }
    }
}
