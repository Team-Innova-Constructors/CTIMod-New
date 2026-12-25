package com.hoshino.cti.util.Damage;

public interface DamageLevelAccess extends Cloneable {
    int NO_OVERRIDE = -1;

    int cti$getDamageLevelOverride();
    void cti$initializeDamageLevel(int level);
    boolean cti$isBypassRespawn();
    default DamageLevelAccess cti$copyWithDamageLevel(int level) {
        return cti$copyWithDamageLevel(level, false);
    }
    DamageLevelAccess cti$copyWithDamageLevel(int level, boolean bypassRespawn);
    void cti$resetDamageLevelOverride();
}
