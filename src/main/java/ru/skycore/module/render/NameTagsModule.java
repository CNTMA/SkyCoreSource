package ru.skycore.module.render;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.ToDoubleFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.misc.MediaHiderModule;
import ru.skycore.module.misc.StreamerModeModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.recovered.RecoveredMdClass;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMtClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredNeClass;
import ru.skycore.recovered.RecoveredQnClass;
import ru.skycore.recovered.RecoveredQsClass;
import ru.skycore.recovered.RecoveredRgClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.NumberSetting;

public final class NameTagsModule extends Module {
   private final BooleanSetting viewenchants;
   private static final float ENCHANT_TEXT_SIZE = 5.5F;
   private final RecoveredMdClass itemCache;
   private final ModeSetSetting rendering;
   private Object layoutWorld;
   private static final int FRIEND_BACKGROUND = 2013296640;
   private static final EquipmentSlot[] EQUIPMENT_ORDER = new EquipmentSlot[]{
      EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
   };
   private final BooleanSetting viewarmor;
   private final NumberSetting scale = this.add(new NumberSetting("Scale", "Общий размер неймтегов", 0.8, 0.5, 1.5, 0.05, "x"));
   private final BooleanSetting vieweffects;
   private static final float MAIN_TEXT_SIZE = 7.0F;
   private final Map<Integer, NameTagsModule.CachedNameLayout> nameLayoutCache;
   private static final float HELD_ITEM_TEXT_SIZE = 6.5F;
   private final BooleanSetting viewitem;
   private final BooleanSetting viewdisplayname;
   private static final int BACKGROUND = 1426063360;
   private static final int VALUE_COLOR = -48060;
   private final BooleanSetting viewitemicon;
   private static final float EFFECT_TEXT_SIZE = 5.25F;
   private final BooleanSetting viewhead;
   private static final Identifier STEVE_SKIN = Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");

   public static Component resolveItemName(ItemStack var0, boolean var1) {
      if (var0.is(Items.PLAYER_HEAD)) {
         Component var2 = var0.getCustomName();
         if (var2 != null) {
            return var2;
         } else {
            ResolvableProfile var3 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
            if (var3 != null && var3.name().filter("skycore"::equalsIgnoreCase).isPresent()) {
               Component var4 = (Component)var0.get(DataComponents.ITEM_NAME);
               return (Component)(var4 != null ? var4 : Component.translatable(var0.getItem().getDescriptionId()));
            } else {
               return var0.getHoverName();
            }
         }
      } else {
         return var1 ? var0.getHoverName() : var0.getItemName();
      }
   }

   public NameTagsModule() {
      super("Name Tags", "Отображает имя и информацию об существах", Category.RENDER);
      this.rendering = this.add(
         new ModeSetSetting(
            "Отображать",
            List.of("Игроков", "Монстров", "Друзей", "Животных", "Себя", "Жителей", "Голых", "Предметы"),
            Set.of("Себя", "Друзей", "Игроков", "Голых", "Предметы")
         )
      );
      this.viewhead = this.add(new BooleanSetting("Отображать голову", true));
      this.viewitemicon = this.add(new BooleanSetting("Отображать иконку предмета", true));
      this.vieweffects = this.add(new BooleanSetting("Отображать эффекты", false));
      this.viewarmor = this.add(new BooleanSetting("Отображать броню", false));
      this.viewenchants = this.add(new BooleanSetting("Отображать зачарования", false));
      this.viewitem = this.add(new BooleanSetting("Отображать левую руку", false));
      this.viewdisplayname = this.add(new BooleanSetting("Отображать визуальное имя предмета", false));
      this.itemCache = new RecoveredMdClass();
      this.nameLayoutCache = new HashMap<>();
      this.viewdisplayname.visibleWhen(this.viewitem::get);
   }

   private static int effectColor(String var0) {
      if (var0.contains("strength")) {
         return -43691;
      } else if (var0.contains("fire_resistance")) {
         return -22016;
      } else if (var0.contains("speed")) {
         return -11141121;
      } else if (var0.contains("absorption")) {
         return -171;
      } else if (var0.contains("regeneration")) {
         return -43521;
      } else {
         return var0.contains("jump_boost") ? -11141291 : -1;
      }
   }

   private static boolean hasCustomFont(Style var0) {
      return !var0.getFont().equals(Style.EMPTY.getFont());
   }

   private void drawStack(GuiGraphicsExtractor var1, ItemStack var2, float var3, float var4) {
      RecoveredMfClass.flush();
      Matrix3x2fStack var5 = var1.pose();
      var5.pushMatrix();

      try {
         var5.translate(var3, var4);
         var5.scale(0.5F);
         this.itemCache.draw(var1, var2, true);
         var1.itemDecorations(Minecraft.getInstance().font, var2, 0, 0);
      } finally {
         var5.popMatrix();
      }
   }

   public static boolean shouldHideVanillaTag(Entity var0) {
      NameTagsModule var1 = SkycoreClient.modules().get(NameTagsModule.class).orElse(null);
      return var1 != null
         && var1.isEnabled()
         && (var0 instanceof ItemEntity ? var1.rendering.isSelected("Предметы") : var0 instanceof LivingEntity var2 && var1.isEntityTarget(var2));
   }

   private static NameTagsModule.ScreenBounds computeScreenBounds(Entity var0, float var1) {
      Minecraft var2 = Minecraft.getInstance();
      Vec3 var3 = RecoveredQnClass.interpolatedPosition(var0, var1);
      AABB var4 = var0.getBoundingBox();
      if (NoWebModule.shouldHideVisualSneak(var0)) {
         var4 = new AABB(var4.minX, var4.minY, var4.minZ, var4.maxX, var4.minY + NoWebModule.visualHeight(var0), var4.maxZ);
      }

      var4 = var4.move(var3.subtract(var0.position()));
      double var5 = 0.2 - (var0.isCrouching() && !NoWebModule.shouldHideVisualSneak(var0) && !var2.player.getAbilities().flying ? 0.1 : 0.0);
      var4 = new AABB(var4.minX, var4.minY, var4.minZ, var4.maxX, var4.maxY + var5, var4.maxZ);
      float var7 = Float.POSITIVE_INFINITY;
      float var8 = Float.POSITIVE_INFINITY;
      float var9 = Float.NEGATIVE_INFINITY;
      float var10 = Float.NEGATIVE_INFINITY;

      for (int var11 = 0; var11 < 8; var11++) {
         RecoveredQnClass.ScreenPoint var12 = RecoveredQnClass.projectToScreen(
            var2, new Vec3((var11 & 1) == 0 ? var4.minX : var4.maxX, (var11 & 2) == 0 ? var4.minY : var4.maxY, (var11 & 4) == 0 ? var4.minZ : var4.maxZ)
         );
         if (var12 == null) {
            return null;
         }

         var7 = Math.min(var7, var12.x());
         var8 = Math.min(var8, var12.y());
         var9 = Math.max(var9, var12.x());
         var10 = Math.max(var10, var12.y());
      }

      return !(var9 < 0.0F) && !(var10 < 0.0F) && !(var7 > var2.getWindow().getGuiScaledWidth()) && !(var8 > var2.getWindow().getGuiScaledHeight())
         ? new NameTagsModule.ScreenBounds(var7, var8, var9, var10)
         : null;
   }

   private static void appendRun(RecoveredMtClass.Builder var0, StringBuilder var1, int var2) {
      if (!var1.isEmpty()) {
         var0.appendSegment(var1.toString(), var2, 0.0F);
         var1.setLength(0);
      }
   }

   private static void drawText(float var0, float var1, float var2, String var3, int var4) {
      RecoveredMfClass.text(var0, var1, var2, var3).weight(500).color(var4).draw();
   }

   private void renderEntityTag(GuiGraphicsExtractor var1, LivingEntity var2, NameTagsModule.ScreenBounds var3, RecoveredNeClass var4, float var5) {
      Minecraft var6 = Minecraft.getInstance();
      RecoveredQnClass.ScreenPoint var7 = RecoveredQnClass.projectToScreen(
         var6, RecoveredQnClass.interpolatedPosition(var2, var5).add(0.0, NoWebModule.visualHeight(var2), 0.0)
      );
      if (var7 != null) {
         int var8 = var2 instanceof Player var9 && RecoveredUeClass.INSTANCE.isFriend(var9.getGameProfile().name()) ? 1 : 0;
         int var22 = var2 == var6.player && StreamerModeModule.INSTANCE.isEnabled() ? 1 : 0;
         Component var10 = (Component)(var22 != 0 ? Component.literal(StreamerModeModule.getCustomName()) : var2.getDisplayName());
         if (MediaHiderModule.INSTANCE.isEnabled() && var2 instanceof Player var11) {
            MediaHiderModule.alias(var11.getGameProfile().name());
            var10 = MediaHiderModule.names(var2.getDisplayName());
         }

         if (var8 != 0 && var22 == 0) {
            var10 = Component.empty()
               .append(var10)
               .append(Component.literal(" [").withStyle(ChatFormatting.GRAY))
               .append(Component.literal("F").withStyle(ChatFormatting.GREEN))
               .append(Component.literal("]").withStyle(ChatFormatting.GRAY));
         }

         float var23 = RecoveredQsClass.scoreboardMode() ? RecoveredQsClass.getScoreboardHealth(var2) : var2.getHealth();
         String var12 = Integer.toString(Math.max(0, Math.round(var23)));
         int var13 = var8 != 0 ? 2013296640 : 1426063360;
         RecoveredMtClass var14 = this.cachedNameLayout(var2, var10, var4);
         float var15 = var14.width() + 6.0F;
         float var16 = var4.getWidth(var12, 7.0F) + 6.0F;
         int var17 = this.viewhead.get() && var2 instanceof Player ? 1 : 0;
         float var18 = (var17 != 0 ? 11.5F : 0.0F) + var15 + 0.5F + var16;
         this.withTagScale(var1, var7.x(), var7.y(), () -> {
            float var12x = var7.x() - var18 / 2.0F;
            float var13x = var7.y() - 16.0F;
            if (var17 != 0) {
               block(var12x, var13x, 11.0F, var13);
               drawHead(var2, var12x + 1.5F, var13x + 1.5F);
               var12x += 11.5F;
            }

            block(var12x, var13x, var15, var13);
            float var14x = centeredTextY(var4, var13x, 11.0F, 7.0F);
            RecoveredMfClass.coloredText(var12x + 3.0F, var14x, var14);
            var12x += var15 + 0.5F;
            block(var12x, var13x, var16, var13);
            drawText(var12x + 3.0F, var14x, 7.0F, var12, -48060);
            if (this.viewarmor.get()) {
               this.drawArmorRow(var1, var2, var7.x(), var13x);
            }
         });
         this.withTagScale(var1, var7.x(), var3.bottom, () -> {
            float var5x = var3.bottom + 6.0F;
            if (this.viewitem.get()) {
               var5x = this.drawHeldItems(var2, var7.x(), var5x, var13);
            }

            if (this.vieweffects.get()) {
               drawEffects(var2, var7.x(), var5x);
            }
         });
      }
   }

   private static String roman(int var0) {
      if (var0 >= 1 && var0 <= 3999) {
         int[] var1 = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
         String[] var2 = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
         StringBuilder var3 = new StringBuilder();

         for (int var4 = 0; var4 < var1.length; var4++) {
            while (var0 >= var1[var4]) {
               var3.append(var2[var4]);
               var0 -= var1[var4];
            }
         }

         return var3.toString();
      } else {
         return Integer.toString(var0);
      }
   }

   public static RecoveredMtClass layoutComponent(RecoveredNeClass var0, Component var1, float var2, int var3, ToDoubleFunction<Component> var4) {
      RecoveredMtClass.Builder var5 = new RecoveredMtClass.Builder(var0, var2);
      ArrayList var6 = new ArrayList();
      var1.getVisualOrderText().accept((var1x, var2x, var3x) -> {
         if (RecoveredRgClass.isDisplayChar(var3x) || hasCustomFont(var2x)) {
            var6.add(new NameTagsModule.StyledCodePoint(var2x, var3x));
         }

         return true;
      });
      StringBuilder var7 = new StringBuilder();
      int var8 = var3;

      for (Object recoveredElement311 : var6) {
         NameTagsModule.StyledCodePoint var10 = (NameTagsModule.StyledCodePoint)recoveredElement311;
         int var11 = resolveStyleColor(var10.style, var3);
         if (!RecoveredRgClass.isVoiceIndicator(var10.codePoint) && !hasCustomFont(var10.style)) {
            String var19 = RecoveredRgClass.replaceCodePoint(var10.codePoint);
            if (var19 != null && var19.length() > 1) {
               appendRun(var5, var7, var8);
               float var20 = (var11 >>> 24) / 255.0F;
               int[] var14 = new int[var19.length()];

               for (int var15 = 0; var15 < var19.length(); var15++) {
                  var14[var15] = RecoveredRgClass.getGradientColorForReplacement(var10.codePoint, var15, var19.length(), var20, var11);
               }

               var5.appendColoredSegment(var19, var14, 0.0F);
            } else {
               String var13 = var19 == null ? new String(Character.toChars(var10.codePoint)) : var19;
               if (!var13.isEmpty()) {
                  if (!var7.isEmpty() && var8 != var11) {
                     appendRun(var5, var7, var8);
                  }

                  if (var7.isEmpty()) {
                     var8 = var11;
                  }

                  var7.append(var13);
               }
            }
         } else {
            appendRun(var5, var7, var8);
            MutableComponent var12 = Component.literal(new String(Character.toChars(var10.codePoint))).setStyle(var10.style);
            var5.appendVanilla(var12, (float)var4.applyAsDouble(var12), var11);
         }
      }

      appendRun(var5, var7, var8);
      return var5.build();
   }

   private Component itemName(ItemStack var1) {
      return resolveItemName(var1, this.viewdisplayname.get());
   }

   private static int resolveStyleColor(Style var0, int var1) {
      TextColor var2 = var0.getColor();
      if (var2 == null) {
         return var1;
      }

      int var3 = var1 >>> 24;
      if (var3 == 0) {
         var3 = 255;
      }

      return var3 << 24 | var2.getValue() & 16777215;
   }

   private RecoveredMtClass cachedNameLayout(Entity var1, Component var2, RecoveredNeClass var3) {
      NameTagsModule.CachedNameLayout var4 = this.nameLayoutCache.get(var1.getId());
      if (var4 != null && var4.name.equals(var2)) {
         return var4.layout;
      }

      RecoveredMtClass var5 = layoutComponent(var3, var2, 7.0F, -1);
      this.nameLayoutCache.put(var1.getId(), new NameTagsModule.CachedNameLayout(var2, var5));
      return var5;
   }

   private void renderItemTag(GuiGraphicsExtractor var1, ItemEntity var2, NameTagsModule.ScreenBounds var3, RecoveredNeClass var4) {
      this.withTagScale(var1, var3.centerX(), var3.top, () -> this.drawItemTag(var1, var2, var3, var4));
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      if (this.isEnabled()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null && var3.player != null && var3.getWindow() != null) {
            if (this.layoutWorld != var3.level) {
               this.nameLayoutCache.clear();
               this.layoutWorld = var3.level;
            } else if (this.nameLayoutCache.size() > 2048) {
               this.nameLayoutCache.clear();
            }

            GuiGraphicsExtractor var4 = new GuiGraphicsExtractor(
               var3,
               var1,
               (int)Math.round(var3.mouseHandler.getScaledXPos(var3.getWindow())),
               (int)Math.round(var3.mouseHandler.getScaledYPos(var3.getWindow()))
            );
            RecoveredMhClass.enter2D(var4, var2);
            RecoveredMfClass.beginFrame();

            try {
               float var5 = var2.getGameTimeDeltaPartialTick(false);
               RecoveredNeClass var6 = RecoveredMzClass.forWeight(500);

               for (Entity var8 : var3.level.entitiesForRendering()) {
                  if (!var8.isRemoved()) {
                     if (var8 instanceof ItemEntity var9 && this.rendering.isSelected("Предметы")) {
                        NameTagsModule.ScreenBounds var18 = computeScreenBounds(var9, var5);
                        if (var18 != null) {
                           this.renderItemTag(var4, var9, var18, var6);
                        }
                     } else if (var8 instanceof LivingEntity var10 && var10.isAlive() && this.isEntityTarget(var10)) {
                        NameTagsModule.ScreenBounds var11 = computeScreenBounds(var10, var5);
                        if (var11 != null) {
                           this.renderEntityTag(var4, var10, var11, var6, var5);
                        }
                     }
                  }
               }

               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         } else {
            this.itemCache.clear();
            this.nameLayoutCache.clear();
            this.layoutWorld = null;
         }
      }
   }

   public static RecoveredMtClass layoutComponent(RecoveredNeClass var0, Component var1, float var2, int var3) {
      return layoutComponent(var0, var1, var2, var3, var1x -> {
         Font var2x = Minecraft.getInstance().font;
         return var2x.width(var1x) * var2 / 9.0F;
      });
   }

   private float drawHeldItems(LivingEntity var1, float var2, float var3, int var4) {
      RecoveredNeClass var5 = RecoveredMzClass.forWeight(500);
      float var6 = var3;
      ItemStack[] var7 = new ItemStack[]{var1.getMainHandItem(), var1.getOffhandItem()};

      for (int var8 = 0; var8 < var7.length; var8++) {
         if (!var7[var8].isEmpty()) {
            Component var9 = this.itemName(var7[var8]);
            RecoveredMtClass var10 = layoutComponent(var5, var9, 6.5F, -1);
            float var11 = var10.width();
            float var12 = var2 - var11 / 2.0F;
            RecoveredMfClass.rect(var12 - 1.5F, var6, var11 + 3.0F, 10.0F).color(var4).hudGlow(false).draw();
            RecoveredMfClass.coloredText(var12, centeredTextY(var5, var6, 10.0F, 6.5F), var10);
            var6 += 11.0F;
         }
      }

      return var6;
   }

   private static void drawHead(LivingEntity var0, float var1, float var2) {
      Identifier var3 = var0 instanceof AbstractClientPlayer var4 ? var4.getSkin().body().texturePath() : STEVE_SKIN;
      float var8 = var0.hurtTime > 0 ? Math.min(0.25F, var0.hurtTime / 10.0F) : 0.0F;
      RecoveredMfClass.skycoreTagHead(var1, var2, 8.0F, var3, var8);
   }

   private static void drawEffects(LivingEntity var0, float var1, float var2) {
      RecoveredNeClass var3 = RecoveredMzClass.forWeight(500);
      ArrayList var4 = new ArrayList();

      for (MobEffectInstance var6 : var0.getActiveEffects()) {
         int var7 = var6.getDuration();
         if (var7 > 20) {
            String var8 = BuiltInRegistries.MOB_EFFECT.getKey((MobEffect)var6.getEffect().value()).getPath();
            String var9 = ((MobEffect)var6.getEffect().value()).getDisplayName().getString();
            int var10 = var6.getAmplifier() + 1;
            if (var10 > 1) {
               var9 = var9 + " " + roman(var10);
            }

            var9 = var9 + " " + String.format(Locale.ROOT, "%d:%02d", var7 / 1200, var7 / 20 % 60);
            var4.add(new NameTagsModule.EffectLine(var9, var3.getWidth(var9, 5.25F), effectColor(var8)));
         }
      }

      var4.sort(Comparator.comparingDouble(NameTagsModule.EffectLine::width));

      for (int var14 = 0; var14 < var4.size(); var14++) {
         NameTagsModule.EffectLine var15 = (NameTagsModule.EffectLine)var4.get(var14);
         drawText(var1 - var15.width / 2.0F, var2 + var14 * 7.0F, 5.25F, var15.text, var15.color);
      }
   }

   private static float centeredTextY(RecoveredNeClass var0, float var1, float var2, float var3) {
      return var1 + (var2 - var0.textHeight(var3)) * 0.5F;
   }

   private void drawItemTag(GuiGraphicsExtractor var1, ItemEntity var2, NameTagsModule.ScreenBounds var3, RecoveredNeClass var4) {
      ItemStack var5 = var2.getItem();
      if (!var5.isEmpty()) {
         MutableComponent var6 = Component.empty().append(this.itemName(var5)).withStyle(var5.getRarity().color());
         RecoveredMtClass var7 = this.cachedNameLayout(var2, var6, var4);
         float var8 = var7.width() + 6.0F;
         int var9 = var5.getCount() > 1 ? 1 : 0;
         String var10 = "x" + var5.getCount();
         float var11 = var9 != 0 ? var4.getWidth(var10, 7.0F) + 6.0F : 0.0F;
         boolean var12 = this.viewitemicon.get();
         float var13 = (var12 ? 12.0F : 0.0F) + var8 + (var9 != 0 ? 1.0F + var11 : 0.0F);
         float var14 = var3.centerX() - var13 / 2.0F;
         float var15 = var3.top - 14.0F;
         if (var12) {
            block(var14, var15, 11.0F, 1426063360);
            this.drawStack(var1, var5, var14 + 1.5F, var15 + 1.5F);
            var14 += 12.0F;
         }

         block(var14, var15, var8, 1426063360);
         float var16 = centeredTextY(var4, var15, 11.0F, 7.0F);
         RecoveredMfClass.coloredText(var14 + 3.0F, var16, var7);
         if (var9 != 0) {
            var14 += var8 + 1.0F;
            block(var14, var15, var11, 1426063360);
            drawText(var14 + 3.0F, var16, 7.0F, var10, -48060);
         }
      }
   }

   private static void block(float var0, float var1, float var2, int var3) {
      RecoveredMfClass.skycoreTagRect(var0, var1, var2, 11.0F, 2.0F, var3);
   }

   private void drawArmorRow(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4) {
      int var5 = 0;

      for (EquipmentSlot var9 : EQUIPMENT_ORDER) {
         if (!var2.getItemBySlot(var9).isEmpty()) {
            var5++;
         }
      }

      float var24 = var3 - var5 * 9.5F / 2.0F + 3.0F;
      float var25 = var4 - 12.0F;

      for (EquipmentSlot var11 : EQUIPMENT_ORDER) {
         ItemStack var12 = var2.getItemBySlot(var11);
         if (!var12.isEmpty()) {
            if (this.viewenchants.get()) {
               float var13 = var25 - 4.0F;
               RecoveredNeClass var14 = RecoveredMzClass.forWeight(500);

               for (Entry var16 : var12.getEnchantments().entrySet()) {
                  Enchantment var17 = (Enchantment)((Holder)var16.getKey()).value();
                  String var18 = var17.description().getString();
                  String var19 = var18.substring(0, Math.min(2, var18.length()));
                  if (var17.getMaxLevel() != 1 || var16.getIntValue() != 1) {
                     var19 = var19 + var16.getIntValue();
                  }

                  float var20 = var14.getWidth(var19, 5.5F);
                  drawText(var24 - var20 / 2.0F + 5.0F, var13, 5.5F, var19, -1);
                  var13 -= 6.0F;
               }
            }

            this.drawStack(var1, var12, var24, var25);
            var24 += 10.5F;
         }
      }
   }

   private void withTagScale(GuiGraphicsExtractor var1, float var2, float var3, Runnable var4) {
      Matrix3x2fStack var5 = var1.pose();
      var5.pushMatrix();

      try {
         var5.translate(var2, var3);
         var5.scale(this.scale.get().floatValue());
         var5.translate(-var2, -var3);
         var4.run();
      } finally {
         var5.popMatrix();
      }
   }

   private boolean isEntityTarget(LivingEntity var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 == var2.player) {
         return this.rendering.isSelected("Себя") && !var2.options.getCameraType().isFirstPerson();
      } else if (var1 instanceof Player var3) {
         return RecoveredUeClass.INSTANCE.isFriend(var3.getGameProfile().name())
            ? this.rendering.isSelected("Друзей")
            : this.rendering.isSelected(var3.getArmorValue() == 0 ? "Голых" : "Игроков");
      } else if (var1 instanceof Villager) {
         return this.rendering.isSelected("Жителей");
      } else {
         return var1 instanceof Animal ? this.rendering.isSelected("Животных") : var1 instanceof Mob && this.rendering.isSelected("Монстров");
      }
   }

   @Override
   public void onDisable() {
      this.itemCache.clear();
      this.nameLayoutCache.clear();
      this.layoutWorld = null;
   }

   public record CachedNameLayout(Component name, RecoveredMtClass layout) {
      public CachedNameLayout {
      }
   }

   public record EffectLine(String text, float width, int color) {
      public EffectLine {
      }
   }

   public record ScreenBounds(float left, float top, float right, float bottom) {
      public ScreenBounds {
      }

      public float centerX() {
         return (this.left + this.right) / 2.0F;
      }
   }

   public record StyledCodePoint(Style style, int codePoint) {
      public StyledCodePoint {
      }
   }
}
