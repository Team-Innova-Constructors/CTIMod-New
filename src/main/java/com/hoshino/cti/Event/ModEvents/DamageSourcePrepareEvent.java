package com.hoshino.cti.Event.ModEvents;

import com.hoshino.cti.util.Damage.DamageAttackContext;
import com.hoshino.cti.util.Damage.DamageLevelAccess;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import lombok.Getter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;


@Getter
public final class DamageSourcePrepareEvent extends LivingEvent {
    private final DamageSource originalSource;
    private final float amount;
    private DamageSource source;

    private DamageSourcePrepareEvent(LivingEntity target, DamageSource source, float amount) {
        super(target);
        this.originalSource = this.source = source;
        this.amount = amount;
    }

    public static DamageSource prepare(LivingEntity target, DamageSource source, float amount) {
        DamageSource prepared = DamageAttackContext.reusePrepared(target, source, amount);
        if (prepared != null) return prepared;
        var event = new DamageSourcePrepareEvent(target, source, amount);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getSource();
    }

    @Nullable public Entity getAttacker() { return source.getEntity(); }

    public int getDamageLevel() { return DamageSourceUtil.getDamageLevel(source); }

    public void setSource(DamageSource replacement) {
        if (!DamageSourceUtil.isPiercingDamage(source)) source = Objects.requireNonNull(replacement);
    }

    public void editSource(Consumer<DamageSource> edit) {
        if (DamageSourceUtil.isPiercingDamage(source)) return;
        DamageLevelAccess access = (DamageLevelAccess) source;
        DamageSource copy = (DamageSource) access.cti$copyWithDamageLevel(access.cti$getDamageLevelOverride());
        edit.accept(copy);
        source = copy;
    }

    public void setDamageLevel(int level) {
        level = DamageSourceUtil.clampDamageLevel(level);
        if (!DamageSourceUtil.isPiercingDamage(source) && level != getDamageLevel()) {
            source = DamageSourceUtil.copyWithDamageLevel(source, level);
        }
    }

    public void setMinDamageLevel(int level) {
        if (getDamageLevel() < level) setDamageLevel(level);
    }

    public void setMaxDamageLevel(int level) {
        if (getDamageLevel() > level) setDamageLevel(level);
    }

    public void addDamageLevel(int delta) {
        setDamageLevel(DamageSourceUtil.clampDamageLevel((long) getDamageLevel() + delta));
    }
}
