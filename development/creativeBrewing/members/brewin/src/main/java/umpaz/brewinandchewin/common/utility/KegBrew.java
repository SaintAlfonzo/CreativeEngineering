// SPDX-License-Identifier: GPL-3.0-only
package umpaz.brewinandchewin.common.utility;

/**
 * Port addition (creative-brewing #5): one keg's fermenting progress and the only code that moves it. A loaded keg calls
 * {@link #advance} with the time since its last tick, a keg that was unloaded with all the time it missed, so both end the
 * same. Time is in keg units, {@link #DAY} a day (KegClock). No Minecraft classes, for the headless test
 * (tools/brewing_heat_test).
 */
public final class KegBrew {
   /** Units in a day: the length of a recipe's fermenting_time of one day. */
   public static final int DAY = 24000;
   /** The progress bar's full length: container data holds 16 bits, too few for a ferment of several days. */
   public static final int BAR = 1000;
   private static final double EPSILON = 1.0E-6;

   /** Units fermented so far, 0 to the recipe's time. */
   private double progress;
   /** The checkpoint of the last heat read (BnCPackHeat.brewCheckpoint), -1 = read before going on. */
   private int read = -1;
   private double speed = 1.0;

   /** The keg around the brew. */
   public interface Keg {
      /** The length of the batch that can ferment now, or 0 when nothing can: then the brew pauses and keeps its progress. */
      int batch();

      /** Reads the heat around the keg for the next part of the ferment and returns its speed. */
      double readHeat(int checkpoint);

      /** The batch is done: progress is back at 0 and the keg makes the result. */
      void finish();
   }

   /** Ferments for the given units: batch after batch while the keg can. Returns whether a batch was finished. */
   public boolean advance(double units, int reads, Keg keg) {
      boolean finished = false;
      double left = units;
      while (left > 0.0) {
         int total = keg.batch();
         if (total <= 0) {
            this.read = -1;
            break;
         }
         int checkpoint = BnCPackHeat.brewCheckpoint((int)this.progress, total, reads);
         if (checkpoint > this.read) {
            this.read = checkpoint;
            this.speed = Math.max(0.001, keg.readHeat(checkpoint));
            continue; // the new heat may not suit the recipe
         }
         int next = reads <= 1 || checkpoint >= reads - 1 ? total : (int)Math.min(total, ((long)total * (checkpoint + 1) + reads - 1) / reads);
         double need = (next - this.progress) / this.speed;
         if (need > left + EPSILON) {
            this.progress += left * this.speed;
            break;
         }
         left -= need;
         this.progress = next;
         if (next >= total) {
            this.reset();
            keg.finish();
            finished = true;
         }
      }
      return finished;
   }

   /** Starts over: another recipe, or a finished batch. */
   public void reset() {
      this.progress = 0.0;
      this.read = -1;
   }

   /** The recipe's time changed: the brew keeps its share. */
   public void rescale(int oldTotal, int newTotal) {
      if (oldTotal > 0 && newTotal > 0 && oldTotal != newTotal) {
         this.progress = Math.min(newTotal, this.progress * newTotal / oldTotal);
         this.read = -1;
      }
   }

   /** From a save; the heat is read again before it goes on. */
   public void load(double saved) {
      this.progress = Double.isFinite(saved) ? Math.max(0.0, saved) : 0.0;
      this.read = -1;
   }

   public double progress() {
      return this.progress;
   }

   /** Progress on the 0 to BAR scale of the screen. */
   public static int bar(double progress, int total) {
      return total <= 0 ? 0 : (int)Math.max(0, Math.min(BAR, progress * BAR / total));
   }

   /** Units as days for texts, one decimal only when needed: 4, 0.5. */
   public static String days(double units) {
      double days = Math.round(units / DAY * 10.0) / 10.0;
      return days == Math.rint(days) ? Long.toString((long)days) : Double.toString(days);
   }
}
