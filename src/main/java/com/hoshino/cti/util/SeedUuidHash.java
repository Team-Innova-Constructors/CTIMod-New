package com.hoshino.cti.util;

import java.util.SplittableRandom;
import java.util.UUID;

/**
 * 基于「存档种子 + 玩家 UUID」的确定性混淆工具。
 * <p>
 * 相同输入永远得到相同结果，不同种子或不同 UUID 得到互相独立、分布均匀的 64 位值。
 * 混合使用 SplitMix64 finalizer（与 {@code ModUtilMixin} 里的写法一致），
 * 数据全部来自 {@link #derive(long, UUID)} 的 64 位输出，不依赖随机数生成器的内部状态。
 * <p>
 * 注意：{@code long getSeed()} 只有服务端能拿到（{@code ServerLevel#getSeed()}），
 * 客户端需要该数值时应由服务端计算后同步，不要在客户端自行计算。
 */
public final class SeedUuidHash {

    private static final long GOLDEN = 0x9E3779B97F4A7C15L;

    private SeedUuidHash() {
    }

    /**
     * 由存档种子与玩家 UUID 派生一个 64 位值。
     * 同一个存档 + 同一个玩家永远返回同一个值；不同组合的结果统计上互相独立。
     */
    public static long derive(long worldSeed, UUID uuid) {
        long h = mix(worldSeed + GOLDEN);
        h = mix(h ^ uuid.getMostSignificantBits());
        h = mix(h ^ uuid.getLeastSignificantBits());
        return h;
    }

    /**
     * 带用途盐（salt）的派生：同一个玩家在同一个存档下，
     * 不同玩法/不同用途各用一个 salt，得到的数值互相独立，避免各系统抽到同一序列。
     */
    public static long derive(long worldSeed, UUID uuid, long salt) {
        return mix(derive(worldSeed, uuid) ^ (salt * GOLDEN));
    }

    /**
     * 派生一个 [0, bound) 范围内的确定性整数。
     *
     * @throws IllegalArgumentException bound &lt;= 0
     */
    public static int bounded(long worldSeed, UUID uuid, int bound) {
        return bounded(worldSeed, uuid, 0L, bound);
    }

    /**
     * 带 salt 的 [0, bound) 确定性整数。
     *
     * @throws IllegalArgumentException bound &lt;= 0
     */
    public static int bounded(long worldSeed, UUID uuid, long salt, int bound) {
        if (bound <= 0) throw new IllegalArgumentException("bound must be positive: " + bound);
        return (int) Long.remainderUnsigned(derive(worldSeed, uuid, salt), bound);
    }

    /**
     * 用同一个种子初始化一个确定性的小随机流，适合一次要取多个互不相关的数字时使用：
     * <pre>{@code
     * SplittableRandom rng = SeedUuidHash.randomStream(worldSeed, uuid);
     * int a = rng.nextInt(100);
     * int b = rng.nextInt(100);
     * }</pre>
     */
    public static SplittableRandom randomStream(long worldSeed, UUID uuid) {
        return new SplittableRandom(derive(worldSeed, uuid));
    }

    /**
     * 带 salt 的确定性随机流。
     */
    public static SplittableRandom randomStream(long worldSeed, UUID uuid, long salt) {
        return new SplittableRandom(derive(worldSeed, uuid, salt));
    }

    /** SplitMix64 finalizer：把任意 long 打散成分布均匀的 long。 */
    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
