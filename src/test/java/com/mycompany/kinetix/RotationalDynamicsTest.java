/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kinetix;

import com.mycompany.kinetix.model.MechanicsUtilityModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the Rotational Dynamics methods of {@link MechanicsUtilityModel}.
 *
 * @author Paul Djeudo
 */
public class RotationalDynamicsTest {

    private static final double DELTA = 1e-9; // to set a margin of error when comparing two double values

    // torque tests

    @Test
    void torqueIsMaximumWhenForceIsTangent() {
        assertEquals(10.0, MechanicsUtilityModel.torque(20, 0.5, Math.PI / 2), DELTA);
    }

    @Test
    void torqueIsZeroWhenForceIsRadial() {
        assertEquals(0.0, MechanicsUtilityModel.torque(20, 0.5, 0), DELTA);
    }

    @Test
    void torqueAtThirtyDegreesIsHalfOfMaximum() {
        assertEquals(5.0, MechanicsUtilityModel.torque(20, 0.5, Math.PI / 6), DELTA);
    }

    @Test
    void torqueIsZeroAtHalfAndFullTurn() {
        // Math.sin(Math.PI) is about 1.2e-16, not exactly 0, so the delta matters here
        assertEquals(0.0, MechanicsUtilityModel.torque(20, 0.5, Math.PI), DELTA);
        assertEquals(0.0, MechanicsUtilityModel.torque(20, 0.5, 2 * Math.PI), DELTA);
    }

    @Test
    void torqueIsZeroWhenForceIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.torque(0, 0.5, Math.PI / 2), DELTA);
    }

    @Test
    void torqueIsZeroWhenRadiusIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.torque(20, 0, Math.PI / 2), DELTA);
    }

    @Test
    void torqueScalesLinearlyWithForce() {
        double single = MechanicsUtilityModel.torque(20, 0.5, 1.0);
        double doubled = MechanicsUtilityModel.torque(40, 0.5, 1.0);
        assertEquals(2 * single, doubled, DELTA);
    }

    // disk moment of inertia tests

    @Test
    void diskMomentOfInertia() {
        assertEquals(0.25, MechanicsUtilityModel.diskMomentOfInertia(2.0, 0.5), DELTA);
    }

    @Test
    void inertiaIsZeroWhenMassIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.diskMomentOfInertia(0, 0.5), DELTA);
    }

    @Test
    void inertiaIsZeroWhenRadiusIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.diskMomentOfInertia(2.0, 0), DELTA);
    }

    @Test
    void inertiaQuadruplesWhenRadiusDoubles() {
        double small = MechanicsUtilityModel.diskMomentOfInertia(2.0, 0.5);
        double big = MechanicsUtilityModel.diskMomentOfInertia(2.0, 1.0);
        assertEquals(4 * small, big, DELTA);
    }

    // angular acceleration tests

    @Test
    void angularAccelerationIsTorqueOverInertia() {
        assertEquals(40.0, MechanicsUtilityModel.angularAcceleration(10.0, 0.25), DELTA);
    }

    @Test
    void angularAccelerationIsZeroWhenTorqueIsZero() {
        assertEquals(0.0, MechanicsUtilityModel.angularAcceleration(0, 0.25), DELTA);
    }
}