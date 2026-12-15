
package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Limelight AprilTag Test", group = "Tests")
public class LimelightAprilTagTest extends OpMode {

    private Limelight3A limelight;

    @Override
    public void init() {

        // Map Limelight
        limelight = hardwareMap.get(
                Limelight3A.class, "limelight"
        );

        telemetry.addLine("Limelight initialized");
        telemetry.update();
    }

    @Override
    public void start() {

        // Start Limelight
        limelight.start();
    }

    @Override
    public void loop() {

        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {

            telemetry.addData("Status", "Target detected!");

            telemetry.addData(
                    "Number of Tags",
                    result.getFiducialResults().size()
            );

            for (LLResultTypes.FiducialResult tag :
                    result.getFiducialResults()) {

                telemetry.addData(
                        "Tag ID",
                        tag.getFiducialId()
                );

                telemetry.addData(
                        "Target X",
                        tag.getTargetXDegrees()
                );

                telemetry.addData(
                        "Target Y",
                        tag.getTargetYDegrees()
                );
            }

        } else {

            telemetry.addData("Status", "No valid target");
        }

        telemetry.update();
    }

    @Override
    public void stop() {
        limelight.stop();
    }
}
