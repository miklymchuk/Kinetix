/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kinetix;

import com.mycompany.kinetix.model.MechanicsUtilityModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the 2D kinematics (projectile) methods of {@link MechanicsUtilityModel}.
 *
 * @author Paul Djeudo
 */
public class Kinematics2DTest {

    private static final double DELTA = 1e-9;
    private static final double G = MechanicsUtilityModel.GRAVITY_CONSTANT;

    // velocityX(v, angle) tests

    @Test
    void velocityXIsFullSpeedWhenLaunchedHorizontally() {
        assertEquals(10.0, MechanicsUtilityModel.velocityX(10, 0), DELTA);
    }

    @Test
    void velocityXIsZeroWhenLaunchedStraightUp() {
        // Math.cos(Math.PI / 2) is about 6e-17, not exactly 0, so the delta matters here
        assertEquals(0.0, MechanicsUtilityModel.velocityX(20, Math.PI / 2), DELTA);
    }

    @Test
    void velocityXAtSixtyDegreesIsHalfTheSpeed() {
        assertEquals(5.0, MechanicsUtilityModel.velocityX(10, Math.PI / 3), DELTA);
    }

    @Test
    void velocityXIsNegativeWhenLaunchedBackwards() {
        assertEquals(-10.0, MechanicsUtilityModel.velocityX(10, Math.PI), DELTA);
    }

    // velocityY(v, angle) tests

    @Test
    void velocityYIsFullSpeedWhenLaunchedStraightUp() {
        assertEquals(10.0, MechanicsUtilityModel.velocityY(10, Math.PI / 2), DELTA);
    }

    @Test
    void velocityYIsZeroWhenLaunchedHorizontally() {
        assertEquals(0.0, MechanicsUtilityModel.velocityY(10, 0), DELTA);
    }

    @Test
    void velocityYAtThirtyDegreesIsHalfTheSpeed() {
        assertEquals(5.0, MechanicsUtilityModel.velocityY(10, Math.PI / 6), DELTA);
    }

    @Test
    void velocityYIsNegativeWhenLaunchedDownwards() {
        assertEquals(-10.0, MechanicsUtilityModel.velocityY(10, -Math.PI / 2), DELTA);
    }

    // speed(vx, vy) tests

    @Test
    void speedOfThreeFourFiveTriangle() {
        assertEquals(5.0, MechanicsUtilityModel.speed(3, 4), DELTA);
    }

    @Test
    void speedIsZeroWhenBothComponentsAreZero() {
        assertEquals(0.0, MechanicsUtilityModel.speed(0, 0), DELTA);
    }

    @Test
    void speedIgnoresTheSignOfTheComponents() {
        assertEquals(5.0, MechanicsUtilityModel.speed(-3, -4), DELTA);
    }

    @Test
    void speedAlongASingleAxisIsThatComponent() {
        assertEquals(7.0, MechanicsUtilityModel.speed(0, -7), DELTA);
        assertEquals(7.0, MechanicsUtilityModel.speed(7, 0), DELTA);
    }

    @Test
    void speedRecombinedFromComponentsEqualsLaunchSpeed() {
        double angle = Math.toRadians(37);
        double vx = MechanicsUtilityModel.velocityX(20, angle);
        double vy = MechanicsUtilityModel.velocityY(20, angle);
        assertEquals(20.0, MechanicsUtilityModel.speed(vx, vy), DELTA);
    }

    // projectileX(v, angle, t) tests

    @Test
    void horizontalLaunchTravelsSpeedTimesTime() {
        assertEquals(30.0, MechanicsUtilityModel.projectileX(10, 0, 3), DELTA);
    }

    @Test
    void straightUpLaunchDoesNotMoveHorizontally() {
        assertEquals(0.0, MechanicsUtilityModel.projectileX(10, Math.PI / 2, 3), DELTA);
    }

    @Test
    void projectileXAtSixtyDegrees() {
        // 10 * 0.5 * 2 = 10
        assertEquals(10.0, MechanicsUtilityModel.projectileX(10, Math.PI / 3, 2), DELTA);
    }

    @Test
    void projectileXIsZeroAtTimeZero() {
        assertEquals(0.0, MechanicsUtilityModel.projectileX(10, 0.5, 0), DELTA);
    }

    @Test
    void projectileXIsNegativeWhenLaunchedBackwards() {
        assertEquals(-30.0, MechanicsUtilityModel.projectileX(10, Math.PI, 3), DELTA);
    }

    // projectileY(v, angle, t) tests

    @Test
    void straightUpLaunchHeightAfterOneSecond() {
        // 20*1 - 0.5*9.81*1 = 15.095
        assertEquals(20 - 0.5 * G, MechanicsUtilityModel.projectileY(20, Math.PI / 2, 1), DELTA);
    }

    @Test
    void straightUpLaunchHeightAfterTwoSeconds() {
        // 20*2 - 0.5*9.81*4 = 20.38
        assertEquals(40 - 2 * G, MechanicsUtilityModel.projectileY(20, Math.PI / 2, 2), DELTA);
    }

    @Test
    void projectileYIsZeroAtTimeZero() {
        assertEquals(0.0, MechanicsUtilityModel.projectileY(20, 0.7, 0), DELTA);
    }

    @Test
    void horizontalLaunchFallsLikeFreeFall() {
        assertEquals(-0.5 * G, MechanicsUtilityModel.projectileY(10, 0, 1), DELTA);
        assertEquals(-2 * G, MechanicsUtilityModel.projectileY(10, 0, 2), DELTA);
    }

    @Test
    void straightUpLaunchReachesTheExpectedApex() {
        // max height = v^2 / (2g), reached at t = v / g
        double v = 9.81;
        assertEquals(v * v / (2 * G), MechanicsUtilityModel.projectileY(v, Math.PI / 2, v / G), DELTA);
    }

    @Test
    void straightUpLaunchLandsBackAtTheStartAfterTwiceTheApexTime() {
        double v = 9.81;
        assertEquals(0.0, MechanicsUtilityModel.projectileY(v, Math.PI / 2, 2 * v / G), DELTA);
    }

    // flightTime(v, angle, startHeight)

    @Test
    void flightTimeOfStraightUpLaunchFromGround() {
        // t = 2v / g
        assertEquals(2.0, MechanicsUtilityModel.flightTime(9.81, Math.PI / 2, 0), DELTA);
    }

    @Test
    void flightTimeFromGroundAtThirtyDegrees() {
        // t = 2 v sin(angle) / g
        double expected = 2 * 20 * Math.sin(Math.PI / 6) / G;
        assertEquals(expected, MechanicsUtilityModel.flightTime(20, Math.PI / 6, 0), DELTA);
    }

    @Test
    void flightTimeOfHorizontalLaunchFromHeightIsFreeFallTime() {
        // fall time = sqrt(2h / g); with h = 4.905 it is exactly 1 second
        assertEquals(1.0, MechanicsUtilityModel.flightTime(10, 0, 0.5 * G), DELTA);
    }

    @Test
    void flightTimeOfObjectDroppedFromRest() {
        // h = 19.62 -> sqrt(2 * 19.62 / 9.81) = 2
        assertEquals(2.0, MechanicsUtilityModel.flightTime(0, 0, 4 * G * 0.5), DELTA);
    }

    @Test
    void flightTimeIsZeroForObjectAtRestOnTheGround() {
        assertEquals(0.0, MechanicsUtilityModel.flightTime(0, 0, 0), DELTA);
    }

    @Test
    void flightTimeIsZeroWhenLaunchedStraightDownFromTheGround() {
        assertEquals(0.0, MechanicsUtilityModel.flightTime(10, -Math.PI / 2, 0), DELTA);
    }

    @Test
    void flightTimeIsLongerFromAHigherStart() {
        double low = MechanicsUtilityModel.flightTime(10, Math.PI / 4, 10);
        double high = MechanicsUtilityModel.flightTime(10, Math.PI / 4, 20);
        assertTrue(high > low);
    }
}
