package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMmClass;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.StringSetting;

public final class CosmeticsModule extends Module {
   private final StringSetting swordModel;
   private final StringSetting masks;
   private final RecoveredMmClass renderer;
   private final StringSetting sword;
   private final StringSetting backpacks;
   private final ActionSetting openCosmetics = new ActionSetting("Open cosmetics");
   private final StringSetting hats;
   private final StringSetting leftLeg;
   private final StringSetting wings = this.hidden("Cosmetic Wings");
   private final StringSetting leftArm;
   private final StringSetting rightLeg;
   private final StringSetting pets;
   private final StringSetting rightArm;

   public CosmeticsModule.EquippedSnapshot equippedSnapshot() {
      return new CosmeticsModule.EquippedSnapshot(
         this.wings.get(),
         this.backpacks.get(),
         this.hats.get(),
         this.masks.get(),
         this.pets.get(),
         this.leftArm.get(),
         this.rightArm.get(),
         this.leftLeg.get(),
         this.rightLeg.get(),
         this.sword.get(),
         this.swordModel.get(),
         this.isEnabled()
      );
   }

   public RecoveredMmClass renderer() {
      return this.renderer;
   }

   public void select(String var1, String var2) {
      if (var1 != null) {
         String var3 = var2 == null ? "" : var2;
         switch (var1.toLowerCase()) {
            case "wings":
               this.wings.set(var3);
               break;
            case "backpacks":
               this.backpacks.set(var3);
               break;
            case "hats":
               this.hats.set(var3);
               if (!var3.isBlank()) {
                  this.masks.set("");
               }
               break;
            case "masks":
               this.masks.set(var3);
               if (!var3.isBlank()) {
                  this.hats.set("");
               }
               break;
            case "pets":
               this.pets.set(var3);
               break;
            case "left_arm":
               this.leftArm.set(var3);
               if (!var3.isBlank()) {
                  this.rightArm.set("");
               }
               break;
            case "right_arm":
               this.rightArm.set(var3);
               if (!var3.isBlank()) {
                  this.leftArm.set("");
               }
               break;
            case "left_leg":
               this.leftLeg.set(var3);
               if (!var3.isBlank()) {
                  this.rightLeg.set("");
               }
               break;
            case "right_leg":
               this.rightLeg.set(var3);
               if (!var3.isBlank()) {
                  this.leftLeg.set("");
               }
         }
      }
   }

   public void clearEquipped() {
      this.wings.set("");
      this.backpacks.set("");
      this.hats.set("");
      this.masks.set("");
      this.pets.set("");
      this.leftArm.set("");
      this.rightArm.set("");
      this.leftLeg.set("");
      this.rightLeg.set("");
      this.selectSword("", "");
   }

   public String selectedSwordModel() {
      return this.swordModel.get();
   }

   public void selectSword(String var1, String var2) {
      this.sword.set(var1 == null ? "" : var1);
      this.swordModel.set(var2 == null ? "" : var2);
   }

   public float equippedPreviewSpan() {
      return !this.isEnabled()
         ? 2.0F
         : this.renderer
            .previewSpan(
               this.wings.get(),
               this.backpacks.get(),
               this.hats.get(),
               this.masks.get(),
               this.pets.get(),
               this.leftArm.get(),
               this.rightArm.get(),
               this.leftLeg.get(),
               this.rightLeg.get()
            );
   }

   public void restoreEquipped(CosmeticsModule.EquippedSnapshot var1) {
      if (var1 != null) {
         this.clearEquipped();
         this.select("wings", var1.wings());
         this.select("backpacks", var1.backpacks());
         this.select("hats", var1.hats());
         this.select("masks", var1.masks());
         this.select("pets", var1.pets());
         this.select("left_arm", var1.leftArm());
         this.select("right_arm", var1.rightArm());
         this.select("left_leg", var1.leftLeg());
         this.select("right_leg", var1.rightLeg());
         this.selectSword(var1.sword(), var1.swordModel());
         this.setEnabled(var1.enabled());
      }
   }

   public String selected(String var1) {
      if (var1 == null) {
         return "";
      }

      return switch (var1.toLowerCase()) {
         case "wings" -> (String)this.wings.get();
         case "backpacks" -> (String)this.backpacks.get();
         case "hats" -> (String)this.hats.get();
         case "masks" -> (String)this.masks.get();
         case "pets" -> (String)this.pets.get();
         case "left_arm" -> (String)this.leftArm.get();
         case "right_arm" -> (String)this.rightArm.get();
         case "left_leg" -> (String)this.leftLeg.get();
         case "right_leg" -> (String)this.rightLeg.get();
         default -> "";
      };
   }

   public String selectedSword() {
      return this.sword.get();
   }

   public void renderWorld() {
   }

   private StringSetting hidden(String var1) {
      StringSetting var2 = new StringSetting(var1, "", 256);
      var2.visibleWhen(() -> false);
      return var2;
   }

   public void setOpenAction(Runnable var1) {
      this.openCosmetics.action(var1);
   }

   public CosmeticsModule() {
      super("Cosmetics", "Local cosmetics ported from the source client", Category.RENDER);
      this.backpacks = this.hidden("Cosmetic Backpacks");
      this.hats = this.hidden("Cosmetic Hats");
      this.masks = this.hidden("Cosmetic Masks");
      this.pets = this.hidden("Cosmetic Pets");
      this.leftArm = this.hidden("Cosmetic Left Arm");
      this.rightArm = this.hidden("Cosmetic Right Arm");
      this.leftLeg = this.hidden("Cosmetic Left Leg");
      this.rightLeg = this.hidden("Cosmetic Right Leg");
      this.sword = this.hidden("Cosmetic Sword");
      this.swordModel = this.hidden("Cosmetic Sword Model");
      this.renderer = new RecoveredMmClass();
      this.addSettings(
         this.openCosmetics,
         this.wings,
         this.backpacks,
         this.hats,
         this.masks,
         this.pets,
         this.leftArm,
         this.rightArm,
         this.leftLeg,
         this.rightLeg,
         this.sword,
         this.swordModel
      );
   }

   public record EquippedSnapshot(
      String wings,
      String backpacks,
      String hats,
      String masks,
      String pets,
      String leftArm,
      String rightArm,
      String leftLeg,
      String rightLeg,
      String sword,
      String swordModel,
      boolean enabled
   ) {
      public EquippedSnapshot {
      }

      public boolean hasAny() {
         return !this.wings.isBlank()
            || !this.backpacks.isBlank()
            || !this.hats.isBlank()
            || !this.masks.isBlank()
            || !this.pets.isBlank()
            || !this.leftArm.isBlank()
            || !this.rightArm.isBlank()
            || !this.leftLeg.isBlank()
            || !this.rightLeg.isBlank()
            || !this.sword.isBlank()
            || !this.swordModel.isBlank();
      }
   }
}
