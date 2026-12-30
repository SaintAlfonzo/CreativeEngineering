// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.client;

/** On AppleSkin's food tooltip component (AppleSkinTooltipMixin): what the food does not give, and whether it is alcohol. */
public interface FoodRow {
	boolean solrp$noHunger();

	boolean solrp$noSaturation();

	boolean solrp$alcohol();
}
