package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="Feature Bot Auto By Encoder", group="Feature Bot")
public class FeatureBotAutoByEncoder extends LinearOpMode {

    // Drivetrain motors (4-motor Mecanum setup matching FeatureBotTeleOpBlue / DriveTest)
    private DcMotorEx frontLeftDrive   = null;
    private DcMotorEx frontRightDrive  = null;
    private DcMotorEx backLeftDrive    = null;
    private DcMotorEx backRightDrive   = null;

    // Shooter and Intake mechanisms
    private DcMotorEx frontShooterMotor = null;
    private DcMotorEx backShooterMotor  = null;
    private CRServo   shooterServo      = null;
    private DcMotorEx intakeMotor       = null;

    private final ElapsedTime runtime = new ElapsedTime();

    // --- Encoder & Wheel Calculations ---
    // Adjust COUNTS_PER_MOTOR_REV based on your motor model:
    // GoBILDA 312 RPM Yellow Jacket: 537.7
    // TETRIX: 1440
    // REV Core Hex: 288
    static final double COUNTS_PER_MOTOR_REV    = 537.7; 
    static final double DRIVE_GEAR_REDUCTION    = 1.0;     // No external gearing
    static final double WHEEL_DIAMETER_INCHES   = 4.33;    // Standard 96mm mecanum wheel
    static final double COUNTS_PER_INCH         = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) /
                                                  (WHEEL_DIAMETER_INCHES * Math.PI);

    static final double DRIVE_SPEED             = 0.6;
    static final double TURN_SPEED              = 0.5;
    static final double SHOOTER_VELOCITY        = 1700.0;  // Target velocity for shooter flywheels
    
    @Override
    public void runOpMode() {

        // Initialize all 4 drivetrain motors using your robot configuration names
        frontLeftDrive  = hardwareMap.get(DcMotorEx.class, "frontLeftDrive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "frontRightDrive");
        backLeftDrive   = hardwareMap.get(DcMotorEx.class, "backLeftDrive");
        backRightDrive  = hardwareMap.get(DcMotorEx.class, "backRightDrive");

        // Initialize Shooter and Intake hardware
        frontShooterMotor = hardwareMap.get(DcMotorEx.class, "frontShooterMotor");
        backShooterMotor  = hardwareMap.get(DcMotorEx.class, "backShooterMotor");
        shooterServo      = hardwareMap.get(CRServo.class, "shooterServo");
        intakeMotor       = hardwareMap.get(DcMotorEx.class, "intakeMotor");

        // Configure Shooter motors
        frontShooterMotor.setDirection(DcMotor.Direction.FORWARD);
        frontShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        backShooterMotor.setDirection(DcMotor.Direction.FORWARD);
        backShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        shooterServo.setDirection(CRServo.Direction.FORWARD);

        // Configure Intake motor
        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setPower(0);

        // Set motor directions (Left side reversed so positive power drives forward)
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);

        // Reset encoders
        frontLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        // Use encoders
        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set zero power behavior to BRAKE so the robot stops promptly
        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Send telemetry message to indicate successful initialization
        telemetry.addData("Status", "Initialized. Starting at: ");
        telemetry.addData("Encoders (FL, FR, BL, BR)", "%d : %d : %d : %d",
                frontLeftDrive.getCurrentPosition(),
                frontRightDrive.getCurrentPosition(),
                backLeftDrive.getCurrentPosition(),
                backRightDrive.getCurrentPosition());
        telemetry.update();

        // Wait for the game to start (driver presses START on Driver Station)
        waitForStart();

        if (opModeIsActive()) {
            // --- Autonomous Path Sequence: Start right in front of the hive ---

            telemetry.addData("Status", "Shooting sequence starting...");
            telemetry.update();

            // 1. Front and back shooter motors turn on
            frontShooterMotor.setVelocity(SHOOTER_VELOCITY);
            backShooterMotor.setVelocity(SHOOTER_VELOCITY);

            // 2. Turn on shooter servo
            shooterServo.setPower(0.75);

            // 3. Wait 1.5 seconds for flywheels and servo to spin up / feed
            sleep(1500);

            // 4. Activate the intake motor to push/collect balls
            telemetry.addData("Status", "Activating intake...");
            telemetry.update();
            intakeMotor.setPower(1.0); // Run intake (adjust sign if it needs to reverse)

            // 5. Run everything for another 2.0 seconds to score all balls
            sleep(2000);

            // 6. Stop shooter, servo, and intake
            frontShooterMotor.setVelocity(0.0);
            backShooterMotor.setVelocity(0.0);
            shooterServo.setPower(0.0);
            intakeMotor.setPower(0.0);

            telemetry.addData("Status", "Driving away and parking...");
            telemetry.update();

            // 7. Drive backward away from the hive (e.g. 24 inches back)
            encoderDrive(DRIVE_SPEED, -24, -24, 4.0);

            // 8. Drive to parking area (turn and drive)
            encoderDrive(TURN_SPEED, 12, -12, 3.0);   // Turn
            encoderDrive(DRIVE_SPEED, -18, -18, 3.0);  // Drive into parking area

            telemetry.addData("Path", "Complete");
            telemetry.update();
            sleep(1000);
        }
    }

    /**
     * Method to perform a relative move using encoders across all 4 Mecanum motors.
     * @param speed Speed from 0.0 to 1.0
     * @param leftInches Distance in inches for left side motors (positive = forward, negative = backward)
     * @param rightInches Distance in inches for right side motors
     * @param timeoutS Maximum time in seconds allowed for this move
     */
    public void encoderDrive(double speed, double leftInches, double rightInches, double timeoutS) {
        int newFrontLeftTarget;
        int newBackLeftTarget;
        int newFrontRightTarget;
        int newBackRightTarget;

        if (opModeIsActive()) {
            // Calculate new target positions
            newFrontLeftTarget = frontLeftDrive.getCurrentPosition() + (int)(leftInches * COUNTS_PER_INCH);
            newBackLeftTarget  = backLeftDrive.getCurrentPosition() + (int)(leftInches * COUNTS_PER_INCH);
            newFrontRightTarget = frontRightDrive.getCurrentPosition() + (int)(rightInches * COUNTS_PER_INCH);
            newBackRightTarget  = backRightDrive.getCurrentPosition() + (int)(rightInches * COUNTS_PER_INCH);

            // Set targets
            frontLeftDrive.setTargetPosition(newFrontLeftTarget);
            backLeftDrive.setTargetPosition(newBackLeftTarget);
            frontRightDrive.setTargetPosition(newFrontRightTarget);
            backRightDrive.setTargetPosition(newBackRightTarget);

            // Switch to RUN_TO_POSITION mode
            frontLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            backLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            frontRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            backRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            // Reset timeout and apply power
            runtime.reset();
            frontLeftDrive.setPower(Math.abs(speed));
            backLeftDrive.setPower(Math.abs(speed));
            frontRightDrive.setPower(Math.abs(speed));
            backRightDrive.setPower(Math.abs(speed));

            // Keep looping while active, within timeout, and motors are busy
            while (opModeIsActive() &&
                    (runtime.seconds() < timeoutS) &&
                    (frontLeftDrive.isBusy() && frontRightDrive.isBusy() &&
                     backLeftDrive.isBusy() && backRightDrive.isBusy())) {

                telemetry.addData("Pathing", "Running to target...");
                telemetry.addData("Left Pos (FL/BL)", "%d / %d", frontLeftDrive.getCurrentPosition(), backLeftDrive.getCurrentPosition());
                telemetry.addData("Right Pos (FR/BR)", "%d / %d", frontRightDrive.getCurrentPosition(), backRightDrive.getCurrentPosition());
                telemetry.update();
            }

            // Stop all motion
            frontLeftDrive.setPower(0);
            backLeftDrive.setPower(0);
            frontRightDrive.setPower(0);
            backRightDrive.setPower(0);

            // Revert to RUN_USING_ENCODER mode
            frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            // Brief pause between moves
            sleep(250);
        }
    }
}
