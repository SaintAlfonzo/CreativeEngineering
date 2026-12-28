// SPDX-License-Identifier: GPL-3.0-only
// Headless checks of row temperature #75 (ruling CS-73): keg heat checkpoints and Vinery's daily re-read; and of
// creative-brewing #5: a keg that was unloaded ends the same as one that ticked all the time.
import net.satisfy.vinery.core.wine.VintageClock;
import umpaz.brewinandchewin.common.utility.BnCPackHeat;
import umpaz.brewinandchewin.common.utility.KegBrew;

public class BrewingHeatTest {
   static int fails;

   static void check(String name, boolean ok) {
	  System.out.println((ok ? "ok " : "FAIL ") + name);
	  if (!ok) {
		 fails++;
	  }
   }

   /** A keg of the given batches; the heat stays the same, or suits the recipe only from a moment on. */
   static final class Keg implements KegBrew.Keg {
	  final KegBrew brew = new KegBrew();
	  final double speed;
	  final int total;
	  int batches;
	  int done;
	  int reads;
	  boolean fits = true;

	  Keg(double speed, int total, int batches) {
		 this.speed = speed;
		 this.total = total;
		 this.batches = batches;
	  }

	  public int batch() {
		 return fits && batches > 0 ? total : 0;
	  }

	  public double readHeat(int checkpoint) {
		 reads++;
		 return speed;
	  }

	  public void finish() {
		 batches--;
		 done++;
	  }

	  boolean same(Keg o) {
		 return done == o.done && batches == o.batches && Math.abs(brew.progress() - o.brew.progress()) < 0.01;
	  }
   }

   /** The clock the pack's 60 minute day gives: a step of one every third tick. Unloaded for the middle part. */
   static void loadedAndUnloaded(double speed, int total, int batches, int reads, int time, int away) {
	  Keg loaded = new Keg(speed, total, batches);
	  Keg gone = new Keg(speed, total, batches);
	  int leave = (time - away) / 2;
	  for (int t = 0; t < time; t++) {
		 loaded.brew.advance(1, reads, loaded);
		 if (t < leave || t >= leave + away) {
			gone.brew.advance(1, reads, gone);
		 } else if (t == leave) {
			KegBrew saved = gone.brew;
			saved.load(saved.progress()); // chunk unloaded and loaded: progress saved, heat read again
			saved.advance(away, reads, gone);
		 }
	  }
	  check("loaded = unloaded: speed " + speed + ", " + total + " units, " + batches + " batches, " + reads + " reads, away " + away + " of " + time
			+ " (" + loaded.done + " done, " + Math.round(loaded.brew.progress()) + ")", loaded.same(gone) && loaded.reads > 0);
   }

   static void kegs() {
	  for (double speed : new double[] {0.5, 0.75, 1.0, 1.1, 1.37, 2.0}) {
		 loadedAndUnloaded(speed, 96000, 1, 4, 90000, 80000);
		 loadedAndUnloaded(speed, 48000, 1, 16, 120000, 100000);
		 loadedAndUnloaded(speed, 24000, 5, 4, 100000, 70000);
		 loadedAndUnloaded(speed, 24000, 3, 1, 50000, 49999);
		 loadedAndUnloaded(speed, 7, 1000, 4, 5000, 4000);
	  }
	  Keg day = new Keg(1.0, 24000, 2);
	  day.brew.advance(23999, 4, day);
	  check("one unit before the day nothing is done", day.done == 0);
	  day.brew.advance(1, 4, day);
	  check("a one day batch takes 24000", day.done == 1 && day.brew.progress() == 0);
	  Keg far = new Keg(1.0, 96000, 1);
	  far.brew.advance(1.0E9, 4, far);
	  check("away for years: only the batch in the keg", far.done == 1 && far.brew.progress() == 0);

	  Keg pause = new Keg(1.0, 96000, 1);
	  pause.brew.advance(50000, 4, pause);
	  pause.fits = false;
	  for (int t = 0; t < 40000; t++) pause.brew.advance(1, 4, pause);
	  check("a paused keg keeps its progress", pause.brew.progress() == 50000);
	  pause.fits = true;
	  int before = pause.reads;
	  pause.brew.advance(46000, 4, pause);
	  check("it goes on where it was, with a new heat read", pause.done == 1 && pause.reads > before);

	  KegBrew old = new KegBrew();
	  old.load(4800);
	  old.rescale(9600, 96000);
	  check("half done stays half done under a new time", old.progress() == 48000);
	  old.rescale(96000, 96000);
	  check("the same time changes nothing", old.progress() == 48000);
	  old.load(4799);
	  old.rescale(4800, 48000);
	  check("a share never finishes early", old.progress() < 48000);
	  old.rescale(0, 24000);
	  check("no old time: unchanged", old.progress() == 47990);

	  check("bar fits 16 bits at any length", KegBrew.bar(95999, 96000) == 999 && KegBrew.bar(2.0E9, 2000000000) == KegBrew.BAR && KegBrew.BAR < 32767);
	  check("bar at half and without a time", KegBrew.bar(48000, 96000) == 500 && KegBrew.bar(10, 0) == 0);
	  check("days", KegBrew.days(96000).equals("4") && KegBrew.days(24000).equals("1") && KegBrew.days(12000).equals("0.5")
			&& KegBrew.days(52800).equals("2.2"));
   }

   public static void main(String[] args) {
	  kegs();
	  check("start is checkpoint 0", BnCPackHeat.brewCheckpoint(0, 1000, 4) == 0);
	  check("just below a quarter stays 0", BnCPackHeat.brewCheckpoint(249, 1000, 4) == 0);
	  check("a quarter is checkpoint 1", BnCPackHeat.brewCheckpoint(250, 1000, 4) == 1);
	  check("three quarters is checkpoint 3", BnCPackHeat.brewCheckpoint(750, 1000, 4) == 3);
	  check("past the end caps at reads - 1", BnCPackHeat.brewCheckpoint(5000, 1000, 4) == 3);
	  check("reads 1 never re-reads", BnCPackHeat.brewCheckpoint(999, 1000, 1) == 0);
	  check("16ths", BnCPackHeat.brewCheckpoint(500, 1000, 16) == 8);
	  check("no total is 0", BnCPackHeat.brewCheckpoint(10, 0, 4) == 0);
	  check("large ferment no overflow", BnCPackHeat.brewCheckpoint(Integer.MAX_VALUE - 1, Integer.MAX_VALUE, 16) == 15);
	  check("same day is not new", !VintageClock.isNewDay(100, 23999, 24000));
	  check("next day is new", VintageClock.isNewDay(23999, 24000, 24000));
	  check("fractional day length", VintageClock.isNewDay(0, 12001, 12000.5));
	  check("zero day length never new", !VintageClock.isNewDay(0, 99999, 0));
	  System.out.println(fails == 0 ? "ALL ok" : fails + " FAILED");
	  System.exit(fails == 0 ? 0 : 1);
   }
}
