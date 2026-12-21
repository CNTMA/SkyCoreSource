package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import ru.skycore.mixin.LivingEntityMixin_p;
import ru.skycore.mixin.MinecraftMixin_s;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;

public final class NoDelayModule extends Module {
   public static final NoDelayModule INSTANCE = new NoDelayModule();
   private final BooleanSetting fastExp;
   private final BooleanSetting blocks;
   private final BooleanSetting jumps = this.add(new BooleanSetting("Jumps", true));

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null) {
         if (this.jumps.get()) {
            ((LivingEntityMixin_p)var2).skycore$setNoJumpDelay(0);
         }

         this.prepareHeldUse(var1);
      }
   }

   private NoDelayModule() {
      super("No Delay", "Removes jump delay and held-right-click block placement delay", Category.PLAYER);
      this.blocks = this.add(new BooleanSetting("Blocks", false));
      this.fastExp = this.add(new BooleanSetting("Fast EXP", true));
   }

   public void prepareHeldUse(Minecraft var1) {
      if (this.isEnabled()
         && var1 != null
         && var1.player != null
         && var1.level != null
         && var1.gameMode != null
         && var1.options != null
         && var1.gui.screen() == null
         && var1.gui.overlay() == null
         && var1.options.keyUse.isDown()) {
         LocalPlayer var2 = var1.player;
         if (var2.connection != null && !var2.isSpectator() && var2.isAlive() && !var2.isUsingItem() && !var2.isHandsBusy()) {
            int var3 = !(var2.getMainHandItem().getItem() instanceof BlockItem) && !(var2.getOffhandItem().getItem() instanceof BlockItem) ? 0 : 1;
            int var4 = this.blocks.get() && var3 != 0 && var1.hitResult instanceof BlockHitResult ? 1 : 0;
            int var5 = this.fastExp.get() && var2.getMainHandItem().is(Items.EXPERIENCE_BOTTLE) ? 1 : 0;
            if (var4 != 0 || var5 != 0) {
               ((MinecraftMixin_s)var1).skycore$setRightClickDelay(0);
            }
         }
      }
   }
}
