package com.mycompany.kinetix;

/**
 * Abstraction: what every simulation page can do, without saying HOW.
 * Each simulation (car, cannon, free fall, ...) decides for itself what
 * play, pause and reset actually mean.
 */
public interface Simulation {

    /** starts the simulation, or resumes it if it was paused */
    void play();

    /** freezes the simulation where it is */
    void pause();

    /** puts the simulation back to its starting state */
    void reset();
}
