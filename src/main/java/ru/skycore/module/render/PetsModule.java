package ru.skycore.module.render;

import net.minecraft.client.Minecraft;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredNmClass;
import ru.skycore.recovered.RecoveredNnClass;
import ru.skycore.recovered.RecoveredNoClass;
import ru.skycore.setting.ModeSetting;

public final class PetsModule extends Module {
   private final RecoveredNoClass controller;
   private final ModeSetting pet = this.add(new ModeSetting("Pet", "Dog", "Dog", "Rat", "Dragon", "Spike", "Minun", "Mama ptica", "AngryBird"));
   private final RecoveredNmClass renderer;

   public RecoveredNnClass selectedPet() {
      return RecoveredNnClass.fromLabel(this.pet.get());
   }

   @Override
   public void onDisable() {
      this.controller.reset();
   }

   public PetsModule() {
      super("Pets", "A small companion that follows you", Category.RENDER);
      this.controller = new RecoveredNoClass();
      this.renderer = new RecoveredNmClass();
   }

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null) {
            float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            this.renderer.render(this.selectedPet(), this.controller, var2);
         }
      }
   }

   public void selectPet(RecoveredNnClass var1) {
      if (var1 != null) {
         this.pet.set(var1.label());
         this.controller.reset();
      }
   }

   @Override
   public void onTick() {
      this.controller.tick(this.selectedPet());
   }

   @Override
   public void onEnable() {
      this.controller.reset();
   }
}
