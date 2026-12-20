package org.firstinspires.ftc.teamcode.autos;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.SleepAction;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.utility.RoadRunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utility.Robot;
import org.firstinspires.ftc.teamcode.utility.Storage;

@Config
@Autonomous(name = "RedDelayedAUTO", group = "Autonomous")
public class RedDelayedAUTO extends LinearOpMode {
    Robot robot = new Robot();
    public static MecanumDrive drive;

    @Override
    public void runOpMode() {

        while (!isStopRequested() && !opModeIsActive()) {

            telemetry.update();
            telemetry.addLine("RED ALLIANCE");
        }
        Storage.autoRan = Storage.AutoRan.FACING_HIVE;

        //Here the initial position is set for the AUTO
        Pose2d initialPose = new Pose2d(-63.0198, 13.6450, Math.toRadians(-0.4131));
        drive = new MecanumDrive(hardwareMap, initialPose);
        robot.setUpRobot(hardwareMap);

        robot.launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(125.0, 0.0, 2.0, 12.75));

        /*
        This autonomous aims to get 1.5 tips by doing the following actions:
        1) Shooting 3 out of 4 preloaded pollen
        2) Intake 3 new pollen from the Garden
        3) Go to the other cell on the opposite side of the starting and shoot
        4) Park without touching the wall in order to earn the Leave & Park points and RP
         */

        waitForStart();

        if (isStopRequested()) return;

        //Start the AUTO by shooting the 3 of the four preloaded pollen
        Actions.runBlocking(
                new SequentialAction(
                        new SleepAction(10.0),
                        new SleepAction(0.3),
                        new Robot.shootBall(),
                        new SleepAction(0.1),
                        new Robot.shootBallSlow(),
                        new SleepAction(0.75)
                )
        );

//        //Approaching the Garden
//        Vector2d intakePosOne = new Vector2d(63.6597, -46.3874);
//        TrajectoryActionBuilder goToIntakeOne = drive.actionBuilder(drive.localizer.getPose())
//                .strafeToLinearHeading(intakePosOne, Math.toRadians(-90.9845))
//                .waitSeconds(0.1);
//
//        Actions.runBlocking(
//                new SequentialAction(
//                        goToIntakeOne.build(),
//                        new SleepAction(0.1)
//                )
//        );
//
//        //Finished intaking the pollen
//        Vector2d intakePosOneClose = new Vector2d(59.6098,-64.4207);
//        TrajectoryActionBuilder goToIntakeOneClose = drive.actionBuilder(drive.localizer.getPose())
//                .strafeToLinearHeading(intakePosOneClose, Math.toRadians(-23.236))
//                .waitSeconds(0.1);
//
//        Actions.runBlocking(
//                new SequentialAction(
//                        goToIntakeOneClose.build(),
//                        new SleepAction(0.1),
//                        new Robot.intakeBall(),
//                        new SleepAction(0.0)
//                )
//        );
//
//        //Un-intake position
//        Vector2d unIntake = new Vector2d(59.6098,-58.4207);
//        TrajectoryActionBuilder goToUnIntake = drive.actionBuilder(drive.localizer.getPose())
//                .strafeToLinearHeading(unIntake, Math.toRadians(-93.555))
//                .waitSeconds(0.25);
//
//        Actions.runBlocking(
//                new SequentialAction(
//                        goToUnIntake.build()
//                )
//        );
//
//        //Going to shoot at the other cell
//        Vector2d shootPositionEnd = new Vector2d(-64.5208, -24.0);
//        TrajectoryActionBuilder goToShootEnd = drive.actionBuilder(drive.localizer.getPose())
//                .strafeToLinearHeading(shootPositionEnd, Math.toRadians(-162.1357))
//                .waitSeconds(0.1);
//
//        Actions.runBlocking(
//                new SequentialAction(
//                        goToShootEnd.build(),
//                        new SleepAction(0.3),
//                        new Robot.shootBall(),
//                        new SleepAction(0.1),
//                        new Robot.shootBall(),
//                        new SleepAction(0.75)
//                )
//        );

        //Park position
        Vector2d parkPose = new Vector2d(-50.8278, -54.6341);
        TrajectoryActionBuilder goToParkPose = drive.actionBuilder(drive.localizer.getPose())
                .splineTo(parkPose, Math.toRadians(-120.4585))
                .waitSeconds(0.25);

        Actions.runBlocking(
                new SequentialAction(
                        goToParkPose.build()
                )
        ); //The robot ends AUTO here

    }// End of the OpMode

}// End of the autonomous class
