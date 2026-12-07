/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kinetix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the 1D kinematics methods of {@link MechanicsUtility}.
 *
 * @author Paul Djeudo
 */
public class Kinematics1DTest {
    private static final double DELTA = 1e-9;

    // finalPosition(v, t): constant velocity 

    @Test
    void constantVelocityPosition() {
        assertEquals(20.0, MechanicsUtility.finalPosition(5, 4), DELTA);
    }

    @Test
    void constantVelocityWithFractionalTime() {
        assertEquals(1.5, MechanicsUtility.finalPosition(3, 0.5), DELTA);
    }

    @Test
    void constantVelocityZeroVelocityMeansNoMovement() {
        assertEquals(0.0, MechanicsUtility.finalPosition(0, 10), DELTA);
    }

    @Test
    void constantVelocityZeroTimeMeansNoMovement() {
        assertEquals(0.0, MechanicsUtility.finalPosition(5, 0), DELTA);
    }

    @Test
    void constantVelocityNegativeVelocityMovesBackwards() {
        assertEquals(-20.0, MechanicsUtility.finalPosition(-5, 4), DELTA);
    }

    // finalPosition(x, v, a, t): constant acceleration 

    @Test
    void positionWithAcceleration() {
        // 10 + 2*4 + 0.5*3*4^2 = 42
        assertEquals(42.0, MechanicsUtility.finalPosition(10, 2, 3, 4), DELTA);
    }

    @Test
    void freeFallFromRestForOneSecond() {
        assertEquals(4.905, MechanicsUtility.finalPosition(0, 0, MechanicsUtility.GRAVITY_CONSTANT, 1), DELTA);
    }

    @Test
    void zeroAccelerationMatchesConstantVelocity() {
        assertEquals(MechanicsUtility.finalPosition(5, 4),
                     MechanicsUtility.finalPosition(0, 5, 0, 4), DELTA);
    }

    @Test
    void zeroTimeReturnsInitialPosition() {
        assertEquals(7.0, MechanicsUtility.finalPosition(7, 2, 3, 0), DELTA);
    }

    @Test
    void deceleratingObjectCoversPartOfTheDistance() {
        // 10*5 + 0.5*(-2)*25 = 25
        assertEquals(25.0, MechanicsUtility.finalPosition(0, 10, -2, 5), DELTA);
    }

    @Test
    void deceleratingObjectComesBackToStart() {
        // it stops at t = 5, then returns, and is back at x = 0 at t = 10
        assertEquals(0.0, MechanicsUtility.finalPosition(0, 10, -2, 10), DELTA);
    }

    @Test
    void positionWithAccelerationHandlesLargeValues() {
        assertEquals(1e6 + 1e6 + 0.5 * 2 * 1e6,
                     MechanicsUtility.finalPosition(1e6, 1e3, 2, 1e3), 1e-3);
    }

    // time(x, a): time from displacement and acceleration

    @Test
    void timeFromDisplacementAndAcceleration() {
        // 8 = 0.5 * 4 * t^2  ->  t = 2
        assertEquals(2.0, MechanicsUtility.time(8, 4), DELTA);
    }

    @Test
    void timeIsZeroForZeroDisplacement() {
        assertEquals(0.0, MechanicsUtility.time(0, 4), DELTA);
    }

    @Test
    void timeIsPositiveWhenDisplacementAndAccelerationAreBothNegative() {
        assertEquals(2.0, MechanicsUtility.time(-8, -4), DELTA);
    }

    @Test
    void timeIsTheInverseOfPositionFromRest() {
        double a = MechanicsUtility.GRAVITY_CONSTANT;
        double x = MechanicsUtility.finalPosition(0, 0, a, 3);
        assertEquals(3.0, MechanicsUtility.time(x, a), DELTA);
    }

    // timeFromVelocity(x, v) tests

    @Test
    void timeFromDisplacementAndVelocity() {
        assertEquals(5.0, MechanicsUtility.timeFromVelocity(100, 20), DELTA);
    }

    @Test
    void timeFromVelocityIsZeroForZeroDisplacement() {
        assertEquals(0.0, MechanicsUtility.timeFromVelocity(0, 20), DELTA);
    }

    @Test
    void timeFromVelocityIsPositiveWhenBothAreNegative() {
        assertEquals(5.0, MechanicsUtility.timeFromVelocity(-100, -20), DELTA);
    }

    @Test
    void timeFromVelocityIsTheInverseOfConstantVelocityPosition() {
        double x = MechanicsUtility.finalPosition(7, 3);
        assertEquals(3.0, MechanicsUtility.timeFromVelocity(x, 7), DELTA);
    }

    // finalVelocity(v, a, t) tests 

    @Test
    void finalVelocityWithAcceleration() {
        assertEquals(14.0, MechanicsUtility.finalVelocity(2, 3, 4), DELTA);
    }

    @Test
    void finalVelocityWithZeroAccelerationIsUnchanged() {
        assertEquals(6.0, MechanicsUtility.finalVelocity(6, 0, 10), DELTA);
    }

    @Test
    void finalVelocityWithZeroTimeIsUnchanged() {
        assertEquals(6.0, MechanicsUtility.finalVelocity(6, 3, 0), DELTA);
    }

    @Test
    void deceleratingObjectComesToRest() {
        assertEquals(0.0, MechanicsUtility.finalVelocity(10, -2, 5), DELTA);
    }

    @Test
    void deceleratingObjectReversesDirection() {
        assertEquals(-6.0, MechanicsUtility.finalVelocity(10, -2, 8), DELTA);
    }

    @Test
    void freeFallVelocityAfterOneSecond() {
        assertEquals(9.81, MechanicsUtility.finalVelocity(0, MechanicsUtility.GRAVITY_CONSTANT, 1), DELTA);
    } 
}
