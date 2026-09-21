package org.andengine.util.math;

/** Compatibility for the arithmetic methods removed from android.util.FloatMath. */
public final class FloatMath {
    private FloatMath() {
    }

    public static float ceil(float value) {
        return (float) Math.ceil(value);
    }

    public static float cos(float value) {
        return (float) Math.cos(value);
    }

    public static float floor(float value) {
        return (float) Math.floor(value);
    }

    public static float sin(float value) {
        return (float) Math.sin(value);
    }

    public static float sqrt(float value) {
        return (float) Math.sqrt(value);
    }
}
