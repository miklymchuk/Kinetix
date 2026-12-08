package com.mycompany.kinetix.model;
import java.lang.Math;
import javafx.animation.Interpolator;

/**
 * Static formulas for kinematics, momentum and rotational dynamics used by the
 * simulations
 *
 * @author Daniel Savulescu
 */
public class MechanicsUtilityModel {
    //Gravity of each planet in m/s²
    public static final double GRAVITY_CONSTANT = 9.81;
    public static final double MOON_GRAVITY_CONSTANT = 1.62;
    public static final double MARS_GRAVITY_CONSTANT = 3.72;

    //Interpolator for an object that accelerates from rest: the distance covered grows with t²
    public static Interpolator accelerationInterpolator = new Interpolator() {
        @Override
        protected double curve(double t) {
            return t * t;
        }
    };
    
    /**
     * creates the utility, every method is static so it is not needed
     */
    public MechanicsUtilityModel() {};
    /*
    Note: all measurements are in meters, meters per second, meters per second square, seconds, radians, kilograms, newtons,
    kilogram meter per second, newton meter, depending on the situation
    */
    
    //1D Kinematics
    
    /**
     * calculates the final position of an object with a constant velocity
     * @param v the velocity
     * @param t the time
     * @return the final position
     */
    public static double finalPosition(double v, double t) {
        return v * t;
    }
    
    /**
     * calculates the final position of the object
     * @param x the initial position
     * @param v the initial velocity
     * @param a the acceleration
     * @param t the time of the displacement
     * @return the final position
     */
    public static double finalPosition(double x, double v, double a, double t) {
        return x + v * t + 0.5 * a * Math.pow(t, 2);
    }
    
    /**
     * calculates the time of the object when given the displacement and acceleration
     * @param x the displacement
     * @param a the acceleration
     * @return the time
     */
    public static double time(double x, double a) {
        double t = Math.sqrt(2 * x / a);
        return t;
    }
    
    /**
     * calculates the time of the object when given the displacement and velocity
     * @param x the displacement
     * @param v the velocity
     * @return the time
     */
    public static double timeFromVelocity(double x, double v) {
        double t = x/v;
        return t;
    }
    
    /**
     * calculates the final velocity of the object
     * @param v the initial velocity
     * @param a the acceleration
     * @param t the time of the displacement
     * @return the final velocity
     */
    public static double finalVelocity(double v, double a, double t) {
        return v + a * t; 
    }
    
    //2D Kinematics
    
    /**
     * calculates the final position in x
     * @param v the velocity
     * @param angleRad the angle at which the velocity is set
     * @param t the time of the displacement
     * @return the final position in x
     */
    public static double projectileX(double v, double angleRad, double t) {
        return v * Math.cos(angleRad) * t;
    }
    
    /**
     * calculates the final position in y
     * @param v the velocity
     * @param angleRad the angle at which the velocity is set
     * @param t the time of the displacement
     * @return the final position in y
     */
    public static double projectileY(double v, double angleRad, double t) {
        return v * Math.sin(angleRad) * t - 0.5 * GRAVITY_CONSTANT * Math.pow(t, 2);
    }
    
    /**
     * calculates the speed in x
     * @param v the velocity
     * @param angleRad the angle at which the projectile is launched
     * @return the speed in x
     */
    public static double velocityX(double v, double angleRad) {
        return v * Math.cos(angleRad);
    }
    
    /**
     * calculates the speed in y
     * @param v the velocity
     * @param angleRad the angle at which the projectile is launched
     * @return the speed in y
     */
    public static double velocityY(double v, double angleRad) {
        return v * Math.sin(angleRad);
    }
    
    /**
     * calculates the speed
     * @param vx the velocity in x
     * @param vy the velocity in y
     * @return the speed
     */
    public static double speed(double vx, double vy) {
        return Math.hypot(vx, vy);
    }
    
    /**
     * calculates how long a projectile stays in the air
     *
     * @param v the velocity
     * @param angleRad the angle at which the projectile is launched
     * @param startHeight the height the projectile starts from
     * @return the flight time
     */
    public static double flightTime(double v, double angleRad, double startHeight) {
        double vy = velocityY(v, angleRad);
        return (vy + Math.sqrt(vy * vy + 2 * GRAVITY_CONSTANT * startHeight)) / GRAVITY_CONSTANT;
    }
    
    //Linear momentum
    
    /**
     * calculates the momentum
     * @param mass the mass of the object
     * @param velocity the velocity of the object
     * @return the momentum of the object
     */
    public static double momentum(double mass, double velocity) {
        return mass * velocity;
    }
    
    /**
     * calculates the final velocity of the first object in a collision
     * @param ma the mass of the first object
     * @param va the initial velocity of the first object
     * @param mb the mass of the second object
     * @param vb the initial velocity of the second object
     * @param lb the momentum of the second object
     * @return the final velocity of the first object
     */
    public static double finalVelocity(double ma, double va, double mb, double vb, double lb) {       
        return (((ma - mb) * va) + (2 * lb)) / (ma + mb);
    }
    
    //Rotational Dynamics
    
    /**
     * calculates the torque of an object
     * @param force the force on the object
     * @param radius the radius of the object
     * @param angleRad the angle at which the force was applied
     * @return the torque of the object
     */
    public static double torque(double force, double radius, double angleRad) {
        return radius * force * Math.sin(angleRad);
    }
    
    /**
     * calculates the moment of inertia of a solid disk
     * @param mass the mass of the disk
     * @param radius the radius of the disk
     * @return the moment of inertia of the disk
     */
    public static double diskMomentOfInertia(double mass, double radius) {
        return 0.5 * mass * radius * radius;
    }

    /**
     * calculates the angular acceleration of an object
     * @param torque the net torque on the object
     * @param momentOfInertia the moment of inertia of the object
     * @return the angular acceleration of the object
     */
    public static double angularAcceleration(double torque, double momentOfInertia) {
        return torque / momentOfInertia;
    }
}
