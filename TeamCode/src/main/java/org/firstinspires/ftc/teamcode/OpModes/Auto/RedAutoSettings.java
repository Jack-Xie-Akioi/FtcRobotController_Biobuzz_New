package org.firstinspires.ftc.teamcode.OpModes.Auto;

import com.bylazar.configurables.annotations.Configurable;

/**
 * All the numbers you tune for "Red 2.5 Tip Solo" (Red_V1_Solo).
 *
 * X and Y are inches, HEADING is degrees.
 * You can change these live in Panels. Press INIT again to use the new numbers.
 * Panels does NOT save them, so copy the good numbers back into this file.
 */
@Configurable
public class RedAutoSettings {

    // ================= PLACES THE ROBOT STOPS =================

    @Configurable
    public static class start {
        public static double X = 30.706878421813485;
        public static double Y = 7.1;
        public static double HEADING = 180;
    }

    @Configurable
    public static class pollen {
        public static double X = 8.51517804964321;
        public static double Y = 7.1;
        public static double HEADING = 180;
    }

    @Configurable
    public static class upperScore {
        public static double X = 26.038671778881643;
        public static double Y = 121.4066344734252;
        public static double HEADING = 90;
    }

    @Configurable
    public static class upperFlower {
        public static double X = 46.5;
        public static double Y = 126.5;
        public static double HEADING = 90;
    }

    @Configurable
    public static class lowerFlower {
        public static double X = 14.8;
        public static double Y = 48.44121497447097;
        public static double HEADING = 180;
    }

    @Configurable
    public static class lowerScore {
        public static double X = 25.546944685808317;
        public static double Y = 18.675956425704356;
        public static double HEADING = 180;
    }

    @Configurable
    public static class parking {
        public static double X = 11.182177406703733;
        public static double Y = 93.73832391364974;
        public static double HEADING = 104;
    }

    // ================= CURVE POINTS =================
    // The robot does not stop here. These points only bend the path.

    /** Bends the path from the pollen to the upper score spot. */
    @Configurable
    public static class curveToUpperScore {
        public static double X = 24.348198198198197;
        public static double Y = 34.46672297297298;
    }

    /** Bends the path between the upper score spot and the upper flower. */
    @Configurable
    public static class curveToUpperFlower {
        public static double X = 46.5242718446602;
        public static double Y = 118.12427184466023;
    }

    /** First bend from the upper flower to the lower flower. */
    @Configurable
    public static class curveToLowerFlowerA {
        public static double X = 14.152603231597839;
        public static double Y = 114.9326750448833;
    }

    /** Second bend from the upper flower to the lower flower. */
    @Configurable
    public static class curveToLowerFlowerB {
        public static double X = 47.035008976660684;
        public static double Y = 50.104129263913826;
    }

    // ================= WAIT TIMES (seconds) =================

    @Configurable
    public static class times {
        public static double SPIN_UP = 3.5;         // flywheel gets up to speed
        public static double SHOOT_PRELOAD = 1.0;
        public static double SHOOT = 2.0;
        public static double COLLECT_FLOWER = 3.0;
    }

    // ================= SHOOTER =================

    @Configurable
    public static class flywheel {
        public static double TARGET_RPM = 2100;     // actually ticks/sec, same as constants.shooter
    }
}
