// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

/** Color of the tracks on the map, as ABGR (the order of a texture's pixels): the track, its lower edge, and that edge under another track. */
public enum TrainMapColor {
	RED(0xFF7C57D4, 0xFF70437D, 0xFF4A2754),
	GRAY(0xFFA8B5B5, 0xFF776E6C, 0xFF56504E),
	WHITE(0xFFE8F9F9, 0xFF889595, 0xFF56504E);

	final int track;
	final int edge;
	final int shadow;

	TrainMapColor(int track, int edge, int shadow) {
		this.track = track;
		this.edge = edge;
		this.shadow = shadow;
	}
}
