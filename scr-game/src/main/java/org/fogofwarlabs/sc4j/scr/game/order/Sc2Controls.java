package org.fogofwarlabs.sc4j.scr.game.order;

/**
 * Tells whether the StarCraft II style controls are on: workers rally onto minerals and gas, buildings can be selected together and train
 * together. They are on unless the system property {@code sc2.controls} is {@code false}, which restores the native rules.
 */
public final class Sc2Controls {
    /**
     * The most units one selection holds: the largest count whose selection command still fits the recorded command size of a replay.
     */
    public static final int MAXIMUM_SELECTED = 60;

    /**
     * Whether the controls are on.
     */
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("sc2.controls", "true"));

    private Sc2Controls() {
    }
}
