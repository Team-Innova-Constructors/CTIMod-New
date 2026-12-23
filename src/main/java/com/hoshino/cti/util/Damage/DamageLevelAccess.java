package com.hoshino.cti.util.Damage;

public interface DamageLevelAccess extends Cloneable {
    int cti$getDamageLevelOverride();
    DamageLevelAccess cti$copyWithDamageLevel(int level);
    void cti$resetDamageLevelOverride();
}
