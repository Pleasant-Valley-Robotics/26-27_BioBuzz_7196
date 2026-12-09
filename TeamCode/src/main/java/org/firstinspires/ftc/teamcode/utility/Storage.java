package org.firstinspires.ftc.teamcode.utility;

public class Storage {
    public static enum Alliance{
        RED,
        BLUE
    }

    public static Alliance alliance = Alliance.RED;

    public static enum AutoRan {
        FACING_HIVE,
        AWAY_HIVE
    }

    public static AutoRan autoRan = AutoRan.FACING_HIVE;

    public static enum AprilTagClustersRed{
        RED_AUDIENCE,
        RED_SCORING
    }
    public static AprilTagClustersRed redClusters = AprilTagClustersRed.RED_AUDIENCE;
    public static enum AprilTagClustersBlue{
        BLUE_AUDIENCE,
        BLUE_SCORING
    }
    public static AprilTagClustersBlue blueClusters = AprilTagClustersBlue.BLUE_AUDIENCE;
}
