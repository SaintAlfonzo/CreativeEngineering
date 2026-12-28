// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Headless checks of the train map (#218), run by tools/test_train_map.sh. */
public class TrainMapTest {
	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		entries();
		requests();
		straights();
		crossing();
		curve();
		carriages();
		view();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}

	private static final UUID TRAIN = new UUID(1, 2);

	private static TrainMapEntry entry(double x) {
		TrainMapEntry entry = new TrainMapEntry(TRAIN, 2);
		entry.add(Level.OVERWORLD, new Vec3(x, 64, -5), new Vec3(x - 6, 64, -5));
		entry.addNowhere();
		return entry;
	}

	private static TrainMapEntry send(TrainMapEntry entry, boolean light) {
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		entry.write(buf, light);
		TrainMapEntry read = TrainMapEntry.read(buf, light);
		check(buf.readableBytes() == 0, (light ? "light" : "full") + " entry: read to the end");
		return read;
	}

	private static void entries() {
		TrainMapEntry sent = entry(100);
		sent.state = TrainMapEntry.State.RUNNING_MANUALLY;
		sent.signal = TrainMapEntry.Signal.CHAIN_SIGNAL;
		sent.backwards = true;
		sent.stationDistance = 345;
		sent.owner = "Owner";
		sent.station = "Station";
		sent.waitingFor = new UUID(3, 4);
		TrainMapEntry full = send(sent, false);
		check(full.train.equals(TRAIN) && full.carriages() == 2 && full.dimensions.get(0) == Level.OVERWORLD && full.dimensions.get(1) == null,
				"full entry: train and dimensions, none for a carriage in a portal");
		check(full.position(0, false, 1).equals(new Vec3(94, 64, -5)), "full entry: rear bogey");
		check(full.state == sent.state && full.signal == sent.signal && full.backwards && !full.fueled && full.stationDistance == 345,
				"full entry: state");
		check(full.owner.equals("Owner") && full.station.equals("Station") && full.waitingFor.equals(sent.waitingFor), "full entry: names");

		sent = entry(110);
		sent.fueled = true;
		sent.station = "Not sent";
		full.update(send(sent, true), true);
		check(full.fueled && full.station.equals("Station") && full.owner.equals("Owner"), "light entry: new state, names kept");
		check(full.position(0, true, 0).x == 100 && full.position(0, true, 0.5).x == 105 && full.position(0, true, 1).x == 110, "glides between two packets");

		TrainMapEntry nether = new TrainMapEntry(TRAIN, 2);
		nether.add(Level.NETHER, new Vec3(14, 70, 0), new Vec3(8, 70, 0));
		nether.add(Level.OVERWORLD, new Vec3(900, 64, 0), new Vec3(894, 64, 0));
		full.update(nether, false);
		check(full.position(0, true, 0).x == 14 && full.position(1, true, 0).x == 900, "no glide into another dimension or out of a portal");
		TrainMapEntry shorter = new TrainMapEntry(TRAIN, 1);
		shorter.add(Level.NETHER, new Vec3(20, 70, 0), new Vec3(14, 70, 0));
		full.update(shorter, false);
		check(full.carriages() == 1 && full.position(0, true, 0).x == 14, "fewer carriages");
		full.update(nether, false);
		check(full.position(1, true, 0).x == 900, "more carriages");
	}

	private static void requests() {
		TrainMapRequests requests = new TrainMapRequests();
		UUID a = new UUID(0, 1);
		check(requests.isEmpty() && requests.request(a, 100), "first request: answered at once");
		int answers = 0;
		for (int i = 0; i < 1000; i++) if (requests.request(a, 100 + i / 100)) answers++;
		check(answers == 0, "1000 requests in 10 ticks: no more answers of their own");
		requests.expire(129);
		check(requests.players().contains(a), "stays 20 ticks after the last request");
		requests.expire(130);
		check(requests.isEmpty(), "then drops out");
		requests.request(a, 100);
		check(requests.request(a, 200), "back after a break: answered at once");
		requests.expire(5);
		check(requests.isEmpty(), "a tick count that starts over leaves nobody on the list");
	}

	private static final int LOW = -64;
	private static final TrainMapColor COLOR = TrainMapColor.RED;

	private interface Draw {
		void phase(TrackPainter painter, int phase);
	}

	private static TrainMapPixels paint(Draw... tracks) {
		TrainMapPixels map = new TrainMapPixels();
		TrackPainter painter = new TrackPainter(map, COLOR, LOW);
		for (int phase = TrackPainter.OUTLINES; phase <= TrackPainter.CURVES; phase++) for (Draw track : tracks) track.phase(painter, phase);
		painter.shadeCrossings();
		return map;
	}

	private static int count(TrainMapPixels map, int color) {
		int count = 0;
		for (int[] section : map.sections().values()) for (int pixel : section) if (pixel != 0 && TrainMapPixels.rgb(pixel) == TrainMapPixels.rgb(color)) count++;
		return count;
	}

	private static Draw straight(Vec3 from, Vec3 to) {
		return (painter, phase) -> painter.straight(phase, from, to);
	}

	private static void straights() {
		// blocks -130 to -121 on z = 5: over the edge of a section, west of 0
		Vec3 west = new Vec3(-130, 64, 5.5);
		Vec3 east = new Vec3(-120, 64, 5.5);
		TrainMapPixels map = paint(straight(west, east));
		TrainMapPixels back = paint(straight(east, west));
		boolean line = true;
		boolean same = true;
		for (int x = -130; x < -120; x++) {
			line &= map.is(x, 5, COLOR.track) && map.heightAt(x, 5) == 64 && map.get(x, 4) == 0xFF000000 && map.get(x, 6) == 0xFF000000;
			same &= back.is(x, 5, COLOR.track);
		}
		check(line && count(map, COLOR.track) == 10, "straight: 10 blocks, height 64, a black line on both sides");
		check(map.get(-131, 5) == 0xFF000000 && map.get(-120, 5) == 0xFF000000 && map.isEmpty(-131, 4) && map.isEmpty(-119, 5), "straight: closed ends, open corners");
		check(same && count(back, COLOR.track) == 10, "straight: the same in the other direction");
		check(map.sections().size() == 2, "straight: two sections");

		map = paint(straight(new Vec3(0, 0, 0), new Vec3(5, 0, 5)));
		line = true;
		for (int i = 0; i < 5; i++) line &= map.is(i, i, COLOR.track) && (i == 4 || map.is(i, i + 1, COLOR.edge));
		check(line && count(map, COLOR.track) == 5, "diagonal: 5 steps with the darker edge below");

		map = paint(straight(new Vec3(0, 0, 0.5), new Vec3(16, 16, 0.5)));
		check(map.heightAt(0, 0) == 48 && map.heightAt(15, 0) == 51, "slope: the height rises along the track");
	}

	private static void crossing() {
		Draw low = straight(new Vec3(0, 60, 10.5), new Vec3(20, 60, 10.5));
		Draw high = straight(new Vec3(10.5, 80, 0), new Vec3(10.5, 80, 20));
		for (TrainMapPixels map : new TrainMapPixels[] {paint(low, high), paint(high, low)}) {
			check(map.is(10, 10, COLOR.track) && map.heightAt(10, 10) == 68, "crossing: the higher track is on top");
			check(map.is(9, 10, COLOR.edge) && map.is(12, 10, COLOR.edge) && map.is(13, 10, COLOR.track), "crossing: the lower one is shaded 2 blocks far");
		}
	}

	private static void curve() {
		// a quarter turn of radius 20, as Create lays it: both ends outward, the handles at 0.5523 of the radius
		int segments = 40;
		float[] lut = new float[segments + 1];
		java.util.Arrays.fill(lut, 1);
		Vec3 end1 = new Vec3(0.5, 0.1875, 0);
		Vec3 end2 = new Vec3(20, 0.1875, 19.5);
		Vec3 up = new Vec3(0, 1, 0);
		Map<TrackCurve.Cell, Double> cells = TrackCurve.cells(end1, end2, end1.add(0, 0, 11), end2.add(-11, 0, 0), up, up, segments, lut);
		check(cells.containsKey(new TrackCurve.Cell(0, 0)) && cells.containsKey(new TrackCurve.Cell(19, 19)), "curve: from end to end");
		boolean joined = true;
		int corners = 0;
		for (TrackCurve.Cell cell : cells.keySet()) {
			Set<TrackCurve.Cell> near = new HashSet<>();
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) near.add(new TrackCurve.Cell(cell.x() + x, cell.z() + z));
			near.retainAll(cells.keySet());
			joined &= !near.isEmpty();
			boolean alongX = near.contains(new TrackCurve.Cell(cell.x() - 1, cell.z())) || near.contains(new TrackCurve.Cell(cell.x() + 1, cell.z()));
			boolean alongZ = near.contains(new TrackCurve.Cell(cell.x(), cell.z() - 1)) || near.contains(new TrackCurve.Cell(cell.x(), cell.z() + 1));
			if (alongX && alongZ) corners++;
		}
		check(joined, "curve: no gap");
		check(corners <= 2, "curve: one pixel wide (" + corners + " corners, " + cells.size() + " cells)");
		TrainMapPixels map = paint((painter, phase) -> painter.curve(phase, 100, 64, -100, cells));
		check(count(map, COLOR.track) == cells.size() && count(map, COLOR.edge) > 0, "curve: drawn from its first track, with the darker edge");
		check(map.is(100, -100, COLOR.track) && map.heightAt(100, -100) == 64, "curve: place and height");
	}

	private static void carriages() {
		Vec3 middle = new Vec3(0, 0, 0);
		check(CarriageSprite.turn(middle, new Vec3(0, 0, 5)) == 0 && CarriageSprite.turn(middle, new Vec3(0, 0, -5)) == 0, "carriage: north and south look the same");
		check(CarriageSprite.turn(middle, new Vec3(5, 0, 0)) == 4 && CarriageSprite.turn(middle, new Vec3(5, 0, 5)) == 2 && CarriageSprite.turn(middle, new Vec3(-5, 0, 5)) == 6, "carriage: east 4, diagonals 2 and 6");
		boolean grows = true;
		boolean inSheet = true;
		for (int turn = 0; turn < 8; turn++) {
			int last = 0;
			for (int length = 1; length < 40; length++) {
				CarriageSprite sprite = new CarriageSprite(turn, length);
				grows &= sprite.pieces >= Math.max(2, last) && sprite.contains(0, -3);
				last = sprite.pieces;
				for (int color = 0; color < 16; color++) {
					for (int piece = 0; piece < sprite.pieces; piece++) {
						inSheet &= sprite.sheetX(color) >= 0 && sprite.sheetX(color) + 16 <= 512 && sprite.sheetY(color, piece) >= 16 && sprite.sheetY(color, piece) + 16 <= 256;
					}
				}
			}
			grows &= last > 10;
		}
		check(grows, "carriage: longer ones have more pieces, in every turn");
		check(inSheet, "carriage: every piece of every color is on the 512 x 256 sheet");
		Set<Integer> colors = new HashSet<>();
		for (int i = 0; i < 500; i++) colors.add(CarriageSprite.color(UUID.nameUUIDFromBytes(new byte[] {(byte) i, (byte) (i >> 8)})));
		check(colors.size() == 16 && colors.stream().allMatch(c -> c >= 0 && c < 16), "carriage: 16 colors by train id");
	}

	private static void view() {
		MapView view = new MapView(1000, -2000, 2, 400, 200, 100, 50);
		check(view.mouseBlockX() == 1050 && view.mouseBlockZ() == -1975, "view: block under the mouse");
		check(view.sees(1000, -2000) && view.sees(1200, -1900) && view.sees(970, -1950) && !view.sees(960, -1950) && !view.sees(1100, -1860), "view: what it sees, with a margin of 32 blocks");
		check(view.sees(0, -4000, 5000, 4000), "view: a section larger than the screen");
	}
}
