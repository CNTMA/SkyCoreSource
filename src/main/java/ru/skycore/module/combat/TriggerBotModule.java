package ru.skycore.module.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;

public final class TriggerBotModule extends Module {
   private final BooleanSetting mobs = this.add(new BooleanSetting("Mobs", true));
   private static boolean vanillaClickActive;
   private final BooleanSetting players = this.add(new BooleanSetting("Players", true));
   private static final double ATTACK_RANGE_SQR = 9.0;
   private static final float MIN_ATTACK_CHARGE = 0.99F;
   private int lastAttackTick = -1;

   private boolean isValidTarget(LocalPlayer var1, LivingEntity var2) {
      if (var2 != var1 && var2.isAlive() && !var2.isRemoved() && !var2.isInvulnerable() && !(var2 instanceof ArmorStand) && var2.tickCount >= 3) {
         return var2 instanceof Player var3
            ? this.players.get()
               && !AntiBotModule.isBot(var3)
               && !RecoveredUeClass.INSTANCE.isFriend(var3.getGameProfile().name())
               && !var3.getGameProfile().name().equalsIgnoreCase(var1.getGameProfile().name())
            : this.mobs.get() && var2 instanceof Mob;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.lastAttackTick = -1;
   }

   public TriggerBotModule() {
      super("TriggerBot", "Auto-click only on your crosshair target within 3 blocks", Category.COMBAT);
   }

   public static boolean isVanillaClickActive() {
      return vanillaClickActive;
   }

   @Override
   public void onDisable() {
      this.lastAttackTick = -1;
   }

   public void onVanillaKeybinds(Minecraft var1, Runnable var2) {
      if (this.isEnabled()
         && var1 != null
         && var1.player != null
         && var1.level != null
         && var1.gameMode != null
         && var1.options != null
         && var1.gui.screen() == null
         && var1.gui.overlay() == null
         && var2 != null) {
         LocalPlayer var3 = var1.player;
         if (var3.isAlive()
            && !var3.isSpectator()
            && !var3.isHandsBusy()
            && !var3.isUsingItem()
            && !var3.isBlocking()
            && !var1.options.keyAttack.isDown()
            && this.lastAttackTick != var3.tickCount
            && !SkycoreClient.modules().get(AttackAuraModule.class).map(Module::isEnabled).orElse(false)
            && var1.hitResult instanceof EntityHitResult var4
            && var4.getEntity() instanceof LivingEntity var5
            && this.isValidTarget(var3, var5)
            && !(var4.getLocation().distanceToSqr(var3.getEyePosition()) > 9.0)
            && var3.hasLineOfSight(var5)
            && !(var3.getAttackStrengthScale(0.0F) < 0.99F)) {
            vanillaClickActive = true;

            try {
               var2.run();
               this.lastAttackTick = var3.tickCount;
            } finally {
               vanillaClickActive = false;
            }
         }
      }
   }
}
