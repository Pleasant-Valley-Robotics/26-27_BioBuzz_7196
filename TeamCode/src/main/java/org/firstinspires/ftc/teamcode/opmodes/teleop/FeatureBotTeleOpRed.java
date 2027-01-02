
package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.subsystems.TurretMechV2;
import org.firstinspires.ftc.teamcode.subsystems.AprilTagTracker;
import org.firstinspires.ftc.teamcode.subsystems.PollenDetector;

@TeleOp(name = "Feature Bot TeleOp RED", group = "Feature Bot")
public class FeatureBotTeleOpRed extends OpMode {

    // Drivetrain motors
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;
    DcMotorEx backShooterMotor;
    DcMotorEx frontShooterMotor;
    CRServo shooterServo;
    Servo depollinator;
    boolean shouldIShoot = false;
    boolean didIShoot = false;
    double pollenShooterVelocity = 1700;
    double nectarShooterVelocity = 1700;

    //   boolean dpadUpChangeRecently = false;
 //   boolean dpadDownChangeRecently = false;

    //intake
    DcMotor intakeMotor;


    // Limelight
    private Limelight3A limelight;

    // Turret and AprilTag systems
    private TurretMechV2 turret = new TurretMechV2();
    private AprilTagTracker tracker = new AprilTagTracker();

    // Webcam pollen (yellow) detector
    private PollenDetector pollen = new PollenDetector();

    // Initial drivetrain speed
    private final double driveScale = 0.75;

    // Search mode
    private boolean searchEnabled = false;
    private boolean previousSearchButton = false;
    // Index of the Python pipeline in the Limelight web UI.
    private static final int CLUSTER_PIPELINE = 3;

    // Camera pitch in degrees, + = tilted up (0 = level, 90 = straight up).
    // Measure this on the robot.
    private static final double CAMERA_PITCH_DEG = 30.0;

    // Python input [1] values
    private static final double ANY = 0, BLUE = 1, RED = 2;

    // python layout (must match apriltag_cluster.py). Distances are in inches,
    // angles in degrees: use Math.toRadians() before Math.sin/cos/tan.
    private static final int CLUSTER_ID = 0, NUM_TAGS = 1, RANGE = 2, BEARING = 3,
            HEIGHT = 4, ELEVATION = 5, STICKER_PITCH = 6, ROLL = 7;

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

        backShooterMotor = hardwareMap.get(DcMotorEx.class, "backShooterMotor");
        backShooterMotor.setDirection(DcMotorEx.Direction.FORWARD);
        backShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        backShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        frontShooterMotor = hardwareMap.get(DcMotorEx.class, "frontShooterMotor");
        frontShooterMotor.setDirection(DcMotorEx.Direction.FORWARD);
        frontShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        frontShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        shooterServo = hardwareMap.get(CRServo.class, "shooterServo");
        shooterServo.setDirection(DcMotorEx.Direction.FORWARD);

        depollinator = hardwareMap.get(Servo.class, "depollinator");
        depollinator.setPosition(0.0);


        // Initialize Limelight
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(CLUSTER_PIPELINE);
        limelight.start();

        double alliance = ANY;
        if (gamepad1.b) alliance = RED;
        if (gamepad1.x) alliance = BLUE;
        if (gamepad1.a) alliance = ANY;
        telemetry.addData("Alliance (B red / X blue / A any)",
                    alliance == RED ? "RED" : alliance == BLUE ? "BLUE" : "ANY");
        telemetry.update();

        // Inputs: [0] 1 = inputs valid (0 makes the script use its own defaults),
        // [1] alliance, [2] camera pitch in degrees
        limelight.updatePythonInputs(new double[] {1, alliance, CAMERA_PITCH_DEG, 0, 0, 0, 0, 0});

        // Initialize turret
        turret.init(hardwareMap, telemetry);

        // Initialize pollen detector (call only once)
        pollen.init(hardwareMap);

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

        // --------------------------------
        // 1. DRIVETRAIN CONTROL
        // --------------------------------

        intakeMotor.setPower(gamepad2.left_stick_y/1.2);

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
        double[] py = (result != null) ? result.getPythonOutput() : null;

        if (gamepad2.right_bumper && !didIShoot) {
            shouldIShoot = !shouldIShoot;
        }

        didIShoot = gamepad2.right_bumper;

        if (shouldIShoot) {
            double targetVelocity;
            if(pollen.seesPollen()) {
                targetVelocity = pollenShooterVelocity;

            }
            else{
                targetVelocity = nectarShooterVelocity;
            }
            frontShooterMotor.setVelocity(targetVelocity);
            backShooterMotor.setVelocity(targetVelocity);

            // Spin feeder servo only when shooter motors reach ~90% speed
            if (Math.abs(frontShooterMotor.getVelocity()) >= targetVelocity * 0.9 &&
                    Math.abs(backShooterMotor.getVelocity()) >= targetVelocity * 0.9) {
                shooterServo.setPower(0.75);
            } else {
                shooterServo.setPower(0.0);
            }

        } else {
            frontShooterMotor.setVelocity(0.0);
            backShooterMotor.setVelocity(0.0);

            shooterServo.setPower(0.0);
        }

//
//        bool ToggleShooting = false;
//        if(gamepad1.aWasPressed())
//        {
//            ToggleShooting = !ToggleShooting;
//        }

//        if (gamepad2.dpad_up && !dpadUpChangeRecently) {
//            pollenShooterVelocity += 100;
//
//        }
//        if (gamepad2.dpad_down && !dpadDownChangeRecently) {
//            pollenShooterVelocity -= 100;
//        }
//
//        dpadUpChangeRecently = gamepad2.dpad_up;
//        dpadDownChangeRecently = gamepad2.dpad_down;
//
//        //max is 6000
//        if (pollenShooterVelocity > 2000) {
//            pollenShooterVelocity = 2000;
//        }
//        if (pollenShooterVelocity < 100) {
//            pollenShooterVelocity = 100;
 //       }
        if(gamepad2.y){
            depollinator.setPosition(0.87);
        }
        if(gamepad2.a){
            depollinator.setPosition(0.0);
        }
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
// Priority 2: Lock onto bearing 0 using Python cluster bearing
        else if (py != null && py.length >= 8 && py[CLUSTER_ID] >= 0) {

            turret.update(py[BEARING]);

        }
// Priority 3: Automatic AprilTag tracking
        else if (targetX != null) {

            turret.update(targetX);

        }
// Priority 4: Search for AprilTags
        else if (searchEnabled) {

            turret.search();

        }
// Priority 5: Hold position
        else {

            turret.hold();

        }

        telemetry.addData("Search Enabled", searchEnabled);
        telemetry.addData("Manual Override",
                Math.abs(manualInput) > 0.08);

        // --------------------------------
        // 4. TELEMETRY
        // --------------------------------
        telemetry.addData("Shooter Velocity: ", frontShooterMotor.getVelocity());
        telemetry.addData("Shooter", shouldIShoot);

        telemetry.addData("Alliance", "RED");
        telemetry.addData("Target TX", targetX == null ? "None" : targetX);
        telemetry.addData("Pollen Seen", pollen.seesPollen());

        telemetry.addData("FL Power", frontLeftPower * driveScale);
        telemetry.addData("FR Power", frontRightPower * driveScale);
        telemetry.addData("BL Power", backLeftPower * driveScale);
        telemetry.addData("BR Power", backRightPower * driveScale);


        if (py != null && py.length >= 8 && py[CLUSTER_ID] >= 0) {
            telemetry.addData("Cluster", "%d  (%d/4 tags)", (int) py[CLUSTER_ID], (int) py[NUM_TAGS]);
            telemetry.addData("Range (in)", "%.1f", py[RANGE]);
            telemetry.addData("Bearing (+ left)", "%.2f°", py[BEARING]);
            telemetry.addData("Height (in)", "%.1f", py[HEIGHT]);
            telemetry.addData("Elevation", "%.2f°", py[ELEVATION]);
            telemetry.addData("Sticker pitch", "%.1f°", py[STICKER_PITCH]);
            telemetry.addData("Roll", "%.1f°  %s", py[ROLL],
                    Math.abs(py[ROLL]) < 90 ? "right-side up" : "upside down");


        } else {
            telemetry.addLine("No cluster");
        }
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
        limelight.stop();
    }
}
