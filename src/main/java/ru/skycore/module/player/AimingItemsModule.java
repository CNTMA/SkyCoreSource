package ru.skycore.module.player;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.setting.ModeSetSetting;

public final class AimingItemsModule extends Module {
   public static final AimingItemsModule INSTANCE = new AimingItemsModule();
   private final ModeSetSetting loot = this.add(new ModeSetSetting("Pick Up", List.of("Heads", "Elytra"), Set.of("Heads", "Elytra")));

   private AimingItemsModule() {
      super("Aiming Items", "Aims the camera at selected items", Category.PLAYER);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         ItemEntity var2 = null;
         double var3 = Double.MAX_VALUE;

         for (Entity var6 : var1.level.entitiesForRendering()) {
            if (var6 instanceof ItemEntity var7 && this.wanted(var7)) {
               double var8 = var1.player.distanceToSqr(var7);
               if (var8 < var3) {
                  var3 = var8;
                  var2 = var7;
               }
            }
         }

         if (var2 != null) {
            Vec3 var13 = var2.getBoundingBox().getCenter().subtract(var1.player.getEyePosition());
            float var14 = (float)Math.toDegrees(Math.atan2(var13.z, var13.x)) - 90.0F;
            float var15 = (float)(-Math.toDegrees(Math.atan2(var13.y, Math.hypot(var13.x, var13.z))));
            RecoveredTeClass.update(new RecoveredTdClass(var14, var15), 360.0F, 360.0F, 360.0F, 360.0F, 40, Integer.MAX_VALUE, true);
         }
      }
   }

   private boolean wanted(ItemEntity var1) {
      return this.loot.isSelected("Heads") && var1.getItem().is(Items.PLAYER_HEAD) || this.loot.isSelected("Elytra") && var1.getItem().is(Items.ELYTRA);
   }
}
