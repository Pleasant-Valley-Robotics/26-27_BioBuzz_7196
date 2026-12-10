
package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.subsystems.TurretMechV2;
import org.firstinspires.ftc.teamcode.subsystems.AprilTagTracker;

@TeleOp(name = "Feature Bot TeleOp BLUE", group = "Feature Bot")
public class FeatureBotTeleOpBlue extends OpMode {

    // Drivetrain motors
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;

    // Limelight
    private Limelight3A limelight;

    // Turret and AprilTag systems
    private TurretMechV2 turret = new TurretMechV2();
    private AprilTagTracker tracker = new AprilTagTracker();

    // Initial drivetrain speed
    private final double driveScale = 0.5;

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

        // Initialize Limelight
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        // Initialize turret
        turret.init(hardwareMap, telemetry);

        // Select BLUE alliance
        tracker.setAlliance(AprilTagTracker.Alliance.BLUE);

        telemetry.addLine("BLUE Feature Bot Initialized");
        telemetry.addLine("Tracking AprilTags 39 and 44");
        telemetry.addLine("Waiting for start...");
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
        // 1. DRIVETRAIN CONTROL
        // --------------------------------

        double axial = -gamepad1.left_stick_y;
        double lateral = gamepad1.left_stick_x;
        double yaw = gamepad1.right_stick_x;

        double frontLeftPower = axial + lateral + yaw;
        double frontRightPower = axial - lateral - yaw;
        double backLeftPower = axial - lateral + yaw;
        double backRightPower = axial + lateral - yaw;

        // Normalize wheel powers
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

        // Apply drivetrain power
        frontLeftDrive.setPower(frontLeftPower * driveScale);
        frontRightDrive.setPower(frontRightPower * driveScale);
        backLeftDrive.setPower(backLeftPower * driveScale);
        backRightDrive.setPower(backRightPower * driveScale);

        // --------------------------------
        // 2. LIMELIGHT APRILTAG DETECTION
        // --------------------------------

        LLResult result = limelight.getLatestResult();

        Double targetX = tracker.getTargetX(result);

        // --------------------------------
        // 3. TURRET CONTROL
        // --------------------------------

        turret.update(targetX);

        // --------------------------------
        // 4. TELEMETRY
        // --------------------------------

        telemetry.addData("Alliance", "BLUE");
        telemetry.addData("Target TX", targetX == null ? "None" : targetX);

        telemetry.addData("FL Power", frontLeftPower * driveScale);
        telemetry.addData("FR Power", frontRightPower * driveScale);
        telemetry.addData("BL Power", backLeftPower * driveScale);
        telemetry.addData("BR Power", backRightPower * driveScale);

        telemetry.update();
    }

    @Override
    public void stop() {

        // Stop drivetrain
        frontLeftDrive.setPower(0);
        frontRightDrive.setPower(0);
        backLeftDrive.setPower(0);
        backRightDrive.setPower(0);

        // Stop turret
        turret.stop();
    }
}
