// SPDX-License-Identifier: GPL-3.0-only
// Headless checks of row temperature #75 (ruling CS-73): keg heat checkpoints and Vinery's daily re-read.
import net.satisfy.vinery.core.wine.VintageClock;
import umpaz.brewinandchewin.common.utility.BnCPackHeat;

public class BrewingHeatTest {
   static int fails;

   static void check(String name, boolean ok) {
      System.out.println((ok ? "ok " : "FAIL ") + name);
      if (!ok) {
         fails++;
      }
   }

   public static void main(String[] args) {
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
