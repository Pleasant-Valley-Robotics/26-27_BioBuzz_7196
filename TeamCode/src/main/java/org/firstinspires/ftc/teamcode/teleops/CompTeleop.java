/* Copyright (c) 2025 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package org.firstinspires.ftc.teamcode.teleops;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Webcam;
import org.firstinspires.ftc.teamcode.utility.Robot;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.utility.Storage;
import org.firstinspires.ftc.teamcode.utility.Storage.Alliance;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

/*
 * This OpMode illustrates how to program your robot to drive field relative.  This means
 * that the robot drives the direction you push the joystick regardless of the current orientation
 * of the robot.
 *
 * This OpMode assumes that you have four mecanum wheels each on its own motor named:
 *   front_left_motor, front_right_motor, back_left_motor, back_right_motor
 *
 *   and that the left motors are flipped such that when they turn clockwise the wheel moves backwards
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 *
 */
@TeleOp(name = "compTeleOp", group = "Robot")
public class CompTeleop extends OpMode {
    Robot robot = new Robot();
    Webcam webcam = new Webcam();
    private ElapsedTime runtime = new ElapsedTime();

    //This is the desired velocity that we want to use
    double targetVelocity = 1125.0;
    double maxFeederSpeed = 0.3;
    double DRIVE_MULTIPLIER = 0.3;
//    public MecanumDrive mecanumDrive;

    double kP = 0.05;
    double kD = 0.002;
    double lastError = 0.0;
    boolean autoAim = false;

    private static String DESIRED_CLUSTER = "RED_AUDIENCE";

    @Override
    public void init() {
        // This imports the set-up function which defines all the motors and looks for their designated names
        robot.setUpRobot(hardwareMap);
        robot.launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        robot.launcher.setVelocityPIDFCoefficients(Robot.launcherPIDF.kP,Robot.launcherPIDF.kI, Robot.launcherPIDF.kD, Robot.launcherPIDF.kF);
        webcam.Camera(hardwareMap); // Hardware mapping the Camera
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        waitForStart(); // Waiting for the start button to be pressed

        Webcam.initAprilTag(); // Sets up the processors on the camera and sets the resolution

        if(gamepad1.bWasPressed()){
            Storage.alliance = Alliance.RED;
        } else if (gamepad1.xWasPressed()){
            Storage.alliance = Alliance.BLUE;
        }

        runtime.reset();
    }

    private void waitForStart() {

    }

    @Override
    public void loop() {
        telemetry.addLine("Webcam initialized!");
        Webcam.telemetryAprilTag(telemetry); // Displays the telemetry of the April Tag that it sees and the center that it detects

        telemetry.addLine("Press A to reset Yaw");
        telemetry.addLine("Gamepad 1: Chassis");
        telemetry.addLine("Gamepad 2: Endefectors");
        telemetry.addLine("G2: Right stick is intake - up = intake & down = outtake");
        telemetry.addLine("G2: Left bumper starts the launcher & B stops it");
        telemetry.addData("Target Velocity", targetVelocity);
        telemetry.addData("Velocity", robot.launcher.getVelocity());
        telemetry.addData("Velocity Error", 1175.0 - robot.launcher.getVelocity());
        telemetry.update();
        //Sets up the drivetrain
        //if (gamepad1.left_bumper) {
          //  mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        //}

        if (gamepad1.dpad_left) {
            Webcam.visionPortal.stopStreaming();
        } else if (gamepad1.dpad_right) {
            Webcam.visionPortal.resumeStreaming();
        }
        if (gamepad2.x) {
            robot.depollinator.setPosition(0.567);
        }
        if (gamepad2.y) {
            robot.depollinator.setPosition(0.0);
        }
        //Increases the velocity based on the current target Velocity
        if (gamepad2.dpad_up){
            robot.launcher.setVelocity(targetVelocity + 50.0);
        }
        //Decreases the velocity based on the current target Velocity
        if (gamepad2.dpad_down){
            robot.launcher.setVelocity(targetVelocity - 10.0);
        }

        //Starts the launcher motor
        if (gamepad2.left_bumper){
            robot.launcher.setVelocity(targetVelocity);
        }
        if (gamepad2.bWasPressed()){
            robot.launcher.setVelocity(0.0);
        }

        //Starts the launcher feeder to feed the pollen to the launcher wheel
        robot.launcherFeeder.setPower(gamepad2.left_stick_y * maxFeederSpeed); // Gives the power

        robot.intake.setPower(-gamepad2.right_stick_y); // This gives the right stick on the second gamepad the power to intake and outtake
        robot.rightFeeder.setPower(-gamepad2.right_stick_y);
        robot.leftFeeder.setPower(-gamepad2.right_stick_y);

        if (Storage.alliance == Alliance.RED && gamepad1.dpad_up) {
            Storage.AprilTagClustersRed redClusters = Storage.AprilTagClustersRed.RED_AUDIENCE;
            DESIRED_CLUSTER = "RED_AUDIENCE";
        } else if (Storage.alliance == Alliance.RED && gamepad1.dpad_down) {
            Storage.AprilTagClustersRed redClusters = Storage.AprilTagClustersRed.RED_SCORING;
            DESIRED_CLUSTER = "RED_SCORING";
        }

        if (Storage.alliance == Alliance.BLUE && gamepad1.dpad_up) {
            Storage.AprilTagClustersBlue blueClusters = Storage.AprilTagClustersBlue.BLUE_SCORING;
            DESIRED_CLUSTER = "BLUE_SCORING";
        } else if (Storage.alliance == Alliance.BLUE && gamepad1.dpad_down) {
            Storage.AprilTagClustersBlue blueClusters = Storage.AprilTagClustersBlue.BLUE_AUDIENCE;
            DESIRED_CLUSTER = "BLUE_AUDIENCE";
        }

        double max = 0.0;

        double axial   = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
        double lateral =  gamepad1.left_stick_x;
        double yaw     =  gamepad1.right_stick_x;

        double bearing = webcam.getBearing(DESIRED_CLUSTER);


        telemetry.addData("Bearing:", webcam.getBearing(DESIRED_CLUSTER));

        if (autoAim) {
            double error = -(bearing);
            double autoAimPower = kP * error;
            yaw = autoAimPower;
        }

        double frontLeftPower = axial + lateral + yaw;
        double backLeftPower = axial - lateral + yaw;
        double frontRightPower = axial - lateral - yaw;
        double backRightPower = axial + lateral - yaw;

        max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if(max > 1.0) {
            frontLeftPower /= max;
            backLeftPower /= max;
            frontRightPower /= max;
            backRightPower /= max;
        }

        robot.frontLeftDrive.setPower(frontLeftPower);
        robot.backLeftDrive.setPower(backLeftPower);
        robot.frontRightDrive.setPower(frontRightPower);
        robot.backRightDrive.setPower(backRightPower);


        if (gamepad1.yWasPressed()) {
            autoAim = !autoAim;
        }
    //    Webcam.visionPortal.close();
    }

//    public void autoAim (double yawError) {
//        double currentError = detection.ftcPose.yaw;
//        double correctionPower = (yawError * kP);
//
//        double turnPower = Math.max(-0.5, Math.min(0.5, turnPower));
//
//        robot.frontLeftDrive.setPower(-turnPower);
//        robot.backLeftDrive.setPower(-turnPower);
//        robot.frontRightDrive.setPower(turnPower);
//        robot.backRightDrive.setPower(turnPower);
//
//        lastError = yawError;
    }


