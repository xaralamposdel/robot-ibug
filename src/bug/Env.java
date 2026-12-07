package bug;

import javax.vecmath.Vector3d;
import simbad.sim.EnvironmentDescription;
import javax.vecmath.*;
import simbad.sim.*;

public class Env extends EnvironmentDescription {
    Env(){
        this.light1IsOn = true; // Goal
        this.light1Position = new Vector3d(0,2,-3);

        // Simple Obstacles
        //simpleObstacles(this);
        //add(new MyRobot(new Vector3d(-3, 0, 8), "Robot"));

        // Maze
        //maze(this);
        //add(new MyRobot(new Vector3d(-6, 0, 5), "Robot"));

        // Advanced Maze
        advancedMaze(this);
        add(new MyRobot(new Vector3d(8, 0, 4), "Robot"));

    }

    // Simple Obstacles Object
    static void simpleObstacles(EnvironmentDescription environment){
        environment.add(new Box(new Vector3d(-4, 0, 4), new Vector3f(2, 1, 2), environment));  // Top-left block
        environment.add(new Box(new Vector3d(4, 0, 4), new Vector3f(2, 1, 2), environment));   // Top-right block
        environment.add(new Box(new Vector3d(0, 0, 0), new Vector3f(3, 1, 3), environment));   // Center block
        environment.add(new Box(new Vector3d(-4, 0, -4), new Vector3f(2, 1, 2), environment)); // Bottom-left block
        environment.add(new Box(new Vector3d(4, 0, -4), new Vector3f(2, 1, 2), environment));  // Bottom-right block
    }

    // Maze Object
    static void maze(EnvironmentDescription environment){
        environment.add(new Box(new Vector3d(1,0,8), new Vector3f(14,1,1),environment));
        environment.add(new Box(new Vector3d(-1,0,4), new Vector3f(12,1,1),environment));
        environment.add(new Box(new Vector3d(1,0,-8), new Vector3f(16,1,1),environment));
        environment.add(new Box(new Vector3d(-6.5,0,-1.5), new Vector3f(1,1,12),environment));
        environment.add(new Box(new Vector3d(8.5,0,0.5), new Vector3f(1,1,16),environment));
        environment.add(new Box(new Vector3d(4.5,0,0), new Vector3f(1,1,7),environment));
        environment.add(new Box(new Vector3d(1,0,-4), new Vector3f(7,1,1),environment));
        environment.add(new Box(new Vector3d(-2.5,0,-1.5), new Vector3f(1,1,4),environment));
        environment.add(new Box(new Vector3d(-0.5,0,0), new Vector3f(3,1,1),environment));
    }

    // Advanced Maze Object
    static void advancedMaze(EnvironmentDescription environment){
        // Outer boundary walls
        environment.add(new Box(new Vector3d(0, 0, 10), new Vector3f(20, 1, 1), environment));   // Top wall
        environment.add(new Box(new Vector3d(0, 0, -10), new Vector3f(20, 1, 1), environment));  // Bottom wall
        environment.add(new Box(new Vector3d(-10, 0, 0), new Vector3f(1, 1, 20), environment));  // Left wall
        environment.add(new Box(new Vector3d(10, 0, 0), new Vector3f(1, 1, 20), environment));   // Right wall

        // Internal maze walls
        environment.add(new Box(new Vector3d(-7, 0, 8), new Vector3f(6, 1, 1), environment));
        environment.add(new Box(new Vector3d(-4, 0, 6), new Vector3f(1, 1, 4), environment));
        environment.add(new Box(new Vector3d(-2, 0, 4), new Vector3f(4, 1, 1), environment));
        environment.add(new Box(new Vector3d(0, 0, 2), new Vector3f(1, 1, 4), environment));
        environment.add(new Box(new Vector3d(3, 0, 4), new Vector3f(6, 1, 1), environment));
        environment.add(new Box(new Vector3d(5, 0, 1), new Vector3f(1, 1, 6), environment));

        environment.add(new Box(new Vector3d(-6, 0, -1), new Vector3f(6, 1, 1), environment));
        environment.add(new Box(new Vector3d(-4, 0, -3), new Vector3f(1, 1, 4), environment));
        environment.add(new Box(new Vector3d(-1, 0, -5), new Vector3f(6, 1, 1), environment));
        environment.add(new Box(new Vector3d(1, 0, -7), new Vector3f(1, 1, 4), environment));
        environment.add(new Box(new Vector3d(4, 0, -9), new Vector3f(6, 1, 1), environment));

        // Traps
        environment.add(new Box(new Vector3d(-9, 0, -7), new Vector3f(1, 1, 4), environment));
        environment.add(new Box(new Vector3d(-8, 0, -4), new Vector3f(3, 1, 1), environment));
        environment.add(new Box(new Vector3d(7, 0, 7), new Vector3f(1, 1, 4), environment));
        environment.add(new Box(new Vector3d(6, 0, 5), new Vector3f(3, 1, 1), environment));

        // Cross
        environment.add(new Box(new Vector3d(0, 0, 0), new Vector3f(1, 1, 3), environment));
        environment.add(new Box(new Vector3d(0, 0, 0), new Vector3f(3, 1, 1), environment));
    }
}