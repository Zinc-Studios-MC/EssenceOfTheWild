package net.mrmisc.essenceofthewild.event.server;

import net.minecraft.tags.BiomeTags;
import net.mrmisc.essenceofthewild.entity.custom.cave_spider.CaveSpiderEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mrmisc.essenceofthewild.EssenceOfTheWildMod;
import net.mrmisc.essenceofthewild.entity.EOTWEntities;
import net.mrmisc.essenceofthewild.entity.custom.mooshroom.MooshroomEntity;
import net.mrmisc.essenceofthewild.entity.custom.mooshroom.MooshroomVariants;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = EssenceOfTheWildMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ReplaceVanillaMobEvent {

    private static final Map<EntityType<?>, Supplier<? extends EntityType<? extends Mob>>> REPLACEMENTS = Map.ofEntries(
            Map.entry(EntityType.COW, EOTWEntities.COW),
            Map.entry(EntityType.MOOSHROOM, EOTWEntities.MOOSHROOM),
            Map.entry(EntityType.SHEEP, EOTWEntities.SHEEP),
            Map.entry(EntityType.PIG, EOTWEntities.PIG),
            Map.entry(EntityType.CHICKEN, EOTWEntities.CHICKEN),
            Map.entry(EntityType.RABBIT, EOTWEntities.RABBIT),
            Map.entry(EntityType.FOX, EOTWEntities.FOX),
            Map.entry(EntityType.WOLF, EOTWEntities.WOLF),
            Map.entry(EntityType.SPIDER, EOTWEntities.SPIDER),
            Map.entry(EntityType.CAVE_SPIDER, EOTWEntities.CAVE_SPIDER),
            Map.entry(EntityType.CAT, EOTWEntities.CAT)
    );

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide() || !(level instanceof ServerLevelAccessor serverLevel)) {
            return;
        }

        Entity entity = event.getEntity();
        Supplier<? extends EntityType<? extends Mob>> replacementType = REPLACEMENTS.get(entity.getType());
        if (replacementType == null || !(entity instanceof Mob vanilla)) {
            return;
        }

        Mob replacement = replacementType.get().create(level);
        if (replacement == null) {
            return;
        }

        replacement.moveTo(vanilla.getX(), vanilla.getY(), vanilla.getZ(), vanilla.getYRot(), vanilla.getXRot());
        if (replacement instanceof Animal) {
            DifficultyInstance difficulty = new DifficultyInstance(level.getDifficulty(), level.getDayTime(), 0,
                    level.getMoonBrightness());
            replacement.finalizeSpawn(serverLevel, difficulty, MobSpawnType.CONVERSION, null, null);
        }

        copyCommonState(vanilla, replacement);
        copySpeciesState(vanilla, replacement);
        boolean hadRiders = copyPassengers(vanilla, replacement);

        if (hadRiders) {
            serverLevel.getLevel().addFreshEntityWithPassengers(replacement);
        } else {
            level.addFreshEntity(replacement);
        }
        event.setCanceled(true);
    }

    private static void copyCommonState(Mob vanilla, Mob replacement) {
        replacement.yHeadRot = vanilla.yHeadRot;
        replacement.yBodyRot = vanilla.yBodyRot;
        replacement.setDeltaMovement(vanilla.getDeltaMovement());
        if (vanilla instanceof AgeableMob vanillaAgeable && replacement instanceof AgeableMob ageable) {
            ageable.setAge(vanillaAgeable.getAge());
        }
        replacement.setHealth(vanilla.getHealth());
        replacement.setInvulnerable(vanilla.isInvulnerable());
        replacement.setNoAi(vanilla.isNoAi());
        for (MobEffectInstance effect : vanilla.getActiveEffects()) {
            replacement.addEffect(new MobEffectInstance(effect));
        }

        if (vanilla.hasCustomName()) {
            replacement.setCustomName(vanilla.getCustomName());
            replacement.setCustomNameVisible(vanilla.isCustomNameVisible());
        }
        if (vanilla.isPersistenceRequired()) {
            replacement.setPersistenceRequired();
        }
    }

    private static void copySpeciesState(Mob vanilla, Mob replacement) {
        if (replacement instanceof CaveSpiderEntity spider) {
            spider.setJungle(vanilla.level().getBiome(vanilla.blockPosition()).is(BiomeTags.IS_JUNGLE));
        } else if (vanilla instanceof MushroomCow vanillaMooshroom && replacement instanceof MooshroomEntity mooshroom) {
            boolean brown = vanillaMooshroom.getVariant() == MushroomCow.MushroomType.BROWN;
            mooshroom.setVariant(brown ? MooshroomVariants.BROWN : MooshroomVariants.RED);
            mooshroom.setVariant(brown ? MushroomCow.MushroomType.BROWN : MushroomCow.MushroomType.RED);
        } else if (vanilla instanceof Sheep vanillaSheep && replacement instanceof Sheep sheep) {
            sheep.setColor(vanillaSheep.getColor());
            sheep.setSheared(vanillaSheep.isSheared());
        } else if (vanilla instanceof Pig vanillaPig && replacement instanceof Pig pig && vanillaPig.isSaddled()) {
            pig.equipSaddle(null);
        } else if (vanilla instanceof Chicken vanillaChicken && replacement instanceof Chicken chicken) {
            chicken.setChickenJockey(vanillaChicken.isChickenJockey());
        } else if (vanilla instanceof Rabbit vanillaRabbit && replacement instanceof Rabbit rabbit) {
            rabbit.setVariant(vanillaRabbit.getVariant());
        } else if (vanilla instanceof Fox vanillaFox && replacement instanceof Fox fox) {
            CompoundTag tag = new CompoundTag();
            vanillaFox.addAdditionalSaveData(tag);
            fox.readAdditionalSaveData(tag);
        } else if (vanilla instanceof net.minecraft.world.entity.animal.Cat vanillaCat
                && replacement instanceof net.minecraft.world.entity.animal.Cat cat) {
            CompoundTag tag = new CompoundTag();
            vanillaCat.addAdditionalSaveData(tag);
            cat.readAdditionalSaveData(tag);
        } else if (vanilla instanceof Wolf vanillaWolf && replacement instanceof Wolf wolf) {
            CompoundTag tag = new CompoundTag();
            vanillaWolf.addAdditionalSaveData(tag);
            wolf.readAdditionalSaveData(tag);
            wolf.setHealth(vanillaWolf.getHealth());
        }
    }

    private static boolean copyPassengers(Mob vanilla, Mob replacement) {
        List<Entity> riders = List.copyOf(vanilla.getPassengers());
        for (Entity rider : riders) {
            rider.stopRiding();
            rider.startRiding(replacement, true);
        }
        return !riders.isEmpty();
    }
}
