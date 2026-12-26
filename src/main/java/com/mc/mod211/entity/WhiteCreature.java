package com.mc.mod211.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 实体「211」。
 * <p>
 * 行为：
 * <ul>
 *   <li>每秒在半径 21.1 格内寻找存活玩家，找到后锁定。</li>
 *   <li>锁定后每 2.1 秒（42 tick）向目标瞬移 5 格，瞬移时播放极小音量的音效与粒子。</li>
 *   <li>与目标距离不足 5 格时瞬移到玩家背后偷袭，造成 5 点伤害。</li>
 *   <li>玩家离开 11 格范围后失去目标，恢复游荡；失去索敌 2112 tick 后自动消失。</li>
 *   <li>免疫常规近战攻击伤害。</li>
 *   <li>只会在不完整方块（耕地等）上生成，见 {@code SpawnPlacements} 注册。</li>
 * </ul>
 */
public class WhiteCreature extends PathfinderMob {
    /** 侦测半径（格）。 */
    private static final double DETECT_RANGE = 21.1D;
    /** 失去索敌的距离（格）。 */
    private static final double LOSE_RANGE = 11.0D;
    /** 进入偷袭的距离（格）。 */
    private static final double ATTACK_RANGE = 5.0D;
    /** 每次瞬移的距离（格）。 */
    private static final double BLINK_DISTANCE = 5.0D;
    /** 瞬移间隔（tick），2.1 秒。 */
    private static final int BLINK_INTERVAL = 42;
    /** 失去索敌后自动消失的 tick 数。 */
    private static final int DESPAWN_TICKS = 2112;
    /** 偷袭伤害（5 点，即 2.5 颗心）。 */
    private static final float BACKSTAB_DAMAGE = 5.0F;

    private Player target;
    private int tickCounter;
    private int searchCooldown;
    private int idleTicks;

    public WhiteCreature(EntityType<? extends WhiteCreature> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, DETECT_RANGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.updateHunting();
        }
    }

    /** 服务端逻辑：索敌、瞬移、偷袭、超时消失。 */
    private void updateHunting() {
        // 目标死亡或离开 11 格范围，失去索敌
        if (this.target != null && (!this.target.isAlive() || this.distanceTo(this.target) > LOSE_RANGE)) {
            this.target = null;
            this.tickCounter = 0;
        }

        if (this.target == null) {
            // 游荡：每秒检测一次周围 21.1 格内的存活玩家
            if (++this.idleTicks >= DESPAWN_TICKS) {
                this.discard();
                return;
            }
            if (--this.searchCooldown <= 0) {
                this.searchCooldown = 20;
                Player found = this.level().getNearestPlayer(this, DETECT_RANGE);
                if (found != null && found.isAlive() && !found.isSpectator()) {
                    this.target = found;
                    this.tickCounter = 0;
                    this.idleTicks = 0;
                }
            }
            return;
        }

        this.idleTicks = 0;
        this.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        this.tickCounter++;

        if (this.tickCounter < BLINK_INTERVAL) {
            return;
        }
        this.tickCounter = 0;

        double distance = this.distanceTo(this.target);
        if (distance < ATTACK_RANGE) {
            this.backstab();
        } else {
            this.blinkTowards(this.target);
        }
    }

    /** 向目标方向瞬移 5 格，带极小音量的音效和粒子。 */
    private void blinkTowards(Player player) {
        Vec3 delta = new Vec3(
                player.getX() - this.getX(),
                player.getY() - this.getY(),
                player.getZ() - this.getZ());
        double length = delta.length();
        if (length < 1.0E-4D) {
            return;
        }
        // 不到 5 格时不越过玩家
        double step = Math.min(BLINK_DISTANCE, Math.max(length - 1.0D, 0.0D));
        if (step <= 0.0D) {
            return;
        }
        Vec3 offset = delta.normalize().scale(step);
        this.teleportTo(this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z);
        this.playBlinkEffects(this.getX(), this.getY(), this.getZ());
    }

    /** 瞬移到玩家背后并造成 5 点伤害。 */
    private void backstab() {
        Vec3 look = this.target.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0D, look.z);
        if (horizontal.lengthSqr() < 1.0E-4D) {
            horizontal = new Vec3(0.0D, 0.0D, 1.0D);
        }
        Vec3 behind = this.target.position().subtract(horizontal.normalize().scale(1.0D));
        this.teleportTo(behind.x, behind.y, behind.z);
        this.playBlinkEffects(behind.x, behind.y, behind.z);
        this.target.hurt(this.damageSources().mobAttack(this), BACKSTAB_DAMAGE);
    }

    private void playBlinkEffects(double x, double y, double z) {
        // 音量极小（0.05）
        this.level().playSound(
                null, x, y, z,
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.05F, 0.6F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    x, y + this.getBbHeight() * 0.5D, z,
                    8, 0.2D, 0.5D, 0.2D, 0.02D);
        }
    }

    /** 免疫常规近战攻击（直接实体为生物的近战伤害无效）。 */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof LivingEntity
                && !(source.getDirectEntity() instanceof WhiteCreature)) {
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    public boolean isHunting() {
        return this.target != null;
    }

    public Player getHuntingTarget() {
        return this.target;
    }

    /**
     * 只允许生成在不完整方块上（耕地、泥土小径、台阶等）。
     * 下方是完整方块时不生成。
     */
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            SpawnGroupData data) {
        if (!this.isSpawnSurfaceValid(level, this.blockPosition())) {
            this.discard();
            return null;
        }
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    /** 判断给定位置下方是否为「不完整方块」。 */
    private boolean isSpawnSurfaceValid(ServerLevelAccessor level, BlockPos pos) {
        if (pos.getY() <= level.getMinBuildHeight()) {
            return false;
        }
        BlockPos below = pos.below();
        BlockState state = level.getBlockState(below);
        return !state.isAir() && !state.isCollisionShapeFullBox(level, below);
    }
}
