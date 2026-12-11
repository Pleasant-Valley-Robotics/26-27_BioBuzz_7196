
/* Copyright (c) 2023 FIRST. All rights reserved.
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

package org.firstinspires.ftc.teamcode.subsystems;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

/*
 * This OpMode illustrates the basics of AprilTag recognition and pose estimation, using
 * two webcams.
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list.
 */
public class Webcam {
    public static final String DESIRED_CLUSTER = "RED AUDIENCE";
    public static WebcamName webcam;
    private static AprilTagProcessor aprilTag;
    public static VisionPortal visionPortal;

    private static int desiredID = 0;

    private static boolean targetFound = false;
    private static double targetRange = 0;
    private static double targetBearing = 0;
    private static double targetYaw = 0;

    private static int percentFound = 0;

    private static final double DESIRED_DISTANCE = 12.0;

    private static final double SPEED_GAIN = 0.02;
    private static final double TURN_GAIN = 0.01;
    private static final double STRAFE_GAIN = 0.01;

    private static final double MAX_AUTO_SPEED = 0.35;
    private static final double MAX_AUTO_TURN = 0.25;
    private static final double MAX_AUTO_STRAFE = 0.25;

    // Calculated movement outputs
    public static double drive = 0;
    public static double strafe = 0;
    public static double turn = 0;

    private static double targetX = 0;
    private static double targetY = 0;

    public void Camera (HardwareMap hardwareMap) {
        webcam = hardwareMap.get(WebcamName.class, "webcam");
        initAprilTag();
    }

    /**
     * Initialize the AprilTag processor.
     */
    public static void initAprilTag() {
        double fx = 799.494952;
        double fy = 799.832060;
        double cx = 644.011016;
        double cy = 447.804766;

        if (visionPortal != null){
            visionPortal.close();
        }

        // Create the AprilTag processor by using a builder.
        aprilTag = new AprilTagProcessor.Builder()
            .setLensIntrinsics(fx, fy, cx, cy)
            .build();

        // Create the vision portal by using a builder.
        visionPortal = new VisionPortal.Builder()
                .setCamera(webcam)
                .setCameraResolution(new Size(1280,800))
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(aprilTag)
                .build();

    }   // end method initAprilTag()

    /**
     * Add telemetry about AprilTag detections.
     */
    public static void telemetryAprilTag(Telemetry telemetry) {
        targetFound = false;

        targetRange = 0;
        targetBearing = 0;
        targetYaw = 0;
        percentFound = 0;

        targetX = 0;
        targetY = 0;

        percentFound = 0;

        drive = 0;
        strafe = 0;
        turn = 0;

        List<AprilTagDetection> currentDetections = aprilTag.getDetections();
        telemetry.addData("# AprilTags Detected", currentDetections.size());

        // Step through the list of detections and display info for each one.
        for (AprilTagDetection detection : currentDetections) {
            if (detection instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection singleDet = (AprilTagSingleDetection) detection;

                if (singleDet.metadata != null) {
                    telemetry.addLine(String.format("\n==== (ID %d) %s", singleDet.id, singleDet.metadata.name));
                    telemetry.addLine(String.format("XYZ %6.1f %6.1f %6.1f  (inch)", detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z));
                    telemetry.addLine(String.format("PRY %6.1f %6.1f %6.1f  (deg)", detection.ftcPose.pitch, detection.ftcPose.roll, detection.ftcPose.yaw));
                    telemetry.addLine(String.format("RBE %6.1f %6.1f %6.1f  (inch, deg, deg)", detection.ftcPose.range, detection.ftcPose.bearing, detection.ftcPose.elevation));
                } else {
                    telemetry.addLine(String.format("\n==== (ID %d) Unknown", singleDet.id));
                    telemetry.addLine(String.format("Center %6.0f %6.0f   (pixels)", singleDet.center.x, singleDet.center.y));
                }
                }else {
                AprilTagClusterDetection clusterDet = (AprilTagClusterDetection) detection;
                telemetry.addLine(String.format("\n==== Tag Cluster (%s)", clusterDet.metadata.name));
                telemetry.addLine(String.format("Percent tags found: %d", clusterDet.percentClusterFound));
                telemetry.addLine(String.format("XYZ %6.1f %6.1f %6.1f  (inch)", detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z));
                telemetry.addLine(String.format("PRY %6.1f %6.1f %6.1f  (deg)", detection.ftcPose.pitch, detection.ftcPose.roll, detection.ftcPose.yaw));
                telemetry.addLine(String.format("RBE %6.1f %6.1f %6.1f  (inch, deg, deg)", detection.ftcPose.range, detection.ftcPose.bearing, detection.ftcPose.elevation));

                if (DESIRED_CLUSTER.equals(
                        clusterDet.metadata.name)) {

                    // Target successfully detected

                    targetFound = true;

                    // Extract cluster position

                    targetX = detection.ftcPose.x;
                    targetY = detection.ftcPose.y;

                    targetRange = detection.ftcPose.range;
                    targetBearing = detection.ftcPose.bearing;
                    targetYaw = detection.ftcPose.yaw;

                    percentFound =
                            clusterDet.percentClusterFound;


                    // Only target the first matching cluster

                    break;
                }
            }
        }   // end for() loop



        if (targetFound) {

            // Forward/backward error

            double forwardError =
                    targetY - DESIRED_DISTANCE;


            // Horizontal positioning error

            double strafeError = targetX;


            // Rotational alignment error

            double headingError = targetBearing;


            // Calculate drive correction

            drive = Range.clip(

                    forwardError * SPEED_GAIN,

                    -MAX_AUTO_SPEED,
                    MAX_AUTO_SPEED
            );


            // Calculate sideways correction

            strafe = Range.clip(

                    -strafeError * STRAFE_GAIN,

                    -MAX_AUTO_STRAFE,
                    MAX_AUTO_STRAFE
            );


            // Calculate turning correction

            turn = Range.clip(

                    headingError * TURN_GAIN,

                    -MAX_AUTO_TURN,
                    MAX_AUTO_TURN
            );
        }

        if (targetFound) {

            telemetry.addData(
                    "Target Name",
                    DESIRED_CLUSTER
            );

            telemetry.addData(
                    "Cluster Range",
                    targetRange
            );

            telemetry.addData(
                    "Cluster X",
                    targetX
            );

            telemetry.addData(
                    "Cluster Y",
                    targetY
            );

            telemetry.addData(
                    "Cluster Bearing",
                    targetBearing
            );

            telemetry.addData(
                    "Cluster Yaw",
                    targetYaw
            );

            telemetry.addData(
                    "Percent Found",
                    percentFound
            );

            telemetry.addLine("\n===== AUTO CORRECTIONS =====");

            telemetry.addData("Drive", drive);
            telemetry.addData("Strafe", strafe);
            telemetry.addData("Turn", turn);

        } else {

            telemetry.addLine(
                    "Waiting for desired cluster..."
            );
        }
    }
    public boolean isTargetFound() {
        return targetFound;
    }

    public double getDrive() {
        return drive;
    }

    public double getStrafe() {
        return strafe;
    }

    public double getTurn() {
        return turn;
    }
       // end method telemetryAprilTag()
    public double getBearing(){
        return targetBearing;
    }

}   // end class