package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;
import ru.skycore.input.KeyInput;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredPhClass;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.Setting;
import ru.skycore.ui.DraggableElement;

public final class BindsHud {
   private final DraggableElement draggable = new DraggableElement("binds", 0.0065F, 0.145F);
   private static final float KEY_RIGHT_PAD = 4.0F;
   private static final float ITEM_SEPARATOR_GAP = 6.0F;
   private static final float HEIGHT = 24.0F;
   private static final float PAD_RIGHT = 6.0F;
   private static final float KEY_ICON_GAP = 3.0F;
   private static final float KEY_CHIP_RADIUS = 5.25F;
   private static final float ITEM_SIZE = 12.5F;
   private static final float KEY_TEXT_SIZE = 7.5F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final float PAD_LEFT = 6.0F;
   private static final float KEY_ICON_SIZE = 7.0F;
   private static final float KEY_CHIP_HEIGHT = 10.5F;
   private static final float RADIUS = 8.0F;
   private static final float CARD_GAP = 7.0F;
   private static final float SEPARATOR_HEIGHT = 10.0F;
   private long lastFrameAt;
   private final Map<KeybindSetting, BindsHud.CardState> cards = new IdentityHashMap<>();
   private static final float KEY_LEFT_PAD = 4.0F;
   private static final float SEPARATOR_KEY_GAP = 6.0F;
   private float visibilityProgress;
   private static final float MOTION_BASE = 4.0E-6F;
   private static final float VISIBILITY_BASE = 1.0E-5F;
   private static final float KEY_CHIP_MIN_WIDTH = 22.0F;

   public void render(float var1, float var2, List<Module> var3, boolean var4) {
      float var5 = this.deltaSeconds();
      LocalPlayer var6 = Minecraft.getInstance().player;
      List<BindsHud.BoundItem> var7 = this.collect(var3, var6);
      this.syncCards(var7, var5);
      int var8 = !var4 && var7.isEmpty() ? 0 : 1;
      this.visibilityProgress = approach(this.visibilityProgress, var8 != 0 ? 1.0F : 0.0F, var5, 1.0E-5F);
      float var9 = smoothstep(this.visibilityProgress);
      if (var8 == 0 && var9 <= 0.001F) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         List<BindsHud.BoundItem> var10 = this.visibleItems(var7);
         if (var10.isEmpty() && var4) {
            var10 = List.of(new BindsHud.BoundItem(null, Items.ENDER_PEARL.getDefaultInstance(), KeyInput.name(82)));
         }

         if (var10.isEmpty()) {
            this.draggable.setBounds(0.0F, 0.0F);
         } else {
            float var11 = this.draggable.x();
            float var12 = this.draggable.y();
            float var13 = 24.0F * var1;
            float var14 = 7.0F * var1;
            float var15 = 0.0F;

            for (int var16 = 0; var16 < var10.size(); var16++) {
               var15 += this.cardWidth(var10.get(var16), var1);
               if (var16 + 1 < var10.size()) {
                  var15 += var14;
               }
            }

            this.draggable.setBounds(var15, var13);
            float var27 = var11;

            for (Object recoveredElement88 : var10) {
               BindsHud.BoundItem var18 = (BindsHud.BoundItem)recoveredElement88;
               BindsHud.CardState var19 = var18.setting == null ? null : this.cards.get(var18.setting);
               float var20 = var19 == null ? 1.0F : smoothstep(var19.progress);
               float var21 = var20 * var9;
               float var22 = (1.0F - var20) * 3.0F * var1;
               float var23 = this.cardWidth(var18, var1);
               this.drawCard(var18, var27, var12 + var22, var23, var13, var1, var2, var21);
               var27 += var23 + var14;
            }
         }
      }
   }

   private float deltaSeconds() {
      long var1 = System.nanoTime();
      float var3 = clamp((float)(var1 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
      this.lastFrameAt = var1;
      return var3;
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      if (var0 == 0.0F && var1 > 0.0F) {
         return Math.min(var1, 0.08F);
      }

      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   private static ItemStack findInventoryMatch(LocalPlayer var0, String var1) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         String var2 = normalize(var1);

         for (int var3 = 0; var3 < 36; var3++) {
            ItemStack var4 = var0.getInventory().getItem(var3);
            if (matches(var4, var2)) {
               return var4.copy();
            }
         }

         ItemStack var8 = var0.getOffhandItem();
         return matches(var8, var2) ? var8.copy() : ItemStack.EMPTY;
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static boolean matches(ItemStack var0, String var1) {
      if (var0 != null && !var0.isEmpty()) {
         String var2 = normalize(var0.getHoverName().getString());
         return !var1.isEmpty() && (var2.contains(var1) || var1.contains(var2));
      } else {
         return false;
      }
   }

   private static float smoothstep(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.toLowerCase().replace(" key", "").replace(" bind", "").replace(" ", "").replace("_", "").replace("-", "");
   }

   private static ItemStack resolveItem(Module var0, KeybindSetting var1, LocalPlayer var2) {
      String var3 = var0.getName();
      String var4 = var1.getName();
      if ("Elytra Helper".equals(var3)) {
         if ("Swap Key".equals(var4)) {
            return Items.ELYTRA.getDefaultInstance();
         }

         if ("Firework Key".equals(var4)) {
            return Items.FIREWORK_ROCKET.getDefaultInstance();
         }
      }

      if ("Click Pearl".equals(var3)) {
         return Items.ENDER_PEARL.getDefaultInstance();
      }

      if ("Fast EXP".equals(var3)) {
         return Items.EXPERIENCE_BOTTLE.getDefaultInstance();
      }

      if ("Arrow Swap".equals(var3)) {
         return Items.ARROW.getDefaultInstance();
      }

      if ("ReallyWorld Helper".equals(var3)) {
         if ("Anti flight key".equals(var4)) {
            return Items.FIREWORK_STAR.getDefaultInstance();
         }

         if ("Trap key".equals(var4)) {
            return Items.HEART_OF_THE_SEA.getDefaultInstance();
         }
      }

      if ("FT Helper".equals(var3)) {
         if ("Open Shulker".equals(var4)) {
            return Items.SHULKER_BOX.getDefaultInstance();
         }

         if ("Wind Charge".equals(var4)) {
            return Items.WIND_CHARGE.getDefaultInstance();
         }

         if (var4.toLowerCase().contains("potion") || "Holy Water".equals(var4) || "Popper".equals(var4)) {
            return Items.SPLASH_POTION.getDefaultInstance();
         }
      }

      if ("Auto Swap".equals(var3)) {
         if ("Helmet Swap Key".equals(var4)) {
            return Items.ELYTRA.getDefaultInstance();
         }

         if ("Swap Key".equals(var4)) {
            String var9 = modeValue(var0, "Hand Item 1");
            return itemForMode(var9).getDefaultInstance();
         }
      }

      ItemStack var5 = findInventoryMatch(var2, var4);
      return var5 == null ? ItemStack.EMPTY : var5;
   }

   private void drawCard(BindsHud.BoundItem var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      drawBlock(var2, var3, var4, var5, 8.0F * var6, var6, var7, var8);
      float var9 = 12.5F * var6;
      float var10 = var2 + 6.0F * var6;
      float var11 = var3 + (var5 - var9) * 0.5F;
      GuiGraphicsExtractor var12 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var12 != null && !var1.stack.isEmpty()) {
         RecoveredMfClass.flush();
         if (var8 >= 0.999F) {
            drawItem(var12, var1.stack, var10, var11, var9);
         } else {
            RecoveredPhClass.withAlpha(var8, () -> drawItem(var12, var1.stack, var10, var11, var9));
         }
      }

      float var13 = var10 + var9 + 6.0F * var6;
      float var14 = 10.0F * var6;
      RecoveredMfClass.rect(var13, var3 + (var5 - var14) * 0.5F, 1.5F * var6, var14)
         .color(shade(alpha(-1, 0.03F * var8), var7))
         .radius(1.5F * var6)
         .hudGlow(false)
         .draw();
      String var15 = "\ue004";
      float var16 = 7.5F * var6;
      float var17 = RecoveredMzClass.hudRegular().getWidth(var1.key, var16);
      float var18 = 7.0F * var6;
      float var19 = RecoveredMzClass.csGuiIcons().getWidth(var15, var18);
      float var20 = Math.max(22.0F * var6, 4.0F * var6 + var17 + 3.0F * var6 + var19 + 4.0F * var6);
      float var21 = 10.5F * var6;
      float var22 = var13 + 1.5F * var6 + 6.0F * var6;
      float var23 = var3 + (var5 - var21) * 0.5F;
      RecoveredMfClass.rect(var22, var23, var20, var21).color(shade(alpha(-1, 0.02F * var8), var7)).radius(5.25F * var6).hudGlow(false).draw();
      RecoveredMfClass.text(var22 + 4.0F * var6, var23 + 2.0F * var6 - 0.6F, var16, var1.key)
         .font(RecoveredMzClass.hudRegular())
         .color(shade(alpha(-1, 0.5F * var8), var7))
         .draw();
      RecoveredMfClass.text(var22 + var20 - 4.0F * var6 - var19, var23 + 1.8F * var6, var18, var15)
         .font(RecoveredMzClass.csGuiIcons())
         .color(shade(alpha(-1, 0.25F * var8), var7))
         .draw();
   }

   private float cardWidth(BindsHud.BoundItem var1, float var2) {
      float var3 = 7.5F * var2;
      float var4 = RecoveredMzClass.hudRegular().getWidth(var1.key, var3);
      float var5 = RecoveredMzClass.csGuiIcons().getWidth("\ue004", 7.0F * var2);
      float var6 = Math.max(22.0F * var2, 4.0F * var2 + var4 + 3.0F * var2 + var5 + 4.0F * var2);
      return 6.0F * var2 + 12.5F * var2 + 6.0F * var2 + 1.5F * var2 + 6.0F * var2 + var6 + 6.0F * var2;
   }

   private List<BindsHud.BoundItem> collect(List<Module> var1, LocalPlayer var2) {
      ArrayList var3 = new ArrayList();

      for (Module var5 : var1) {
         if (var5.isEnabled()) {
            for (Setting var7 : var5.getSettings()) {
               if (var7 instanceof KeybindSetting var8 && var8.get() != -1 && var8.isVisible()) {
                  ItemStack var9 = resolveItem(var5, var8, var2);
                  if (var9 != null && !var9.isEmpty()) {
                     var3.add(new BindsHud.BoundItem(var8, var9, KeyInput.name(var8.get())));
                  }
               }
            }
         }
      }

      return var3;
   }

   public BindsHud() {
      this.lastFrameAt = System.nanoTime();
   }

   private static int shade(int var0, float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round((var0 >>> 16 & 0xFF) * var1);
      int var4 = Math.round((var0 >>> 8 & 0xFF) * var1);
      int var5 = Math.round((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   private static void drawItem(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4) {
      Minecraft var5 = Minecraft.getInstance();
      Matrix3x2fStack var6 = var0.pose();
      float var7 = var5.getWindow().getGuiScale();
      float var8 = var4 / 16.0F;
      float var9 = Math.round(var2 * var7) / var7;
      float var10 = Math.round(var3 * var7) / var7;
      var6.pushMatrix();
      var6.translate(var9, var10);
      var6.scale(var8);
      var0.item(var1, 0, 0);
      var6.popMatrix();
   }

   private static String modeValue(Module var0, String var1) {
      for (Setting var3 : var0.getSettings()) {
         if (var3 instanceof ModeSetting var4 && var1.equals(var3.getName())) {
            return var4.get();
         }
      }

      return "";
   }

   private List<BindsHud.BoundItem> visibleItems(List<BindsHud.BoundItem> var1) {
      ArrayList<BindsHud.BoundItem> var2 = new ArrayList<>(var1);

      for (Entry var4 : this.cards.entrySet()) {
         BindsHud.CardState var5 = (BindsHud.CardState)var4.getValue();
         if (!var5.target && !(var5.progress <= 0.005F)) {
            boolean var6 = var2.stream().anyMatch(var1x -> var1x.setting == var4.getKey());
            if (!var6) {
               var2.add(new BindsHud.BoundItem((KeybindSetting)var4.getKey(), var5.stack, var5.key));
            }
         }
      }

      return var2;
   }

   private static Item itemForMode(String var0) {
      return switch (var0 == null ? "" : var0.toLowerCase()) {
         case "axe" -> Items.DIAMOND_AXE;
         case "totem" -> Items.TOTEM_OF_UNDYING;
         case "elytra" -> Items.ELYTRA;
         default -> Items.DIAMOND_SWORD;
      };
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   private static void drawBlock(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (HudPanelStyle.transparent()) {
         RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(shade(HudPanelStyle.background(var7), var6))
            .radius(var4)
            .hudGlow(false)
            .hudPanel(var5, var7)
            .blur(HudPanelStyle.blurRadius(var5), var7)
            .draw();
         HudPanelStyle.drawInvertedPanel(var0, var1, var2, var3, var4, var7);
      } else {
         RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(shade(HudPanelStyle.solidBackground(var7), var6))
            .radius(var4)
            .hudGlow(false)
            .hudPanel(var5, var7)
            .draw();
         HudPanelStyle.drawInvertedPanel(var0, var1, var2, var3, var4, var7);
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private void syncCards(List<BindsHud.BoundItem> var1, float var2) {
      for (BindsHud.CardState var4 : this.cards.values()) {
         var4.target = false;
      }

      int var10 = 0;

      for (BindsHud.BoundItem var5 : var1) {
         BindsHud.CardState var6 = this.cards.get(var5.setting);
         if (var6 == null) {
            var6 = new BindsHud.CardState(var10);
            this.cards.put(var5.setting, var6);
         }

         var6.target = true;
         var6.targetIndex = var10++;
         var6.stack = var5.stack;
         var6.key = var5.key;
      }

      Iterator<Entry<KeybindSetting, BindsHud.CardState>> var12 = this.cards.entrySet().iterator();

      while (var12.hasNext()) {
         BindsHud.CardState var13 = var12.next().getValue();
         var13.progress = approach(var13.progress, var13.target ? 1.0F : 0.0F, var2, 4.0E-6F);
         var13.visualIndex = approach(var13.visualIndex, var13.targetIndex, var2, 3.0E-5F);
         if (!var13.target && var13.progress < 0.005F) {
            var12.remove();
         }
      }
   }

   public record BoundItem(KeybindSetting setting, ItemStack stack, String key) {
      public BoundItem {
      }
   }

   public static final class CardState {
      private ItemStack stack;
      private int targetIndex;
      private float visualIndex;
      private String key;
      private float progress;
      private boolean target = true;

      private CardState(int var1) {
         this.stack = ItemStack.EMPTY;
         this.key = "";
         this.visualIndex = var1;
         this.targetIndex = var1;
      }
   }
}
