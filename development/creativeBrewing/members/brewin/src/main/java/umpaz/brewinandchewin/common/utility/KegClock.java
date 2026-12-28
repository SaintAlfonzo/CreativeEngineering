// SPDX-License-Identifier: GPL-3.0-only
package umpaz.brewinandchewin.common.utility;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.server.level.ServerLevel;
import umpaz.brewinandchewin.BrewinAndChewin;

/**
 * Port addition (creative-brewing #5): the clock kegs ferment on. It is the clock Vinery's wine ages on (VintageClock:
 * overworld days, moved on by sleep and /time add), found by reflection once, because Vinery's module already compiles
 * against this one. Without Vinery: the overworld's day time.
 */
public final class KegClock {
   private static MethodHandle ticks;
   private static MethodHandle dayLength;
   private static boolean resolved;

   private KegClock() {
   }

   private static synchronized void resolve() {
      if (resolved) {
         return;
      }
      try {
         Class<?> type = Class.forName("net.satisfy.vinery.core.wine.VintageClock");
         MethodHandles.Lookup lookup = MethodHandles.publicLookup();
         MethodHandle t = lookup.findStatic(type, "serverTicks", MethodType.methodType(long.class, ServerLevel.class));
         dayLength = lookup.findStatic(type, "serverDayLength", MethodType.methodType(double.class, ServerLevel.class));
         ticks = t;
      } catch (ReflectiveOperationException | LinkageError e) {
         ticks = null;
      } finally {
         resolved = true;
      }
   }

   /** Now on the clock. Only differences count. */
   public static long now(ServerLevel level) {
      if (!resolved) {
         resolve();
      }
      if (ticks != null) {
         try {
            return (long)ticks.invokeExact(level);
         } catch (Throwable t) {
            fail(t);
         }
      }
      return level.getServer().overworld().getDayTime();
   }

   /** Clock time as keg units (KegBrew.DAY a day). */
   public static double units(ServerLevel level, long clockTime) {
      if (ticks != null && dayLength != null) {
         try {
            double day = (double)dayLength.invokeExact(level);
            return day > 0.0 ? clockTime * KegBrew.DAY / day : clockTime;
         } catch (Throwable t) {
            fail(t);
         }
      }
      return clockTime;
   }

   private static void fail(Throwable t) {
      BrewinAndChewin.LOG.warn("Keg: the wine clock failed, kegs follow the overworld's day time", t);
      ticks = null;
   }
}
