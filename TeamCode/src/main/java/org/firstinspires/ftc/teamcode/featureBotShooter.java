package org.firstinspires.ftc.teamcode;


import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;


@TeleOp
public class featureBotShooter extends OpMode {

    DcMotor shooterWheel;
    boolean shouldIShoot = false;
    boolean didIShoot = false;

    double power = 0.75;

    boolean dpadUpChangeRecently = false;
    boolean dpadDownChangeRecently = false;

    @Override
    public void init() {
        shooterWheel = hardwareMap.get(DcMotor.class, "shooterWheel");
        shooterWheel.setDirection(DcMotor.Direction.REVERSE);
        shooterWheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        this.telemetry = telemetry;
    }

    @Override
    public void loop() {

        if (gamepad2.right_bumper && !didIShoot) {
            shouldIShoot = !shouldIShoot;
        }

        didIShoot = gamepad2.right_bumper;

        if (shouldIShoot) {
            shooterWheel.setPower(power);
        } else {
            shooterWheel.setPower(0.0);
        }

        if (gamepad2.dpad_up && !dpadUpChangeRecently) {
            power += 0.05;

        }
        if (gamepad2.dpad_down && !dpadDownChangeRecently) {
            power -= 0.05;
        }

        dpadUpChangeRecently = gamepad2.dpad_up;
        dpadDownChangeRecently = gamepad2.dpad_down;

        if (power > 0.9) {
            power = 0.9;
        }
        if (power < 0.05) {
            power = 0.05;
        }

        telemetry.addData("Power: ", power);
        telemetry.addData("Shooter", shouldIShoot);
        telemetry.update();
    }
}

