package net.mrmisc.essenceofthewild.entity.custom.cat;

import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CatEntity extends Cat implements GeoEntity {
    private static final EntityDataAccessor<Integer> COAT = SynchedEntityData.defineId(CatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> REST = SynchedEntityData.defineId(CatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LICKING = SynchedEntityData.defineId(CatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final String[] COATS = {"cat_texture", "cat2_texture", "cat3_texture", "cat4_texture", "cat5_texture", "cat6_texture", "bald_cat_texture", "fat_cat_texture", "fat_cat2_texture", "fat_cat3_texture", "fat_cat4_texture", "bears_cat_zoey"};
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.cat.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.cat.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.cat.run");
    private static final RawAnimation HUNT = RawAnimation.begin().thenLoop("animation.cat.hunt");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.cat.sit");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.cat.sleep");
    private static final RawAnimation LICK = RawAnimation.begin().thenPlay("animation.cat.lick_overlay");
    private static final RawAnimation SCARED = RawAnimation.begin().thenLoop("animation.cat.scared_overlay");
    private static final RawAnimation MAD = RawAnimation.begin().thenLoop("animation.cat.mad_overlay");
    private static final RawAnimation FRIENDLY = RawAnimation.begin().thenLoop("animation.cat.friendly_overlay");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int lickTicks;
    private int lickDelay = 200;

    public CatEntity(EntityType<? extends Cat> type, Level level) {
        super(type, level);
        entityData.set(COAT, random.nextInt(COATS.length));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COAT, 0);
        entityData.define(REST, 0);
        entityData.define(LICKING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(10, new Goal() {
            private int ticks;
            {
                setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
            }

            private boolean peaceful() {
                return !isTame() && onGround() && !isInWaterOrBubble() && !isOnFire()
                        && getTarget() == null && hurtTime == 0 && !isInLove();
            }

            @Override
            public boolean canUse() {
                return peaceful() && getNavigation().isDone() && random.nextInt(160) == 0;
            }

            @Override
            public boolean canContinueToUse() {
                return peaceful() && ticks > 0;
            }

            @Override
            public void start() {
                ticks = 100 + random.nextInt(300);
                entityData.set(REST, random.nextBoolean() ? 1 : 2);
                getNavigation().stop();
                setJumping(false);
                setSpeed(0);
                xxa = 0;
                zza = 0;
            }

            @Override
            public void tick() {
                ticks--;
            }

            @Override
            public void stop() {
                entityData.set(REST, 0);
            }
        });
    }

    public String coat() {
        return COATS[entityData.get(COAT)];
    }

    public String shape() {
        int coat = entityData.get(COAT);
        return coat == 6 ? "bald_cat" : coat >= 7 && coat <= 10 ? "fat_cat" : "cat";
    }

    public boolean resting() {
        return entityData.get(REST) == 2 || isLying();
    }

    public boolean seated() {
        return entityData.get(REST) == 1 || isInSittingPose();
    }

    public boolean licking() {
        return entityData.get(LICKING);
    }

    @Override
    protected boolean isImmobile() {
        return entityData.get(REST) != 0 || super.isImmobile();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (!seated() || resting() || hurtTime > 0 || isInWaterOrBubble() || !getMainHandItem().isEmpty()) {
            lickTicks = 0;
        } else if (lickTicks > 0) {
            lickTicks--;
        } else if (--lickDelay <= 0) {
            lickTicks = 60;
            lickDelay = 200 + random.nextInt(600);
        }
        entityData.set(LICKING, lickTicks > 0);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isTame() && isOwnedBy(player)) {
            if (stack.is(Items.TROPICAL_FISH) || stack.is(Items.TOTEM_OF_UNDYING)) {
                if (!level().isClientSide && getMainHandItem().isEmpty()) {
                    setItemSlot(EquipmentSlot.MAINHAND, stack.copyWithCount(1));
                    setDropChance(EquipmentSlot.MAINHAND, 1);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (player.isShiftKeyDown() && stack.isEmpty() && !getMainHandItem().isEmpty()) {
                if (!level().isClientSide) {
                    player.setItemInHand(hand, getMainHandItem());
                    setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }
        return super.mobInteract(player, hand);
    }

    public boolean following(Player player) {
        return isAlive() && isTame() && isOwnedBy(player) && !isOrderedToSit() && !seated()
                && !resting() && !isLeashed() && !isPassenger() && !isNoAi();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Coat", entityData.get(COAT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Coat", 99)) {
            entityData.set(COAT, Math.max(0, Math.min(COATS.length - 1, tag.getInt("Coat"))));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3, this::movement));
        controllers.add(new AnimationController<>(this, "emotion", 3, state -> {
            if (resting() || seated()) {
                return PlayState.STOP;
            }
            if (hurtTime > 0 || !isTame() && getSpeed() > 0.3F) {
                return state.setAndContinue(SCARED);
            }
            if (getTarget() != null) {
                return state.setAndContinue(MAD);
            }
            return isTame() && getOwner() != null && distanceToSqr(getOwner()) < 64
                    ? state.setAndContinue(FRIENDLY) : PlayState.STOP;
        }));
        controllers.add(new AnimationController<>(this, "lick", 2, state -> {
            if (licking()) {
                return state.setAndContinue(LICK);
            }
            state.getController().forceAnimationReset();
            return PlayState.STOP;
        }));
    }

    private PlayState movement(AnimationState<CatEntity> state) {
        if (resting()) {
            return state.setAndContinue(SLEEP);
        }
        if (seated()) {
            return state.setAndContinue(SIT);
        }
        if (isCrouching()) {
            return state.setAndContinue(HUNT);
        }
        if (!state.isMoving()) {
            return state.setAndContinue(IDLE);
        }
        return state.setAndContinue(getSpeed() > 0.3F ? RUN : WALK);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
