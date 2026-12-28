// SPDX-License-Identifier: GPL-3.0-only
package net.minecraftforge.fml.util;
import java.lang.reflect.*;
/** Stand-in without the launcher's name remapping: the jars here already use the runtime names. */
public class ObfuscationReflectionHelper {
	@SuppressWarnings("unchecked")
	public static <T, E> T getPrivateValue(Class<? super E> type, E instance, String name) {
		try { return (T) findField(type, name).get(instance); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
	}
	public static <T, E> void setPrivateValue(Class<? super T> type, T instance, E value, String name) {
		try { findField(type, name).set(instance, value); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
	}
	public static <T> Field findField(Class<? super T> type, String name) {
		try { Field f = type.getDeclaredField(name); f.setAccessible(true); return f; } catch (NoSuchFieldException e) { throw new IllegalStateException(e); }
	}
	public static Method findMethod(Class<?> type, String name, Class<?>... params) {
		try { Method m = type.getDeclaredMethod(name, params); m.setAccessible(true); return m; } catch (NoSuchMethodException e) { throw new IllegalStateException(e); }
	}
}
