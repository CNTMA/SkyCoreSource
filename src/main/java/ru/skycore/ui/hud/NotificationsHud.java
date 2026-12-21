package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;
import ru.skycore.module.Module;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredNeClass;
import ru.skycore.recovered.RecoveredPhClass;
import ru.skycore.recovered.RecoveredUhClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.ui.DraggableElement;

public final class NotificationsHud {
   private static final float WIDTH_SPEED = 18.0F;
   private static final long BREAK_CONFIRM_MS = 250L;
   private static final float STACK_GAP = 6.5F;
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static final long HOLD_MS = 2400L;
   private static final float BADGE_WIDTH = 23.0F;
   private static final float CONTENT_GAP = 5.5F;
   private static final float HEIGHT = 23.5F;
   private static final long EXIT_MS = 240L;
   private long lastFrameAt;
   private boolean suppress;
   private float animatedWidth;
   private final EnumMap<EquipmentSlot, NotificationsHud.ArmorState> armorStates;
   private static final int MAX_NOTIFICATIONS = 5;
   private static final float RADIUS = 12.0F;
   private final DraggableElement draggable = new DraggableElement("notifications", 0.5F, 0.58F).lockAxis(DraggableElement.AxisLock.VERTICAL);
   private static final int ARMOR_WARNING_DURABILITY = 50;
   private static final float PAD_X = 8.0F;
   private static final float SLIDE_DISTANCE = 12.0F;
   private final List<NotificationsHud.Entry> overflowExits;
   private static final long ENTER_MS = 260L;
   private Player trackedPlayer;
   private boolean wasPreview;
   private static final float ICON_SIZE = 10.75F;
   private final List<NotificationsHud.PendingBreak> pendingBreaks;
   private static final float TEXT_SIZE = 9.0F;
   private final List<NotificationsHud.Entry> entries = new ArrayList<>();

   public void tick(Player var1) {
      if (var1 == null) {
         this.resetArmorTracking();
      } else {
         if (this.trackedPlayer != var1) {
            this.resetArmorTracking();
            this.trackedPlayer = var1;
         }

         long var2 = System.nanoTime();
         this.confirmPendingBreaks(var1, var2);

         for (EquipmentSlot var7 : ARMOR_SLOTS) {
            ItemStack var8 = var1.getItemBySlot(var7);
            NotificationsHud.ArmorState var9 = this.armorStates.get(var7);
            if (!var8.isEmpty() && var8.isDamageableItem()) {
               int var10 = Math.max(0, var8.getMaxDamage() - var8.getDamageValue());
               int var11 = var9 != null && var9.item == var8.getItem() ? 1 : 0;
               if (var11 == 0 && var9 != null) {
                  this.queuePossibleBreak(var7, var9, var2);
               }

               int var12 = var11 != 0 && var9.warned ? 1 : 0;
               if (var10 > 50) {
                  var12 = 0;
               } else if (var12 == 0) {
                  this.notifyArmorWarning(var1, var7, var8);
                  var12 = 1;
               }

               this.armorStates.put(var7, new NotificationsHud.ArmorState(var8.getItem(), var8.getDamageValue(), var10, var12 != 0, armorName(var7, var8)));
            } else if (var9 != null) {
               this.queuePossibleBreak(var7, var9, var2);
               this.armorStates.remove(var7);
            }
         }
      }
   }

   private static void drawBlock(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      if (HudPanelStyle.transparent()) {
         RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(HudPanelStyle.background(var6))
            .radius(var4)
            .hudGlow(false)
            .hudPanel(var5, var6)
            .blur(HudPanelStyle.blurRadius(var5), var6)
            .draw();
         HudPanelStyle.drawInvertedPanel(var0, var1, var2, var3, var4, var6);
      } else {
         RecoveredMfClass.rect(var0, var1, var2, var3).color(HudPanelStyle.solidBackground(var6)).radius(var4).hudGlow(false).hudPanel(var5, var6).draw();
         HudPanelStyle.drawInvertedPanel(var0, var1, var2, var3, var4, var6);
      }
   }

   private void notifyArmorWarning(Player var1, EquipmentSlot var2, ItemStack var3) {
      if (!this.suppress) {
         String var4 = armorName(var2, var3);
         boolean var5 = RecoveredUuClass.isRussian();
         this.push(
            new NotificationsHud.Entry(
               NotificationsHud.Type.ARMOR_WARNING, "", var4, var5 ? armorAlmostBrokenSuffix(var2, var3) : " is almost broken", System.nanoTime()
            )
         );
         var1.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8F, 0.55F);
      }
   }

   public void onItemUsed(String var1, ItemStack var2) {
      if (var2 != null && !var2.isEmpty()) {
         NotificationsHud.Entry var3 = new NotificationsHud.Entry(NotificationsHud.Type.ITEM_USED, var1, "", "", System.nanoTime());
         var3.item = var2.copy();
         var3.item.setCount(1);
         this.push(var3);
      }
   }

   private static String armorAlmostBrokenSuffix(EquipmentSlot var0, ItemStack var1) {
      return switch (var0) {
         case HEAD, CHEST -> var1.is(Items.ELYTRA) ? " почти сломаны" : " почти сломан";
         case LEGS, FEET -> " почти сломаны";
         default -> " почти сломана";
      };
   }

   private static float contentGap(float var0) {
      return (HudPanelStyle.invertColors() ? 5.5F : 2.5F) * var0;
   }

   private void confirmPendingBreaks(Player var1, long var2) {
      Iterator<NotificationsHud.PendingBreak> var4 = this.pendingBreaks.iterator();

      while (var4.hasNext()) {
         NotificationsHud.PendingBreak var5 = var4.next();
         if (containsStack(var1, var5.item, var5.damage)) {
            var4.remove();
         } else if (var2 >= var5.confirmAt) {
            this.notifyArmorBroken(var1, var5.name);
            var4.remove();
         }
      }
   }

   private static float drawSegment(float var0, float var1, float var2, String var3, int var4) {
      if (var3 != null && !var3.isEmpty()) {
         RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.hudRegular()).color(var4).draw();
         return var0 + RecoveredMzClass.hudRegular().getWidth(var3, var2);
      } else {
         return var0;
      }
   }

   public void onConfigLoaded(String var1) {
      if (!this.suppress) {
         String var2 = var1 != null && !var1.isBlank() ? var1.trim() : "Config";
         this.push(new NotificationsHud.Entry(NotificationsHud.Type.CONFIG, "Конфиг " + var2 + " загружен", "", "", System.nanoTime()));
      }
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private void resetArmorTracking() {
      this.trackedPlayer = null;
      this.armorStates.clear();
      this.pendingBreaks.clear();
   }

   private static int withAlpha(int var0, float var1) {
      int var2 = Math.round((var0 >>> 24 & 0xFF) * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var2 << 24;
   }

   private static boolean matchesStack(ItemStack var0, Item var1, int var2) {
      return var0 != null && !var0.isEmpty() && var0.getItem() == var1 && var0.getDamageValue() == var2;
   }

   private void notifyArmorBroken(Player var1, String var2) {
      if (!this.suppress) {
         this.push(
            new NotificationsHud.Entry(
               NotificationsHud.Type.ARMOR_BROKEN, RecoveredUuClass.isRussian() ? "Сломалось: " : "Broken: ", var2, "", System.nanoTime()
            )
         );
         var1.playSound((SoundEvent)SoundEvents.ITEM_BREAK.value(), 1.0F, 0.7F);
         var1.playSound(SoundEvents.TOTEM_USE, 0.35F, 1.35F);
      }
   }

   private void drawEntry(NotificationsHud.Entry var1, int var2, float var3, float var4, float var5, long var6) {
      float var8 = var1.progress(var6);
      float var9 = var1.slideOffset(var8, 12.0F * var5);
      float var10 = var1.alpha(var8);
      if (!(var10 <= 0.01F)) {
         float var11 = var1.width(var5);
         float var12 = Math.max(0.0F, (var2 - var11) * 0.5F);
         float var13 = var3 + var9;
         int var14 = withAlpha(-1, var10);
         int var15 = withAlpha(-1, 0.8F * var10);
         int var16 = withAlpha(var1.type == NotificationsHud.Type.MODULE_ON ? -10101879 : -35713, var10);
         drawBlock(var12, var13, var11, var4, 12.0F * var5, var5, var10);
         float var17 = 23.0F * var5;
         if (HudPanelStyle.invertColors()) {
            RecoveredMfClass.rect(var12 + 0.7F * var5, var13 + 0.7F * var5, var17 - 0.7F * var5, var4 - 1.4F * var5)
               .color(withAlpha(-1, 0.025F * var10))
               .radius(Math.max(0.0F, 11.0F * var5))
               .hudGlow(false)
               .draw();
         }

         float var23;
         if (var1.type == NotificationsHud.Type.MODULE_ON || var1.type == NotificationsHud.Type.MODULE_OFF) {
            float var28 = 10.75F * var5;
            String var31 = var1.categoryIcon;
            RecoveredMfClass.text(
                  RecoveredMzClass.clickGuiIcons().inkCenteredX(var31, var28, var12 + var17 * 0.5F),
                  RecoveredMzClass.clickGuiIcons().inkCenteredY(var31, var28, var13 + var4 * 0.5F),
                  var28,
                  var31
               )
               .font(RecoveredMzClass.clickGuiIcons())
               .color(var16)
               .draw();
            var23 = var12 + var17 + contentGap(var5);
         } else if (!var1.item.isEmpty()) {
            float var19 = 16.0F * var5;
            var23 = var12 + (var17 - var19) * 0.5F;
            GuiGraphicsExtractor var20 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var20 != null) {
               RecoveredMfClass.flush();
               float var21 = var23;
               float var22 = var13 + (var4 - var19) * 0.5F;
               RecoveredPhClass.withAlpha(var10, () -> {
                  Matrix3x2fStack var5x = var20.pose();
                  var5x.pushMatrix();
                  var5x.translate(var21, var22);
                  var5x.scale(var19 / 16.0F);
                  var20.item(var1.item, 0, 0);
                  var5x.popMatrix();
               });
            }

            var23 = var12 + var17 + contentGap(var5);
         } else {
            String var27 = var1.type == NotificationsHud.Type.CONFIG ? "\ue006" : "k";
            float var30 = 10.75F * var5;
            RecoveredNeClass var33 = var1.type == NotificationsHud.Type.CONFIG ? RecoveredMzClass.csGuiIcons() : RecoveredMzClass.clickGuiIcons();
            RecoveredMfClass.text(var33.inkCenteredX(var27, var30, var12 + var17 * 0.5F), var33.inkCenteredY(var27, var30, var13 + var4 * 0.5F), var30, var27)
               .font(var33)
               .color(var14)
               .draw();
            var23 = var12 + var17 + contentGap(var5);
         }

         float var29 = 9.0F * var5;
         float var32 = var13 + (var4 - var29) * 0.5F - 0.8F * var5;
         int var34 = var1.type != NotificationsHud.Type.MODULE_ON && var1.type != NotificationsHud.Type.MODULE_OFF ? 0 : 1;
         var23 = drawSegment(var23, var32, var29, var1.prefix, var14);
         var23 = drawSegment(var23, var32, var29, var1.highlight, var34 != 0 ? var16 : var14);
         if (var34 != 0 && var1.suffix.startsWith(" was ")) {
            var23 = drawSegment(var23, var32, var29, " was ", var14);
            drawSegment(var23, var32, var29, var1.suffix.substring(5), var16);
         } else {
            drawSegment(var23, var32, var29, var1.suffix, var15);
         }
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public NotificationsHud() {
      this.overflowExits = new ArrayList<>();
      this.armorStates = new EnumMap<>(EquipmentSlot.class);
      this.pendingBreaks = new ArrayList<>();
   }

   public void render(float var1, boolean var2, int var3) {
      long var4 = System.nanoTime();
      float var6 = this.lastFrameAt == 0L ? 0.016F : Math.min(0.05F, (float)(var4 - this.lastFrameAt) / 1.0E9F);
      this.lastFrameAt = var4;
      if (var2) {
         if (!this.wasPreview && this.entries.stream().noneMatch(var0 -> var0.preview)) {
            this.push(previewEntry(var4));
         } else if (this.entries.isEmpty()) {
            this.push(previewEntry(var4));
         }
      } else if (this.wasPreview) {
         for (NotificationsHud.Entry var8 : this.entries) {
            if (var8.preview && !var8.exiting) {
               var8.startExit(var4);
            }
         }
      }

      this.wasPreview = var2;

      for (NotificationsHud.Entry var21 : this.entries) {
         if (!var21.preview && !var21.exiting && var21.shouldExit(var4)) {
            var21.startExit(var4);
         }
      }

      this.entries.removeIf(var2x -> var2x.finished(var4));
      this.overflowExits.removeIf(var2x -> var2x.finished(var4));
      if (var2 && this.entries.isEmpty()) {
         this.push(previewEntry(var4));
      }

      float var20 = 23.5F * var1;
      float var22 = 6.5F * var1;
      float var9 = 30.0F;

      for (int var10 = 0; var10 < this.entries.size(); var10++) {
         this.entries.get(var10).updateStack(var10 * var9, var6);
      }

      float var23 = 0.0F;

      for (NotificationsHud.Entry var12 : this.entries) {
         float var13 = var12.alpha(var12.progress(var4));
         var23 = Math.max(var23, var12.width(var1) * Math.max(var13, 0.15F));
      }

      if (var23 <= 0.0F && var2) {
         var23 = previewEntry(var4).width(var1);
      }

      if (this.animatedWidth <= 0.0F) {
         this.animatedWidth = var23;
      } else {
         this.animatedWidth = moveTowards(this.animatedWidth, var23, 1080.0F * var6);
      }

      float var24 = Math.max(this.animatedWidth, 0.0F);
      int var25 = this.entries.size();
      float var26 = var25 <= 0 ? 0.0F : var25 * var20 + Math.max(0, var25 - 1) * var22;
      int var14 = var25 > 0 ? 1 : 0;
      this.draggable.setBounds(var14 == 0 && !var2 ? 0.0F : Math.max(var24, 1.0F), var14 == 0 && !var2 ? 0.0F : Math.max(var26, var20));
      float var15 = Math.max(0.0F, (var3 - Math.max(var24, 1.0F)) * 0.5F);
      this.draggable.setTarget(var15, this.draggable.targetY());
      if (Math.abs(this.draggable.x() - var15) > 0.5F && !this.draggable.dragging()) {
         this.draggable.snapX(var15);
      }

      float var16 = this.draggable.y();

      for (NotificationsHud.Entry var18 : this.overflowExits) {
         this.drawEntry(var18, var3, var16 + 4.0F * var9 * var1, var20, var1, var4);
      }

      for (NotificationsHud.Entry var28 : this.entries) {
         this.drawEntry(var28, var3, var16 + var28.stackY * var1, var20, var1, var4);
      }
   }

   private static String armorName(EquipmentSlot var0, ItemStack var1) {
      boolean var2 = RecoveredUuClass.isRussian();

      return switch (var0) {
         case HEAD -> var2 ? "Шлем" : "Helmet";
         case CHEST -> var1.is(Items.ELYTRA) ? (var2 ? "Элитры" : "Elytra") : (var2 ? "Нагрудник" : "Chestplate");
         case LEGS -> var2 ? "Поножи" : "Leggings";
         case FEET -> var2 ? "Ботинки" : "Boots";
         default -> var2 ? "Броня" : "Armor";
      };
   }

   public void onModuleToggle(Module var1, boolean var2) {
      if (!this.suppress && var1 != null && !(var1 instanceof ClickGUIModule)) {
         NotificationsHud.Entry var3 = new NotificationsHud.Entry(
            var2 ? NotificationsHud.Type.MODULE_ON : NotificationsHud.Type.MODULE_OFF,
            "Module ",
            var1.getName(),
            var2 ? " was enabled!" : " was disabled!",
            System.nanoTime()
         );
         var3.categoryIcon = RecoveredUhClass.category(var1.getCategory());
         this.push(var3);
      }
   }

   private void push(NotificationsHud.Entry var1) {
      if (!this.suppress && var1 != null) {
         if (var1.preview) {
            if (this.entries.stream().noneMatch(var0 -> var0.preview)) {
               var1.activate(System.nanoTime());
               this.entries.add(var1);
            }
         } else {
            this.entries.removeIf(var0 -> var0.preview);
            var1.activate(System.nanoTime());
            this.entries.add(0, var1);

            while (this.entries.size() > 5) {
               NotificationsHud.Entry var2 = this.entries.remove(this.entries.size() - 1);
               var2.startExit(System.nanoTime());
               this.overflowExits.add(var2);
            }

            while (this.overflowExits.size() > 5) {
               this.overflowExits.remove(0);
            }
         }
      }
   }

   private static boolean containsStack(Player var0, Item var1, int var2) {
      ItemStack var3 = var0.containerMenu.getCarried();
      if (matchesStack(var3, var1, var2)) {
         return true;
      }

      for (Slot var5 : var0.containerMenu.slots) {
         if (matchesStack(var5.getItem(), var1, var2)) {
            return true;
         }
      }

      return false;
   }

   public void setSuppress(boolean var1) {
      this.suppress = var1;
   }

   private void queuePossibleBreak(EquipmentSlot var1, NotificationsHud.ArmorState var2, long var3) {
      this.pendingBreaks.removeIf(var1xx -> var1xx.slot == var1);
      this.pendingBreaks.add(new NotificationsHud.PendingBreak(var1, var2.item, var2.damage, var2.name, var3 + 250000000L));
   }

   private static float moveTowards(float var0, float var1, float var2) {
      return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
   }

   private static NotificationsHud.Entry previewEntry(long var0) {
      NotificationsHud.Entry var2 = new NotificationsHud.Entry(NotificationsHud.Type.PREVIEW, "Обычное уведомление", "", "", var0);
      var2.preview = true;
      return var2;
   }

   public static final class ArmorState {
      private final Item item;
      private final boolean warned;
      private final String name;
      private final int damage;
      private final int remaining;

      private ArmorState(Item var1, int var2, int var3, boolean var4, String var5) {
         this.item = var1;
         this.damage = var2;
         this.remaining = var3;
         this.warned = var4;
         this.name = var5;
      }
   }

   public static final class Entry {
      private final String suffix;
      private final NotificationsHud.Type type;
      private long bornAt;
      private float stackY;
      private boolean exiting;
      private final String highlight;
      private boolean preview;
      private String categoryIcon;
      private final String prefix;
      private long exitAt;
      private ItemStack item = ItemStack.EMPTY;
      private float stackVelocity;

      private boolean shouldExit(long var1) {
         return !this.exiting && var1 - this.bornAt >= 2660000000L;
      }

      private float progress(long var1) {
         return this.exiting
            ? NotificationsHud.clamp((float)(var1 - this.exitAt) / 2.4E8F, 0.0F, 1.0F)
            : NotificationsHud.clamp((float)(var1 - this.bornAt) / 2.6E8F, 0.0F, 1.0F);
      }

      private Entry(NotificationsHud.Type var1, String var2, String var3, String var4, long var5) {
         this.categoryIcon = "g";
         this.type = var1;
         this.prefix = var2 == null ? "" : var2;
         this.highlight = var3 == null ? "" : var3;
         this.suffix = var4 == null ? "" : var4;
         this.bornAt = var5;
      }

      private void updateStack(float var1, float var2) {
         float var3 = Math.min(Math.max(var2, 0.0F), 0.033333335F);
         float var4 = (var1 - this.stackY) * 170.0F - this.stackVelocity * 23.0F;
         this.stackVelocity += var4 * var3;
         this.stackY = this.stackY + this.stackVelocity * var3;
         if (Math.abs(var1 - this.stackY) < 0.01F && Math.abs(this.stackVelocity) < 0.02F) {
            this.stackY = var1;
            this.stackVelocity = 0.0F;
         }
      }

      private boolean finished(long var1) {
         return this.exiting && var1 - this.exitAt >= 240000000L;
      }

      private NotificationsHud.Entry activate(long var1) {
         this.bornAt = var1;
         this.exitAt = 0L;
         this.exiting = false;
         return this;
      }

      private float alpha(float var1) {
         return this.exiting ? 1.0F - smooth(var1) : smooth(var1);
      }

      private float width(float var1) {
         float var2 = 9.0F * var1;
         float var3 = RecoveredMzClass.hudRegular().getWidth(this.prefix + this.highlight + this.suffix, var2);
         return 23.0F * var1 + NotificationsHud.contentGap(var1) + var3 + 8.0F * var1;
      }

      private float slideOffset(float var1, float var2) {
         return this.exiting ? -var2 * smooth(var1) : var2 * (1.0F - smooth(var1));
      }

      private static float smooth(float var0) {
         float var1 = NotificationsHud.clamp(var0, 0.0F, 1.0F);
         return var1 * var1 * (3.0F - 2.0F * var1);
      }

      private NotificationsHud.Entry startExit(long var1) {
         if (!this.exiting) {
            this.exiting = true;
            this.exitAt = var1;
         }

         return this;
      }
   }

   public static final class PendingBreak {
      private final String name;
      private final Item item;
      private final long confirmAt;
      private final EquipmentSlot slot;
      private final int damage;

      private PendingBreak(EquipmentSlot var1, Item var2, int var3, String var4, long var5) {
         this.slot = var1;
         this.item = var2;
         this.damage = var3;
         this.name = var4;
         this.confirmAt = var5;
      }
   }

   public enum Type {
      MODULE_OFF,
      ITEM_USED,
      ARMOR_BROKEN,
      ARMOR_WARNING,
      PREVIEW,
      MODULE_ON,
      CONFIG;

      Type() {
      }
   }
}
