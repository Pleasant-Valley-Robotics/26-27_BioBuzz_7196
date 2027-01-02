package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@Disabled
@TeleOp
public class RedAllianceDistanceGetter extends OpMode {

    private Limelight3A limelight3A;
    private final int[] redClusterIds = {
            34, 35, 36, 37, // Red audience side
            30, 31, 32, 33  // Red scoring side
    };

    @Override
    public void init() {
        limelight3A = hardwareMap.get(Limelight3A.class, "limelight");
        limelight3A.pipelineSwitch(0);
    }

    @Override
    public void start() {
        limelight3A.start();
    }

    @Override
    public void loop() {
        LLResult llresult = limelight3A.getLatestResult();
        String clusterFound = "None";

        double closestDistance = Double.POSITIVE_INFINITY;
        Integer closestId = null;


        if (llresult != null && llresult.isValid()) {


            for (LLResultTypes.FiducialResult tag : llresult.getFiducialResults()) {
                int id = tag.getFiducialId();

                for (int possibleId : redClusterIds) {
                    if (id == possibleId) {
                        Pose3D pose = tag.getTargetPoseCameraSpace();

                        if (pose != null) {
                            double xDistance = pose.getPosition().x;
                            double yDistance = pose.getPosition().y;
                            double zDistance = pose.getPosition().z;
                            double currentIdDistance = Math.sqrt((xDistance*xDistance)+(yDistance*yDistance)+(zDistance*zDistance)) * 39.3701;

                            if (Double.isFinite(currentIdDistance) && currentIdDistance > 0 && currentIdDistance < closestDistance) {
                                closestId = id;
                                closestDistance = currentIdDistance;
                            }
                            break;
                        }
                    }
                }
            }
        }

        if (closestId != null) {
            if (closestId == 34 || closestId == 35 || closestId == 36 || closestId == 37) {
                clusterFound = "Cluster #1-Red Audience Side";
            } else {
                clusterFound = "Cluster #2-Red Scoring Side";
            }
        }

        if (Double.isFinite(closestDistance) && closestDistance > 0) {
            telemetry.addData("Cluster Detected", clusterFound);
            telemetry.addData("Distance (inches) to closest", closestDistance);
            telemetry.addData("Closest apriltag", closestId);
        } else {
            telemetry.addData("Cluster Detected", clusterFound);
            telemetry.addData("Distance (inches) to closest", "Can't Find rn");
            telemetry.addData("Closest apriltag", "None!");
        }
        telemetry.update();
    }

    @Override
    public void stop() {
        limelight3A.stop();
    }
}