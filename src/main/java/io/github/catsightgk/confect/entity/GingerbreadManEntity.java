package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.util.EmblemHelper;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class GingerbreadManEntity extends Villager {
    public static final int BLACKSMITH = 0;
    public static final int FARMER = 1;
    public static final int CITIZEN = 2;
    public static final int ELDER = 3;
    private static final int MAX_TRADE_USES = 999999;
    private static final EntityDataAccessor<Integer> PROFESSION_VARIANT =
            SynchedEntityData.defineId(GingerbreadManEntity.class, EntityDataSerializers.INT);
    private GingerbreadAvoidPlayerGoal avoidPlayerGoal;

    public GingerbreadManEntity(EntityType<? extends GingerbreadManEntity> type, Level level) {
        super(type, level);
        this.ensureGingerbreadVillagerData();
    }

    protected void registerGoals() {
        this.goalSelector.removeAllGoals(goal -> true);
        this.goalSelector.addGoal(0, (Goal) new FloatGoal((Mob) this));
        this.goalSelector.addGoal(1, (Goal) new TradeWithPlayerGoal((AbstractVillager) this));
        this.goalSelector.addGoal(1, (Goal) new LookAtTradingPlayerGoal((AbstractVillager) this));
        this.avoidPlayerGoal = new GingerbreadAvoidPlayerGoal(this);
        this.goalSelector.addGoal(2, (Goal) this.avoidPlayerGoal);
        this.goalSelector.addGoal(
                6, (Goal) new WaterAvoidingRandomStrollGoal((PathfinderMob) this, 0.25));
        this.goalSelector.addGoal(
                8, (Goal) new LookAtPlayerGoal((Mob) this, Player.class, 3.0f, 1.0f));
        this.goalSelector.addGoal(
                8,
                (Goal) new LookAtPlayerGoal((Mob) this, GingerbreadManEntity.class, 5.0f, 0.02f));
        this.goalSelector.addGoal(9, (Goal) new RandomLookAroundGoal((Mob) this));
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PROFESSION_VARIANT, 2);
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType reason,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        if (this.getGingerProfession() != 3) {
            this.setGingerProfession(this.getRandom().nextInt(3));
        }
        this.ensureGingerbreadVillagerData();
        this.updateTrades();
        return data;
    }

    public int getSkinVariant() {
        return this.getGingerProfession();
    }

    public void setSkinVariant(int variant) {
        this.setGingerProfession(variant);
    }

    public int getGingerProfession() {
        return (Integer) this.entityData.get(PROFESSION_VARIANT);
    }

    public void setGingerProfession(int profession) {
        int clamped = Math.max(0, Math.min(3, profession));
        this.entityData.set(PROFESSION_VARIANT, clamped);
        this.getOffers().clear();
        this.updateTrades();
    }

    public void setVillagerData(VillagerData data) {
        super.setVillagerData(GingerbreadManEntity.gingerbreadVillagerData(data));
    }

    protected void customServerAiStep() {
        this.ensureGingerbreadVillagerData();
        super.customServerAiStep();
        this.ensureGingerbreadVillagerData();
        if (this.avoidPlayerGoal != null && this.avoidPlayerGoal.isActive()) {
            this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            this.avoidPlayerGoal.resumeAfterBrainTick();
        }
    }

    private boolean shouldAvoidPlayer(Player player) {
        return this.getGingerProfession() != 3
                && !this.isTrading()
                && !player.isSpectator()
                && !EmblemHelper.has(player, (Item) CCItems.GINGERBREAD_EMBLEM.get());
    }

    public float getVoicePitch() {
        return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2f + 0.2f;
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isAlive() || this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            this.getNavigation().stop();
            this.setTradingPlayer(null);
            this.ensureGingerbreadVillagerData();
            this.updateTrades();
            if (!this.getOffers().isEmpty()) {
                this.setTradingPlayer(player);
                this.openTradingScreen(player, this.getDisplayName(), 1);
            }
        }
        return InteractionResult.sidedSuccess((boolean) this.level().isClientSide);
    }

    protected void updateTrades() {
        this.ensureGingerbreadVillagerData();
        MerchantOffers offers = this.getOffers();
        if (!offers.isEmpty()) {
            return;
        }
        RandomSource random = this.getRandom();
        switch (this.getGingerProfession()) {
            case 0:
                {
                    GingerbreadManEntity.addBlacksmithTrades(offers, random);
                    break;
                }
            case 1:
                {
                    GingerbreadManEntity.addFarmerTrades(offers, random);
                    break;
                }
            case 3:
                {
                    GingerbreadManEntity.addElderTrades(offers);
                    break;
                }
            default:
                {
                    GingerbreadManEntity.addCitizenTrades(offers, random);
                }
        }
    }

    private static void addBlacksmithTrades(MerchantOffers offers, RandomSource random) {
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 4, 13),
                GingerbreadManEntity.result((ItemLike) CCItems.HONEY_ARROW.get(), random, 1, 4));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 4, 43),
                GingerbreadManEntity.result((ItemLike) CCItems.HONEY_BOLT.get(), random, 1, 4));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                5,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), 64),
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 32, 51),
                new ItemStack((ItemLike) CCItems.CARAMEL_BOW.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                4,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 50, 59),
                new ItemStack((ItemLike) CCItems.HONEY_SWORD.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 40, 49),
                new ItemStack((ItemLike) CCItems.HONEY_HELMET.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                6,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 55, 62),
                new ItemStack((ItemLike) CCItems.HONEY_PLATE.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                4,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 50, 57),
                new ItemStack((ItemLike) CCItems.HONEY_LEGGINGS.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 35, 49),
                new ItemStack((ItemLike) CCItems.HONEY_BOOTS.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 15, 24),
                new ItemStack((ItemLike) CCItems.HONEYCOMB.get()));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 35, 54),
                new ItemStack((ItemLike) CCItems.PEZ.get()));
        GingerbreadManEntity.ensureTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), 8),
                new ItemStack((ItemLike) CCItems.HONEY_ARROW.get(), 2));
    }

    private static void addFarmerTrades(MerchantOffers offers, RandomSource random) {
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 40, 49),
                GingerbreadManEntity.result((ItemLike) CCItems.FORK.get(), random, 1, 2));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 24, 33),
                GingerbreadManEntity.result((ItemLike) CCItems.LOLLIPOP_SEEDS.get(), random, 1, 2));
        GingerbreadManEntity.addTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 2, 11),
                GingerbreadManEntity.result((ItemLike) CCItems.DRAGIBUS.get(), random, 1, 2));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 4, 13),
                GingerbreadManEntity.result(
                        (ItemLike) CCBlocks.FRAISE_TAGADA_FLOWER.get(), random, 1, 4));
        if (random.nextInt(5) < 2) {
            GingerbreadManEntity.addTrade(
                    offers,
                    GingerbreadManEntity.cost(
                            (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 4, 15),
                    GingerbreadManEntity.result(
                            (ItemLike) CCBlocks.BANANA_SEAWEED.get(), random, 1, 6));
        }
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 8, 17),
                GingerbreadManEntity.result((ItemLike) CCItems.LOLLIPOP.get(), random, 3, 10));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                8,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 15, 34),
                new ItemStack((ItemLike) CCBlocks.LOLLIPOP_BLOCK.get()));
        GingerbreadManEntity.ensureTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), 28),
                new ItemStack((ItemLike) CCItems.LOLLIPOP_SEEDS.get()));
    }

    private static void addCitizenTrades(MerchantOffers offers, RandomSource random) {
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                4,
                GingerbreadManEntity.cost((ItemLike) CCItems.WAFFLE.get(), random, 5, 10),
                GingerbreadManEntity.result(
                        (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 19));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.CANDY_CANE.get(), random, 5, 10),
                GingerbreadManEntity.result(
                        (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 19));
        GingerbreadManEntity.addChance(
                offers,
                random,
                1,
                3,
                GingerbreadManEntity.cost((ItemLike) CCItems.LICORICE.get(), random, 5, 10),
                GingerbreadManEntity.result(
                        (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 24));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                5,
                GingerbreadManEntity.cost((ItemLike) CCItems.HONEY_SHARD.get(), random, 30, 44),
                GingerbreadManEntity.result(
                        (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 24));
        if (random.nextInt(5) < 1) {
            if (random.nextBoolean()) {
                GingerbreadManEntity.addTrade(
                        offers,
                        GingerbreadManEntity.cost(
                                (ItemLike) CCBlocks.CARAMEL_BLOCK.get(), random, 10, 14),
                        GingerbreadManEntity.result(
                                (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 24));
            } else {
                GingerbreadManEntity.addTrade(
                        offers,
                        GingerbreadManEntity.cost(
                                (ItemLike) CCBlocks.TRAMPOJELLY.get(), random, 10, 14),
                        GingerbreadManEntity.result(
                                (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 24));
            }
        }
        GingerbreadManEntity.addChance(
                offers,
                random,
                3,
                5,
                GingerbreadManEntity.cost((ItemLike) CCItems.HONEY_ARROW.get(), random, 20, 24),
                GingerbreadManEntity.result(
                        (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 24));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                5,
                GingerbreadManEntity.cost(
                        (ItemLike) CCBlocks.MARSHMALLOW_LOG.get(), random, 20, 24),
                GingerbreadManEntity.result(
                        (ItemLike) CCItems.CHOCOLATE_COIN.get(), random, 5, 24));
        GingerbreadManEntity.addChance(
                offers,
                random,
                2,
                10,
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), 64),
                GingerbreadManEntity.cost((ItemLike) CCItems.CHOCOLATE_COIN.get(), 64),
                new ItemStack((ItemLike) CCItems.GINGERBREAD_EMBLEM.get()));
        GingerbreadManEntity.ensureTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.CANDY_CANE.get(), 8),
                new ItemStack((ItemLike) CCItems.CHOCOLATE_COIN.get(), 8));
    }

    private static void addElderTrades(MerchantOffers offers) {
        GingerbreadManEntity.addTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.PEZ.get(), 5),
                new ItemStack((ItemLike) CCItems.SKY_KEY.get()));
        GingerbreadManEntity.addTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.PEZ.get(), 10),
                new ItemStack((ItemLike) CCItems.SKY_EMBLEM.get()));
        GingerbreadManEntity.addTrade(
                offers,
                GingerbreadManEntity.cost((ItemLike) CCItems.PEZ.get(), 20),
                new ItemStack((ItemLike) CCItems.RECORD_3.get()));
    }

    private static ItemStack cost(ItemLike item, int count) {
        return new ItemStack(item, count);
    }

    private static ItemStack cost(ItemLike item, RandomSource random, int min, int max) {
        return new ItemStack(item, min + random.nextInt(max - min + 1));
    }

    private static ItemStack result(ItemLike item, RandomSource random, int min, int max) {
        return GingerbreadManEntity.cost(item, random, min, max);
    }

    private static void addChance(
            MerchantOffers offers,
            RandomSource random,
            int pass,
            int outOf,
            ItemStack cost,
            ItemStack result) {
        if (random.nextInt(outOf) < pass) {
            GingerbreadManEntity.addTrade(offers, cost, result);
        }
    }

    private static void addChance(
            MerchantOffers offers,
            RandomSource random,
            int pass,
            int outOf,
            ItemStack firstCost,
            ItemStack secondCost,
            ItemStack result) {
        if (random.nextInt(outOf) < pass) {
            offers.add(new MerchantOffer(firstCost, secondCost, result, 999999, 2, 0.05f));
        }
    }

    private static void addTrade(MerchantOffers offers, ItemStack cost, ItemStack result) {
        offers.add(new MerchantOffer(cost, result, 999999, 2, 0.05f));
    }

    private static void ensureTrade(MerchantOffers offers, ItemStack cost, ItemStack result) {
        if (offers.isEmpty()) {
            GingerbreadManEntity.addTrade(offers, cost, result);
        }
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GingerProfession", this.getGingerProfession());
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GingerProfession")) {
            this.setGingerProfession(tag.getInt("GingerProfession"));
        } else if (tag.contains("SkinVariant")) {
            this.setGingerProfession(tag.getInt("SkinVariant"));
        } else {
            this.ensureGingerbreadVillagerData();
            this.updateTrades();
        }
    }

    private void ensureGingerbreadVillagerData() {
        if (this.level() != null && this.level().isClientSide) {
            return;
        }
        VillagerData data = this.getVillagerData();
        if (data.getProfession() != VillagerProfession.FARMER || data.getLevel() <= 0) {
            this.setVillagerData(data);
        }
    }

    private static VillagerData gingerbreadVillagerData(VillagerData data) {
        VillagerType type = data == null ? VillagerType.PLAINS : data.getType();
        int level = data == null ? 1 : Math.max(1, data.getLevel());
        return new VillagerData(type, VillagerProfession.FARMER, level);
    }

    public boolean canBreed() {
        return false;
    }

    public void setBaby(boolean baby) {
        super.setBaby(false);
    }

    public Component getDisplayName() {
        String key =
                switch (this.getGingerProfession()) {
                    case 0 -> "gingerbread.job.blacksmith";
                    case 1 -> "gingerbread.job.farmer";
                    case 3 -> "gingerbread.job.elder";
                    default -> "gingerbread.job.citizen";
                };
        return Component.translatable((String) key);
    }

    private static final class GingerbreadAvoidPlayerGoal extends Goal {
        private final GingerbreadManEntity gingerbread;
        private final PathNavigation navigation;
        @Nullable private Player threat;
        @Nullable private Path escapePath;
        private boolean active;

        private GingerbreadAvoidPlayerGoal(GingerbreadManEntity gingerbread) {
            this.gingerbread = gingerbread;
            this.navigation = gingerbread.getNavigation();
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        public boolean canUse() {
            Player nearest =
                    this.gingerbread.level().getNearestPlayer((Entity) this.gingerbread, 16.0);
            if (nearest == null || !this.gingerbread.shouldAvoidPlayer(nearest)) {
                return false;
            }
            Vec3 escape =
                    DefaultRandomPos.getPosAway(
                            (PathfinderMob) this.gingerbread,
                            (int) 16,
                            (int) 7,
                            (Vec3) nearest.position());
            if (escape == null
                    || nearest.distanceToSqr(escape)
                            < nearest.distanceToSqr((Entity) this.gingerbread)) {
                return false;
            }
            Path path = this.navigation.createPath(escape.x, escape.y, escape.z, 0);
            if (path == null) {
                return false;
            }
            this.threat = nearest;
            this.escapePath = path;
            return true;
        }

        public boolean canContinueToUse() {
            return this.active
                    && this.threat != null
                    && this.gingerbread.shouldAvoidPlayer(this.threat)
                    && !this.navigation.isDone();
        }

        public void start() {
            this.active = true;
            if (this.escapePath != null) {
                this.navigation.moveTo(this.escapePath, this.speed());
            }
        }

        public void stop() {
            this.active = false;
            this.threat = null;
            this.escapePath = null;
            this.navigation.stop();
        }

        public void tick() {
            if (this.threat == null || !this.gingerbread.shouldAvoidPlayer(this.threat)) {
                this.stop();
                return;
            }
            this.navigation.setSpeedModifier(this.speed());
        }

        private boolean isActive() {
            return this.active;
        }

        private void resumeAfterBrainTick() {
            if (!this.active || this.threat == null) {
                return;
            }
            if (!this.gingerbread.shouldAvoidPlayer(this.threat)) {
                this.stop();
                return;
            }
            if (this.escapePath == null || this.escapePath.isDone()) {
                return;
            }
            this.navigation.moveTo(this.escapePath, this.speed());
        }

        private double speed() {
            return this.threat != null
                            && this.gingerbread.distanceToSqr((Entity) this.threat) < 49.0
                    ? 1.33
                    : 0.8;
        }
    }
}
