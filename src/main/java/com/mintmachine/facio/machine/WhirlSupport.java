package com.mintmachine.facio.machine;

import java.lang.reflect.Method;

/**
 * Whether Ars Technica's whirl can take a pairing of several fan types. Its per-item timer needs a registered
 * type, so a pairing is only used once {@code WhirlProcessingMixin} has been applied to hand it the one type
 * that fits each item; otherwise each pairing falls back to its first type.
 */
public final class WhirlSupport {
    private static volatile Boolean safe;

    private WhirlSupport() {}

    public static boolean compositesSafe() {
        Boolean s = safe;
        if (s == null) {
            s = false;
            try {
                Class<?> c = Class.forName(
                        "com.zeroregard.ars_technica.kinetics.WhirlProcessing",
                        false,
                        WhirlSupport.class.getClassLoader());
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getName().contains("arsfacio$")) {
                        s = true;
                        break;
                    }
                }
            } catch (Throwable ignored) {
                // no Ars Technica, or a version this doesn't know
            }
            safe = s;
        }
        return s;
    }
}
