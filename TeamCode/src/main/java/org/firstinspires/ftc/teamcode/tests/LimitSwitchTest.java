package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.TouchSensor;

@TeleOp(name = "Limit Switch Test")
public class LimitSwitchTest extends LinearOpMode {

    private TouchSensor leftLimit;
    private TouchSensor rightLimit;

    @Override
    public void runOpMode() {

        leftLimit = hardwareMap.get(TouchSensor.class, "leftLimit");
        rightLimit = hardwareMap.get(TouchSensor.class, "rightLimit");

        waitForStart();

        while (opModeIsActive()) {

            telemetry.addData("Left Sensor", leftLimit.isPressed());
            telemetry.addData("Right Sensor", rightLimit.isPressed());

            telemetry.update();
        }
    }
}