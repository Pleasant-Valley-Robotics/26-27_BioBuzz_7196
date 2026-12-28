package org.firstinspires.ftc.teamcode.subsystems;

import android.graphics.Canvas;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

// Uses a webcam to detect yellow (pollen).
public class PollenDetector implements VisionProcessor {

    //mentors wuz here

    // Yellow range in HSV (OpenCV hue is 0-179)
    private static final Scalar YELLOW_LOW = new Scalar(20, 100, 100);
    private static final Scalar YELLOW_HIGH = new Scalar(35, 255, 255);

    // Fraction of the image that must be yellow to count as pollen
    private static final double MIN_YELLOW_FRACTION = 0.02;

    private final Mat hsv = new Mat();
    private final Mat mask = new Mat();

    private volatile boolean yellowSeen = false;

    public void init(HardwareMap hardwareMap) {
        VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), this);
    }

    // True if the camera currently sees yellow (pollen), false if not
    public boolean seesPollen() {
        return yellowSeen;
    }

    @Override
    public void init(int width, int height, CameraCalibration calibration) {
    }

    @Override
    public Object processFrame(Mat frame, long captureTimeNanos) {
        Imgproc.cvtColor(frame, hsv, Imgproc.COLOR_RGB2HSV);
        Core.inRange(hsv, YELLOW_LOW, YELLOW_HIGH, mask);

        double yellowFraction = (double) Core.countNonZero(mask) / mask.total();
        yellowSeen = yellowFraction >= MIN_YELLOW_FRACTION;
        return null;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight,
                            float scaleBmpPxToCanvasPx, float scaleCanvasDensity,
                            Object userContext) {
    }
}
