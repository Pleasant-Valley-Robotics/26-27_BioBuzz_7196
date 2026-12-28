package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;


@TeleOp
public class TotalTeleOp extends OpMode {

    //Shooter stuff:
    DcMotorEx backShooterMotor;
    DcMotorEx frontShooterMotor;

    CRServo shooterServo;

    //shooter variables
    boolean shouldIShoot = false;
    boolean didIShoot = false;
    double shooterVelocity = 1200;
    boolean dpadUpChangeRecently = false;
    boolean dpadDownChangeRecently = false;


    @Override
    public void init() {

        //hw map for shooter
        backShooterMotor = hardwareMap.get(DcMotorEx.class, "backShooterMotor");
        backShooterMotor.setDirection(DcMotorEx.Direction.REVERSE);
        backShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        frontShooterMotor = hardwareMap.get(DcMotorEx.class, "frontShooterMotor");
        frontShooterMotor.setDirection(DcMotorEx.Direction.REVERSE);
        frontShooterMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        shooterServo = hardwareMap.get(CRServo.class, "shooterServo");
        shooterServo.setDirection(DcMotorEx.Direction.REVERSE);


        this.telemetry = telemetry;

    }

    @Override
    public void loop() {

        if (gamepad2.right_bumper && !didIShoot) {
            shouldIShoot = !shouldIShoot;
        }

        didIShoot = gamepad2.right_bumper;

        if (shouldIShoot) {
            frontShooterMotor.setVelocity(shooterVelocity);
            backShooterMotor.setVelocity(shooterVelocity);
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

    }
}