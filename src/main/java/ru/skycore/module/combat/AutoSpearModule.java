package ru.skycore.module.combat;

import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.FlightModule;
import ru.skycore.recovered.RecoveredCoClass;
import ru.skycore.recovered.RecoveredDbClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.NumberSetting;

public final class AutoSpearModule extends Module {
   private static final double PASS_THROUGH_DEPTH = 4.0;
   private final KeybindSetting targetBind = this.add(new KeybindSetting("Захват цели", -1));
   private static final double MAX_ATTACK_DISTANCE = 15.0;
   private static final double MOVEMENT_STEP = 5.0;
   private Player target;
   public static final AutoSpearModule INSTANCE = new AutoSpearModule();
   private Vec3 attackOrigin;
   private boolean useKeyWasDown;
   private int attemptCooldown;
   private int previousSlot;
   private boolean targetRecentlyStabbed;
   private static final int ATTEMPT_COOLDOWN_TICKS = 30;
   private AutoSpearModule.Stage stage;
   private boolean holdingUse;
   private Vec3 attackDestination;
   private final NumberSetting targetDistance = this.add(
      new NumberSetting("Дистанция до игрока", "Максимальная дистанция поиска и удержания цели", 100.0, 1.0, 100.0, 1.0, " блоков")
   );
   private static final double MAX_ATTACK_DISTANCE_SQR = 225.0;
   private Vec3 attackEyeOrigin;

   private void resetTargetState() {
      this.previousSlot = -1;
      this.useKeyWasDown = false;
      this.holdingUse = false;
      this.targetRecentlyStabbed = false;
      this.attackDestination = null;
      this.attackOrigin = null;
      this.attackEyeOrigin = null;
      this.attemptCooldown = 0;
      this.target = null;
      this.stage = AutoSpearModule.Stage.PREPARE;
   }

   private void beginTargeting(Minecraft var1, LocalPlayer var2) {
      if (FlightModule.INSTANCE.isEnabled() && var2.getAbilities().flying) {
         int var3 = findBestSpearSlot(var2);
         if (var3 < 0) {
            RecoveredQqClass.displayError("AutoSpear: копьё не найдено в хотбаре");
         } else {
            Player var4 = this.findTarget(var2);
            if (var4 == null) {
               RecoveredQqClass.displayWarning("AutoSpear: нет подходящей цели на выбранной дистанции");
            } else {
               if (this.target != null) {
                  this.stopTargeting();
               }

               this.useKeyWasDown = var1.options.keyUse.isDown();
               this.previousSlot = var2.getInventory().getSelectedSlot();
               var2.getInventory().setSelectedSlot(var3);
               this.target = var4;
               this.stage = var2.distanceToSqr(var4) > 225.0 ? AutoSpearModule.Stage.APPROACH : AutoSpearModule.Stage.PREPARE;
               this.attackDestination = null;
               this.attackOrigin = null;
               this.attackEyeOrigin = null;
               this.attemptCooldown = 0;
               this.targetRecentlyStabbed = var2.wasRecentlyStabbed(var4, 10);
               if (this.holdSpearUse(var1, var2)) {
                  RecoveredQqClass.displayInfo("AutoSpear: цель " + var4.getGameProfile().name());
               }
            }
         }
      } else {
         RecoveredQqClass.displayError("AutoSpear: включи Flight и полёт");
      }
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null && var1.gameMode != null) {
         if (FlightModule.INSTANCE.isEnabled() && var2.getAbilities().flying) {
            if (this.target != null) {
               if (!isTargetEligible(var2, this.target)) {
                  RecoveredQqClass.displayWarning("AutoSpear: цель потеряна");
                  this.stopTargeting();
               } else if (!this.isWithinTargetDistance(var2, this.target)) {
                  RecoveredQqClass.displayWarning("AutoSpear: цель вышла за выбранную дистанцию");
                  this.stopTargeting();
               } else if (this.holdSpearUse(var1, var2)) {
                  boolean var3 = var2.wasRecentlyStabbed(this.target, 10);
                  if (this.holdingUse && var3 && !this.targetRecentlyStabbed) {
                     AttackAuraModule var8 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
                     if (var8 != null) {
                        var8.markAutoSpearAttack();
                     }

                     RecoveredQqClass.displayInfo("AutoSpear: удар по " + this.target.getGameProfile().name());
                     this.stopTargeting();
                  } else {
                     this.targetRecentlyStabbed = var3;
                     AttackAuraModule var4 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
                     if (var4 != null) {
                        var4.rotateForAutoSpear(this.target, this.stage == AutoSpearModule.Stage.DIVE);
                     }

                     if (this.stage != AutoSpearModule.Stage.APPROACH && var2.distanceToSqr(this.target) > 225.0) {
                        this.stage = AutoSpearModule.Stage.APPROACH;
                        this.attackDestination = null;
                        this.attackOrigin = null;
                        this.attackEyeOrigin = null;
                        this.attemptCooldown = 0;
                     }

                     if (this.stage == AutoSpearModule.Stage.APPROACH) {
                        Vec3 var10 = this.target.getBoundingBox().getCenter();
                        Vec3 var11 = var2.position().subtract(var10);
                        if (var11.lengthSqr() < 1.0E-6) {
                           var11 = var2.getLookAngle().scale(-1.0);
                        }

                        Vec3 var7 = var10.add(var11.normalize().scale(14.5));
                        moveDirect(var2, var7);
                        if (var2.distanceToSqr(this.target) <= 225.0) {
                           var2.setDeltaMovement(Vec3.ZERO);
                           this.stage = AutoSpearModule.Stage.PREPARE;
                        }
                     } else if (this.stage == AutoSpearModule.Stage.COOLDOWN) {
                        var2.setDeltaMovement(Vec3.ZERO);
                        if (--this.attemptCooldown <= 0) {
                           this.stage = AutoSpearModule.Stage.PREPARE;
                        }
                     } else if (this.stage == AutoSpearModule.Stage.PREPARE) {
                        var2.setDeltaMovement(Vec3.ZERO);
                        int var9 = spearUseTicks(var2);
                        int var6 = spearDamageDelayTicks(var2.getMainHandItem());
                        if (var9 >= var6) {
                           this.attackOrigin = var2.position();
                           this.attackEyeOrigin = var2.getEyePosition();
                           this.attackDestination = attackDestination(this.attackOrigin, this.attackEyeOrigin, this.target);
                           this.stage = AutoSpearModule.Stage.DIVE;
                        }
                     } else {
                        if (this.attackOrigin == null || this.attackEyeOrigin == null) {
                           this.attackOrigin = var2.position();
                           this.attackEyeOrigin = var2.getEyePosition();
                        }

                        Vec3 var5 = attackDestination(this.attackOrigin, this.attackEyeOrigin, this.target);
                        this.attackDestination = var5;
                        moveCapped(var2, var5, this.target.position());
                        if (var2.position().distanceToSqr(var5) <= 0.25) {
                           this.stage = AutoSpearModule.Stage.COOLDOWN;
                           this.attackDestination = null;
                           this.attackOrigin = null;
                           this.attackEyeOrigin = null;
                           this.attemptCooldown = 30;
                        }
                     }
                  }
               }
            }
         } else if (this.target != null) {
            RecoveredQqClass.displayError("AutoSpear: атака остановлена, Flight не активен");
            this.stopTargeting();
         }
      }
   }

   private void stopTargeting() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      int var3 = this.target == null && !this.holdingUse && this.previousSlot < 0 ? 0 : 1;
      if (var3 != 0 && var2 != null) {
         var2.setDeltaMovement(Vec3.ZERO);
         if (this.holdingUse && var2.isUsingItem() && isSpear(var2.getUseItem()) && var1.gameMode != null) {
            var1.gameMode.releaseUsingItem(var2);
         }

         if (this.previousSlot >= 0 && this.previousSlot < 9) {
            var2.getInventory().setSelectedSlot(this.previousSlot);
         }
      }

      if (var3 != 0 && var1.options != null) {
         var1.options.keyUse.setDown(this.useKeyWasDown);
      }

      SkycoreClient.modules().get(AttackAuraModule.class).ifPresent(AttackAuraModule::releaseAutoSpearRotation);
      this.resetTargetState();
   }

   private boolean isWithinTargetDistance(LocalPlayer var1, Player var2) {
      double var3 = this.targetDistance.get();
      return var1.distanceToSqr(var2) <= var3 * var3;
   }

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null || var1.level == null || var1.gameMode == null) {
         RecoveredQqClass.displayError("Сначала зайди в мир");
      } else if (!FlightModule.INSTANCE.isEnabled()) {
         RecoveredQqClass.displayError("AutoSpear работает только с включённым Flight");
      } else if (!var2.getAbilities().flying) {
         RecoveredQqClass.displayError("Для AutoSpear сначала активируй полёт");
      } else if (findBestSpearSlot(var2) < 0) {
         RecoveredQqClass.displayError("Положи копьё в хотбар");
      } else {
         this.resetTargetState();
         if (this.targetBind.get() == -1) {
            RecoveredQqClass.displayWarning("AutoSpear: назначь бинд «Захват цели» в настройках модуля");
         } else {
            RecoveredQqClass.displayInfo("AutoSpear готов: нажми бинд захвата цели");
         }
      }
   }

   private boolean holdSpearUse(Minecraft var1, LocalPlayer var2) {
      if (!isSpear(var2.getMainHandItem())) {
         RecoveredQqClass.displayError("AutoSpear: копьё больше не в основной руке");
         this.stopTargeting();
         return false;
      }

      var1.options.keyUse.setDown(true);
      if (!var2.isUsingItem()) {
         this.holdingUse = var1.gameMode.useItem(var2, InteractionHand.MAIN_HAND).consumesAction();
      } else if (isSpear(var2.getUseItem())) {
         this.holdingUse = true;
      }

      return this.holdingUse;
   }

   private static void moveDirect(LocalPlayer var0, Vec3 var1) {
      Vec3 var2 = var0.position();
      Vec3 var3 = var1.subtract(var2);
      Vec3 var4 = var3.lengthSqr() > 25.0 ? var3.normalize().scale(5.0) : var3;
      var0.setDeltaMovement(var4);
      var0.setPos(var2.x + var4.x, var2.y + var4.y, var2.z + var4.z);
   }

   private static void moveCapped(LocalPlayer var0, Vec3 var1, Vec3 var2) {
      Vec3 var3 = var0.position();
      Vec3 var4 = var1.subtract(var3);
      Vec3 var5 = var4.lengthSqr() > 25.0 ? var4.normalize().scale(5.0) : var4;
      Vec3 var6 = var3.add(var5);
      Vec3 var7 = var6.subtract(var2);
      if (var7.lengthSqr() > 225.0) {
         var6 = var2.add(var7.normalize().scale(15.0));
      }

      var0.setDeltaMovement(var6.subtract(var3));
      var0.setPos(var6.x, var6.y, var6.z);
   }

   private static Vec3 attackDestination(Vec3 var0, Vec3 var1, Player var2) {
      Vec3 var3 = var2.getBoundingBox().getCenter().subtract(var1);
      Vec3 var4 = var3.lengthSqr() > 1.0E-6 ? var3.normalize() : new Vec3(0.0, -1.0, 0.0);
      return var0.add(var4.scale(var3.length() + 4.0));
   }

   private boolean isTargetValid(LocalPlayer var1, Player var2) {
      return isTargetEligible(var1, var2) && this.isWithinTargetDistance(var1, var2);
   }

   private void onMouse(MouseInputEvent var1) {
      if (var1.pressed()) {
         this.handleTargetBind(1000 + var1.button().button());
      }
   }

   private static int spearUseTicks(LocalPlayer var0) {
      return var0.isUsingItem() && isSpear(var0.getUseItem()) ? Math.max(0, var0.getUseItem().getUseDuration(var0) - var0.getUseItemRemainingTicks()) : 0;
   }

   private Player findPriorityTarget(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var2.level != null && !RecoveredCoClass.name().isEmpty()
         ? var2.level.players().stream().filter(var2x -> this.isTargetValid(var1, var2x)).filter(RecoveredCoClass::matches).findFirst().orElse(null)
         : null;
   }

   private static boolean isTargetEligible(LocalPlayer var0, Player var1) {
      return var1 != null
         && var1 != var0
         && var1.isAlive()
         && !var1.isInvulnerable()
         && !AntiBotModule.isBot(var1)
         && !RecoveredUeClass.INSTANCE.isFriend(var1.getGameProfile().name());
   }

   private static int spearDamageDelayTicks(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         if (var1 == Items.NETHERITE_SPEAR) {
            return 8;
         } else if (var1 == Items.DIAMOND_SPEAR) {
            return 10;
         } else if (var1 == Items.IRON_SPEAR) {
            return 12;
         } else if (var1 == Items.COPPER_SPEAR) {
            return 13;
         } else {
            return var1 != Items.STONE_SPEAR && var1 != Items.GOLDEN_SPEAR ? 15 : 14;
         }
      } else {
         return Integer.MAX_VALUE;
      }
   }

   private Player findTarget(LocalPlayer var1) {
      Player var2 = this.findLookTarget(var1);
      if (var2 != null) {
         return var2;
      }

      Player var3 = this.findPriorityTarget(var1);
      if (var3 != null) {
         return var3;
      }

      Minecraft var4 = Minecraft.getInstance();
      return var4.level == null
         ? null
         : var4.level
            .players()
            .stream()
            .filter(var2x -> this.isTargetValid(var1, var2x))
            .min(Comparator.comparingDouble(var1xx -> var1xx.distanceToSqr(var1)))
            .orElse(null);
   }

   private void handleTargetBind(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && this.targetBind.get() != -1
         && var1 == this.targetBind.get()
         && var2.player != null
         && var2.level != null
         && var2.gui.screen() == null) {
         if (this.target != null) {
            this.stopTargeting();
            RecoveredQqClass.displayInfo("AutoSpear: атака остановлена");
         } else {
            this.beginTargeting(var2, var2.player);
         }
      }
   }

   private void onKey(KeyInputEvent var1) {
      if (var1.pressed()) {
         this.handleTargetBind(var1.key().key());
      }
   }

   private Player findLookTarget(LocalPlayer var1) {
      EntityHitResult var2 = RecoveredDbClass.rayCastEntity(
         this.targetDistance.get(), var1.getYRot(), var1.getXRot(), var2x -> var2x instanceof Player var3x && this.isTargetValid(var1, var3x)
      );
      return var2 != null && var2.getEntity() instanceof Player var3 ? var3 : null;
   }

   @Override
   public void onDisable() {
      this.stopTargeting();
   }

   private AutoSpearModule() {
      super("AutoSpear", "Разгон и атака копьём в радиусе 15 блоков", Category.COMBAT);
      this.stage = AutoSpearModule.Stage.PREPARE;
      this.previousSlot = -1;
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
   }

   private static boolean isSpear(ItemStack var0) {
      return spearDamageScore(var0) != Integer.MIN_VALUE;
   }

   private static int findBestSpearSlot(LocalPlayer var0) {
      int var1 = -1;
      int var2 = Integer.MIN_VALUE;

      for (int var3 = 0; var3 < 9; var3++) {
         ItemStack var4 = var0.getInventory().getItem(var3);
         int var5 = spearDamageScore(var4);
         if (var5 > var2) {
            var2 = var5;
            var1 = var3;
         }
      }

      return var2 > Integer.MIN_VALUE ? var1 : -1;
   }

   private static int spearDamageScore(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         if (var1 == Items.NETHERITE_SPEAR) {
            return 700;
         } else if (var1 == Items.DIAMOND_SPEAR) {
            return 600;
         } else if (var1 == Items.IRON_SPEAR) {
            return 500;
         } else if (var1 == Items.COPPER_SPEAR) {
            return 400;
         } else if (var1 == Items.STONE_SPEAR) {
            return 300;
         } else if (var1 == Items.GOLDEN_SPEAR) {
            return 200;
         } else {
            return var1 == Items.WOODEN_SPEAR ? 100 : Integer.MIN_VALUE;
         }
      } else {
         return Integer.MIN_VALUE;
      }
   }

   public enum Stage {
      PREPARE,
      APPROACH,
      COOLDOWN,
      DIVE;

      Stage() {
      }
   }
}
