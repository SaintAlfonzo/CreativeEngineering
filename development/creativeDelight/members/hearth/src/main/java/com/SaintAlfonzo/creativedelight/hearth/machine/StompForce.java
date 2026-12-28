// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.hearth.machine;

/**
 * How much one landing presses in a Stomping Basin: 100 points a recipe, and heavy armor adds a bonus. What is left over
 * waits in the basin for the next landing, so at 34 % the third heavy landing presses twice.
 */
public final class StompForce {
    public static final int RECIPE = 100;

    private StompForce() {}

    /** Points in the basin after a landing. */
    public static int land(int carried, boolean heavy, int bonusPercent) {
        return Math.max(0, carried) + RECIPE + (heavy ? Math.max(0, bonusPercent) : 0);
    }
}
