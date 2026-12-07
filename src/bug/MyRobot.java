package bug;

import javax.vecmath.Vector3d;
import simbad.sim.Agent;
import simbad.sim.LightSensor;
import simbad.sim.RangeSensorBelt;
import simbad.sim.RobotFactory;
import static bug.BotUtils.moveStraight;
import static bug.BotUtils.alignToLight;
import static bug.BotUtils.followWall;
import static bug.BotUtils.halt;

public class MyRobot extends Agent {

    // Light sensors mounted on the robot
    LightSensor leftSensor, rightSensor, centerSensor;
    // Sonar belt array
    RangeSensorBelt sensors;

    // History of center‐sensor intensities for peak detection
    double prevIntensity1;
    double prevIntensity2;
    double currentIntensity;

    // Intensity markers for behavior transitions
    double lastAlignIntensity;
    double highestForwardIntensity;

    // Threshold for declaring goal reached
    final double GOAL_INTENSITY = 0.784;

    public enum RobotStatus {
        ORIENTATION,    // Turning toward the light
        FORWARD,        // Moving straight ahead
        FOLLOWING,      // Wall‐following mode
        END             // Goal reached; stop
    }

    public static RobotStatus status;

    public MyRobot(Vector3d start, String name) {
        super(start, name);

        // Attach three light sensors
        leftSensor   = RobotFactory.addLightSensor(this, new Vector3d( 0.6, 0.47, -0.6), 0, "left");
        rightSensor  = RobotFactory.addLightSensor(this, new Vector3d( 0.6, 0.47,  0.6), 0, "right");
        centerSensor = RobotFactory.addLightSensor(this, new Vector3d( 0.0, 0.47,  0.0), 0, "center");

        // Attach sonar belt
        sensors = RobotFactory.addSonarBeltSensor(this, 8);

        // Start by orienting to the light
        status = RobotStatus.ORIENTATION;
    }

    @Override
    public void initBehavior() {
        // Reset intensity history
        prevIntensity1 = prevIntensity2 = currentIntensity = 0;
        lastAlignIntensity = highestForwardIntensity = 0;
    }

    @Override
    public void performBehavior() {
        // Read and smooth each light sensor
        double left  = Math.pow(leftSensor.getLux(),   0.1);
        double right = Math.pow(rightSensor.getLux(),  0.1);
        double center= Math.pow(centerSensor.getLux(), 0.1);

        // Shift history and store new center reading
        prevIntensity1   = prevIntensity2;
        prevIntensity2   = currentIntensity;
        currentIntensity = Math.round(center * 100_000.0) / 100_000.0;

        // If we see the goal light strong enough, stop
        if (center > GOAL_INTENSITY) {
            status = RobotStatus.END;
        }

        switch (status) {
            case ORIENTATION:
                // Remember intensity at start of alignment
                lastAlignIntensity = center;
                // Rotate toward the light
                alignToLight(this, left, right, center);
                break;

            case FORWARD:
                // Move ahead, switching to FOLLOWING if we bump
                moveStraight(this, sensors);
                // Update the highest intensity seen while moving
                double newCenter = Math.pow(centerSensor.getLux(), 0.1);
                if (newCenter != lastAlignIntensity) {
                    highestForwardIntensity = newCenter;
                }
                break;

            case FOLLOWING:
                // Skirt around walls or obstacles
                followWall(this, sensors, false);
                // If we detect a local light‐peak, go re‐orient
                if (center > highestForwardIntensity &&
                        currentIntensity < prevIntensity2 &&
                        prevIntensity2   > prevIntensity1 &&
                        center > lastAlignIntensity) {
                    status = RobotStatus.ORIENTATION;
                }
                break;

            case END:
                // Goal reached: stop all motion
                halt(this);
                break;
        }
    }
}