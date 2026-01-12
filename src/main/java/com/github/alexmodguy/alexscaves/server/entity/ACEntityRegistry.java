package com.github.alexmodguy.alexscaves.server.entity;

import net.minecraft.core.registries.Registries;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.*;
import com.github.alexmodguy.alexscaves.server.entity.living.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber(modid = AlexsCaves.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ACEntityRegistry {


    public static final DeferredRegister<EntityType<?>> DEF_REG = DeferredRegister.create(Registries.ENTITY_TYPE, AlexsCaves.MODID);
    // In 1.21, custom MobCategories are not easily extensible - use existing categories
    // CAVE_CREATURE -> CREATURE, DEEP_SEA_CREATURE -> WATER_CREATURE
    public static final MobCategory CAVE_CREATURE = MobCategory.CREATURE;
    public static final MobCategory DEEP_SEA_CREATURE = MobCategory.WATER_CREATURE;

    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<AlexsCavesBoatEntity>> BOAT = (DeferredHolder) DEF_REG.register("boat", () -> EntityType.Builder.<AlexsCavesBoatEntity>of(AlexsCavesBoatEntity::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("ac_boat"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<AlexsCavesChestBoatEntity>> CHEST_BOAT = (DeferredHolder) DEF_REG.register("chest_boat", () -> EntityType.Builder.<AlexsCavesChestBoatEntity>of(AlexsCavesChestBoatEntity::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("ac_chest_boat"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<MovingMetalBlockEntity>> MOVING_METAL_BLOCK = (DeferredHolder) DEF_REG.register("moving_metal_block", () -> EntityType.Builder.of(MovingMetalBlockEntity::new, MobCategory.MISC).sized(0.99F, 0.99F).updateInterval(10).clientTrackingRange(20).build("moving_metal_block"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<TeletorEntity>> TELETOR = (DeferredHolder) DEF_REG.register("teletor", () -> EntityType.Builder.of(TeletorEntity::new, MobCategory.MONSTER).sized(0.99F, 1.99F).build("teletor"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<MagneticWeaponEntity>> MAGNETIC_WEAPON = (DeferredHolder) DEF_REG.register("magnetic_weapon", () -> EntityType.Builder.of(MagneticWeaponEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(20).build("magnetic_weapon"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<MagnetronEntity>> MAGNETRON = (DeferredHolder) DEF_REG.register("magnetron", () -> EntityType.Builder.of(MagnetronEntity::new, MobCategory.MONSTER).sized(0.8F, 2.0F).build("magnetron"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<BoundroidEntity>> BOUNDROID = (DeferredHolder) DEF_REG.register("boundroid", () -> EntityType.Builder.of(BoundroidEntity::new, MobCategory.MONSTER).sized(1.4F, 0.75F).build("boundroid"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<BoundroidWinchEntity>> BOUNDROID_WINCH = (DeferredHolder) DEF_REG.register("boundroid_winch", () -> EntityType.Builder.of(BoundroidWinchEntity::new, MobCategory.MONSTER).sized(0.8F, 1.4F).build("boundroid_winch"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<FerrouslimeEntity>> FERROUSLIME = (DeferredHolder) DEF_REG.register("ferrouslime", () -> EntityType.Builder.of(FerrouslimeEntity::new, MobCategory.MONSTER).sized(0.85F, 0.85F).build("ferrouslime"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<NotorEntity>> NOTOR = (DeferredHolder) DEF_REG.register("notor", () -> EntityType.Builder.of(NotorEntity::new, MobCategory.AMBIENT).sized(0.5F, 0.65F).build("notor"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<QuarrySmasherEntity>> QUARRY_SMASHER = (DeferredHolder) DEF_REG.register("quarry_smasher", () -> EntityType.Builder.of(QuarrySmasherEntity::new, MobCategory.MISC).sized(0.9F, 1.2F).updateInterval(10).clientTrackingRange(20).build("quarry_smasher"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SeekingArrowEntity>> SEEKING_ARROW = (DeferredHolder) DEF_REG.register("seeking_arrow", () -> EntityType.Builder.<SeekingArrowEntity>of(SeekingArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("seeking_arrow"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SubterranodonEntity>> SUBTERRANODON = (DeferredHolder) DEF_REG.register("subterranodon", () -> EntityType.Builder.of(SubterranodonEntity::new, CAVE_CREATURE).sized(1.75F, 1.2F).clientTrackingRange(12).build("subterranodon"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<VallumraptorEntity>> VALLUMRAPTOR = (DeferredHolder) DEF_REG.register("vallumraptor", () -> EntityType.Builder.of(VallumraptorEntity::new, CAVE_CREATURE).sized(0.8F, 1.5F).clientTrackingRange(8).build("vallumraptor"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GrottoceratopsEntity>> GROTTOCERATOPS = (DeferredHolder) DEF_REG.register("grottoceratops", () -> EntityType.Builder.of(GrottoceratopsEntity::new, CAVE_CREATURE).sized(2.3F, 2.5F).clientTrackingRange(8).build("grottoceratops"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<TrilocarisEntity>> TRILOCARIS = (DeferredHolder) DEF_REG.register("trilocaris", () -> EntityType.Builder.of(TrilocarisEntity::new, MobCategory.WATER_AMBIENT).sized(0.9F, 0.4F).build("trilocaris"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<TremorsaurusEntity>> TREMORSAURUS = (DeferredHolder) DEF_REG.register("tremorsaurus", () -> EntityType.Builder.of(TremorsaurusEntity::new, CAVE_CREATURE).sized(2.5F, 3.85F).clientTrackingRange(8).build("tremorsaurus"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<RelicheirusEntity>> RELICHEIRUS = (DeferredHolder) DEF_REG.register("relicheirus", () -> EntityType.Builder.of(RelicheirusEntity::new, CAVE_CREATURE).sized(2.65F, 5.9F).clientTrackingRange(9).build("relicheirus"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<LuxtructosaurusEntity>> LUXTRUCTOSAURUS = (DeferredHolder) DEF_REG.register("luxtructosaurus", () -> EntityType.Builder.of(LuxtructosaurusEntity::new, MobCategory.MONSTER).sized(6.0F, 8.5F).clientTrackingRange(12).fireImmune().build("luxtructosaurus"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<TephraEntity>> TEPHRA = (DeferredHolder) DEF_REG.register("tephra", () -> EntityType.Builder.of(TephraEntity::new, MobCategory.MISC).sized(0.6F, 0.6F).fireImmune().build("tephra"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<AtlatitanEntity>> ATLATITAN = (DeferredHolder) DEF_REG.register("atlatitan", () -> EntityType.Builder.of(AtlatitanEntity::new, CAVE_CREATURE).sized(5.0F, 8.0F).clientTrackingRange(11).build("atlatitan"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<FallingTreeBlockEntity>> FALLING_TREE_BLOCK = (DeferredHolder) DEF_REG.register("falling_tree_block", () -> EntityType.Builder.of(FallingTreeBlockEntity::new, MobCategory.MISC).sized(0.99F, 0.99F).updateInterval(10).clientTrackingRange(20).build("falling_tree_block"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CrushedBlockEntity>> CRUSHED_BLOCK = (DeferredHolder) DEF_REG.register("crushed_block", () -> EntityType.Builder.of(CrushedBlockEntity::new, MobCategory.MISC).sized(0.99F, 0.99F).updateInterval(10).clientTrackingRange(20).build("crushed_block"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<LimestoneSpearEntity>> LIMESTONE_SPEAR = (DeferredHolder) DEF_REG.register("limestone_spear", () -> EntityType.Builder.<LimestoneSpearEntity>of(LimestoneSpearEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("limestone_spear"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<ExtinctionSpearEntity>> EXTINCTION_SPEAR = (DeferredHolder) DEF_REG.register("extinction_spear", () -> EntityType.Builder.<ExtinctionSpearEntity>of(ExtinctionSpearEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune().build("extinction_spear"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DinosaurSpiritEntity>> DINOSAUR_SPIRIT = (DeferredHolder) DEF_REG.register("dinosaur_spirit", () -> EntityType.Builder.of(DinosaurSpiritEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).fireImmune().build("dinosaur_spirit"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<NuclearExplosionEntity>> NUCLEAR_EXPLOSION = (DeferredHolder) DEF_REG.register("nuclear_explosion", () -> EntityType.Builder.of(NuclearExplosionEntity::new, MobCategory.MISC).sized(0.99F, 0.99F).updateInterval(10).clientTrackingRange(20).build("nuclear_explosion"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<NuclearBombEntity>> NUCLEAR_BOMB = (DeferredHolder) DEF_REG.register("nuclear_bomb", () -> EntityType.Builder.of(NuclearBombEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).updateInterval(10).clientTrackingRange(20).build("nuclear_bomb"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<NucleeperEntity>> NUCLEEPER = (DeferredHolder) DEF_REG.register("nucleeper", () -> EntityType.Builder.of(NucleeperEntity::new, MobCategory.MONSTER).sized(0.98F, 3.95F).build("nucleeper"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<RadgillEntity>> RADGILL = (DeferredHolder) DEF_REG.register("radgill", () -> EntityType.Builder.of(RadgillEntity::new, MobCategory.WATER_AMBIENT).sized(0.9F, 0.6F).build("radgill"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<BrainiacEntity>> BRAINIAC = (DeferredHolder) DEF_REG.register("brainiac", () -> EntityType.Builder.of(BrainiacEntity::new, MobCategory.MONSTER).sized(1.3F, 2.5F).build("brainiac"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownWasteDrumEntity>> THROWN_WASTE_DRUM = (DeferredHolder) DEF_REG.register("thrown_waste_drum", () -> EntityType.Builder.of(ThrownWasteDrumEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).updateInterval(10).clientTrackingRange(20).build("thrown_waste_drum"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GammaroachEntity>> GAMMAROACH = (DeferredHolder) DEF_REG.register("gammaroach", () -> EntityType.Builder.of(GammaroachEntity::new, MobCategory.AMBIENT).sized(1.25F, 0.9F).build("gammaroach"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<RaycatEntity>> RAYCAT = (DeferredHolder) DEF_REG.register("raycat", () -> EntityType.Builder.of(RaycatEntity::new, CAVE_CREATURE).sized(0.85F, 0.6F).build("raycat"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CinderBrickEntity>> CINDER_BRICK = (DeferredHolder) DEF_REG.register("cinder_brick", () -> EntityType.Builder.of(CinderBrickEntity::new, MobCategory.MISC).sized(0.4F, 0.4F).build("cinder_brick"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<TremorzillaEntity>> TREMORZILLA = (DeferredHolder) DEF_REG.register("tremorzilla", () -> EntityType.Builder.of(TremorzillaEntity::new, CAVE_CREATURE).sized(4.5F, 11F).clientTrackingRange(11).fireImmune().build("tremorzilla"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<LanternfishEntity>> LANTERNFISH = (DeferredHolder) DEF_REG.register("lanternfish", () -> EntityType.Builder.of(LanternfishEntity::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.4F).build("lanternfish"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SeaPigEntity>> SEA_PIG = (DeferredHolder) DEF_REG.register("sea_pig", () -> EntityType.Builder.of(SeaPigEntity::new, DEEP_SEA_CREATURE).sized(0.5F, 0.65F).build("sea_pig"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SubmarineEntity>> SUBMARINE = (DeferredHolder) DEF_REG.register("submarine", () -> EntityType.Builder.of(SubmarineEntity::new, MobCategory.MISC).sized(3.5F, 3.3F).updateInterval(10).clientTrackingRange(20).build("submarine"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<HullbreakerEntity>> HULLBREAKER = (DeferredHolder) DEF_REG.register("hullbreaker", () -> EntityType.Builder.of(HullbreakerEntity::new, MobCategory.UNDERGROUND_WATER_CREATURE).sized(4.65F, 4.5F).clientTrackingRange(20).build("hullbreaker"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GossamerWormEntity>> GOSSAMER_WORM = (DeferredHolder) DEF_REG.register("gossamer_worm", () -> EntityType.Builder.of(GossamerWormEntity::new, DEEP_SEA_CREATURE).sized(1.15F, 0.5F).build("gossamer_worm"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<TripodfishEntity>> TRIPODFISH = (DeferredHolder) DEF_REG.register("tripodfish", () -> EntityType.Builder.of(TripodfishEntity::new, DEEP_SEA_CREATURE).sized(0.95F, 0.5F).build("tripodfish"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DeepOneEntity>> DEEP_ONE = (DeferredHolder) DEF_REG.register("deep_one", () -> EntityType.Builder.of(DeepOneEntity::new, MobCategory.MONSTER).sized(0.9F, 2.2F).clientTrackingRange(12).build("deep_one"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<InkBombEntity>> INK_BOMB = (DeferredHolder) DEF_REG.register("ink_bomb", () -> EntityType.Builder.of(InkBombEntity::new, MobCategory.MISC).sized(0.6F, 0.6F).build("ink_bomb"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DeepOneKnightEntity>> DEEP_ONE_KNIGHT = (DeferredHolder) DEF_REG.register("deep_one_knight", () -> EntityType.Builder.of(DeepOneKnightEntity::new, MobCategory.MONSTER).sized(1.15F, 2.5F).clientTrackingRange(12).build("deep_one_knight"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DeepOneMageEntity>> DEEP_ONE_MAGE = (DeferredHolder) DEF_REG.register("deep_one_mage", () -> EntityType.Builder.of(DeepOneMageEntity::new, MobCategory.MONSTER).sized(1.35F, 2.5F).clientTrackingRange(12).build("deep_one_mage"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<WaterBoltEntity>> WATER_BOLT = (DeferredHolder) DEF_REG.register("water_bolt", () -> EntityType.Builder.of(WaterBoltEntity::new, MobCategory.MISC).sized(0.6F, 0.6F).build("water_bolt"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<WaveEntity>> WAVE = (DeferredHolder) DEF_REG.register("wave", () -> EntityType.Builder.of(WaveEntity::new, MobCategory.MISC).sized(0.9F, 0.9F).build("wave"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<MineGuardianEntity>> MINE_GUARDIAN = (DeferredHolder) DEF_REG.register("mine_guardian", () -> EntityType.Builder.of(MineGuardianEntity::new, MobCategory.MONSTER).sized(1.3F, 1.3F).build("mine_guardian"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<MineGuardianAnchorEntity>> MINE_GUARDIAN_ANCHOR = (DeferredHolder) DEF_REG.register("mine_guardian_anchor", () -> EntityType.Builder.of(MineGuardianAnchorEntity::new, MobCategory.MISC).sized(0.6F, 1.35F).build("mine_guardian_anchor"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DepthChargeEntity>> DEPTH_CHARGE = (DeferredHolder) DEF_REG.register("depth_charge", () -> EntityType.Builder.of(DepthChargeEntity::new, MobCategory.MISC).sized(0.7F, 0.7F).build("depth_charge"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<FloaterEntity>> FLOATER = (DeferredHolder) DEF_REG.register("floater", () -> EntityType.Builder.of(FloaterEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).updateInterval(10).clientTrackingRange(20).build("floater"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GuanoEntity>> GUANO = (DeferredHolder) DEF_REG.register("guano", () -> EntityType.Builder.of(GuanoEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("guano"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<FallingGuanoEntity>> FALLING_GUANO = (DeferredHolder) DEF_REG.register("falling_guano", () -> EntityType.Builder.of(FallingGuanoEntity::new, MobCategory.MISC).sized(0.8F, 0.9F).updateInterval(10).clientTrackingRange(20).build("falling_guano"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GloomothEntity>> GLOOMOTH = (DeferredHolder) DEF_REG.register("gloomoth", () -> EntityType.Builder.of(GloomothEntity::new, MobCategory.AMBIENT).sized(0.99F, 0.99F).clientTrackingRange(12).build("gloomoth"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<UnderzealotEntity>> UNDERZEALOT = (DeferredHolder) DEF_REG.register("underzealot", () -> EntityType.Builder.of(UnderzealotEntity::new, MobCategory.MONSTER).sized(0.8F, 1.2F).build("underzealot"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<WatcherEntity>> WATCHER = (DeferredHolder) DEF_REG.register("watcher", () -> EntityType.Builder.of(WatcherEntity::new, MobCategory.MONSTER).sized(0.9F, 1.9F).build("watcher"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CorrodentEntity>> CORRODENT = (DeferredHolder) DEF_REG.register("corrodent", () -> EntityType.Builder.of(CorrodentEntity::new, MobCategory.MONSTER).sized(0.9F, 0.9F).build("corrodent"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<VesperEntity>> VESPER = (DeferredHolder) DEF_REG.register("vesper", () -> EntityType.Builder.of(VesperEntity::new, MobCategory.MONSTER).sized(1.2F, 1.65F).clientTrackingRange(12).build("vesper"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<ForsakenEntity>> FORSAKEN = (DeferredHolder) DEF_REG.register("forsaken", () -> EntityType.Builder.of(ForsakenEntity::new, MobCategory.MONSTER).sized(3F, 3.5F).clientTrackingRange(12).build("forsaken"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<BeholderEyeEntity>> BEHOLDER_EYE = (DeferredHolder) DEF_REG.register("beholder_eye", () -> EntityType.Builder.of(BeholderEyeEntity::new, MobCategory.MISC).sized(0.3F, 0.3F).build("beholder_eye"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DesolateDaggerEntity>> DESOLATE_DAGGER = (DeferredHolder) DEF_REG.register("desolate_dagger", () -> EntityType.Builder.of(DesolateDaggerEntity::new, MobCategory.MISC).sized(0.6F, 0.6F).build("desolate_dagger"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<BurrowingArrowEntity>> BURROWING_ARROW = (DeferredHolder) DEF_REG.register("burrowing_arrow", () -> EntityType.Builder.<BurrowingArrowEntity>of(BurrowingArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("burrowing_arrow"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<DarkArrowEntity>> DARK_ARROW = (DeferredHolder) DEF_REG.register("dark_arrow", () -> EntityType.Builder.of(DarkArrowEntity::new, MobCategory.MISC).sized(1.1F, 0.5F).build("dark_arrow"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SweetishFishEntity>> SWEETISH_FISH = (DeferredHolder) DEF_REG.register("sweetish_fish", () -> EntityType.Builder.of(SweetishFishEntity::new, MobCategory.WATER_AMBIENT).sized(0.7F, 0.45F).build("sweetish_fish"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CaniacEntity>> CANIAC = (DeferredHolder) DEF_REG.register("caniac", () -> EntityType.Builder.of(CaniacEntity::new, MobCategory.MONSTER).sized(0.9F, 2.3F).clientTrackingRange(12).build("caniac"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GumbeeperEntity>> GUMBEEPER = (DeferredHolder) DEF_REG.register("gumbeeper", () -> EntityType.Builder.of(GumbeeperEntity::new, MobCategory.MONSTER).sized(0.8F, 1.6F).build("gumbeeper"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GumballEntity>> GUMBALL = (DeferredHolder) DEF_REG.register("gumball", () -> EntityType.Builder.of(GumballEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).build("gumball"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CandicornEntity>> CANDICORN = (DeferredHolder) DEF_REG.register("candicorn", () -> EntityType.Builder.of(CandicornEntity::new, CAVE_CREATURE).sized(1.7F, 2.25F).build("candicorn"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GumWormEntity>> GUM_WORM = (DeferredHolder) DEF_REG.register("gum_worm", () -> EntityType.Builder.of(GumWormEntity::new, MobCategory.MONSTER).sized(3.5F, 2.7F).clientTrackingRange(14).fireImmune().build("gum_worm"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GumWormSegmentEntity>> GUM_WORM_SEGMENT = (DeferredHolder) DEF_REG.register("gum_worm_segment", () -> EntityType.Builder.of(GumWormSegmentEntity::new, MobCategory.MISC).sized(2.0F, 2.0F).clientTrackingRange(14).fireImmune().build("gum_worm_segment"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CaramelCubeEntity>> CARAMEL_CUBE = (DeferredHolder) DEF_REG.register("caramel_cube", () -> EntityType.Builder.of(CaramelCubeEntity::new, MobCategory.MONSTER).sized(0.8F, 0.8F).build("caramel_cube"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<MeltedCaramelEntity>> MELTED_CARAMEL = (DeferredHolder) DEF_REG.register("melted_caramel", () -> EntityType.Builder.of(MeltedCaramelEntity::new, MobCategory.MISC).sized(0.99F, 0.1F).build("melted_caramel"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GummyBearEntity>> GUMMY_BEAR = (DeferredHolder) DEF_REG.register("gummy_bear", () -> EntityType.Builder.of(GummyBearEntity::new, CAVE_CREATURE).sized(1.45F, 1.2F).build("gummy_bear"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<LicowitchEntity>> LICOWITCH = (DeferredHolder) DEF_REG.register("licowitch", () -> EntityType.Builder.of(LicowitchEntity::new, MobCategory.MONSTER).sized(0.8F, 1.9F).build("licowitch"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SpinningPeppermintEntity>> SPINNING_PEPPERMINT = (DeferredHolder) DEF_REG.register("spinning_peppermint", () -> EntityType.Builder.of(SpinningPeppermintEntity::new, MobCategory.MISC).sized(0.8F, 0.4F).build("spinning_peppermint"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SugarStaffHexEntity>> SUGAR_STAFF_HEX = (DeferredHolder) DEF_REG.register("sugar_staff_hex", () -> EntityType.Builder.of(SugarStaffHexEntity::new, MobCategory.MISC).sized(4.0F, 0.25F).build("sugar_staff_hex"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<GingerbreadManEntity>> GINGERBREAD_MAN = (DeferredHolder) DEF_REG.register("gingerbread_man", () -> EntityType.Builder.of(GingerbreadManEntity::new, MobCategory.MONSTER).sized(0.5F, 0.9F).build("gingerbread_man"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownIceCreamScoopEntity>> THROWN_ICE_CREAM_SCOOP = (DeferredHolder) DEF_REG.register("thrown_ice_cream_scoop", () -> EntityType.Builder.of(ThrownIceCreamScoopEntity::new, MobCategory.MISC).sized(0.4F, 0.4F).build("thrown_ice_cream_scoop"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<FallingFrostmintEntity>> FALLING_FROSTMINT = (DeferredHolder) DEF_REG.register("falling_frostmint", () -> EntityType.Builder.of(FallingFrostmintEntity::new, MobCategory.MISC).sized(0.8F, 0.9F).updateInterval(10).clientTrackingRange(20).build("falling_frostmint"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<CandyCaneHookEntity>> CANDY_CANE_HOOK = (DeferredHolder) DEF_REG.register("candy_cane_hook", () -> EntityType.Builder.of(CandyCaneHookEntity::new, MobCategory.MISC).sized(0.6F, 0.6F).updateInterval(10).clientTrackingRange(20).build("candy_cane_hook"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<SodaBottleRocketEntity>> SODA_BOTTLE_ROCKET = (DeferredHolder) DEF_REG.register("soda_bottle_rocket", () -> EntityType.Builder.of(SodaBottleRocketEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("soda_bottle_rocket"));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<EntityType<?>, EntityType<FrostmintSpearEntity>> FROSTMINT_SPEAR = (DeferredHolder) DEF_REG.register("frostmint_spear", () -> EntityType.Builder.<FrostmintSpearEntity>of(FrostmintSpearEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("frostmint_spear"));

    @SubscribeEvent
    public static void initializeAttributes(EntityAttributeCreationEvent event) {
        event.put(TELETOR.get(), TeletorEntity.createAttributes().build());
        event.put(MAGNETRON.get(), MagnetronEntity.createAttributes().build());
        event.put(BOUNDROID.get(), BoundroidEntity.createAttributes().build());
        event.put(BOUNDROID_WINCH.get(), BoundroidEntity.createAttributes().build());
        event.put(FERROUSLIME.get(), FerrouslimeEntity.createAttributes().build());
        event.put(NOTOR.get(), NotorEntity.createAttributes().build());
        event.put(SUBTERRANODON.get(), SubterranodonEntity.createAttributes().build());
        event.put(VALLUMRAPTOR.get(), VallumraptorEntity.createAttributes().build());
        event.put(GROTTOCERATOPS.get(), GrottoceratopsEntity.createAttributes().build());
        event.put(TRILOCARIS.get(), TrilocarisEntity.createAttributes().build());
        event.put(TREMORSAURUS.get(), TremorsaurusEntity.createAttributes().build());
        event.put(RELICHEIRUS.get(), RelicheirusEntity.createAttributes().build());
        event.put(LUXTRUCTOSAURUS.get(), LuxtructosaurusEntity.createAttributes().build());
        event.put(ATLATITAN.get(), AtlatitanEntity.createAttributes().build());
        event.put(NUCLEEPER.get(), NucleeperEntity.createAttributes().build());
        event.put(RADGILL.get(), RadgillEntity.createAttributes().build());
        event.put(BRAINIAC.get(), BrainiacEntity.createAttributes().build());
        event.put(GAMMAROACH.get(), GammaroachEntity.createAttributes().build());
        event.put(RAYCAT.get(), RaycatEntity.createAttributes().build());
        event.put(TREMORZILLA.get(), TremorzillaEntity.createAttributes().build());
        event.put(LANTERNFISH.get(), LanternfishEntity.createAttributes().build());
        event.put(SEA_PIG.get(), SeaPigEntity.createAttributes().build());
        event.put(HULLBREAKER.get(), HullbreakerEntity.createAttributes().build());
        event.put(GOSSAMER_WORM.get(), GossamerWormEntity.createAttributes().build());
        event.put(TRIPODFISH.get(), TripodfishEntity.createAttributes().build());
        event.put(DEEP_ONE.get(), DeepOneEntity.createAttributes().build());
        event.put(DEEP_ONE_KNIGHT.get(), DeepOneKnightEntity.createAttributes().build());
        event.put(DEEP_ONE_MAGE.get(), DeepOneMageEntity.createAttributes().build());
        event.put(MINE_GUARDIAN.get(), MineGuardianEntity.createAttributes().build());
        event.put(GLOOMOTH.get(), GloomothEntity.createAttributes().build());
        event.put(UNDERZEALOT.get(), UnderzealotEntity.createAttributes().build());
        event.put(WATCHER.get(), WatcherEntity.createAttributes().build());
        event.put(CORRODENT.get(), CorrodentEntity.createAttributes().build());
        event.put(VESPER.get(), VesperEntity.createAttributes().build());
        event.put(FORSAKEN.get(), ForsakenEntity.createAttributes().build());
        event.put(SWEETISH_FISH.get(), SweetishFishEntity.createAttributes().build());
        event.put(CANIAC.get(), CaniacEntity.createAttributes().build());
        event.put(GUMBEEPER.get(), GumbeeperEntity.createAttributes().build());
        event.put(CANDICORN.get(), CandicornEntity.createAttributes().build());
        event.put(GUM_WORM.get(), GumWormEntity.createAttributes().build());
        event.put(CARAMEL_CUBE.get(), CaramelCubeEntity.createAttributes().build());
        event.put(GUMMY_BEAR.get(), GummyBearEntity.createAttributes().build());
        event.put(LICOWITCH.get(), LicowitchEntity.createAttributes().build());
        event.put(GINGERBREAD_MAN.get(), GingerbreadManEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        // Custom spawn placement types for acid and soda fluids
        SpawnPlacementType inAcid = (levelReader, blockPos, entityType) -> !levelReader.getFluidState(blockPos).isEmpty() && levelReader.getFluidState(blockPos).getFluidType() == ACFluidRegistry.ACID_FLUID_TYPE.get();
        SpawnPlacementType inSoda = (levelReader, blockPos, entityType) -> !levelReader.getFluidState(blockPos).isEmpty() && levelReader.getFluidState(blockPos).getFluidType() == ACFluidRegistry.PURPLE_SODA_FLUID_TYPE.get();
        event.register(TELETOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TeletorEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(MAGNETRON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MagnetronEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(BOUNDROID.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BoundroidEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(FERROUSLIME.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, FerrouslimeEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(NOTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, NotorEntity::checkNotorSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(SUBTERRANODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SubterranodonEntity::checkSubterranodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(VALLUMRAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VallumraptorEntity::checkPrehistoricSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GROTTOCERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GrottoceratopsEntity::checkPrehistoricSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(TRILOCARIS.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TrilocarisEntity::checkTrilocarisSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(TREMORSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TremorsaurusEntity::checkPrehistoricSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(RELICHEIRUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RelicheirusEntity::checkPrehistoricSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(LUXTRUCTOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LuxtructosaurusEntity::checkPrehistoricSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ATLATITAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AtlatitanEntity::checkPrehistoricPostBossSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(NUCLEEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, NucleeperEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(RADGILL.get(), inAcid, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RadgillEntity::checkRadgillSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(BRAINIAC.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BrainiacEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GAMMAROACH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GammaroachEntity::checkGammaroachSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(RAYCAT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RaycatEntity::checkRaycatSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(LANTERNFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LanternfishEntity::checkLanternfishSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(SEA_PIG.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SeaPigEntity::checkSeaPigSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(HULLBREAKER.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HullbreakerEntity::checkHullbreakerSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GOSSAMER_WORM.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GossamerWormEntity::checkGossamerWormSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(TRIPODFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TripodfishEntity::checkTripodfishSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(DEEP_ONE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DeepOneBaseEntity::checkDeepOneSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(DEEP_ONE_KNIGHT.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DeepOneBaseEntity::checkDeepOneSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(DEEP_ONE_MAGE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DeepOneBaseEntity::checkDeepOneSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(MINE_GUARDIAN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MineGuardianEntity::checkMineGuardianSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GLOOMOTH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GloomothEntity::checkGloomothSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(UNDERZEALOT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, UnderzealotEntity::checkUnderzealotSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(WATCHER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WatcherEntity::checkWatcherSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(CORRODENT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CorrodentEntity::checkCorrodentSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(VESPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VesperEntity::checkVesperSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(FORSAKEN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ForsakenEntity::checkForsakenSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(SWEETISH_FISH.get(), inSoda, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SweetishFishEntity::checkSweetishFishSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(CANIAC.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CaniacEntity::checkCaniacSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GUMBEEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GumbeeperEntity::checkGumbeeperSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(CANDICORN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CandicornEntity::checkCandicornSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GUM_WORM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GumWormEntity::checkGumWormSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(CARAMEL_CUBE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CaramelCubeEntity::checkCaramelCubeSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GUMMY_BEAR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GummyBearEntity::checkGummyBearSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(LICOWITCH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LicowitchEntity::checkLicowitchSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(GINGERBREAD_MAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GingerbreadManEntity::checkGingerbreadManSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
    }
}
