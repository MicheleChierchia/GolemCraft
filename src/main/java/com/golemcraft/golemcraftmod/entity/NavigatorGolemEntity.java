package com.golemcraft.golemcraftmod.entity;

import com.golemcraft.golemcraftmod.entity.ai.NavigatorGuideGoal;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class NavigatorGolemEntity extends CompanionGolemEntity {

    private BlockPos deathBeaconPos = null;
    private UUID managedBoatUUID = null;

    public NavigatorGolemEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return BaseGolemEntity.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public int getOxidationLevel() {
        return 0;
    }

    @Override
    public void setOxidationLevel(int level) {
        super.setOxidationLevel(0);
    }

    @Override
    public boolean shouldSyncSlot0ToMainHand() {
        return false;
    }

    @Override
    protected boolean isBusy() {
        return hasActiveMap() || deathBeaconPos != null;
    }

    public boolean hasActiveMap() {
        return this.getItemInHand(InteractionHand.MAIN_HAND).is(Items.FILLED_MAP);
    }

    public BlockPos getDeathBeaconPos() {
        return deathBeaconPos;
    }

    public void clearDeathBeacon() {
        this.deathBeaconPos = null;
    }

    public void onOwnerDeath(BlockPos pos) {
        this.despawnManagedBoat();
        this.deathBeaconPos = pos;
        this.setStaying(false);
        this.setStayPos(null);
        this.getNavigation().stop();
    }

    public Boat getManagedBoat() {
        if (this.getVehicle() instanceof Boat boat) {
            return boat;
        }
        if (managedBoatUUID != null && this.level() instanceof ServerLevel sl) {
            Entity entity = sl.getEntity(managedBoatUUID);
            if (entity instanceof Boat boat && !boat.isRemoved()) {
                return boat;
            }
            managedBoatUUID = null;
        }
        return null;
    }

    public void setManagedBoat(Boat boat) {
        this.managedBoatUUID = boat != null ? boat.getUUID() : null;
    }

    public void despawnManagedBoat() {
        Boat boat = getManagedBoat();
        if (boat != null) {
            boat.ejectPassengers();
            boat.discard();
        }
        this.managedBoatUUID = null;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DeathBeaconGoal(this));
        this.goalSelector.addGoal(2, new NavigatorGuideGoal(this));
        this.registerCompanionGoals(3, 4, 5);
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        if (itemstack.is(Items.BRUSH)) {
            if (!this.level().isClientSide()) {
                this.despawnManagedBoat();
            }
            return super.mobInteract(player, hand);
        }

        if (player.isSecondaryUseActive()) {
            return super.mobInteract(player, hand);
        }

        boolean isOwner = this.getOwnerUUID() == null || this.getOwnerUUID().equals(player.getUUID());
        if (this.hasActiveMap()) {
            if (!isOwner) {
                return InteractionResult.PASS;
            }
            if (!this.level().isClientSide()) {
                ItemStack heldMap = this.getItemInHand(InteractionHand.MAIN_HAND).copy();
                this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                this.despawnManagedBoat();
                this.getNavigation().stop();
                if (!player.getInventory().add(heldMap)) {
                    player.drop(heldMap, false);
                }
                this.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0F, 0.9F);
            }
            return InteractionResult.SUCCESS;
        }

        if (itemstack.is(Items.FILLED_MAP)) {
            if (!isOwner) {
                return InteractionResult.PASS;
            }
            if (!this.level().isClientSide()) {
                if (this.getOwnerUUID() == null) {
                    this.setOwnerUUID(player.getUUID());
                }
                Vec3 dest = resolveMapDestination(itemstack);
                if (dest == null) {
                    this.playSound(SoundEvents.VILLAGER_NO, 1.0F, 1.0F);
                    player.sendOverlayMessage(Component.translatable("message.golemcraft.navigator_invalid_map"));
                    return InteractionResult.SUCCESS;
                }
                ItemStack singleMap = itemstack.copyWithCount(1);
                this.setItemInHand(InteractionHand.MAIN_HAND, singleMap);
                this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                this.setStaying(false);
                this.setStayPos(null);
                this.clearDeathBeacon();
                this.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0F, 1.1F);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.8D, this.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.0D);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    public Vec3 resolveMapDestination(ItemStack stack) {
        if (!stack.is(Items.FILLED_MAP)) {
            return null;
        }

        MapItemSavedData data = MapItem.getSavedData(stack, this.level());
        if (data != null && !data.dimension.equals(this.level().dimension())) {
            return null;
        }

        double bestDistSq = Double.MAX_VALUE;
        Vec3 bestPos = null;

        MapDecorations decorations = stack.get(DataComponents.MAP_DECORATIONS);
        if (decorations != null) {
            for (MapDecorations.Entry entry : decorations.decorations().values()) {
                if (isPlayerOrFrameDecoration(entry.type())) {
                    continue;
                }
                double dx = entry.x() - this.getX();
                double dz = entry.z() - this.getZ();
                double distSq = dx * dx + dz * dz;
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestPos = new Vec3(entry.x(), this.getY(), entry.z());
                }
            }
        }

        if (data != null) {
            for (MapBanner banner : data.getBanners()) {
                BlockPos bp = banner.pos();
                double bx = bp.getX() + 0.5D;
                double bz = bp.getZ() + 0.5D;
                double distSq = (bx - this.getX()) * (bx - this.getX()) + (bz - this.getZ()) * (bz - this.getZ());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestPos = new Vec3(bx, this.getY(), bz);
                }
            }

            double scaleFactor = (1 << data.scale) / 2.0D;
            for (MapDecoration dec : data.getDecorations()) {
                if (isPlayerOrFrameDecoration(dec.type())) {
                    continue;
                }
                double wx = data.centerX + dec.x() * scaleFactor;
                double wz = data.centerZ + dec.y() * scaleFactor;
                double distSq = (wx - this.getX()) * (wx - this.getX()) + (wz - this.getZ()) * (wz - this.getZ());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestPos = new Vec3(wx, this.getY(), wz);
                }
            }
        }

        return bestPos;
    }

    private static boolean isPlayerOrFrameDecoration(Holder<MapDecorationType> type) {
        return type.is(MapDecorationTypes.PLAYER)
                || type.is(MapDecorationTypes.PLAYER_OFF_MAP)
                || type.is(MapDecorationTypes.PLAYER_OFF_LIMITS)
                || type.is(MapDecorationTypes.FRAME);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide()) {
            this.despawnManagedBoat();
        }
        super.die(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy()) {
            this.despawnManagedBoat();
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.deathBeaconPos != null) {
            output.store("DeathBeaconPos", BlockPos.CODEC, this.deathBeaconPos);
        }
        if (this.managedBoatUUID != null) {
            output.store("ManagedBoatUUID", Codec.STRING, this.managedBoatUUID.toString());
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("DeathBeaconPos", BlockPos.CODEC).ifPresent(pos -> this.deathBeaconPos = pos);
        input.read("ManagedBoatUUID", Codec.STRING).ifPresent(raw -> {
            try {
                this.managedBoatUUID = UUID.fromString(raw);
            } catch (IllegalArgumentException ignored) {
                this.managedBoatUUID = null;
            }
        });
    }

    private static class DeathBeaconGoal extends Goal {
        private static final int ROCKET_INTERVAL_TICKS = 40;
        private static final double MIN_DETECT_DIST_SQ = 36.0D;
        private static final double MAX_DETECT_DIST_SQ = 4096.0D;

        private final NavigatorGolemEntity golem;
        private int rocketCooldown = 0;

        DeathBeaconGoal(NavigatorGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return golem.getDeathBeaconPos() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return golem.getDeathBeaconPos() != null;
        }

        @Override
        public void start() {
            rocketCooldown = 10;
        }

        @Override
        public void tick() {
            BlockPos beaconPos = golem.getDeathBeaconPos();
            if (beaconPos == null) {
                return;
            }

            if (golem.distanceToSqr(Vec3.atBottomCenterOf(beaconPos)) > 4.0D) {
                golem.getNavigation().moveTo(beaconPos.getX() + 0.5D, beaconPos.getY(), beaconPos.getZ() + 0.5D, 1.15D);
            } else {
                golem.getNavigation().stop();
            }

            Player owner = golem.getOwnerPlayer();
            if (owner == null || !owner.isAlive() || owner.isSpectator() || !owner.level().dimension().equals(golem.level().dimension())) {
                return;
            }

            golem.getLookControl().setLookAt(owner, 15.0F, golem.getMaxHeadXRot());
            double distSq = golem.distanceToSqr(owner);
            if (distSq <= MIN_DETECT_DIST_SQ) {
                golem.clearDeathBeacon();
                golem.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                return;
            }

            if (distSq <= MAX_DETECT_DIST_SQ) {
                if (rocketCooldown <= 0) {
                    launchFirecracker();
                    rocketCooldown = ROCKET_INTERVAL_TICKS;
                } else {
                    rocketCooldown--;
                }
            }
        }

        private void launchFirecracker() {
            if (!(golem.level() instanceof ServerLevel sl)) {
                return;
            }
            ItemStack rocketStack = new ItemStack(Items.FIREWORK_ROCKET);
            FireworkExplosion explosion = new FireworkExplosion(
                    FireworkExplosion.Shape.BURST,
                    IntList.of(0x2864E6, 0xFFD038, 0xE63946),
                    IntList.of(0xFFFFFF),
                    true,
                    true
            );
            rocketStack.set(DataComponents.FIREWORKS, new Fireworks(2, List.of(explosion)));

            FireworkRocketEntity rocket = new FireworkRocketEntity(
                    sl,
                    golem.getX(),
                    golem.getY() + 1.1D,
                    golem.getZ(),
                    rocketStack
            );
            sl.addFreshEntity(rocket);
        }
    }
}
