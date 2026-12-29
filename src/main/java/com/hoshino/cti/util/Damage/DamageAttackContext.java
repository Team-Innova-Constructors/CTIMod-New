package com.hoshino.cti.util.Damage;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.content.piercingDamage.PiercingDamageHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.entity.PartEntity;

import java.util.Iterator;

public final class DamageAttackContext {
    private DamageAttackContext() {}

    private static final ThreadLocal<Scope> CURRENT = ThreadLocal.withInitial(Scope::new);

    private static final class Scope {
        Entity receiver;
        LivingEntity target;
        DamageSource original;
        DamageSource source;
        float amount;
        boolean claimed;
        Attempt attempt;

        DamageSource independentSource(DamageSource incoming) {
            if (incoming == source) return original;
            if (attempt != null && incoming == attempt.routedSource) return attempt.beforeRouting;
            return incoming;
        }
    }

    private static final class Attempt {
        DamageSource beforeRouting;
        DamageSource routedSource;
        boolean enteredPiercing;
    }

    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private static final ClassValue<Boolean> DIRECT = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            for (String name : new String[]{"m_6469_", "hurt"}) {
                try {
                    Class<?> owner = type.getMethod(name, DamageSource.class, float.class).getDeclaringClass();
                    return owner == LivingEntity.class || owner == Player.class;
                } catch (NoSuchMethodException ignored) {
                    // Try the other mapping.
                }
            }
            return false;
        }
    };

    private static boolean forwarded(Iterator<StackWalker.StackFrame> frames, Entity receiver, boolean directPiercing) {
        Class<?> inner = null;
        while (frames.hasNext()) {
            StackWalker.StackFrame frame = frames.next();
            Class<?> owner = frame.getDeclaringClass();
            String name = frame.getMethodName();
            if (owner == DamageAttackContext.class && name.equals("hurt")) {
                return inner != null && inner.isInstance(receiver);
            }
            if (!name.equals("hurt") && !name.equals("m_6469_")) {
                if (inner != null) return false;
                continue;
            }
            if (!Entity.class.isAssignableFrom(owner)
                    || !frame.getDescriptor().equals("(Lnet/minecraft/world/damagesource/DamageSource;F)Z")) return false;
            if (inner == null && !directPiercing && owner != LivingEntity.class && owner != Player.class) return false;
            if (inner != null && (owner == inner || !inner.isAssignableFrom(owner))) {
                // A multipart hit crosses from the living parent to the original part.
                if (!(receiver instanceof PartEntity<?>)
                        || !LivingEntity.class.isAssignableFrom(inner) || !owner.isInstance(receiver)) return false;
            }
            inner = owner;
        }
        return false;
    }

    private static boolean isForwarding(Scope scope, LivingEntity target, DamageSource source, float amount) {
        if (scope.claimed || target != scope.target) return false;
        if (source == scope.source) {
            // 原样转交无需查栈。部位转发、改值和换源仍需区分父类调用与独立受击。
            if (scope.receiver == target && amount == scope.amount) return true;
            if (DIRECT.get(scope.receiver.getClass())) return true;
        }
        if (source.getEntity() != scope.source.getEntity()
                || source.getDirectEntity() != scope.source.getDirectEntity()) return false;
        return WALKER.walk(stream -> forwarded(stream.iterator(), scope.receiver, false));
    }

    public static DamageSource reusePrepared(LivingEntity target, DamageSource source, float amount) {
        Scope scope = CURRENT.get();
        DamageSource prepared = scope.source;
        if (prepared == null) return null;
        if (!isForwarding(scope, target, source, amount)) {
            DamageSource independent = scope.independentSource(source);
            if (independent == source) return null;
            scope.source = null;
            try {
                return DamageSourcePrepareEvent.prepare(target, independent, amount);
            } finally {
                scope.source = prepared;
            }
        }

        DamageSource routed = source == prepared ? prepared
                : DamageSourceUtil.copyWithDamageLevel(source, DamageSourceUtil.getDamageLevel(prepared));
        scope.claimed = true;
        if (scope.attempt != null) {
            scope.attempt.beforeRouting = source;
            scope.attempt.routedSource = routed;
        }
        return routed;
    }

    public static float enterPiercing(LivingEntity target, DamageSource source, float amount) {
        Scope scope = CURRENT.get();
        Attempt attempt = scope.attempt;
        if (attempt == null || attempt.enteredPiercing || scope.target != target) return amount;
        if (attempt.routedSource != source) {
            if (scope.claimed || source != scope.source
                    || !WALKER.walk(stream -> forwarded(stream.iterator(), scope.receiver, true))) return amount;
            scope.claimed = true;
        }
        attempt.enteredPiercing = true;
        return scope.amount;
    }

    static boolean hurt(Entity target, DamageSource source, float amount) {
        Entity parent = target instanceof PartEntity<?> part ? part.getParent() : target;
        LivingEntity living = parent instanceof LivingEntity entity ? entity : null;
        if (DamageImmunity.isAbsolute(living)) return false;
        if (living == null || target.level.isClientSide
                || !living.isAlive() || !(amount > 0) || !Float.isFinite(amount)) {
            return target.hurt(source, amount);
        }

        Scope scope = CURRENT.get();
        LivingEntity previousTarget = scope.target;
        DamageSource previousOriginal = scope.original;
        float previousAmount = scope.amount;
        boolean previousClaimed = scope.claimed;
        DamageSource previousSource = scope.source;
        Entity previousReceiver = scope.receiver;
        Attempt previousAttempt = scope.attempt;
        try {
            DamageSource original = scope.independentSource(source);
            scope.target = null;
            scope.source = null;
            scope.attempt = null;
            DamageSource prepared = DamageSourcePrepareEvent.prepare(living, original, amount);
            scope.target = living;
            scope.original = original;
            scope.amount = amount;
            scope.claimed = false;
            scope.receiver = target;
            scope.source = prepared;
            if (!DamageSourceUtil.isPiercingDamage(prepared)) {
                return target.hurt(prepared, amount);
            }

            Attempt attempt = new Attempt();
            scope.attempt = attempt;
            float health = living.getHealth();
            boolean hit = target.hurt(prepared, amount);
            if (attempt.enteredPiercing) return hit;

            float lostHealth = Math.max(0.0F, health - living.getHealth());
            boolean landed = hit || lostHealth > 0.0F;
            float remaining = scope.amount - lostHealth;
            if (!(remaining > 0.0F) || !living.isAlive() || living.isRemoved()) return landed;

            scope.claimed = true;
            attempt.enteredPiercing = true;
            boolean pierced = PiercingDamageHooks.onPiercingAttack(living, prepared, remaining);
            return landed || pierced;
        } finally {
            scope.target = previousTarget;
            scope.original = previousOriginal;
            scope.amount = previousAmount;
            scope.claimed = previousClaimed;
            scope.source = previousSource;
            scope.receiver = previousReceiver;
            scope.attempt = previousAttempt;
        }
    }
}
