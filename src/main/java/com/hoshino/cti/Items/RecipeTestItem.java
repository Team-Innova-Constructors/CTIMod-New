package com.hoshino.cti.Items;

import com.google.common.collect.Lists;
import com.hoshino.cti.register.CtiTab;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.WorldData;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class RecipeTestItem extends Item {
    public RecipeTestItem() {
        super(new Item.Properties().tab(CtiTab.MIXC).stacksTo(1));
    }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicBoolean RELOADING = new AtomicBoolean(false);

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!level.isClientSide) {
            MinecraftServer server = level.getServer();
            if (server == null) {
                return stack;
            }
            if (!RELOADING.compareAndSet(false, true)) {
                living.sendSystemMessage(Component.literal("已有重载任务正在进行中，请稍候...").withStyle(ChatFormatting.YELLOW));
                return stack;
            }

            living.sendSystemMessage(Component.literal("开始检查配方").withStyle(ChatFormatting.AQUA));
            RecipeManager beforeManager = server.getRecipeManager();
            int totalBefore = beforeManager.getRecipes().size();
            Map<ResourceLocation, Integer> perTypeBefore = snapshotPerType(beforeManager);
            living.sendSystemMessage(Component.literal("重载前有 " + totalBefore + " 个配方").withStyle(ChatFormatting.AQUA));

            living.sendSystemMessage(Component.literal("开始重载").withStyle(ChatFormatting.AQUA));
            PackRepository repository = server.getPackRepository();
            WorldData data = server.getWorldData();
            Collection<String> collection1 = repository.getSelectedIds();
            Collection<String> collection2 = discoverNewPacks(repository, data, collection1);

            reloadPacks(collection2, server).whenCompleteAsync((unused, throwable) -> {
                RELOADING.set(false);
                if (throwable != null) {
                    LOGGER.warn("Failed to execute reload", throwable);
                    Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
                    living.sendSystemMessage(Component.literal("重载失败：" + cause.getMessage()).withStyle(ChatFormatting.RED));
                    return;
                }
                RecipeManager afterManager = server.getRecipeManager();
                int totalAfter = afterManager.getRecipes().size();
                Map<ResourceLocation, Integer> perTypeAfter = snapshotPerType(afterManager);
                List<String> diffs = new ArrayList<>();
                for (Map.Entry<ResourceLocation, Integer> entry : perTypeBefore.entrySet()) {
                    int before = entry.getValue();
                    int after = perTypeAfter.getOrDefault(entry.getKey(), 0);
                    if (before != after) {
                        diffs.add("  - " + entry.getKey() + ": " + before + " -> " + after);
                    }
                }
                for (Map.Entry<ResourceLocation, Integer> entry : perTypeAfter.entrySet()) {
                    if (!perTypeBefore.containsKey(entry.getKey()) && entry.getValue() != 0) {
                        diffs.add("  - " + entry.getKey() + ": 0 -> " + entry.getValue());
                    }
                }
                if (totalAfter != totalBefore || !diffs.isEmpty()) {
                    living.sendSystemMessage(Component.literal("重载前后配方数量不一致：" + totalBefore + " -> " + totalAfter + " 掉配方/变动了！").withStyle(ChatFormatting.RED));
                    for (String diff : diffs) {
                        living.sendSystemMessage(Component.literal(diff).withStyle(ChatFormatting.YELLOW));
                    }
                } else {
                    living.sendSystemMessage(Component.literal("重载前后配方数量一致：" + totalBefore + " | " + totalAfter).withStyle(ChatFormatting.GREEN));
                }
            }, server);
        }

        return stack;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Map<ResourceLocation, Integer> snapshotPerType(RecipeManager manager) {
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<>();
        for (Map.Entry<ResourceKey<RecipeType<?>>, RecipeType<?>> entry : ForgeRegistries.RECIPE_TYPES.getEntries()) {
            counts.put(entry.getKey().location(), manager.getAllRecipesFor((RecipeType) entry.getValue()).size());
        }
        return counts;
    }

    public static CompletableFuture<Void> reloadPacks(Collection<String> packs, MinecraftServer server) {
        return server.reloadResources(packs);
    }

    public static Collection<String> discoverNewPacks(PackRepository repository, WorldData data, Collection<String> collection) {
        repository.reload();
        Collection<String> selected = Lists.newArrayList(collection);
        Collection<String> disabled = data.getDataPackConfig().getDisabled();
        for (String available : repository.getAvailableIds()) {
            if (!disabled.contains(available) && !selected.contains(available)) {
                selected.add(available);
            }
        }
        return selected;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 1;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }
}
