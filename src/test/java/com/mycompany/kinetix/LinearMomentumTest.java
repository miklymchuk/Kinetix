/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kinetix;

import com.mycompany.kinetix.model.MechanicsUtilityModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the linear momentum methods of {@link MechanicsUtilityModel}.
 *
 * @author Paul Djeudo
 */
public class LinearMomentumTest {

    private static final double DELTA = 1e-9;

    // momentum(mass, velocity)

    @Test
    void momentumIsMassTimesVelocity() {
        assertEquals(6.0, MechanicsUtilityModel.momentum(2, 3), DELTA);
    }

    @Test
    void momentumOfARealisticObject() {
        // a 1500 kg car at 20 m/s
        assertEquals(30000.0, MechanicsUtilityModel.momentum(1500, 20), DELTA);
    }

    @Test
    void momentumWithFractionalValues() {
        assertEquals(0.25, MechanicsUtilityModel.momentum(0.5, 0.5), DELTA);
    }

    @Test
    void momentumIsZeroWhenMassIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.momentum(0, 10), DELTA);
    }

    @Test
    void momentumIsZeroWhenVelocityIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.momentum(10, 0), DELTA);
    }

    @Test
    void momentumIsNegativeWhenMovingBackwards() {
        assertEquals(-6.0, MechanicsUtilityModel.momentum(2, -3), DELTA);
    }

    @Test
    void momentumReversesWithVelocity() {
        assertEquals(-MechanicsUtilityModel.momentum(2, 3), MechanicsUtilityModel.momentum(2, -3), DELTA);
    }

    @Test
    void momentumScalesLinearlyWithMass() {
        assertEquals(2 * MechanicsUtilityModel.momentum(2, 3), MechanicsUtilityModel.momentum(4, 3), DELTA);
    }

    @Test
    void momentumOfTwoEqualObjectsMovingOppositelyCancels() {
        double total = MechanicsUtilityModel.momentum(2, 3) + MechanicsUtilityModel.momentum(2, -3);
        assertEquals(0.0, total, DELTA);
    }

    @Test
    void momentumHandlesLargeValues() {
        assertEquals(1e9, MechanicsUtilityModel.momentum(1e6, 1e3), DELTA);
    }

    // finalVelocity(ma, va, mb, vb, lb): elastic collision

    @Test
    void equalMassesExchangeVelocities() {
        // A moves at 5, B at -3 (momentum -6); afterwards A moves at -3
        double lb = MechanicsUtilityModel.momentum(2, -3);
        assertEquals(-3.0, MechanicsUtilityModel.finalVelocity(2, 5, 2, -3, lb), DELTA);
    }

    @Test
    void equalMassesHeadOnAtEqualSpeedsEachReverse() {
        double lb = MechanicsUtilityModel.momentum(1, -4);
        assertEquals(-4.0, MechanicsUtilityModel.finalVelocity(1, 4, 1, -4, lb), DELTA);
    }

    @Test
    void heavyObjectHittingALightRestingObjectKeepsMovingForward() {
        // (3 - 1) / (3 + 1) * 8 = 4
        assertEquals(4.0, MechanicsUtilityModel.finalVelocity(3, 8, 1, 0, 0), DELTA);
    }

    @Test
    void lightObjectHittingAHeavyRestingObjectBouncesBack() {
        // (1 - 3) / (1 + 3) * 8 = -4
        assertEquals(-4.0, MechanicsUtilityModel.finalVelocity(1, 8, 3, 0, 0), DELTA);
    }

    @Test
    void equalMassesWithRestingTargetStopTheFirstObject() {
        // the moving object stops and hands all its velocity to the other one
        assertEquals(0.0, MechanicsUtilityModel.finalVelocity(2, 7, 2, 0, 0), DELTA);
    }

    @Test
    void objectBouncesBackAtAboutItsSpeedOffAVeryHeavyWall() {
        assertEquals(-10.0, MechanicsUtilityModel.finalVelocity(1, 10, 1e12, 0, 0), 1e-6);
    }

    @Test
    void nothingChangesWhenBothObjectsMoveTogetherAtTheSameVelocity() {
        // no relative motion, so no collision: A keeps its velocity of 5
        double lb = MechanicsUtilityModel.momentum(3, 5);
        assertEquals(5.0, MechanicsUtilityModel.finalVelocity(2, 5, 3, 5, lb), DELTA);
    }

    @Test
    void bothObjectsAtRestStayAtRest() {
        assertEquals(0.0, MechanicsUtilityModel.finalVelocity(2, 0, 3, 0, 0), DELTA);
    }

    @Test
    void objectIsPushedForwardByAMovingObjectBehindIt() {
        // A at rest, B (mass 1) comes in at 6: A leaves at 2*1*6 / (1 + 1) = 6
        double lb = MechanicsUtilityModel.momentum(1, 6);
        assertEquals(6.0, MechanicsUtilityModel.finalVelocity(1, 0, 1, 6, lb), DELTA);
    }

    // conservation laws: both objects, using the method twice

    @Test
    void totalMomentumIsConservedInACollision() {
        double ma = 2, va = 6, mb = 3, vb = -1;
        double vaAfter = MechanicsUtilityModel.finalVelocity(ma, va, mb, vb, MechanicsUtilityModel.momentum(mb, vb));
        double vbAfter = MechanicsUtilityModel.finalVelocity(mb, vb, ma, va, MechanicsUtilityModel.momentum(ma, va));
        double before = MechanicsUtilityModel.momentum(ma, va) + MechanicsUtilityModel.momentum(mb, vb);
        double after = MechanicsUtilityModel.momentum(ma, vaAfter) + MechanicsUtilityModel.momentum(mb, vbAfter);
        assertEquals(before, after, DELTA);
    }

    @Test
    void kineticEnergyIsConservedInAnElasticCollision() {
        double ma = 2, va = 6, mb = 3, vb = -1;
        double vaAfter = MechanicsUtilityModel.finalVelocity(ma, va, mb, vb, MechanicsUtilityModel.momentum(mb, vb));
        double vbAfter = MechanicsUtilityModel.finalVelocity(mb, vb, ma, va, MechanicsUtilityModel.momentum(ma, va));
        double before = 0.5 * ma * va * va + 0.5 * mb * vb * vb;
        double after = 0.5 * ma * vaAfter * vaAfter + 0.5 * mb * vbAfter * vbAfter;
        assertEquals(before, after, DELTA);
    }

    @Test
    void relativeVelocityReversesInAnElasticCollision() {
        double ma = 2, va = 6, mb = 3, vb = -1;
        double vaAfter = MechanicsUtilityModel.finalVelocity(ma, va, mb, vb, MechanicsUtilityModel.momentum(mb, vb));
        double vbAfter = MechanicsUtilityModel.finalVelocity(mb, vb, ma, va, MechanicsUtilityModel.momentum(ma, va));
        assertEquals(-(va - vb), vaAfter - vbAfter, DELTA);
    }

    @Test
    void knownCollisionResults() {
        // 2 kg at 6 m/s hits 3 kg at -1 m/s: A leaves at -2.4, B at 4.6
        assertEquals(-2.4, MechanicsUtilityModel.finalVelocity(2, 6, 3, -1, MechanicsUtilityModel.momentum(3, -1)), DELTA);
        assertEquals(4.6, MechanicsUtilityModel.finalVelocity(3, -1, 2, 6, MechanicsUtilityModel.momentum(2, 6)), DELTA);
    }
}