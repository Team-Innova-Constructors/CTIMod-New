package com.hoshino.cti.Modifier;

public final class StarExecution {
    public static final float IMPACT = 12f;
    public static final float WAVE = 3.5f;
    public static final float MARK = 9f;

    private StarExecution() {}

    public static boolean melee(float health, float maxHealth) {
        return health <= maxHealth * 0.18f;
    }

    public static float threshold(int dust) {
        return (21 + Math.min(57, dust / 100)) / 100f;
    }

    public static boolean belowThreshold(float health, float maxHealth, float threshold) {
        return health < maxHealth * (double) Math.round(threshold * 100) / 100;
    }

    public static boolean overkill(float skillDamage, float maxHealth, boolean marked) {
        return (double) skillDamage * (marked ? MARK : 1) > maxHealth * 10.0;
    }
}
