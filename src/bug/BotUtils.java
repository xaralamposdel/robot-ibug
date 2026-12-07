package bug;

import simbad.sim.RangeSensorBelt;
import javax.vecmath.Point3d;
import javax.vecmath.Vector3d;

public class BotUtils {

    // Navigation Factors
    static double GAIN_ROTATE = 3.0;
    static double GAIN_MOVE = 0.8;
    static double GAIN_APPROACH = 1.0;

    static double MIN_SAFE_DISTANCE = 0.8;

    // Move forward
    public static void moveStraight(MyRobot bot, RangeSensorBelt sensors) {
        if (detectCollision(sensors)) {
            MyRobot.status = MyRobot.RobotStatus.FOLLOWING;
        } else {
            bot.setTranslationalVelocity(3);
            MyRobot.status = MyRobot.RobotStatus.ORIENTATION;
        }
    }

    // Object check
    public static boolean detectCollision(RangeSensorBelt sensors) {
        int[] frontSensors = {0, 1, 2, 6, 7};
        for (int i : frontSensors) {
            if (sensors.getMeasurement(i) < 1) {
                return true;
            }
        }
        return false;
    }

    // Rotate to light
    public static void alignToLight(MyRobot bot, double left, double right, double center) {
        bot.setTranslationalVelocity(0);

        if (Math.abs(right - left) > 0.001) {
            bot.setRotationalVelocity(Math.signum(left - right) * 0.5);
        } else if (center > left) {
            bot.setRotationalVelocity(2);
        } else {
            bot.setRotationalVelocity(0);
            MyRobot.status = MyRobot.RobotStatus.FORWARD;
        }
    }

    // Stop robot
    public static void halt(MyRobot bot) {
        bot.setRotationalVelocity(0);
        bot.setTranslationalVelocity(0);
    }

    // Compute hit point
    public static Point3d computeHitPoint(MyRobot bot, RangeSensorBelt sensors, int index) {
        double range;
        if (sensors.hasHit(index)) {
            range = bot.getRadius() + sensors.getMeasurement(index);
        } else {
            range = bot.getRadius() + sensors.getMaxRange();
        }

        double x = range * Math.cos(sensors.getSensorAngle(index));
        double z = range * Math.sin(sensors.getSensorAngle(index));
        return new Point3d(x, 0, z);
    }

    // Normalize to [-pi, pi]
    public static double normalizeAngle(double angle) {
        if (angle > Math.PI) return angle - 2 * Math.PI;
        if (angle <= -Math.PI) return angle + 2 * Math.PI;
        return angle;
    }

    // Follow object wall
    public static void followWall(MyRobot bot, RangeSensorBelt sensors, boolean goClockwise) {
        int minIdx = 0;
        for (int i = 1; i < sensors.getNumSensors(); i++) {
            if (sensors.getMeasurement(i) < sensors.getMeasurement(minIdx)) {
                minIdx = i;
            }
        }

        Point3d obstacle = computeHitPoint(bot, sensors, minIdx);
        double distance = obstacle.distance(new Point3d(0, 0, 0));

        Vector3d tangentVector = goClockwise ?
                new Vector3d(-obstacle.z, 0, obstacle.x) :
                new Vector3d(obstacle.z, 0, -obstacle.x);

        double tangentAngle = Math.atan2(tangentVector.z, tangentVector.x);
        double approachAngle = Math.atan(GAIN_APPROACH * (distance - MIN_SAFE_DISTANCE));
        if (goClockwise) approachAngle = -approachAngle;

        double targetAngle = normalizeAngle(tangentAngle + approachAngle);

        bot.setRotationalVelocity(GAIN_ROTATE * targetAngle);
        bot.setTranslationalVelocity(GAIN_MOVE * Math.cos(targetAngle));
    }
}