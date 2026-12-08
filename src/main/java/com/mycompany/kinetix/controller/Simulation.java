package com.mycompany.kinetix.controller;

/**
 * The methods that every simulation page has to have, each page decides how it
 * does them
 * 
 * @author Daniel Savulescu
 */
public interface Simulation {

    /**
     * starts the simulation, or continues it if it was paused
     */
    void play();

    /**
     * pauses the simulation
     */
    void pause();

    /**
     * puts the simulation back to the start
     */
    void reset();
}
