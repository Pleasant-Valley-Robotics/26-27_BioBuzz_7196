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

    DcMotorEx backShooterMotor;
    DcMotorEx frontShooterMotor;
    boolean shouldIShoot = false;
    boolean didIShoot = false;

    double shooterVelocity = 1200;

    boolean dpadUpChangeRecently = false;
    boolean dpadDownChangeRecently = false;

    @Override
    public void init() {
        backShooterMotor = hardwareMap.get(DcMotorEx.class, "shooterWheel1");
        backShooterMotor.setDirection(DcMotorEx.Direction.REVERSE);
        backShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        frontShooterMotor = hardwareMap.get(DcMotorEx.class, "shooterWheel2");
        frontShooterMotor.setDirection(DcMotorEx.Direction.REVERSE);
        frontShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        this.telemetry = telemetry;


    }

    @Override
    public void loop() {

        if (gamepad2.right_bumper && !didIShoot) {
            shouldIShoot = !shouldIShoot;
        }

        didIShoot = gamepad2.right_bumper;

        if (shouldIShoot) {
            backShooterMotor.setVelocity(shooterVelocity);
            frontShooterMotor.setVelocity(shooterVelocity);
        } else {
            backShooterMotor.setPower(0.0);
            frontShooterMotor.setPower(0.0);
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

