package com.hoshino.cti.client.event;

import com.github.alexthe666.iceandfire.client.render.entity.RenderDragonFireCharge;
import com.hoshino.cti.Modifier.Contributors.Nkssdtt;
import com.hoshino.cti.Modifier.genre.elemental.fiery.BasicOverHeatModifier;
import com.hoshino.cti.Modifier.genre.elemental.fiery.Exothermic;
import com.hoshino.cti.Modifier.genre.elemental.fiery.ReplacedHeatSword;
import com.hoshino.cti.Screen.AtmosphereCondensatorScreen;
import com.hoshino.cti.Screen.AtmosphereExtractorScreen;
import com.hoshino.cti.Screen.ReactorNeutronCollectorScreen;
import com.hoshino.cti.Screen.menu.CtiMenu;
import com.hoshino.cti.client.CtiKeyBinding;
import com.hoshino.cti.client.CtiParticleType;
import com.hoshino.cti.client.InitPartModel;
import com.hoshino.cti.Cti;
import com.hoshino.cti.client.Screen.ConstrainedDrainScreen;
import com.hoshino.cti.client.Screen.BatchedCasterScreen;
import com.hoshino.cti.client.Screen.ElectrolyserScreen;
import com.hoshino.cti.client.Screen.RefineryScreen;
import com.hoshino.cti.client.Screen.SoulForgeScreen;
import com.hoshino.cti.client.hud.CurseInfoHud;
import com.hoshino.cti.client.hud.EnvironmentalHud;
import com.hoshino.cti.client.hud.FoxExposedOverlay;
import com.hoshino.cti.client.hud.EjianOverlay;
import com.hoshino.cti.client.hud.RadianceHud;
import com.hoshino.cti.client.particle.*;
import com.hoshino.cti.client.particle.ParticleType.StarFallParticleProvider;
import com.hoshino.cti.client.renderer.projectile.FieryCircleSlashRenderer;
import com.hoshino.cti.client.renderer.projectile.PlasmaCircleSlashRenderer;
import com.hoshino.cti.client.renderer.projectile.RadianceBeamRenderer;
import com.hoshino.cti.client.renderer.projectile.StarDragonAmmoRenderer;
import com.hoshino.cti.client.util.RenderUtil;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.NksszsPacket;
import com.hoshino.cti.netwrok.packet.PRadianceOverloadC2S;
import com.hoshino.cti.netwrok.packet.StarHitPacket;
import com.hoshino.cti.register.*;
import com.hoshino.cti.util.Vec3Helper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Matrix4f;
import me.desht.pneumaticcraft.client.ColorHandlers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.smeltery.client.render.CastingBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.FaucetBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.HeatingStructureBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.TankBlockEntityRenderer;
import slimeknights.tconstruct.tools.TinkerModifiers;
import vazkii.botania.client.render.block_entity.SpecialFlowerBlockEntityRenderer;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.hoshino.cti.content.environmentSystem.EnvironmentalHandler;
import com.hoshino.cti.util.EntityUtil;
import com.hoshino.cti.util.method.GetModifierLevel;

import static slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper.TANK_HELPER;


public class ClientEventHandler {
    private static final ResourceLocation PLUS_ICON = Cti.getResource("textures/gui/plus.png");
    private static final ResourceLocation GUI_FIRE_ICON = Cti.getResource("textures/gui/gui_fire.png");

    public static volatile boolean hasBrightnessBoost = false;
    public static boolean hasPhoenixEquip = false;
    public static boolean localPlayerAntiStun = false;

    public static void updateClientRenderFlags() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            resetClientRenderFlags();
            return;
        }
        boolean brightness = false;
        for (var stack : player.getArmorSlots()) {
            if (stack.getItem() instanceof IModifiable && ToolStack.from(stack).getModifierLevel(CtiModifiers.BRIGHTNESS_BOOST.getId()) > 0) {
                brightness = true;
                break;
            }
        }
        hasBrightnessBoost = brightness;
        hasPhoenixEquip = GetModifierLevel.equipHasModifierLevel(player, CtiModifiers.PHOENIX.getId());
        localPlayerAntiStun = EntityUtil.isAntiStun(player);
    }

    public static void resetClientRenderFlags() {
        hasBrightnessBoost = false;
        hasPhoenixEquip = false;
        localPlayerAntiStun = false;
    }

    @Mod.EventBusSubscriber(modid = Cti.MOD_ID,value = Dist.CLIENT,bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Mods {

        @SubscribeEvent
        public static void registerLoader(ModelEvent.RegisterGeometryLoaders event){
            InitPartModel.init(event::register);
        }

        @SubscribeEvent
        public static void registerParticles(RegisterParticleProvidersEvent event) {
            event.register(CtiParticleType.STAR_LINE.get(), StarLineParticle::provider);
            event.register(CtiParticleType.RED_SPARK.get(), RedSparkParticle::provider);
            event.register(CtiParticleType.FIERY_EXPLODE.get(), FieryExplodeParticle::provider);
            event.register(CtiParticleType.FIERY_LINE.get(), FieryJavelinLineParticle::provider);
            event.register(CtiParticleType.ION.get(), IonParticle::provider);
            event.register(CtiParticleType.STARFALL.get(), StarFallParticleProvider::new);
            event.register(CtiParticleType.IONIC_EXPLOSION.get(), IonicExplosionParticle.IonicExplosionParticleProvider::new);
            event.register(CtiParticleType.GEL_EXPLOSION.get(), GelExplosionParticle.Provider::new);
            event.register(CtiParticleType.VOID_ARC.get(), new VoidArcParticle.Provider());
            event.register(CtiParticleType.MANA_STRIKE.get(), ManaStrikeParticle::provider);
            event.register(CtiParticleType.WHITE_SPARK.get(), WhiteSparkParticle::provider);
            event.register(CtiParticleType.NORMAL_SLASH.get(), NormalSlashParticle::provider);
            event.register(CtiParticleType.DRAGON_DISORDER.get(), new DragonDisorderParticle.Provider());
        }
        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                MenuScreens.register(CtiMenu.ATMOSPHERE_EXT_MENU.get(), AtmosphereExtractorScreen::new);
                MenuScreens.register(CtiMenu.ATMOSPHERE_CON_MENU.get(), AtmosphereCondensatorScreen::new);
                MenuScreens.register(CtiMenu.NEUT_COL_MENU.get(), ReactorNeutronCollectorScreen::new);
                MenuScreens.register(CtiMenu.REFINERY_MENU.get(), RefineryScreen::new);
                MenuScreens.register(CtiMenu.SOUL_FORGE_MENU.get(), SoulForgeScreen::new);
                MenuScreens.register(CtiMenu.ELECTROLYSER_MENU.get(), ElectrolyserScreen::new);
                MenuScreens.register(CtiMenu.CONSTRAINED_DRAIN_MENU.get(), ConstrainedDrainScreen::new);
                MenuScreens.register(CtiMenu.BATCHED_CASTER_MENU.get(), BatchedCasterScreen::new);
                CtiEntityRenderer.registerEntityRenderers();
                ItemBlockRenderTypes.setRenderLayer(CtiBlock.SILICATED_GLASS.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(CtiBlock.SOUL_FORGE_GLASS.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(CtiBlock.HEPATIZON_COOLING_UNIT.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(CtiBlock.ZIRCONIUM_COOLING_UNIT.get(), RenderType.cutout());
            });
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(CtiEntity.star_dragon_ammo.get(), StarDragonAmmoRenderer::new);
            event.registerEntityRenderer(CtiEntity.GEL_CLOUD.get(), NoopRenderer::new);
            event.registerEntityRenderer(CtiEntity.VOID_ARC.get(), NoopRenderer::new);
            event.registerEntityRenderer(CtiEntity.RADIANCE_FLARE.get(), RadianceBeamRenderer::new);
            event.registerEntityRenderer(CtiEntity.RUSTED_FIREBALL.get(),pContext -> new RenderDragonFireCharge(pContext,true));
            event.registerEntityRenderer(CtiEntity.FIERY_CIRCLE_SLASH.get(), FieryCircleSlashRenderer::new);
            event.registerEntityRenderer(CtiEntity.PLASMA_CIRCLE_SLASH.get(), PlasmaCircleSlashRenderer::new);

            event.registerBlockEntityRenderer(CtiBlockEntityType.HEPATIZON_BASIN.get(), CastingBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.HEPATIZON_TABLE.get(), CastingBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.HEPATIZON_FAUCET.get(), FaucetBlockEntityRenderer::new);

            event.registerBlockEntityRenderer(CtiBlockEntityType.ZR_ALLOY_TABLE.get(), CastingBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.ZR_ALLOY_BASIN.get(), CastingBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.ZR_ALLOY_FAUCET.get(), FaucetBlockEntityRenderer::new);

            event.registerBlockEntityRenderer(CtiBlockEntityType.ADVANCED_ALLOYER.get(), TankBlockEntityRenderer::new);

            event.registerBlockEntityRenderer(CtiBlockEntityType.REFINERY.get(), HeatingStructureBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.BATCHED_CASTER.get(), HeatingStructureBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.SOUL_FORGE.get(), HeatingStructureBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.ELECTROLYSER_CATHODE.get(), HeatingStructureBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.ELECTROLYSER_ANODE.get(), HeatingStructureBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(CtiBlockEntityType.TANK.get(), TankBlockEntityRenderer::new);

            event.registerBlockEntityRenderer(CtiBlockEntityType.REACTIVE_FLOWER.get(), SpecialFlowerBlockEntityRenderer::new);
        }

        @SubscribeEvent
        public static void registerGuiOverlay(RegisterGuiOverlaysEvent event) {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                event.registerAboveAll("ionize", EnvironmentalHud.ENVIRONMENT_OVERLAY);
                event.registerAboveAll("curse", CurseInfoHud.CurseHUD);
                event.registerAboveAll("exposed", FoxExposedOverlay.EXPOSED_OVERLAY);
                event.registerAboveAll("ejian", EjianOverlay.VIGNETTE_OVERLAY);
                event.registerAboveAll("radiance", RadianceHud.RADIANCE_OVERLAY);
                event.registerAboveAll("overheat",(gui, poseStack, partialTick, screenWidth, screenHeight) -> {
                    var player = SafeClientAccess.getPlayer();
                    if (player!=null){
                        var mainHandItem = player.getMainHandItem();
                        if (mainHandItem.getItem() instanceof IModifiable){
                            ToolStack toolStack = ToolStack.from(mainHandItem);
                            var toolData = toolStack.getPersistentData();
                            if (toolData.contains(BasicOverHeatModifier.KEY_HEAT, Tag.TAG_INT)||player.hasEffect(CtiEffects.OVERHEAT.get())){
                                int heat = toolData.getInt(BasicOverHeatModifier.KEY_HEAT);
                                var ovheatEffect = player.getEffect(CtiEffects.OVERHEAT.get());
                                if (ovheatEffect!=null){
                                    heat = Math.min(100,ovheatEffect.getDuration());
                                }
                                int length = (int) Math.floor(heat*16f/100);
                                int x = screenWidth/2;
                                int y = screenHeight/2;
                                int ARGB = ovheatEffect!=null?0xFFFF6C00:0x80FF6C00;
                                GuiComponent.fill(poseStack,x-8,y+16,x+8,y+15,0x20000000);
                                GuiComponent.fill(poseStack,x-8,y+16,x-8+length,y+15,ARGB);
                            }
                        }
                    }
                });
                event.registerAboveAll("double_edged",(gui, poseStack, partialTick, screenWidth, screenHeight) -> {
                    var player = SafeClientAccess.getPlayer();
                    if (player!=null){
                        var mainHandItem = player.getMainHandItem();
                        if (mainHandItem.getItem() instanceof IModifiable){
                            float strength = player.getAttackStrengthScale(0);
                            if (0.6f <= strength && strength < 0.75f){
                                ToolStack toolStack = ToolStack.from(mainHandItem);
                                if (toolStack.getModifierLevel(CtiModifiers.double_edged.getId())>0){
                                    int j = screenHeight / 2 + 13;
                                    int k = screenWidth / 2 - 1;
                                    RenderSystem.setShader(GameRenderer::getPositionTexShader);
                                    RenderSystem.setShaderTexture(0, PLUS_ICON);
                                    GuiComponent.blit(poseStack,k,j,0,0,3,3,3,3);
                                }
                            }
                        }
                    }
                });
            }
        }

        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(CtiKeyBinding.STAR_HIT);
            event.register(CtiKeyBinding.NKSSZS);
            event.register(CtiKeyBinding.RADIANCE_OVERLOAD);
        }

        @SubscribeEvent
        public static void addSprite(TextureStitchEvent.Pre event){
            event.addSprite(Cti.getResource("slots/slime_can_slot"));
            event.addSprite(Cti.getResource("slots/oxygen_can_slot"));
        }

//        @SubscribeEvent
//        public static void onRenderLivingPost(RenderLivingEvent.Post<LivingEntity, ? extends EntityModel<LivingEntity>> event) {
//            LivingEntity entity = event.getEntity();
//            PoseStack poseStack = event.getPoseStack();
//            MultiBufferSource bufferSource = event.getMultiBufferSource();
//            if (Minecraft.getInstance().player != null && entity instanceof Mob mob) {
//                poseStack.pushPose();
//                float heightOffset = entity.getBbHeight() + 3F;
//                poseStack.translate(0F, heightOffset, 0F);
//                poseStack.mulPose(Vector3f.YP.rotationDegrees(-entity.getYRot()));
//                poseStack.mulPose(Vector3f.XP.rotationDegrees(90F));
//                poseStack.mulPose(Vector3f.YP.rotationDegrees(225F));
//                poseStack.mulPose(Vector3f.XP.rotationDegrees(-90F));
//                poseStack.scale(2.5F, 2.5F, 2.5F);
//                ItemStack ironSword = new ItemStack(Items.IRON_SWORD);
//                Minecraft.getInstance().getItemRenderer().renderStatic(ironSword, ItemTransforms.TransformType.NONE, event.getPackedLight(), OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.getId());
//                poseStack.popPose();
//            }
//        }

        @SubscribeEvent
        public static void addDeco(RegisterItemDecorationsEvent event){
            ForgeRegistries.ITEMS.getValues().stream().filter(item -> item instanceof IModifiable).forEach(item -> {
                event.register(item, (font, stack, xOffset, yOffset, blitOffset) -> {
                    CompoundTag rawTag = stack.getTag();
                    if (rawTag == null || !rawTag.contains(ToolStack.TAG_PERSISTENT_MOD_DATA, Tag.TAG_COMPOUND)) {
                        return false;
                    }
                    CompoundTag persistentTag = rawTag.getCompound(ToolStack.TAG_PERSISTENT_MOD_DATA);
                    if (persistentTag.isEmpty()) {
                        return false;
                    }
                    ToolStack toolStack = ToolStack.from(stack);
                    PoseStack poseStack = null;
                    int capacity = TANK_HELPER.getCapacity(toolStack);
                    if (capacity > 0) {
                        FluidStack fluid = TANK_HELPER.getFluid(toolStack);
                        if (!fluid.isEmpty()) {
                            int height = (int) (fluid.getAmount() * 16f / capacity);
                            if (height > 0) {
                                poseStack = new PoseStack();
                                int z = (int) blitOffset;
                                TextureAtlasSprite sprite = RenderUtil.getFluidStillSprite(fluid);
                                if (stack.isBarVisible()) {
                                    //耐久条占 列2~14、行13~14，流体拆块绕开该区域
                                    int top = 16 - height;
                                    if (top < 13)
                                        blitFluidPart(poseStack, xOffset, yOffset, z, sprite, 0, top, 16, 13 - top, height);
                                    if (top <= 13) {
                                        blitFluidPart(poseStack, xOffset, yOffset, z, sprite, 0, 13, 2, 2, height);
                                        blitFluidPart(poseStack, xOffset, yOffset, z, sprite, 15, 13, 1, 2, height);
                                    }
                                    blitFluidPart(poseStack, xOffset, yOffset, z, sprite, 0, 15, 16, 1, height);
                                } else {
                                    blitFluidPart(poseStack, xOffset, yOffset, z, sprite, 0, 16 - height, 16, height, height);
                                }
                            }
                        }
                    }
                    if (persistentTag.contains(Exothermic.KEY_TICKS.toString(), Tag.TAG_ANY_NUMERIC)
                            && toolStack.getModifierLevel(CtiModifiers.EXOTHERMIC.getId()) > 0) {
                        int heat = toolStack.getPersistentData().getInt(Exothermic.KEY_TICKS);
                        if (heat > 0) {
                            int height = (int) (heat * 16 / 200f);
                            if (height > 0) {
                                if (poseStack == null) {
                                    poseStack = new PoseStack();
                                }
                                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                                RenderSystem.setShaderTexture(0, GUI_FIRE_ICON);
                                GuiComponent.blit(poseStack, xOffset, yOffset + 16 - height, (int) (blitOffset + 300), 0, 16 - height, 16, height, 16, 16);
                            }
                        }
                    }
                    return poseStack != null;
                });
            });
        }

        /**
         * 与 GuiComponent.blit(PoseStack,int,int,int,int,int,TextureAtlasSprite) 的整图映射一致
         * （getU0→getU1 横向、getV0→getV1 纵向压缩到流体柱），仅按子矩形位置对 UV 做线性插值，
         * 用于绕开耐久条区域分块渲染。坐标均为槽位内 16x16 像素坐标。
         */
        private static void blitFluidPart(PoseStack poseStack, int slotX, int slotY, int z,
                                          TextureAtlasSprite sprite, int pxX, int pxY, int w, int h, int fluidHeight) {
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            float u0 = sprite.getU0(), u1 = sprite.getU1();
            float v0 = sprite.getV0(), v1 = sprite.getV1();
            float uA = u0 + (u1 - u0) * pxX / 16f;
            float uB = u0 + (u1 - u0) * (pxX + w) / 16f;
            float vA = v0 + (v1 - v0) * (pxY + fluidHeight - 16) / fluidHeight;
            float vB = v0 + (v1 - v0) * (pxY + h + fluidHeight - 16) / fluidHeight;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder builder = tesselator.getBuilder();
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            Matrix4f matrix = poseStack.last().pose();
            builder.vertex(matrix, slotX + pxX, slotY + pxY, z).uv(uA, vA).endVertex();
            builder.vertex(matrix, slotX + pxX, slotY + pxY + h, z).uv(uA, vB).endVertex();
            builder.vertex(matrix, slotX + pxX + w, slotY + pxY + h, z).uv(uB, vB).endVertex();
            builder.vertex(matrix, slotX + pxX + w, slotY + pxY, z).uv(uB, vA).endVertex();
            BufferUploader.drawWithShader(builder.end());
        }


    }

    @Mod.EventBusSubscriber(modid = Cti.MOD_ID,value = Dist.CLIENT,bus =Mod.EventBusSubscriber.Bus.FORGE)
    public static class Forge {
        @SubscribeEvent
        public static void onStarHitPressed(InputEvent.Key event) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.level.isClientSide() && CtiKeyBinding.STAR_HIT.consumeClick()) {
                var mainHand = player.getMainHandItem();
                if (!(mainHand.getItem() instanceof IModifiable)) return;
                if (ToolStack.from(mainHand).getModifierLevel(CtiModifiers.STAR_DARGON_HIT_STATIC_MODIFIER.getId()) <= 0) return;
                var mob = Vec3Helper.getPointedEntity(player, player.getLevel(), 50, Mob.class, Mob::isAlive, Mob -> false);
                if (mob != null) {
                    CtiPacketHandler.sendToServer(new StarHitPacket(mob.getUUID()));
                }
            }
        }
        @SubscribeEvent
        public static void onNKSSZSPressed(InputEvent.Key event) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.level.isClientSide() && CtiKeyBinding.NKSSZS.consumeClick()) {
                var mainHand = player.getMainHandItem();
                if (!(mainHand.getItem() instanceof IModifiable)) return;
                var view = ToolStack.from(mainHand);
                if (view.getModifierLevel(CtiModifiers.NKSSZS_STATIC_MODIFIER.getId()) <= 0) return;
                var mob = Vec3Helper.getPointedEntity(player, player.getLevel(), 7, Mob.class, Mob::isAlive, Mob -> false);
                if (mob != null) {
                    CtiPacketHandler.sendToServer(new NksszsPacket(mob.getUUID()));
                }
            }
        }
        @SubscribeEvent
        public static void onRadianceOverloadPressed(InputEvent.Key event) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.level.isClientSide() && CtiKeyBinding.RADIANCE_OVERLOAD.consumeClick()) {
                // 只要求主手是可改装的工具，是否有掣光流派词条、掣光值是否已满都交给服务端判定
                if (!(player.getMainHandItem().getItem() instanceof IModifiable)) return;
                CtiPacketHandler.sendToServer(new PRadianceOverloadC2S());
            }
        }
        @SubscribeEvent
        public static void registerBlockColorHandlers(RegisterColorHandlersEvent.Block event){
            for (var block : CtiBlock.BLOCK.getEntries()) {
                if (block.get() instanceof ColorHandlers.ITintableBlock tintable) {
                    event.register(tintable::getTintColor, block.get());
                }
            }
        }
    }
}
