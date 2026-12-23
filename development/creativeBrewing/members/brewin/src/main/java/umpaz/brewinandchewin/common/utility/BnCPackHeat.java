// SPDX-License-Identifier: GPL-3.0-only
package umpaz.brewinandchewin.common.utility;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import umpaz.brewinandchewin.BrewinAndChewin;

/**
 * Port addition (plan_cold_sweat.md 2.11, row temperature #15): the pack's block heat scale from Creative Atmosphere'
 * {@code com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat}, found by reflection once. Without Elements (class or
 * method missing), with the pack temperature off ({@code at} gives NaN), or when a call throws, {@link #at} gives NaN
 * and the keg keeps its own heat-tag count. A call that throws turns the bridge off for the session (logged once).
 */
public final class BnCPackHeat {
   private static final String CLASS = "com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat";
   private static volatile MethodHandle at;
   private static volatile MethodHandle kegStep;
   private static volatile MethodHandle kegSpeed;
   private static volatile boolean resolved;

   private BnCPackHeat() {
   }

   private static synchronized void resolve() {
      if (resolved) {
         return;
      }
      try {
         Class<?> type = Class.forName(CLASS);
         MethodHandles.Lookup lookup = MethodHandles.publicLookup();
         MethodType reading = MethodType.methodType(double.class, Level.class, BlockPos.class);
         MethodHandle a;
         try {
            a = lookup.findStatic(type, "kegAt", reading);
         } catch (NoSuchMethodException e) {
            a = lookup.findStatic(type, "at", reading); // an older Creative Atmosphere: the plain block heat
         }
         MethodHandle s = lookup.findStatic(type, "kegStep", MethodType.methodType(int.class, double.class));
         MethodHandle v = lookup.findStatic(type, "kegSpeed", MethodType.methodType(double.class, double.class));
         at = a;
         kegStep = s;
         kegSpeed = v;
      } catch (ReflectiveOperationException | LinkageError e) {
         at = null;
      } finally {
         resolved = true;
      }
   }

   private static void fail(Throwable t) {
      BrewinAndChewin.LOG.warn("Keg: Creative Atmosphere block heat failed, kegs fall back to their own heat count", t);
      at = null;
   }

   /**
    * Row temperature #75 (CS-73): the checkpoint index (0 to reads - 1) a ferment at time of total has reached; the
    * keg re-reads the heat each time this grows.
    */
   public static int brewCheckpoint(int time, int total, int reads) {
      if (total <= 0 || reads <= 1 || time <= 0) {
         return 0;
      }
      return (int) Math.min(reads - 1, (long) time * reads / total);
   }

   /** The pack's heat for a keg or wine rack at pos (BlockHeat.kegAt), 0 to 100, or NaN when the pack scale is absent, off or failing. */
   public static double at(Level level, BlockPos pos) {
      if (!resolved) {
         resolve();
      }
      MethodHandle handle = at;
      if (handle == null) {
         return Double.NaN;
      }
      try {
         double heat = (double) handle.invokeExact(level, pos);
         return Double.isFinite(heat) ? heat : Double.NaN;
      } catch (Throwable t) {
         fail(t);
         return Double.NaN;
      }
   }

   /** The keg's five steps (1 cold to 5 hot) for a pack heat value; 3 when the bridge is off. */
   public static int kegStep(double heat) {
      if (!resolved) {
         resolve();
      }
      MethodHandle handle = kegStep;
      if (handle == null || at == null) {
         return 3;
      }
      try {
         return Math.max(1, Math.min(5, (int) handle.invokeExact(heat)));
      } catch (Throwable t) {
         fail(t);
         return 3;
      }
   }

   /** The keg's fermenting speed multiplier for a pack heat value; 1 when the bridge is off. */
   public static double kegSpeed(double heat) {
      if (!resolved) {
         resolve();
      }
      MethodHandle handle = kegSpeed;
      if (handle == null || at == null) {
         return 1.0;
      }
      try {
         double speed = (double) handle.invokeExact(heat);
         return Double.isFinite(speed) && speed > 0.0 ? speed : 1.0;
      } catch (Throwable t) {
         fail(t);
         return 1.0;
      }
   }
}
