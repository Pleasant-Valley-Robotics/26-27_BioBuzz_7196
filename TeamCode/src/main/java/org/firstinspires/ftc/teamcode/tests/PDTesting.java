package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.subsystems.AprilTagTracker;
import org.firstinspires.ftc.teamcode.subsystems.TurretMechV2;

@TeleOp(name = "PD Testing", group = "Test")
public class PDTesting extends OpMode {

    // Drivetrain motors
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;

    // Limelight and Turret
    private Limelight3A limelight;
    private final TurretMechV2 turret = new TurretMechV2();
    private final AprilTagTracker tracker = new AprilTagTracker();

    private static final int CLUSTER_PIPELINE = 3;
    private static final double CAMERA_PITCH_DEG = 30.0;
    private static final double RED = 2;

    // Edge detection state variables for tuning kP and kD
    private boolean dpadUpPrev = false;
    private boolean dpadDownPrev = false;
    private boolean dpadLeftPrev = false;
    private boolean dpadRightPrev = false;

    // Current tunable parameters
    private double currentKP;
    private double currentKD;

    @Override
    public void init() {
        // Initialize drivetrain
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "frontLeftDrive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "frontRightDrive");
        backLeftDrive = hardwareMap.get(DcMotorEx.class, "backLeftDrive");
        backRightDrive = hardwareMap.get(DcMotorEx.class, "backRightDrive");

        // Motor directions
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);

        // Motor modes
        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Braking behavior
        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize Limelight and Turret
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(CLUSTER_PIPELINE);
        limelight.start();
        limelight.updatePythonInputs(new double[] {1, RED, CAMERA_PITCH_DEG, 0, 0, 0, 0, 0});

        turret.init(hardwareMap, telemetry);

        // Set alliance for tracker (e.g. RED)
        tracker.setAlliance(AprilTagTracker.Alliance.RED);

        // Load initial kP and kD from turret
        currentKP = turret.getkP();
        currentKD = turret.getkD();

        telemetry.addLine("PD Testing OpMode Initialized");
        telemetry.addLine("Gamepad 2 Dpad Up/Down: Adjust kP (+/- 0.0005)");
        telemetry.addLine("Gamepad 2 Dpad Right/Left: Adjust kD (+/- 0.0001)");
        telemetry.update();
    }

    @Override
    public void start() {
        limelight.start();
        turret.resetTimer();
    }

    @Override
    public void loop() {
        // --------------------------------
        // 1. DRIVETRAIN CONTROL (Gamepad 1)
        // --------------------------------
        double axial = -gamepad1.left_stick_y;
        double lateral = gamepad1.left_stick_x;
        double yaw = gamepad1.right_stick_x;

        double frontLeftPower = axial + lateral + yaw;
        double frontRightPower = axial - lateral - yaw;
        double backLeftPower = axial - lateral + yaw;
        double backRightPower = axial + lateral - yaw;

        double max = Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
        );

        if (max > 1.0) {
            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;
        }

        frontLeftDrive.setPower(frontLeftPower);
        frontRightDrive.setPower(frontRightPower);
        backLeftDrive.setPower(backLeftPower);
        backRightDrive.setPower(backRightPower);

        // --------------------------------
        // 2. DYNAMIC kP & kD TUNING (Gamepad 2)
        // --------------------------------
        boolean dpadUp = gamepad2.dpad_up;
        boolean dpadDown = gamepad2.dpad_down;
        boolean dpadRight = gamepad2.dpad_right;
        boolean dpadLeft = gamepad2.dpad_left;

        // kP adjustments
        if (dpadUp && !dpadUpPrev) {
            currentKP += 0.0005;
        }
        if (dpadDown && !dpadDownPrev) {
            currentKP = Math.max(0.0, currentKP - 0.0005);
        }

        // kD adjustments
        if (dpadRight && !dpadRightPrev) {
            currentKD += 0.0001;
        }
        if (dpadLeft && !dpadLeftPrev) {
            currentKD = Math.max(0.0, currentKD - 0.0001);
        }

        dpadUpPrev = dpadUp;
        dpadDownPrev = dpadDown;
        dpadRightPrev = dpadRight;
        dpadLeftPrev = dpadLeft;

        // Apply tuned values to turret
        turret.setkP(currentKP);
        turret.setkD(currentKD);

        // --------------------------------
        // 3. TURRET TRACKING & CONTROL
        // --------------------------------
        LLResult result = limelight.getLatestResult();
        double[] py = (result != null) ? result.getPythonOutput() : null;
        Double targetX = tracker.getTargetX(result);

        // Fallback to any fiducial result if alliance-filtered tracker returns null
        if (targetX == null && result != null && result.isValid() && result.getFiducialResults() != null && !result.getFiducialResults().isEmpty()) {
            targetX = result.getFiducialResults().get(0).getTargetXDegrees();
        }

        double manualInput = gamepad2.right_stick_x;

        if (Math.abs(manualInput) > 0.08) {
            turret.manualControl(manualInput);
        } else if (targetX != null) {
            turret.update(targetX);
        } else if (py != null && py.length >= 8 && py[0] >= 0 && py[1] > 0) {
            turret.update(py[3]);
        } else {
            turret.hold();
        }

        // --------------------------------
        // 4. TELEMETRY DISPLAY
        // --------------------------------
        telemetry.addData("=== PD TUNING ===", "");
        telemetry.addData("kP (Dpad Up/Down)", "%.5f", currentKP);
        telemetry.addData("kD (Dpad Right/Left)", "%.5f", currentKD);
        telemetry.addData("-----------------", "");
        telemetry.addData("Limelight Valid", result != null && result.isValid());
        telemetry.addData("Fiducial Count", result != null && result.getFiducialResults() != null ? result.getFiducialResults().size() : 0);
        telemetry.addData("Python Bearing", py != null && py.length >= 8 && py[0] >= 0 ? py[3] : "None");
        telemetry.addData("Target TX", targetX == null ? "None" : targetX);
        telemetry.addData("Manual Override", Math.abs(manualInput) > 0.08);
        telemetry.addData("Left Limit", turret.isLeftLimitPressed());
        telemetry.addData("Right Limit", turret.isRightLimitPressed());
        telemetry.update();
    }

    @Override
    public void stop() {
        frontLeftDrive.setPower(0);
        frontRightDrive.setPower(0);
        backLeftDrive.setPower(0);
        backRightDrive.setPower(0);
        turret.stop();
    }
}
