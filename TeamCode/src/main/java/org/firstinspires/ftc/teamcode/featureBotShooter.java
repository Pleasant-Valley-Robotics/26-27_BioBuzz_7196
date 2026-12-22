package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;


@Disabled
@TeleOp
public class featureBotShooter extends OpMode {

    DcMotorEx shooterWheel1;
    DcMotorEx shooterWheel2;
    boolean shouldIShoot = false;
    boolean didIShoot = false;

    double shooterVelocity = 1200;

    boolean dpadUpChangeRecently = false;
    boolean dpadDownChangeRecently = false;

    @Override
    public void init() {
        shooterWheel1 = hardwareMap.get(DcMotorEx.class, "shooterWheel1");
        shooterWheel1.setDirection(DcMotorEx.Direction.REVERSE);
        shooterWheel1.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        shooterWheel2 = hardwareMap.get(DcMotorEx.class, "shooterWheel2");
        shooterWheel2.setDirection(DcMotorEx.Direction.REVERSE);
        shooterWheel2.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        this.telemetry = telemetry;


    }

    @Override
    public void loop() {

        if (gamepad2.right_bumper && !didIShoot) {
            shouldIShoot = !shouldIShoot;
        }

        didIShoot = gamepad2.right_bumper;

        if (shouldIShoot) {
            shooterWheel1.setVelocity(shooterVelocity);
            shooterWheel2.setVelocity(shooterVelocity);
        } else {
            shooterWheel1.setPower(0.0);
            shooterWheel2.setPower(0.0);
        }

        if (gamepad2.dpad_up && !dpadUpChangeRecently) {
            shooterVelocity += 100;

        }
        if (gamepad2.dpad_down && !dpadDownChangeRecently) {
            shooterVelocity -= 100;
        }

        dpadUpChangeRecently = gamepad2.dpad_up;
        dpadDownChangeRecently = gamepad2.dpad_down;

        if (shooterVelocity > 6000) {
            shooterVelocity = 6000;
        }
        if (shooterVelocity < 100) {
            shooterVelocity = 100;
        }

        telemetry.addData("Shooter Velocity: ", shooterVelocity);
        telemetry.addData("Shooter", shouldIShoot);
        telemetry.update();
    }
}

