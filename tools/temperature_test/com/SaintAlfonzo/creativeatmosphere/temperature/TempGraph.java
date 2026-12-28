// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Locale;

import javax.imageio.ImageIO;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;

/**
 * The height graph (plan_cold_sweat.md 2.5, row temperature #5): temperature by height for sample biomes, drawn from
 * TempCurves.overworld with the shipped defaults (TempParams.DEFAULTS = the config defaults), so it shows what the game
 * computes. Four panels: the two underground options ([temperature.underground] fromSurface true / false) by mid
 * summer and mid winter. Noon, clear sky, sky access above the surface. Usage: TempGraph <out.png>
 */
public final class TempGraph {

	record Sample(String name, Climate climate, int surfaceY) {}

	static final Sample[] SAMPLES = {
			new Sample("Desert (arid)", Climate.ARID, 68),
			new Sample("Jungle (tropical)", Climate.TROPICAL, 72),
			new Sample("Savanna (dry)", Climate.DRY, 70),
			new Sample("Plains (temperate)", Climate.TEMPERATE, 66),
			new Sample("Windswept hills (temperate)", Climate.TEMPERATE, 130),
			new Sample("Taiga (cold)", Climate.COLD, 70),
			new Sample("Snowy plains (frozen)", Climate.FROZEN, 66),
			new Sample("Frozen peaks (extreme cold)", Climate.EXTREME_COLD, 190),
	};
	// fixed categorical order (dataviz reference palette, light mode)
	static final Color[] SERIES = {c("#257de0"), c("#f47230"), c("#00b894"), c("#f2a600"), c("#ee7fac"), c("#008a17"),
			c("#6a4ce2"), c("#ec4647")};
	static final Color TEXT = c("#191919"), TEXT2 = c("#666666"), GRID = c("#e4e4e4");
	static final Color[] BANDS = {c("#e6eef8"), c("#eef3fa"), c("#f5f8fc"), c("#ffffff"), c("#fcf6f2"), c("#f9ede5"), c("#f5e3d8")};

	static final int W = 1800, H = 1700, PANEL_W = 760, PANEL_H = 560, Y_MIN = -64, Y_MAX = 400;

	public static void main(String[] args) throws Exception {
		BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, W, H);
		g.setColor(TEXT);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
		g.drawString("World temperature by height (defaults; noon, clear sky)", 60, 55);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 19));
		g.setColor(TEXT2);
		g.drawString("Height up the side, temperature (0 to 100 scale; plus/minus display in brackets) across. "
				+ "Dot: the sample's surface; dash: where underground starts.", 60, 85);
		g.drawString("Lines with the same rule lie on top of each other (in summer desert, jungle and savanna are all hot).", 60, 110);
		TempParams p = new TempParams();
		String[] seasons = {"mid summer (tropical: mid wet)", "mid winter (tropical: mid dry)"};
		int[][] season = {{4, 4}, {10, 1}};
		for (int row = 0; row < 2; row++) {
			p.fromSurface = row == 0;
			String opt = row == 0 ? "Option fromSurface = true (default): underground starts 16 blocks below the chunk's surface"
					: "Option fromSurface = false: underground starts below y48";
			int rowY = 170 + row * (PANEL_H + 170);
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
			g.setColor(TEXT);
			g.drawString(opt, 60, rowY);
			for (int col = 0; col < 2; col++) {
				int x0 = 100 + col * (PANEL_W + 120), y0 = rowY + 50;
				panel(g, p, x0, y0, "Mid " + seasons[col].substring(4), season[col][0], season[col][1]);
			}
		}
		legend(g, 60, H - 60);
		g.dispose();
		ImageIO.write(img, "png", new File(args[0]));
		System.out.println("wrote " + args[0]);
	}

	static void panel(Graphics2D g, TempParams p, int x0, int y0, String title, int sub, int tropical) {
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
		g.setColor(TEXT);
		g.drawString(title, x0, y0 - 12);
		// level bands
		double lo = 0;
		TempScale.Level[] levels = TempScale.Level.values();
		for (int i = 0; i < levels.length; i++) {
			double hi = i < p.edges.length ? p.edges[i] : 100;
			int a = px(x0, lo), b = px(x0, hi);
			g.setColor(BANDS[i]);
			g.fillRect(a, y0, b - a, PANEL_H);
			g.setColor(TEXT2);
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
			String name = levels[i].id();
			int w = g.getFontMetrics().stringWidth(name);
			g.drawString(name, (a + b - w) / 2, y0 + 18);
			lo = hi;
		}
		// grid and axes
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
		for (int y = -64; y <= Y_MAX; y += 64) {
			int yy = py(y0, y);
			g.setColor(GRID);
			g.drawLine(x0, yy, x0 + PANEL_W, yy);
			g.setColor(TEXT2);
			g.drawString("y" + y, x0 - 55, yy + 5);
		}
		for (double t : new double[]{0, 10, 25, 40, 60, 75, 90, 100}) {
			int xx = px(x0, t);
			g.setColor(GRID);
			g.drawLine(xx, y0 + 24, xx, y0 + PANEL_H);
			g.setColor(TEXT2);
			String s = fmt(t) + " (" + TempScale.format(t, TempScale.Unit.PLUS_MINUS, p) + ")";
			g.drawString(s, xx - g.getFontMetrics().stringWidth(s) / 2, y0 + PANEL_H + 20);
		}
		g.drawLine(x0, y0 + PANEL_H, x0 + PANEL_W, y0 + PANEL_H);
		// series
		for (int i = 0; i < SAMPLES.length; i++) {
			Sample s = SAMPLES[i];
			Path2D path = new Path2D.Double();
			TempCurves.Inputs in = new TempCurves.Inputs();
			in.climate = s.climate;
			in.sub = sub;
			in.tropical = tropical;
			in.surfaceY = s.surfaceY;
			in.dayTime = 6000;
			for (int y = Y_MIN; y <= Y_MAX; y++) {
				in.y = y;
				in.sky = y >= s.surfaceY;
				double t = TempCurves.overworld(in, p).total;
				if (y == Y_MIN) path.moveTo(px(x0, t), py(y0, y));
				else path.lineTo(px(x0, t), py(y0, y));
			}
			g.setColor(SERIES[i]);
			g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(path);
			in.y = s.surfaceY;
			in.sky = true;
			double ts = TempCurves.overworld(in, p).total;
			int cx = px(x0, ts), cy = py(y0, s.surfaceY);
			g.setColor(Color.WHITE);
			g.fillOval(cx - 7, cy - 7, 14, 14);
			g.setColor(SERIES[i]);
			g.fillOval(cx - 5, cy - 5, 10, 10);
			double line = TempCurves.undergroundLine(s.surfaceY, p);
			int ly = py(y0, line);
			g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{5, 4}, 0));
			g.drawLine(cx - 14, ly, cx + 14, ly);
		}
		g.setStroke(new BasicStroke(1));
	}

	static void legend(Graphics2D g, int x, int y) {
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
		int cx = x;
		for (int i = 0; i < SAMPLES.length; i++) {
			String s = SAMPLES[i].name + " (surface y" + SAMPLES[i].surfaceY + ")";
			int w = g.getFontMetrics().stringWidth(s);
			if (cx + w + 40 > W - 40) {
				cx = x;
				y += 30;
			}
			g.setColor(SERIES[i]);
			g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.drawLine(cx, y - 6, cx + 24, y - 6);
			g.setColor(TEXT);
			g.drawString(s, cx + 32, y);
			cx += w + 70;
		}
	}

	static int px(int x0, double t) {
		return x0 + (int) Math.round(t / 100.0 * PANEL_W);
	}

	static int py(int y0, double y) {
		return y0 + (int) Math.round((Y_MAX - y) / (double) (Y_MAX - Y_MIN) * PANEL_H);
	}

	static String fmt(double t) {
		return t == Math.rint(t) ? String.valueOf((int) t) : String.format(Locale.ROOT, "%.1f", t);
	}

	static Color c(String hex) {
		return Color.decode(hex);
	}
}
