package ru.skycore.module.player;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.HudMixin_k;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredEeClass;
import ru.skycore.recovered.RecoveredEmClass;
import ru.skycore.recovered.RecoveredRoClass;

public final class AutoToolModule extends Module {
   private int suppressTicks;
   public static final AutoToolModule INSTANCE = new AutoToolModule();
   private int visualSlot;
   private int postRestoreTicks;
   private boolean swapping;
   private int oldSlot = -1;

   private void onPreTick(PlayerEventBj var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.player != null && var2.level != null) {
         if (this.suppressTicks > 0) {
            this.suppressTicks--;
            suppressHeldItemTooltip(var2);
         }

         if (this.postRestoreTicks > 0) {
            this.postRestoreTicks--;
            suppressHeldItemTooltip(var2);
            if (this.postRestoreTicks == 0) {
               this.visualSlot = -1;
            }
         }

         if (!RecoveredEeClass.INSTANCE.method9()) {
            if (var2.hitResult instanceof BlockHitResult var3 && var2.options.keyAttack.isDown()) {
               BlockState var10 = var2.level.getBlockState(var3.getBlockPos());
               int var5 = this.findBestSlot(var10);
               if (var5 != -1) {
                  this.swapping = true;
                  if (this.oldSlot == -1) {
                     this.oldSlot = var2.player.getInventory().getSelectedSlot();
                  }

                  if (var5 != this.oldSlot) {
                     int var6 = this.visualSlot != this.oldSlot ? 1 : 0;
                     this.visualSlot = this.oldSlot;
                     if (var6 != 0) {
                        RecoveredRoClass.hold(this.oldSlot, 8);
                     } else {
                        RecoveredRoClass.refresh(8);
                     }
                  } else {
                     this.visualSlot = -1;
                  }

                  this.suppressTicks = 4;
                  this.postRestoreTicks = 0;
                  suppressHeldItemTooltip(var2);
                  this.swapToSlot(var5);
               }
            } else if (this.swapping) {
               this.restoreSlot(var2);
            }
         }
      }
   }

   private static int getEfficiencyLevel(ItemStack var0) {
      ItemEnchantments var1 = EnchantmentHelper.getEnchantmentsForCrafting(var0);

      for (Entry<Holder<Enchantment>> var3 : var1.entrySet()) {
         String var4 = var3.getKey().unwrapKey().map(var0x -> var0x.identifier().getPath()).orElse("");
         if ("efficiency".equals(var4)) {
            return var3.getIntValue();
         }
      }

      return 0;
   }

   private void restoreSlot(Minecraft var1) {
      int var2 = this.oldSlot;
      this.swapToSlot(var2);
      if (var2 >= 0 && var2 < 9) {
         this.visualSlot = var2;
         this.postRestoreTicks = 10;
         RecoveredRoClass.hold(var2, 10);
      } else {
         this.visualSlot = -1;
      }

      this.suppressTicks = 6;
      suppressHeldItemTooltip(var1);
      this.oldSlot = -1;
      this.swapping = false;
   }

   @Override
   public void onDisable() {
      this.oldSlot = -1;
      this.swapping = false;
      this.visualSlot = -1;
      this.postRestoreTicks = 0;
      this.suppressTicks = Math.max(this.suppressTicks, 4);
      suppressHeldItemTooltip(Minecraft.getInstance());
      super.onDisable();
   }

   public static boolean shouldSuppressHeldItemTooltip() {
      return INSTANCE.isEnabled() && (INSTANCE.swapping || INSTANCE.suppressTicks > 0 || INSTANCE.visualSlot != -1 || INSTANCE.postRestoreTicks > 0);
   }

   public int findBestSlot(BlockState var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player == null) {
         return -1;
      }

      if (var1.is(Blocks.COBWEB)) {
         int var3 = this.findEfficiencyShearsSlot(5);
         if (var3 != -1) {
            return var3;
         }
      }

      int var11 = -1;
      float var4 = 1.0F;

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = var2.player.getInventory().getItem(var5);
         if (!var6.isEmpty()) {
            float var7 = RecoveredEmClass.destroySpeed(var6, var1);
            if (var7 > var4) {
               var4 = var7;
               var11 = var5;
            }
         }
      }

      return var11;
   }

   private AutoToolModule() {
      super("AutoTool", "Берёт из хотбара самый быстрый предмет для ломания", Category.PLAYER);
      this.visualSlot = -1;
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
   }

   private void swapToSlot(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 >= 0 && var1 <= 8 && var2.player != null) {
         var2.player.getInventory().setSelectedSlot(var1);
      }
   }

   private static void suppressHeldItemTooltip(Minecraft var0) {
      if (var0.gui != null) {
         HudMixin_k var1 = (HudMixin_k)var0.gui.hud;
         var1.skycore$setOverlayMessageTime(0);
         var1.skycore$setToolHighlightTimer(0);
      }
   }

   private int findEfficiencyShearsSlot(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player == null) {
         return -1;
      }

      int var3 = -1;
      int var4 = var1 - 1;

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = var2.player.getInventory().getItem(var5);
         if (var6.is(Items.SHEARS)) {
            int var7 = getEfficiencyLevel(var6);
            if (var7 > var4) {
               var4 = var7;
               var3 = var5;
            }
         }
      }

      return var3;
   }

   public static int getVisualSlot() {
      return !INSTANCE.isEnabled() ? -1 : INSTANCE.visualSlot;
   }
}
