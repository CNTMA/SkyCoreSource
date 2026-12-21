package ru.skycore.module.combat;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.CancellablePlayerEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredTtClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class AutoSpearModule_cp extends Module {
   private Object world;
   private final ModeSetting spearMode;
   public static final AutoSpearModule_cp INSTANCE = new AutoSpearModule_cp();
   private int boostTicks;
   private boolean corrected;
   private int ticks;
   private final DoubleSetting boostMaxBps;
   private AutoSpearModule_cp.Stage stage;
   private static final double REPOSITION_DISTANCE = 0.3;
   private static final double VSTEP = 5.0;
   private final DoubleSetting range = this.add(new DoubleSetting("Target Range", 32.0, 6.0, 64.0, 1.0));
   private boolean lowHpRequested;
   private boolean boostTakeoffSent;
   private double cruiseY;
   private String requestedName;
   private static final double ATTACK_ABOVE_TARGET = 3.0;
   private int oldSlot;
   private boolean releasingSpear;
   private boolean wasFlying;
   private Vec3 chargeOrigin;
   private boolean holdingSpear;
   private Vec3 chargedVelocity;
   private static final double ASCENT_HEIGHT = 50.0;
   private double lastBoostDistance;
   private static final double HSTEP = 4.5;
   private static final double HORIZONTAL_EPSILON = 0.08;
   private UUID targetId;

   private void onStopUsingItem(CancellablePlayerEvent var1) {
      if (this.isEnabled()
         && this.holdingSpear
         && !this.releasingSpear
         && this.stage != AutoSpearModule_cp.Stage.ESCAPE
         && var1.player() == Minecraft.getInstance().player) {
         var1.cancel();
      }
   }

   public Vec3 onGlidingVelocity(Vec3 var1) {
      if (!this.isBoosting()) {
         return var1;
      }

      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null || !var2.isFallFlying()) {
         return var1;
      }

      if (this.stage == AutoSpearModule_cp.Stage.BOOST_CHARGE) {
         return Vec3.ZERO;
      }

      if (this.stage == AutoSpearModule_cp.Stage.BOOST_ESCAPE) {
         return new Vec3(var1.x, Math.max(var1.y, 0.11), var1.z);
      }

      Player var3 = this.getTarget(var2);
      if (var3 == null) {
         return var1;
      }

      double var4 = Math.min(this.boostMaxBps.get() / 20.0, Math.max(var1.horizontalDistance(), this.chargedVelocity.horizontalDistance()));
      double var6 = Math.min(2.0, var2.distanceTo(var3) / Math.max(1.0, var4));
      Vec3 var8 = var3.getBoundingBox().getCenter().add(var3.getDeltaMovement().scale(var6)).subtract(var2.getEyePosition());
      double var9 = Math.hypot(var8.x, var8.z);
      if (var9 < 0.001) {
         return var1;
      }

      double var11 = var8.x / var9 * var4;
      double var13 = var8.z / var9 * var4;
      double var15 = 0.36;
      double var17 = var1.x + (var11 - var1.x) * var15;
      double var19 = var1.z + (var13 - var1.z) * var15;
      double var21 = Math.hypot(var17, var19);
      double var23 = this.boostMaxBps.get() / 20.0;
      if (var21 > var23 && var21 > 0.0) {
         var17 *= var23 / var21;
         var19 *= var23 / var21;
      }

      double var25 = Math.max(-0.85, Math.min(0.25, var8.y * 0.06));
      double var27 = var1.y + (var25 - var1.y) * 0.3;
      return new Vec3(var17, var27, var19);
   }

   private Player findLowHpTarget(LocalPlayer var1) {
      Player var2 = null;
      double var3 = Double.MAX_VALUE;
      double var5 = this.range.get() * this.range.get();

      for (Player var8 : var1.level().players()) {
         if (valid(var1, var8) && !(var8.distanceToSqr(var1) > var5)) {
            double var9 = var8.getHealth() + var8.getAbsorptionAmount();
            if (var2 == null || var9 < var3 || var9 == var3 && var8.distanceToSqr(var1) < var2.distanceToSqr(var1)) {
               var2 = var8;
               var3 = var9;
            }
         }
      }

      return var2;
   }

   private AutoSpearModule_cp() {
      super("Auto Spear", "Fly to a player and strike with a spear, then escape upward", Category.COMBAT);
      this.spearMode = this.add(new ModeSetting("Режим копья", "Обычный", "Обычный", "Разгон"));
      this.boostMaxBps = this.add(new DoubleSetting("Скорость запуска BPS", 55.0, 50.0, 60.0, 5.0));
      this.chargedVelocity = Vec3.ZERO;
      this.lastBoostDistance = Double.POSITIVE_INFINITY;
      this.oldSlot = -1;
      this.stage = AutoSpearModule_cp.Stage.IDLE;
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onCorrection);
      SkycoreClient.events().subscribe(CancellablePlayerEvent.class, this::onStopUsingItem);
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         if (this.isEnabled()) {
            this.requestedName = null;
            this.lowHpRequested = false;
            this.resetFlight();
         }
      });
   }

   @Override
   public void onEnable() {
      this.lowHpRequested = false;
      this.requestedName = null;
      this.resetFlight();
      RecoveredQqClass.displayInfo("SpearExploit: enabled. Use .kill <nick> to select a target");
   }

   private static boolean valid(LocalPlayer var0, Player var1) {
      return var1 != var0
         && var1.isAlive()
         && !var1.isSpectator()
         && !AntiBotModule.isBot(var1)
         && !RecoveredUeClass.INSTANCE.isFriend(var1.getGameProfile().name())
         && hasHighTierArmor(var1);
   }

   private static boolean spear(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && BuiltInRegistries.ITEM.getKey(var0.getItem()).getPath().endsWith("_spear");
   }

   private Player getTarget(LocalPlayer var1) {
      if (this.targetId == null) {
         return null;
      }

      for (Player var3 : var1.level().players()) {
         if (var3.getUUID().equals(this.targetId) && valid(var1, var3)) {
            return var3;
         }
      }

      return null;
   }

   private void moveVertical(LocalPlayer var1, double var2) {
      double var4 = var2 - var1.getY();
      double var6 = Math.copySign(Math.min(5.0, Math.abs(var4)), var4);
      this.move(var1, var1.position().add(0.0, var6, 0.0));
   }

   private void releaseBoost(LocalPlayer var1, Player var2) {
      if (this.holdingSpear && var1.isUsingItem() && spear(var1.getUseItem())) {
         aimAt(var1, var2);
         RecoveredRcClass.sendSilentPacket(
            new PosRot(var1.getX(), var1.getY(), var1.getZ(), var1.getYRot(), var1.getXRot(), var1.onGround(), var1.horizontalCollision)
         );
         this.releaseSpear(var1);
         this.boostTicks = 0;
         this.stage = AutoSpearModule_cp.Stage.BOOST_ESCAPE;
      } else {
         this.fail("Auto Spear: копьё больше не заряжено");
      }
   }

   public void cancelKill() {
      this.lowHpRequested = false;
      this.requestedName = null;
      this.resetFlight();
      RecoveredQqClass.displayInfo("SpearExploit: target cleared");
   }

   private static int spearSlot(LocalPlayer var0) {
      for (int var1 = 0; var1 < 9; var1++) {
         if (spear(var0.getInventory().getItem(var1))) {
            return var1;
         }
      }

      return -1;
   }

   private void fail(String var1) {
      RecoveredQqClass.displayError(var1);
      this.requestedName = null;
      this.lowHpRequested = false;
      this.resetFlight();
   }

   private static boolean hasHighTierArmor(Player var0) {
      for (EquipmentSlot var4 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         Item var5 = var0.getItemBySlot(var4).getItem();

         int var6 = switch (var4) {
            case HEAD -> var5 != Items.DIAMOND_HELMET && var5 != Items.NETHERITE_HELMET ? 0 : 1;
            case CHEST -> var5 != Items.DIAMOND_CHESTPLATE && var5 != Items.NETHERITE_CHESTPLATE ? 0 : 1;
            case LEGS -> var5 != Items.DIAMOND_LEGGINGS && var5 != Items.NETHERITE_LEGGINGS ? 0 : 1;
            case FEET -> var5 != Items.DIAMOND_BOOTS && var5 != Items.NETHERITE_BOOTS ? 0 : 1;
            default -> 0;
         };
         if (var6 == 0) {
            return false;
         }
      }

      return true;
   }

   public boolean isBoosting() {
      return this.isEnabled()
         && (
            this.stage == AutoSpearModule_cp.Stage.BOOST_CHARGE
               || this.stage == AutoSpearModule_cp.Stage.BOOST_LAUNCH
               || this.stage == AutoSpearModule_cp.Stage.BOOST_ESCAPE
         );
   }

   private boolean clearPath(LocalPlayer var1, Vec3 var2) {
      Vec3 var3 = var1.position();
      int var4 = Math.max(1, (int)Math.ceil(var3.distanceTo(var2) / 0.4));

      for (int var5 = 1; var5 <= var4; var5++) {
         Vec3 var6 = var3.lerp(var2, (double)var5 / var4);
         if (!var1.level().noCollision(var1, var1.getDimensions(Pose.STANDING).makeBoundingBox(var6))) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (this.stage == AutoSpearModule_cp.Stage.IDLE) {
         if ((this.requestedName != null || this.lowHpRequested) && var2 != null && var2.isAlive() && var1.level != null) {
            Player var18 = this.lowHpRequested ? this.findLowHpTarget(var2) : this.findNamedTarget(var2, this.requestedName);
            if (var18 != null) {
               this.requestedName = null;
               this.lowHpRequested = false;
               this.beginFlight(var2, var18);
            }
         }
      } else if (var2 != null && var1.level == this.world && var2.isAlive() && !this.corrected) {
         if ((
               this.stage == AutoSpearModule_cp.Stage.BOOST_TAKEOFF
                  || this.stage == AutoSpearModule_cp.Stage.BOOST_CHARGE
                  || this.stage == AutoSpearModule_cp.Stage.BOOST_LAUNCH
                  || this.stage == AutoSpearModule_cp.Stage.BOOST_ESCAPE
                  || var2.getAbilities().mayfly
                  || var2.isCreative()
            )
            && ++this.ticks <= 1200) {
            if (this.stage == AutoSpearModule_cp.Stage.ESCAPE
               || this.stage == AutoSpearModule_cp.Stage.BOOST_ESCAPE
               || this.holdingSpear && var2.isUsingItem() && spear(var2.getUseItem())) {
               Player var3 = this.getTarget(var2);
               if (var3 == null && this.stage != AutoSpearModule_cp.Stage.ESCAPE && this.stage != AutoSpearModule_cp.Stage.BOOST_ESCAPE) {
                  this.fail("SpearExploit: target lost");
               } else {
                  if (var3 != null) {
                     aimAt(var2, var3);
                  }

                  switch (this.stage) {
                     case ASCEND:
                        if (Math.abs(var2.getY() - this.cruiseY) <= 0.08) {
                           this.stage = AutoSpearModule_cp.Stage.CRUISE;
                        } else {
                           this.moveVertical(var2, this.cruiseY);
                        }
                        break;
                     case DESCEND:
                        double var21 = var3.getX() - var2.getX();
                        double var23 = var3.getZ() - var2.getZ();
                        double var25 = Math.hypot(var21, var23);
                        if (var25 <= 0.08) {
                           this.move(var2, new Vec3(var3.getX(), this.cruiseY, var3.getZ()));
                           if (this.isEnabled()) {
                              this.stage = AutoSpearModule_cp.Stage.DESCEND;
                           }
                        } else {
                           double var27 = Math.min(4.5, var25) / var25;
                           this.move(var2, new Vec3(var2.getX() + var21 * var27, this.cruiseY, var2.getZ() + var23 * var27));
                        }
                        break;
                     case ESCAPE:
                        double var20 = var3.getY() + 3.0;
                        if (var20 > this.cruiseY) {
                           this.fail("SpearExploit: target too high for approach");
                        } else {
                           double var22 = var3.getX() - var2.getX();
                           double var24 = var3.getZ() - var2.getZ();
                           double var26 = Math.hypot(var22, var24);
                           double var28 = var20 - var2.getY();
                           if (eyeDistance(var2, var3) <= 4.4 && eyeDistance(var2, var3) >= 2.0 && var2.getY() >= var3.getY() + 1.5) {
                              this.stage = AutoSpearModule_cp.Stage.ATTACK;
                              break;
                           }

                           double var29 = var26 < 0.001 ? 0.0 : Math.min(4.5, var26) / var26;
                           this.move(
                              var2,
                              new Vec3(
                                 var2.getX() + var22 * var29, var2.getY() + Math.copySign(Math.min(5.0, Math.abs(var28)), var28), var2.getZ() + var24 * var29
                              )
                           );
                        }
                        break;
                     case ATTACK:
                        if (!(eyeDistance(var2, var3) > 4.4) && !(eyeDistance(var2, var3) < 2.0)) {
                           this.releaseAndAscend(var1, var2, var3);
                           break;
                        }

                        this.stage = AutoSpearModule_cp.Stage.DESCEND;
                        break;
                     case IDLE:
                        if (var2.getY() >= this.cruiseY - 0.08) {
                           RecoveredQqClass.displayInfo("SpearExploit: finished, awaiting .kill <nick>");
                           this.resetFlight();
                        } else {
                           this.moveVertical(var2, this.cruiseY);
                        }
                        break;
                     case CRUISE:
                        if (var2.isFallFlying()) {
                           this.stage = AutoSpearModule_cp.Stage.BOOST_CHARGE;
                           this.boostTicks = 0;
                           this.chargedVelocity = Vec3.ZERO;
                           this.chargeOrigin = var2.position();
                           var2.setDeltaMovement(Vec3.ZERO);
                        } else if (this.ticks > 36) {
                           this.fail("Auto Spear: сервер не разрешил планирование");
                        } else if (var2.onGround()) {
                           var2.jumpFromGround();
                        } else if (!this.boostTakeoffSent && this.ticks >= 2 && var2.connection != null) {
                           var2.connection.send(new ServerboundPlayerCommandPacket(var2, Action.START_FALL_FLYING));
                           var2.startFallFlying();
                           this.boostTakeoffSent = true;
                        }
                        break;
                     case BOOST_TAKEOFF:
                        if (!var2.isFallFlying()) {
                           this.fail("Auto Spear: планирование прервано до запуска");
                        } else if (this.chargeOrigin != null && var2.position().distanceTo(this.chargeOrigin) > 0.8) {
                           this.fail("Auto Spear: не удалось удержать позицию разгона");
                        } else {
                           this.boostTicks++;
                           double var19 = RecoveredTtClass.startAccelerationFactor(this.boostTicks, 0.5, 0.22);
                           Vec3 var6 = RecoveredTtClass.accelerate(this.chargedVelocity, var2.getYRot(), 100.0 * var19, this.boostMaxBps.get());
                           this.chargedVelocity = new Vec3(var6.x, 0.0, var6.z);
                           var2.setDeltaMovement(Vec3.ZERO);
                           if (this.chargedVelocity.horizontalDistance() * 20.0 >= this.boostMaxBps.get() - 0.05) {
                              Vec3 var7 = var3.getBoundingBox().getCenter().subtract(var2.getEyePosition());
                              if (var7.lengthSqr() < 0.001) {
                                 this.fail("Auto Spear: цель слишком близко для запуска");
                              } else {
                                 double var8 = Math.hypot(var7.x, var7.z);
                                 if (var8 < 0.001) {
                                    this.fail("Auto Spear: нет горизонтального направления запуска");
                                 } else {
                                    double var10 = this.chargedVelocity.horizontalDistance();
                                    double var12 = var7.x / var8 * var10;
                                    double var14 = var7.z / var8 * var10;
                                    double var16 = Math.max(-0.6, Math.min(0.2, var7.y * 0.1));
                                    this.stage = AutoSpearModule_cp.Stage.BOOST_LAUNCH;
                                    this.boostTicks = 0;
                                    this.lastBoostDistance = Double.POSITIVE_INFINITY;
                                    var2.setDeltaMovement(new Vec3(var12, var16, var14));
                                    RecoveredQqClass.displayInfo("Auto Spear: разгон " + (int)Math.round(var10 * 20.0) + " BPS — вылет!");
                                 }
                              }
                           } else if (this.boostTicks > 100) {
                              this.fail("Auto Spear: скорость запуска не набрана");
                           }
                        }
                        break;
                     case BOOST_CHARGE:
                        if (!var2.isFallFlying()) {
                           this.fail("Auto Spear: планирование остановлено во время рывка");
                           break;
                        }

                        this.boostTicks++;
                        double var4 = eyeDistance(var2, var3);
                        if (!(var4 <= 2.9) && (!(var4 <= 4.0) || !(var4 > this.lastBoostDistance + 0.25))) {
                           if (this.boostTicks > 100) {
                              this.fail("Auto Spear: цель не достигнута после разгона");
                           }
                        } else {
                           this.releaseBoost(var2, var3);
                        }

                        this.lastBoostDistance = var4;
                        break;
                     case BOOST_LAUNCH:
                        if (++this.boostTicks >= 14 || !var2.isFallFlying()) {
                           RecoveredQqClass.displayInfo("Auto Spear: разгон завершён, ожидаю .kill");
                           this.resetFlight();
                        }
                  }

                  if (this.isEnabled() && var3 != null) {
                     aimAt(var2, var3);
                  }
               }
            } else {
               this.fail("SpearExploit: spear charge interrupted");
            }
         } else {
            this.fail("SpearExploit: flight permission lost or timeout");
         }
      } else {
         this.fail(this.corrected ? "SpearExploit: Grim/server rollback" : "SpearExploit: world changed");
      }
   }

   private static double horizontalDistance(LocalPlayer var0, Player var1) {
      return Math.hypot(var1.getX() - var0.getX(), var1.getZ() - var0.getZ());
   }

   private void onCorrection(PacketEventBe var1) {
      if (this.isEnabled() && this.stage != AutoSpearModule_cp.Stage.IDLE && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.corrected = true;
      }
   }

   private void releaseSpear(LocalPlayer var1) {
      if (this.holdingSpear && var1 != null && var1.isUsingItem() && spear(var1.getUseItem()) && Minecraft.getInstance().gameMode != null) {
         this.releasingSpear = true;

         try {
            Minecraft.getInstance().gameMode.releaseUsingItem(var1);
         } finally {
            this.releasingSpear = false;
         }
      }

      this.holdingSpear = false;
   }

   public boolean requestLowHp() {
      if (this.isEnabled() && this.stage == AutoSpearModule_cp.Stage.IDLE) {
         this.requestedName = null;
         this.lowHpRequested = true;
         RecoveredQqClass.displayInfo("Auto Spear: поиск минимального HP в алмазной/незеритовой броне");
         return true;
      } else {
         RecoveredQqClass.displayError("Auto Spear: включи модуль и дождись окончания полёта");
         return false;
      }
   }

   private static void aimAt(LocalPlayer var0, Player var1) {
      Vec3 var2 = var1.getBoundingBox().getCenter().subtract(var0.getEyePosition());
      var0.setYRot((float)(Math.toDegrees(Math.atan2(var2.z, var2.x)) - 90.0));
      var0.setXRot((float)(-Math.toDegrees(Math.atan2(var2.y, Math.hypot(var2.x, var2.z)))));
   }

   public boolean requestKill(String var1) {
      if (!this.isEnabled()) {
         RecoveredQqClass.displayError("SpearExploit: enable the module before using .kill");
         return false;
      }

      if (this.stage != AutoSpearModule_cp.Stage.IDLE) {
         RecoveredQqClass.displayError("SpearExploit: flight already running. Use .kill off to cancel");
         return false;
      }

      if (var1 != null && var1.matches("[A-Za-z0-9_]{3,16}")) {
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var2 != null && var1.equalsIgnoreCase(var2.getGameProfile().name())) {
            RecoveredQqClass.displayError("SpearExploit: cannot target yourself");
            return false;
         } else {
            this.requestedName = var1;
            this.lowHpRequested = false;
            RecoveredQqClass.displayInfo("SpearExploit: waiting for " + var1 + " within " + this.range.get().intValue() + " blocks");
            return true;
         }
      } else {
         RecoveredQqClass.displayError("SpearExploit: invalid player nickname");
         return false;
      }
   }

   private void resetFlight() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      this.releaseSpear(var1);
      if (var1 != null && this.wasFlying && var1.getAbilities().mayfly && !var1.getAbilities().flying) {
         var1.getAbilities().flying = true;
         var1.onUpdateAbilities();
      }

      if (var1 != null && this.oldSlot >= 0 && this.oldSlot < 9) {
         var1.getInventory().setSelectedSlot(this.oldSlot);
      }

      this.oldSlot = -1;
      this.targetId = null;
      this.world = null;
      this.stage = AutoSpearModule_cp.Stage.IDLE;
      this.ticks = 0;
      this.corrected = false;
      this.holdingSpear = false;
      this.releasingSpear = false;
      this.boostTakeoffSent = false;
      this.boostTicks = 0;
      this.chargedVelocity = Vec3.ZERO;
      this.chargeOrigin = null;
      this.lastBoostDistance = Double.POSITIVE_INFINITY;
      this.wasFlying = false;
   }

   private Player findNamedTarget(LocalPlayer var1, String var2) {
      double var3 = this.range.get() * this.range.get();

      for (Player var6 : var1.level().players()) {
         if (var6.getGameProfile().name().equalsIgnoreCase(var2) && valid(var1, var6) && var6.distanceToSqr(var1) <= var3) {
            return var6;
         }
      }

      return null;
   }

   @Override
   public void onDisable() {
      this.lowHpRequested = false;
      this.requestedName = null;
      this.resetFlight();
   }

   private static double eyeDistance(LocalPlayer var0, Player var1) {
      Vec3 var2 = var0.getEyePosition();
      AABB var3 = var1.getBoundingBox();
      return var2.distanceTo(
         new Vec3(
            Math.max(var3.minX, Math.min(var2.x, var3.maxX)),
            Math.max(var3.minY, Math.min(var2.y, var3.maxY)),
            Math.max(var3.minZ, Math.min(var2.z, var3.maxZ))
         )
      );
   }

   private void move(LocalPlayer var1, Vec3 var2) {
      if (!this.clearPath(var1, var2)) {
         this.fail("SpearExploit: route blocked");
      } else {
         var1.setPos(var2.x, var2.y, var2.z);
         var1.setDeltaMovement(Vec3.ZERO);
         var1.fallDistance = 0.0;
      }
   }

   private void beginFlight(LocalPlayer var1, Player var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var1.connection != null && var3.gameMode != null) {
         boolean var4 = this.spearMode.is("Разгон");
         if (var4 && var1.getItemBySlot(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
            this.fail("Auto Spear: для режима Разгон нужны надетые элитры");
         } else if (!var4 && !var1.getAbilities().mayfly && !var1.isCreative()) {
            this.fail("SpearExploit: server /fly required");
         } else {
            int var5 = spearSlot(var1);
            if (var5 == -1) {
               this.fail("SpearExploit: put a spear in your hotbar");
            } else {
               this.cruiseY = var1.getY() + 50.0;
               if (var4 || !(this.cruiseY > var3.level.getMaxY() - 3.0) && !(this.cruiseY < var2.getY() + 3.0)) {
                  this.oldSlot = var1.getInventory().getSelectedSlot();
                  var1.getInventory().setSelectedSlot(var5);
                  this.wasFlying = var1.getAbilities().flying;
                  if (var4 && this.wasFlying) {
                     var1.getAbilities().flying = false;
                     var1.onUpdateAbilities();
                  }

                  if (!var4 && !var1.getAbilities().flying) {
                     var1.getAbilities().flying = true;
                     var1.onUpdateAbilities();
                  }

                  this.targetId = var2.getUUID();
                  this.world = var3.level;
                  this.ticks = 0;
                  this.corrected = false;
                  this.stage = var4 ? AutoSpearModule_cp.Stage.BOOST_TAKEOFF : AutoSpearModule_cp.Stage.ASCEND;
                  this.chargedVelocity = Vec3.ZERO;
                  this.chargeOrigin = null;
                  this.boostTicks = 0;
                  this.boostTakeoffSent = false;
                  this.lastBoostDistance = Double.POSITIVE_INFINITY;
                  if (var3.gameMode.useItem(var1, InteractionHand.MAIN_HAND).consumesAction() && var1.isUsingItem() && spear(var1.getUseItem())) {
                     this.holdingSpear = true;
                     RecoveredQqClass.displayInfo("SpearExploit: flying to " + var2.getGameProfile().name());
                  } else {
                     this.fail("SpearExploit: failed to charge spear");
                  }
               } else {
                  this.fail("SpearExploit: no room for 50-block ascent");
               }
            }
         }
      } else {
         this.fail("SpearExploit: connection unavailable");
      }
   }

   private void releaseAndAscend(Minecraft var1, LocalPlayer var2, Player var3) {
      if (var1.gameMode != null && this.holdingSpear && var2.isUsingItem() && spear(var2.getUseItem())) {
         double var4 = eyeDistance(var2, var3);
         if (!(var4 < 2.0) && !(var4 > 4.4)) {
            Vec3 var6 = var2.position().add(0.0, 5.0, 0.0);
            if (!(var6.y > var2.level().getMaxY() - 1) && this.clearPath(var2, var6)) {
               aimAt(var2, var3);
               Vec3 var7 = var3.getBoundingBox().getCenter().subtract(var2.getEyePosition()).normalize();
               if (var2.getLookAngle().dot(var7) < 0.99) {
                  this.fail("SpearExploit: aim not aligned");
               } else {
                  RecoveredRcClass.sendSilentPacket(
                     new PosRot(var2.getX(), var2.getY(), var2.getZ(), var2.getYRot(), var2.getXRot(), var2.onGround(), var2.horizontalCollision)
                  );
                  this.releaseSpear(var2);
                  RecoveredRcClass.sendSilentPacket(new Pos(var6.x, var6.y, var6.z, false, false));
                  var2.setPos(var6.x, var6.y, var6.z);
                  var2.setDeltaMovement(Vec3.ZERO);
                  var2.fallDistance = 0.0;
                  this.stage = AutoSpearModule_cp.Stage.ESCAPE;
               }
            } else {
               this.fail("SpearExploit: cannot escape upward");
            }
         } else {
            this.fail("SpearExploit: outside charge spear reach");
         }
      } else {
         this.fail("SpearExploit: spear charge ended");
      }
   }

   public enum Stage {
      BOOST_ESCAPE,
      ASCEND,
      DESCEND,
      ESCAPE,
      ATTACK,
      IDLE,
      CRUISE,
      BOOST_TAKEOFF,
      BOOST_CHARGE,
      BOOST_LAUNCH;

      Stage() {
      }
   }
}
