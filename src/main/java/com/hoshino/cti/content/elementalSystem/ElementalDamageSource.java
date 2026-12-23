package com.hoshino.cti.content.elementalSystem;

import com.hoshino.cti.util.Damage.DamageLevelAccess;
import lombok.Getter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Entity;

@Getter
public class ElementalDamageSource extends EntityDamageSource {
    protected boolean isFiery = false;
    protected boolean isBurnt = false;
    protected boolean isFrozen = false;
    protected boolean isChilled = false;
    protected boolean isLightning = false;
    protected boolean isElectrified = false;
    protected boolean isRadioactive = false;
    protected boolean isRadiation = false;
    protected boolean isDraconic = false;
    protected boolean isDragon = false;
    protected boolean isChaotic = false;
    protected boolean isRadiance = false;
    protected int chaoticMinDamage = 0;

    public ElementalDamageSource setFiery(){
        this.isFiery = true;
        return this;
    }
    public ElementalDamageSource setBurnt(){
        this.isBurnt = true;
        return this;
    }
    public ElementalDamageSource setFrozen(){
        this.isFrozen = true;
        return this;
    }
    public ElementalDamageSource setChilled(){
        this.isChilled = true;
        return this;
    }
    public ElementalDamageSource setLightning(){
        this.isLightning = true;
        return this;
    }
    public ElementalDamageSource setElectrified(){
        this.isElectrified = true;
        return this;
    }
    public ElementalDamageSource setRadioactive(){
        this.isRadioactive = true;
        return this;
    }
    public ElementalDamageSource setRadiation(){
        this.isRadiation = true;
        return this;
    }
    public ElementalDamageSource setDraconic(){
        this.isDraconic = true;
        return this;
    }
    public ElementalDamageSource setDragon(){
        this.isDragon = true;
        return this;
    }
    public ElementalDamageSource setChaotic(){
        this.isChaotic = true;
        return this;
    }
    public ElementalDamageSource setRadiance(){
        this.isRadiance = true;
        return this;
    }
    public ElementalDamageSource setChaoticMinDamage(int i){
        this.chaoticMinDamage = i;
        return this;
    }

    @Override
    public boolean isBypassArmor() {
        if (((DamageLevelAccess) this).cti$getDamageLevelOverride() != 0) return super.isBypassArmor();
        return this.isBurnt()||this.isChilled()||this.isElectrified()||this.isChaotic()||this.isRadiation()||this.isDragon()||this.isRadiance()||super.isBypassArmor();
    }

    public ElementalDamageSource(String pDamageTypeId, Entity pEntity) {
        super(pDamageTypeId, pEntity);
    }
    public static ElementalDamageSource fiery(Entity entity){
        return new ElementalDamageSource("cti.scorch",entity).setFiery();
    }
    public static ElementalDamageSource burnt(Entity entity){
        return new ElementalDamageSource("cti.scorch",entity).setBurnt();
    }
    public static ElementalDamageSource frozen(Entity entity){
        return new ElementalDamageSource(DamageSource.FREEZE.msgId,entity).setFrozen();
    }
    public static ElementalDamageSource chilled(Entity entity){
        return new ElementalDamageSource(DamageSource.FREEZE.msgId,entity).setChilled();
    }
    public static ElementalDamageSource lightning(Entity entity){
        return new ElementalDamageSource(DamageSource.LIGHTNING_BOLT.msgId,entity).setLightning();
    }
    public static ElementalDamageSource electrified(Entity entity){
        return new ElementalDamageSource(DamageSource.LIGHTNING_BOLT.msgId,entity).setElectrified();
    }
    public static ElementalDamageSource chaotic(Entity entity,int minDamage){
        return new ElementalDamageSource("cti.chaotic",entity).setChaotic().setChaoticMinDamage(minDamage);
    }
    /** 掣光流派的掣光伤害：独立的穿甲物理伤害，调用方需自行清空无敌帧。 */
    public static ElementalDamageSource radiance(Entity entity){
        return new ElementalDamageSource("cti.radiance",entity).setRadiance();
    }
}
