package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.DoubleSetting;

public final class BowNoSlowTestModule extends Module {
   public static final BowNoSlowTestModule INSTANCE = new BowNoSlowTestModule();
   private final DoubleSetting compensation = this.add(new DoubleSetting("Input compensation", 5.0, 1.0, 5.0, 0.25));

   private void onInput(MovementInputEvent var1) {
      if (this.isEnabled()) {
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var2 != null && var2.isUsingItem() && !var2.isPassenger() && !var2.getAbilities().flying) {
            ItemStack var3 = var2.getUseItem();
            if (var3.is(Items.BOW) || var3.is(Items.CROSSBOW)) {
               Vec2 var4 = var1.moveVector();
               if (!(var4.lengthSquared() < 1.0E-6F)) {
                  var1.setMoveVector(var4.scale(this.compensation.get().floatValue()));
               }
            }
         }
      }
   }

   private BowNoSlowTestModule() {
      super("BowNoSlowTest", "Bow/crossbow slowdown regression test", Category.MOVEMENT);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onInput);
   }
}
