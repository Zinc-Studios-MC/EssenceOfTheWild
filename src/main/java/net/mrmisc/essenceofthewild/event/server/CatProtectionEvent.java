package net.mrmisc.essenceofthewild.event.server;

import java.util.Comparator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mrmisc.essenceofthewild.EssenceOfTheWildMod;
import net.mrmisc.essenceofthewild.entity.custom.cat.CatEntity;

@Mod.EventBusSubscriber(modid = EssenceOfTheWildMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CatProtectionEvent {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        boolean fall = event.getSource().is(DamageTypeTags.IS_FALL);
        var cats = player.level().getEntitiesOfClass(CatEntity.class, player.getBoundingBox().inflate(16),
                cat -> cat.following(player) && cat.distanceToSqr(player) <= 256
                        && (cat.getMainHandItem().is(Items.TOTEM_OF_UNDYING)
                        || fall && cat.getMainHandItem().is(Items.TROPICAL_FISH)));
        cats.sort(Comparator.<CatEntity>comparingInt(cat -> cat.getMainHandItem().is(Items.TROPICAL_FISH) ? 0 : 1)
                .thenComparingDouble(cat -> cat.distanceToSqr(player)));
        if (cats.isEmpty()) {
            return;
        }
        CatEntity cat = cats.get(0);
        boolean totem = cat.getMainHandItem().is(Items.TOTEM_OF_UNDYING);
        cat.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        event.setCanceled(true);
        player.setHealth(totem ? 1 : 2);
        player.fallDistance = 0;
        if (totem) {
            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            player.level().broadcastEntityEvent(player, (byte) 35);
        } else {
            cat.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT, 1, 1);
            cat.gameEvent(net.minecraft.world.level.gameevent.GameEvent.EAT);
        }
    }
}
