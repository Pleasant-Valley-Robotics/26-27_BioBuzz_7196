
package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.subsystems.TurretMechV2;
import org.firstinspires.ftc.teamcode.subsystems.AprilTagTracker;

@TeleOp(name = "Feature Bot TeleOp RED", group = "Feature Bot")
public class TestTeleopThing extends OpMode {

    // Drivetrain motors
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;

    //intake
    DcMotor intakeMotor;
//--------------------------------------------------------------------------------------------------
    //Shooter stuff:
    DcMotorEx backShooterMotor;
    DcMotorEx frontShooterMotor;
    CRServo shooterServo;
    boolean shouldIShoot = false;
    boolean didIShoot = false;
    double shooterVelocity = 1200;
    boolean dpadUpChangeRecently = false;
    boolean dpadDownChangeRecently = false;
//--------------------------------------------------------------------------------------------------

    // Limelight
    private Limelight3A limelight;

    // Turret and AprilTag systems
    private TurretMechV2 turret = new TurretMechV2();
    private AprilTagTracker tracker = new AprilTagTracker();

    // Initial drivetrain speed
    private final double driveScale = 1.0;

    // Search mode
    private boolean searchEnabled = false;
    private boolean previousSearchButton = false;
    @Override
    public void init() {
//--------------------------------------------------------------------------------------------------
        //hw map for shooter
        backShooterMotor = hardwareMap.get(DcMotorEx.class, "backShooterMotor");
        backShooterMotor.setDirection(DcMotorEx.Direction.REVERSE);
        backShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        frontShooterMotor = hardwareMap.get(DcMotorEx.class, "frontShooterMotor");
        frontShooterMotor.setDirection(DcMotorEx.Direction.REVERSE);
        frontShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        shooterServo = hardwareMap.get(CRServo.class, "shooterServo");
        shooterServo.setDirection(DcMotorEx.Direction.REVERSE);
//--------------------------------------------------------------------------------------------------

        this.telemetry = telemetry;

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

        //initialize intake
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        intakeMotor.setDirection(DcMotor.Direction.FORWARD); //change depending on whether its forward or back
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        // Select RED alliance
        tracker.setAlliance(AprilTagTracker.Alliance.RED);

        telemetry.addLine("RED Feature Bot Initialized");
        telemetry.addLine("Tracking AprilTags 32 and 35");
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

        intakeMotor.setPower(gamepad2.left_stick_y);

//--------------------------------------------------------------------------------------------^-----

        if (gamepad2.right_bumper && !didIShoot) {
            shouldIShoot = !shouldIShoot;
        }

        didIShoot = gamepad2.right_bumper;

        if (shouldIShoot) {
            frontShooterMotor.setVelocity(shooterVelocity);
            backShooterMotor.setVelocity(shooterVelocity);

            if (shouldIShoot) {
                frontShooterMotor.setVelocity(shooterVelocity);
                backShooterMotor.setVelocity(shooterVelocity);

                // Non-blocking check: Spin feeder servo when motors reach ~90% speed
                if (Math.abs(frontShooterMotor.getVelocity()) >= shooterVelocity * 0.9 &&
                        Math.abs(backShooterMotor.getVelocity()) >= shooterVelocity * 0.9) {
                    shooterServo.setPower(0.75);
                } else {
                    shooterServo.setPower(0.0);
                }
            }

            shooterServo.setPower(0.75);

        } else {
            frontShooterMotor.setVelocity(0.0);
            backShooterMotor.setVelocity(0.0);

            shooterServo.setPower(0.0);
        }

        if (gamepad2.dpad_up && !dpadUpChangeRecently) {
            shooterVelocity += 100;

        }
        if (gamepad2.dpad_down && !dpadDownChangeRecently) {
            shooterVelocity -= 100;
        }

        dpadUpChangeRecently = gamepad2.dpad_up;
        dpadDownChangeRecently = gamepad2.dpad_down;

        //max is 6000
        if (shooterVelocity > 2000) {
            shooterVelocity = 2000;
        }
        if (shooterVelocity < 100) {
            shooterVelocity = 100;
        }

        telemetry.addData("Shooter Velocity: ", shooterVelocity);
        telemetry.addData("Shooter", shouldIShoot);
        telemetry.update();
        //-----------------------------------------------------------------------------------------^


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

        // Gamepad 2 X toggles search mode
        boolean searchButton = gamepad2.x;

        if (searchButton && !previousSearchButton) {
            searchEnabled = !searchEnabled;
        }

        previousSearchButton = searchButton;

// Read manual turret joystick
        double manualInput = gamepad2.right_stick_x;

// Priority 1: Manual override
        if (Math.abs(manualInput) > 0.08) {

            turret.manualControl(manualInput);

        }
// Priority 2: Automatic AprilTag tracking
        else if (targetX != null) {

            turret.update(targetX);

        }
// Priority 3: Search for AprilTags
        else if (searchEnabled) {

            turret.search();

        }
// Priority 4: Hold position
        else {

            turret.hold();

        }

        telemetry.addData("Search Enabled", searchEnabled);
        telemetry.addData("Manual Override",
                Math.abs(manualInput) > 0.08);

        // --------------------------------
        // 4. TELEMETRY
        // --------------------------------

        telemetry.addData("Alliance", "RED");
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

        //Shooter stop and intake stop
        intakeMotor.setPower(0);
        backShooterMotor.setPower(0);
        frontShooterMotor.setPower(0);
        shooterServo.setPower(0);


    }
}
