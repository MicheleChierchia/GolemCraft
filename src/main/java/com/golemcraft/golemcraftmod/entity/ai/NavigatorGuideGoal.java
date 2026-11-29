package com.golemcraft.golemcraftmod.entity.ai;

import com.golemcraft.golemcraftmod.entity.NavigatorGolemEntity;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class NavigatorGuideGoal extends Goal {

    private static final double ARRIVAL_LAND_DIST_SQ = 36.0D;
    private static final double ARRIVAL_BOAT_DIST_SQ = 64.0D;
    private static final double OWNER_WAIT_START_SQ = 196.0D;
    private static final double OWNER_WAIT_RESUME_SQ = 100.0D;
    private static final double OWNER_SLOW_DIST_SQ = 64.0D;
    private static final double BOAT_RETURN_STOP_SQ = 12.25D;
    private static final int MIN_WATER_SPAN = 6;

    private final NavigatorGolemEntity golem;
    private boolean waitingForOwner = false;
    private boolean playerWasAboard = false;
    private int pathCooldown = 0;

    public NavigatorGuideGoal(NavigatorGolemEntity golem) {
        this.golem = golem;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return golem.getDeathBeaconPos() == null
                && golem.hasActiveMap()
                && golem.resolveMapDestination(golem.getMainHandItem()) != null;
    }

    @Override
    public boolean canContinueToUse() {
        return golem.getDeathBeaconPos() == null
                && golem.hasActiveMap()
                && golem.resolveMapDestination(golem.getMainHandItem()) != null;
    }

    @Override
    public void start() {
        waitingForOwner = false;
        playerWasAboard = false;
        pathCooldown = 0;
    }

    @Override
    public void stop() {
        golem.getNavigation().stop();
        waitingForOwner = false;
        playerWasAboard = false;
    }

    @Override
    public void tick() {
        Vec3 target = golem.resolveMapDestination(golem.getMainHandItem());
        if (target == null) {
            return;
        }

        Boat boat = golem.getManagedBoat();
        double dx = target.x - golem.getX();
        double dz = target.z - golem.getZ();
        double distToTargetSq = dx * dx + dz * dz;

        if (boat != null) {
            if (distToTargetSq <= ARRIVAL_BOAT_DIST_SQ) {
                golem.despawnManagedBoat();
                playerWasAboard = false;
                return;
            }
            tickBoatMode(boat, target);
            return;
        }

        if (distToTargetSq <= ARRIVAL_LAND_DIST_SQ) {
            golem.getNavigation().stop();
            return;
        }

        Player owner = golem.getOwnerPlayer();
        if (owner != null && owner.isAlive() && !owner.isSpectator() && owner.level().dimension().equals(golem.level().dimension())) {
            double ownerDistSq = golem.distanceToSqr(owner);
            if (waitingForOwner) {
                golem.getNavigation().stop();
                golem.getLookControl().setLookAt(owner, 15.0F, golem.getMaxHeadXRot());
                if (ownerDistSq <= OWNER_WAIT_RESUME_SQ) {
                    waitingForOwner = false;
                }
                return;
            }
            if (ownerDistSq > OWNER_WAIT_START_SQ) {
                waitingForOwner = true;
                golem.getNavigation().stop();
                golem.getLookControl().setLookAt(owner, 15.0F, golem.getMaxHeadXRot());
                return;
            }
        }

        Vec3 dir = new Vec3(dx, 0.0D, dz).normalize();
        if (shouldSpawnBoat(dir)) {
            if (spawnAndBoardBoat(dir)) {
                return;
            }
        }

        if (--pathCooldown <= 0) {
            pathCooldown = 10;
            double stepDist = Math.min(14.0D, Math.sqrt(distToTargetSq));
            double wx = golem.getX() + dir.x * stepDist;
            double wz = golem.getZ() + dir.z * stepDist;
            int wy = golem.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(wx), Mth.floor(wz));
            double speed = (owner != null && golem.distanceToSqr(owner) > OWNER_SLOW_DIST_SQ) ? 0.65D : 1.15D;
            golem.getNavigation().moveTo(wx, wy, wz, speed);
        }
    }

    private boolean shouldSpawnBoat(Vec3 dir) {
        if (!golem.isInWater() && !isWaterNearEdge(dir)) {
            return false;
        }
        int waterCount = 0;
        for (int i = 1; i <= 10; i++) {
            int sx = Mth.floor(golem.getX() + dir.x * i);
            int sz = Mth.floor(golem.getZ() + dir.z * i);
            if (isWaterColumn(sx, sz)) {
                waterCount++;
            } else {
                break;
            }
        }
        return waterCount >= MIN_WATER_SPAN;
    }

    private boolean isWaterNearEdge(Vec3 dir) {
        for (int i = 1; i <= 3; i++) {
            int sx = Mth.floor(golem.getX() + dir.x * i);
            int sz = Mth.floor(golem.getZ() + dir.z * i);
            if (isWaterColumn(sx, sz)) {
                return true;
            }
        }
        return false;
    }

    private boolean isWaterColumn(int x, int z) {
        int surfaceY = golem.level().getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        BlockPos pos = new BlockPos(x, surfaceY, z);
        return golem.level().getFluidState(pos).is(FluidTags.WATER);
    }

    private boolean spawnAndBoardBoat(Vec3 dir) {
        double spawnX = golem.getX() + dir.x * 2.0D;
        double spawnZ = golem.getZ() + dir.z * 2.0D;
        int sx = Mth.floor(spawnX);
        int sz = Mth.floor(spawnZ);
        if (!isWaterColumn(sx, sz)) {
            spawnX = golem.getX();
            spawnZ = golem.getZ();
            sx = Mth.floor(spawnX);
            sz = Mth.floor(spawnZ);
        }
        double spawnY = golem.level().getHeight(Heightmap.Types.WORLD_SURFACE, sx, sz) - 0.3D;

        Boat boat = EntityTypes.DARK_OAK_BOAT.create(golem.level(), EntitySpawnReason.MOB_SUMMONED);
        if (boat == null) {
            return false;
        }
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0D / Math.PI)) - 90.0F;
        boat.setPos(spawnX, spawnY, spawnZ);
        boat.setYRot(yaw);
        boat.setInvulnerable(true);
        golem.level().addFreshEntity(boat);

        golem.setManagedBoat(boat);
        golem.startRiding(boat, true, true);
        playerWasAboard = false;
        return true;
    }

    private void tickBoatMode(Boat boat, Vec3 target) {
        if (!golem.isPassengerOfSameVehicle(boat)) {
            golem.startRiding(boat, true, true);
        }

        Player owner = golem.getOwnerPlayer();
        boolean ownerAboard = owner != null && boat.hasPassenger(owner);

        if (ownerAboard) {
            playerWasAboard = true;
            Vec3 dir = new Vec3(target.x - boat.getX(), 0.0D, target.z - boat.getZ());
            if (dir.lengthSqr() > 1.0E-4D) {
                dir = dir.normalize();
                if (isSolidShoreAhead(boat, dir)) {
                    golem.despawnManagedBoat();
                    playerWasAboard = false;
                    return;
                }
                steerBoat(boat, dir, 0.32D);
            }
            return;
        }

        if (playerWasAboard && owner != null && owner.isAlive() && owner.level().dimension().equals(boat.level().dimension())) {
            double distToOwnerSq = boat.distanceToSqr(owner);
            if (distToOwnerSq > BOAT_RETURN_STOP_SQ) {
                Vec3 toOwner = new Vec3(owner.getX() - boat.getX(), 0.0D, owner.getZ() - boat.getZ()).normalize();
                steerBoat(boat, toOwner, 0.28D);
                return;
            }
        }

        boat.setPaddleState(false, false);
        boat.setDeltaMovement(0.0D, boat.getDeltaMovement().y, 0.0D);
        if (owner != null) {
            golem.getLookControl().setLookAt(owner, 15.0F, golem.getMaxHeadXRot());
        }
    }

    private boolean isSolidShoreAhead(Boat boat, Vec3 dir) {
        int fx = Mth.floor(boat.getX() + dir.x * 2.2D);
        int fz = Mth.floor(boat.getZ() + dir.z * 2.2D);
        int fy = Mth.floor(boat.getY());
        BlockPos frontPos = new BlockPos(fx, fy, fz);
        return !isWaterColumn(fx, fz)
                && (golem.level().getBlockState(frontPos).isSolid()
                || golem.level().getBlockState(frontPos.below()).isSolid());
    }

    private void steerBoat(Boat boat, Vec3 dir, double speed) {
        float targetYaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0D / Math.PI)) - 90.0F;
        boat.setYRot(targetYaw);
        golem.setYRot(targetYaw);
        golem.setYHeadRot(targetYaw);
        Vec3 current = boat.getDeltaMovement();
        boat.setDeltaMovement(dir.x * speed, current.y, dir.z * speed);
        boat.setPaddleState(true, true);
        boat.move(MoverType.SELF, boat.getDeltaMovement());
    }
}
