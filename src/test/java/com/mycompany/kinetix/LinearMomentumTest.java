/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kinetix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the linear momentum methods of {@link MechanicsUtility}.
 *
 * @author Paul Djeudo
 */
public class LinearMomentumTest {

    private static final double DELTA = 1e-9;

    // momentum(mass, velocity) 

    @Test
    void momentumIsMassTimesVelocity() {
        assertEquals(6.0, MechanicsUtility.momentum(2, 3), DELTA);
    }

    @Test
    void momentumOfARealisticObject() {
        // a 1500 kg car at 20 m/s
        assertEquals(30000.0, MechanicsUtility.momentum(1500, 20), DELTA);
    }

    @Test
    void momentumWithFractionalValues() {
        assertEquals(0.25, MechanicsUtility.momentum(0.5, 0.5), DELTA);
    }

    @Test
    void momentumIsZeroWhenMassIsZero() {
        assertEquals(0.0, MechanicsUtility.momentum(0, 10), DELTA);
    }

    @Test
    void momentumIsZeroWhenVelocityIsZero() {
        assertEquals(0.0, MechanicsUtility.momentum(10, 0), DELTA);
    }

    @Test
    void momentumIsNegativeWhenMovingBackwards() {
        assertEquals(-6.0, MechanicsUtility.momentum(2, -3), DELTA);
    }

    @Test
    void momentumReversesWithVelocity() {
        assertEquals(-MechanicsUtility.momentum(2, 3), MechanicsUtility.momentum(2, -3), DELTA);
    }

    @Test
    void momentumScalesLinearlyWithMass() {
        assertEquals(2 * MechanicsUtility.momentum(2, 3), MechanicsUtility.momentum(4, 3), DELTA);
    }

    @Test
    void momentumOfTwoEqualObjectsMovingOppositelyCancels() {
        double total = MechanicsUtility.momentum(2, 3) + MechanicsUtility.momentum(2, -3);
        assertEquals(0.0, total, DELTA);
    }

    @Test
    void momentumHandlesLargeValues() {
        assertEquals(1e9, MechanicsUtility.momentum(1e6, 1e3), DELTA);
    }

    // finalVelocity(ma, va, mb, vb, lb): elastic collision

    @Test
    void equalMassesExchangeVelocities() {
        // A moves at 5, B at -3 (momentum -6); afterwards A moves at -3
        double lb = MechanicsUtility.momentum(2, -3);
        assertEquals(-3.0, MechanicsUtility.finalVelocity(2, 5, 2, -3, lb), DELTA);
    }

    @Test
    void equalMassesHeadOnAtEqualSpeedsEachReverse() {
        double lb = MechanicsUtility.momentum(1, -4);
        assertEquals(-4.0, MechanicsUtility.finalVelocity(1, 4, 1, -4, lb), DELTA);
    }

    @Test
    void heavyObjectHittingALightRestingObjectKeepsMovingForward() {
        // (3 - 1) / (3 + 1) * 8 = 4
        assertEquals(4.0, MechanicsUtility.finalVelocity(3, 8, 1, 0, 0), DELTA);
    }

    @Test
    void lightObjectHittingAHeavyRestingObjectBouncesBack() {
        // (1 - 3) / (1 + 3) * 8 = -4
        assertEquals(-4.0, MechanicsUtility.finalVelocity(1, 8, 3, 0, 0), DELTA);
    }

    @Test
    void equalMassesWithRestingTargetStopTheFirstObject() {
        // the moving object stops and hands all its velocity to the other one
        assertEquals(0.0, MechanicsUtility.finalVelocity(2, 7, 2, 0, 0), DELTA);
    }

    @Test
    void objectBouncesBackAtAboutItsSpeedOffAVeryHeavyWall() {
        assertEquals(-10.0, MechanicsUtility.finalVelocity(1, 10, 1e12, 0, 0), 1e-6);
    }

    @Test
    void nothingChangesWhenBothObjectsMoveTogetherAtTheSameVelocity() {
        // no relative motion, so no collision: A keeps its velocity of 5
        double lb = MechanicsUtility.momentum(3, 5);
        assertEquals(5.0, MechanicsUtility.finalVelocity(2, 5, 3, 5, lb), DELTA);
    }

    @Test
    void bothObjectsAtRestStayAtRest() {
        assertEquals(0.0, MechanicsUtility.finalVelocity(2, 0, 3, 0, 0), DELTA);
    }

    @Test
    void objectIsPushedForwardByAMovingObjectBehindIt() {
        // A at rest, B (mass 1) comes in at 6: A leaves at 2*1*6 / (1 + 1) = 6
        double lb = MechanicsUtility.momentum(1, 6);
        assertEquals(6.0, MechanicsUtility.finalVelocity(1, 0, 1, 6, lb), DELTA);
    }

    // conservation laws: both objects, using the method twice 

    @Test
    void totalMomentumIsConservedInACollision() {
        double ma = 2, va = 6, mb = 3, vb = -1;
        double vaAfter = MechanicsUtility.finalVelocity(ma, va, mb, vb, MechanicsUtility.momentum(mb, vb));
        double vbAfter = MechanicsUtility.finalVelocity(mb, vb, ma, va, MechanicsUtility.momentum(ma, va));

        double before = MechanicsUtility.momentum(ma, va) + MechanicsUtility.momentum(mb, vb);
        double after = MechanicsUtility.momentum(ma, vaAfter) + MechanicsUtility.momentum(mb, vbAfter);
        assertEquals(before, after, DELTA);
    }

    @Test
    void kineticEnergyIsConservedInAnElasticCollision() {
        double ma = 2, va = 6, mb = 3, vb = -1;
        double vaAfter = MechanicsUtility.finalVelocity(ma, va, mb, vb, MechanicsUtility.momentum(mb, vb));
        double vbAfter = MechanicsUtility.finalVelocity(mb, vb, ma, va, MechanicsUtility.momentum(ma, va));

        double before = 0.5 * ma * va * va + 0.5 * mb * vb * vb;
        double after = 0.5 * ma * vaAfter * vaAfter + 0.5 * mb * vbAfter * vbAfter;
        assertEquals(before, after, DELTA);
    }

    @Test
    void relativeVelocityReversesInAnElasticCollision() {
        double ma = 2, va = 6, mb = 3, vb = -1;
        double vaAfter = MechanicsUtility.finalVelocity(ma, va, mb, vb, MechanicsUtility.momentum(mb, vb));
        double vbAfter = MechanicsUtility.finalVelocity(mb, vb, ma, va, MechanicsUtility.momentum(ma, va));

        assertEquals(-(va - vb), vaAfter - vbAfter, DELTA);
    }

    @Test
    void knownCollisionResults() {
        // 2 kg at 6 m/s hits 3 kg at -1 m/s: A leaves at -2.4, B at 4.6
        assertEquals(-2.4, MechanicsUtility.finalVelocity(2, 6, 3, -1, MechanicsUtility.momentum(3, -1)), DELTA);
        assertEquals(4.6, MechanicsUtility.finalVelocity(3, -1, 2, 6, MechanicsUtility.momentum(2, 6)), DELTA);
    }
}
