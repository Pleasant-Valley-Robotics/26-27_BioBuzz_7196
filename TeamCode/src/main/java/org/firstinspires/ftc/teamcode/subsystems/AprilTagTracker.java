
package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import java.util.List;

public class AprilTagTracker {

    public enum Alliance {
        RED,
        BLUE
    }

    private Alliance alliance = Alliance.RED;

    // Select alliance before the OpMode starts
    public void setAlliance(Alliance alliance) {
        this.alliance = alliance;
    }

    // Find a visible AprilTag belonging to the selected alliance
    public Double getTargetX(LLResult result) {

        if (result == null || !result.isValid()) {
            return null;
        }

        List<LLResultTypes.FiducialResult> aprilTags =
                result.getFiducialResults();

        for (LLResultTypes.FiducialResult tag : aprilTags) {

            int id = tag.getFiducialId();

            if (alliance == Alliance.RED && (id == 32 || id == 35)) {
                return tag.getTargetXDegrees();
            }

            if (alliance == Alliance.BLUE && (id == 39 || id == 44)) {
                return tag.getTargetXDegrees();
            }
        }

        
        return null;
    }
}
