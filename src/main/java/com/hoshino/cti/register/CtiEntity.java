package com.hoshino.cti.register;

import com.hoshino.cti.Entity.Projectiles.*;
import com.hoshino.cti.Entity.vehicles.rocketTier5;
import com.hoshino.cti.integration.botania.entity.ThunderBurstEntity;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.deferred.EntityTypeDeferredRegister;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import vazkii.botania.common.entity.ManaBurstEntity;

public class CtiEntity {
    public static final DeferredRegister<EntityType<?>> ENTITY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "cti");
    public static final EntityTypeDeferredRegister ENTITIES = new EntityTypeDeferredRegister("cti");

    public static final ResourcefulRegistry<EntityType<?>> ENTITY_TYPES = ResourcefulRegistries.create(Registry.ENTITY_TYPE, "cti");
    public static final RegistryEntry<EntityType<rocketTier5>> TIER_5_ROCKET = ENTITY_TYPES.register("tier_5_rocket", () -> EntityType.Builder.<rocketTier5>of(rocketTier5::new, MobCategory.MISC).sized(1.1f, 7.0f).fireImmune().build("cti"));
    public static final RegistryObject<EntityType<FallenStars>> star_blaze = ENTITIES.register("star_blaze", () -> EntityType.Builder.<FallenStars>of((entityType, level) -> new FallenStars(entityType, level, CtiItem.star_blaze.get()), MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new FallenStars(CtiEntity.star_blaze.get(), world, CtiItem.star_blaze.get())).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<FallenStars>> star_ionize = ENTITIES.register("star_ionize", () -> EntityType.Builder.<FallenStars>of((entityType, level) -> new FallenStars(entityType, level, CtiItem.star_ionize.get()), MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new FallenStars(CtiEntity.star_ionize.get(), world, CtiItem.star_ionize.get())).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<FallenStars>> star_frozen = ENTITIES.register("star_frozen", () -> EntityType.Builder.<FallenStars>of((entityType, level) -> new FallenStars(entityType, level, CtiItem.star_frozen.get()), MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new FallenStars(CtiEntity.star_frozen.get(), world, CtiItem.star_frozen.get())).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<FallenStars>> star_pressure = ENTITIES.register("star_pressure", () -> EntityType.Builder.<FallenStars>of((entityType, level) -> new FallenStars(entityType, level, CtiItem.star_pressure.get()), MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new FallenStars(CtiEntity.star_pressure.get(), world, CtiItem.star_pressure.get())).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<TinkerRailgunProjectile>> tinker_railgun = ENTITIES.register("tinker_railgun", () -> EntityType.Builder.<TinkerRailgunProjectile>of((entityType, level) -> new TinkerRailgunProjectile(entityType, level, new ItemStack(TinkerToolParts.toolHandle), TinkerTools.cleaver.get()), MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new TinkerRailgunProjectile(CtiEntity.tinker_railgun.get(), world, new ItemStack(TinkerToolParts.toolHandle), TinkerTools.cleaver.get())).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<MeteorEntity>> meteor_entity = ENTITIES.register("meteor_entity", () -> EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new MeteorEntity(world, spawnEntity.getPosX(), spawnEntity.getPosY(), spawnEntity.getPosZ(), new Vec3(spawnEntity.getVelX(), spawnEntity.getVelY(), spawnEntity.getVelZ()))).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<FriendlyMeteor>> FRIENDLY_METEOR = ENTITIES.register("friendly_meteor", () -> EntityType.Builder.<FriendlyMeteor>of(FriendlyMeteor::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new FriendlyMeteor(CtiEntity.FRIENDLY_METEOR.get(),world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<AethericMeteor>> AETHERIC_METEOR = ENTITIES.register("aetheric_meteor", () -> EntityType.Builder.<AethericMeteor>of(AethericMeteor::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new AethericMeteor(CtiEntity.AETHERIC_METEOR.get(),world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<FieryJavelinProjectile>> FIERY_JAVELIN = ENTITIES.register("fiery_javelin", () -> EntityType.Builder.<FieryJavelinProjectile>of(FieryJavelinProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new FieryJavelinProjectile(CtiEntity.FIERY_JAVELIN.get(),world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<PlasmaWaveSlashProjectile>> PLASMA_WAVE_SLASH = ENTITIES.register("plasma_wave_slash", () -> EntityType.Builder.of(PlasmaWaveSlashProjectile::new, MobCategory.MISC).sized(8F, 1F).setTrackingRange(4).setUpdateInterval(10).setCustomClientFactory((spawnEntity, world) -> new PlasmaWaveSlashProjectile(CtiEntity.PLASMA_WAVE_SLASH.get(), world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<HomingSunStrike>> HOMING_SUNSTRIKE = ENTITIES.register("homing_sunstrike", () -> EntityType.Builder.of(HomingSunStrike::new, MobCategory.MISC).sized(0.1f, 0.1F).setCustomClientFactory((spawnEntity, world) -> new HomingSunStrike(CtiEntity.HOMING_SUNSTRIKE.get(), world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<StarDragonAmmo>> star_dragon_ammo = ENTITY.register(
            "star_dragon_ammo",
            () -> EntityType.Builder.<StarDragonAmmo>of(StarDragonAmmo::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("star_dragon_ammo")
    );
    public static final RegistryObject<EntityType<GelCloudEntity>> GEL_CLOUD = ENTITIES.register("gel_cloud", () -> EntityType.Builder.<GelCloudEntity>of(GelCloudEntity::new, MobCategory.MISC).sized(1, 1).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new GelCloudEntity(world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<VoidArcEntity>> VOID_ARC = ENTITIES.register("void_arc", () -> EntityType.Builder.<VoidArcEntity>of(VoidArcEntity::new, MobCategory.MISC).sized(1, 1).setTrackingRange(4).setUpdateInterval(1).setCustomClientFactory((spawnEntity, world) -> new VoidArcEntity(world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryEntry<EntityType<ManaBurstEntity>> THUNDER_BURST = ENTITY_TYPES.register("thunder_burst",()->
            EntityType.Builder.<ManaBurstEntity>of(ThunderBurstEntity::new, MobCategory.MISC)
                    .sized(3f,3f)
                    .setCustomClientFactory(((spawnEntity, level) -> new ThunderBurstEntity(level)))
                    .setTrackingRange(8)
                    .setShouldReceiveVelocityUpdates(true)
                    .updateInterval(4).build("thunder_burst"));
    public static final RegistryObject<EntityType<FierySlashProjectile>> FIERY_SLASH = ENTITIES.register("fiery_slash", () ->            EntityType.Builder.of(FierySlashProjectile::new, MobCategory.MISC)
                    .sized(8F, 1F)
                    .setTrackingRange(4)
                    .setUpdateInterval(10)
                    .setCustomClientFactory((spawnEntity, world) -> new FierySlashProjectile(CtiEntity.FIERY_SLASH.get(), world))
                    .setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<RadianceFlareEntity>> RADIANCE_FLARE = ENTITIES.register("radiance_flare", () ->
            EntityType.Builder.<RadianceFlareEntity>of(RadianceFlareEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .setTrackingRange(8)
                    .setUpdateInterval(2)
                    .setCustomClientFactory((spawnEntity, world) -> new RadianceFlareEntity(CtiEntity.RADIANCE_FLARE.get(), world))
                    .setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<RubyLaserEntity>> RUBY_LASER = ENTITIES.register("plasma_beam",()->EntityType.Builder.<RubyLaserEntity>of(RubyLaserEntity::new, MobCategory.MISC)
            .sized(0.01f,0.01f)
            .setCustomClientFactory(((spawnEntity, level) -> new RubyLaserEntity(CtiEntity.RUBY_LASER.get(),level)))
            .setTrackingRange(8)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(4));
    public static final RegistryObject<EntityType<MeleeFieryJavelinProjectile>> MELEE_FIERY_JAVELIN = ENTITIES.register("melee_fiery_javelin", () -> EntityType.Builder
            .<MeleeFieryJavelinProjectile>of(MeleeFieryJavelinProjectile::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .setTrackingRange(4)
            .setUpdateInterval(1)
            .setCustomClientFactory((spawnEntity, world) -> new MeleeFieryJavelinProjectile(CtiEntity.MELEE_FIERY_JAVELIN.get(),world))
            .setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<RustedFireballEntity>> RUSTED_FIREBALL = ENTITIES.register("rusted_fire_ball",()->
            EntityType.Builder.<RustedFireballEntity>of(((pEntityType, pLevel) -> new RustedFireballEntity(pLevel)), MobCategory.MISC)
                    .sized(1.5f,1.5f)
                    .setCustomClientFactory(((spawnEntity, level) -> new RustedFireballEntity(level)))
                    .setTrackingRange(8)
                    .setShouldReceiveVelocityUpdates(true)
                    .setUpdateInterval(4));
    public static final RegistryObject<EntityType<FieryCircleSlashEntity>> FIERY_CIRCLE_SLASH = ENTITIES.register("fiery_circle_slash", () ->
            EntityType.Builder.of(FieryCircleSlashEntity::new, MobCategory.MISC)
                    .sized(16F, 1F)
                    .setTrackingRange(4)
                    .setUpdateInterval(10)
                    .setCustomClientFactory((spawnEntity, world) -> new FieryCircleSlashEntity(CtiEntity.FIERY_CIRCLE_SLASH.get(), world))
                    .setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<PlasmaCircleSlashEntity>> PLASMA_CIRCLE_SLASH = ENTITIES.register("plasma_circle_slash", () ->
            EntityType.Builder.<PlasmaCircleSlashEntity>of(PlasmaCircleSlashEntity::new, MobCategory.MISC).sized(3F, 0.1F)
                    .setTrackingRange(4).setUpdateInterval(10).setCustomClientFactory((spawnEntity, world) -> new PlasmaCircleSlashEntity(world)).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<LaserGunLaserEntity>> LASER_GUN_LASER = ENTITIES.register("laser_gun_laser",()->EntityType.Builder.<LaserGunLaserEntity>of(LaserGunLaserEntity::new, MobCategory.MISC)
            .sized(0.01f,0.01f)
            .setCustomClientFactory(((spawnEntity, level) -> new LaserGunLaserEntity(CtiEntity.LASER_GUN_LASER.get(),level)))
            .setTrackingRange(8)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(4));

    public static void register(IEventBus bus){
        ENTITIES.register(bus);
        ENTITY.register(bus);
    }
}
