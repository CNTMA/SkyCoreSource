package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.skycore.client.SkycoreClient;
import ru.skycore.config.ConfigManager;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.TargetESPModule;
import ru.skycore.setting.ModeSetting;
import ru.skycore.ui.recovered.RecoveredVpClass;

public final class RecoveredWeClass extends RecoveredVpClass {
   private final List<RecoveredWeClass.Card> cards = new ArrayList<>();
   private int modelTop;
   private boolean rotating;
   private RemotePlayer player;
   private final ConfigManager config;
   private float pitch;
   private int modelRight;
   private final ModeSetting effect;
   private float zoom;
   private final TargetESPModule module;
   private final Map<EntityRenderState, RecoveredWeClass.Card> catalogStates = new IdentityHashMap<>();
   private int modelLeft;
   private int modelBottom;
   private float opacity;
   private RecoveredPeClass preview;

   public boolean prepareCatalogPreview(GuiEntityRenderState var1, GuiRenderState var2, FeatureRenderDispatcher var3, int var4) {
      RecoveredWeClass.Card var5 = this.catalogStates.get(var1.renderState());
      if (var5 == null) {
         return false;
      }

      var5.renderer.prepare(var1, var2, var3, var4);
      return true;
   }

   private boolean overModel(double var1, double var3) {
      return var1 >= this.modelLeft && var1 < this.modelRight && var3 >= this.modelTop && var3 < this.modelBottom;
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (this.rotating && var1.button() == 0) {
         this.cosmeticRotationTarget = Mth.wrapDegrees(this.cosmeticRotationTarget + (float)var2 * 1.2F);
         this.pitch = Mth.clamp(this.pitch + (float)var4 * 0.008F, -0.5F, 0.5F);
         return true;
      } else {
         return super.mouseDragged(var1, var2, var4);
      }
   }

   public void renderEffect(GuiEntityRenderState var1, int var2) {
      RecoveredWeClass.Card var3 = this.catalogStates.get(var1.renderState());
      if (var3 != null) {
         var3.preview.render(var1, var2);
      } else if (this.preview != null) {
         this.preview.render(var1, var2);
      }
   }

   @Override
   public void renderCosmeticHeaderTabs(float var1, float var2, float var3, float var4) {
      String var5 = "Target ESP";
      float var6 = RecoveredMzClass.forWeight(500).getWidth(var5, 11.0F * var3) + 32.0F * var3;
      RecoveredMfClass.rect(var1, var2, var6, 38.0F * var3).color(RecoveredPmClass.multiplyAlpha(this.elevatedColor(), var4)).radius(16.0F * var3).draw();
      this.text(var1 + 16.0F * var3, var2 + 12.0F * var3, 11.0F, var5, this.primaryColor(), 500, var3, var4);
   }

   @Override
   public void renderCosmetics(float var1, float var2, float var3, float var4) {
      this.opacity = var4;
      float var5 = 186.8F * var3;
      float var6 = 233.8F * var3;
      float var7 = 8.0F * var3;
      int var8 = 0;
      String var9 = this.search.toLowerCase(Locale.ROOT);

      for (RecoveredWeClass.Card var11 : this.cards) {
         if (var11.name.toLowerCase(Locale.ROOT).contains(var9) || this.localize(var11.name).toLowerCase(Locale.ROOT).contains(var9)) {
            float var12 = var1 + var8 % 5 * (var5 + var7);
            float var13 = var2 - this.scroll + var8 / 5 * (var6 + var7);
            var8++;
            if (!(var13 + var6 < var2) && !(var13 > var2 + 642.0F * var3)) {
               this.renderCosmeticCard(
                  var12,
                  var13,
                  var5,
                  var6,
                  154.8F * var3,
                  186.8F * var3,
                  186.8F * var3,
                  187.8F * var3,
                  "target-esp:" + var11.name,
                  null,
                  this.localize(var11.name),
                  null,
                  this.effect.is(var11.name),
                  false,
                  var3,
                  var4
               );
               var11.x = var12 + 16.0F * var3;
               var11.y = var13 + 16.0F * var3;
               var11.size = 154.8F * var3;
               var11.clipTop = var2;
               var11.clipBottom = var2 + 642.0F * var3;
               var11.visible = true;
               float var14 = Math.max(var2, var13);
               float var15 = Math.min(var2 + 642.0F * var3, var13 + var6);
               this.addHit(RecoveredUoClass.COSMETIC, var11.name, null, var12, var14, var5, var15 - var14, null);
            }
         }
      }

      int var19 = (var8 + 4) / 5;
      this.maxScroll = Math.max(0.0F, var19 * var6 + Math.max(0, var19 - 1) * var7 - 642.0F * var3);
      this.targetScroll = Mth.clamp(this.targetScroll, 0.0F, this.maxScroll);
   }

   public RecoveredWeClass(TargetESPModule var1, ConfigManager var2, Screen var3) {
      super(SkycoreClient.modules(), SkycoreClient.themes(), var2, SkycoreClient.modules().get(ClickGUIModule.class).orElseThrow(), true, var3);
      this.zoom = 1.0F;
      this.module = var1;
      this.config = var2;
      this.effect = (ModeSetting)var1.getSettings().stream().filter(var0 -> var0.getName().equals("Effect")).findFirst().orElseThrow();
   }

   @Override
   public void extractCosmeticPreview(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, float var7) {
      this.modelLeft = var2;
      this.modelTop = var3;
      this.modelRight = var4;
      this.modelBottom = var5;
      if (this.player != null && this.preview != null) {
         EntityRenderState var8 = this.playerState();
         this.preview.bind(var8);
         Quaternionf var9 = new Quaternionf().rotateZ((float) Math.PI).rotateX(0.1F + this.pitch).rotateY((float)Math.toRadians(var7));
         var1.entity(var8, var6 * this.zoom, new Vector3f(0.0F, var8.boundingBoxHeight * 0.5F, 0.0F), var9, null, var2, var3, var4, var5);
      }
   }

   @Override
   public float cosmeticPreviewSpan() {
      return this.effect != null && this.effect.is("Deadheads") ? 5.2F : 2.8F;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1) {
      if (var1.button() == 0) {
         this.rotating = false;
      }

      return super.mouseReleased(var1);
   }

   private EntityRenderState playerState() {
      EntityRenderState var1 = this.minecraft.getEntityRenderDispatcher().getRenderer(this.player).createRenderState(this.player, 1.0F);
      var1.shadowPieces.clear();
      var1.outlineColor = 0;
      if (var1 instanceof LivingEntityRenderState var2) {
         var2.bodyRot = 180.0F;
         var2.yRot = var2.xRot = 0.0F;
      }

      return var1;
   }

   @Override
   public void init() {
      super.init();
      if (this.player == null && this.minecraft.level != null && this.minecraft.player != null) {
         this.player = new RemotePlayer(this.minecraft.level, this.minecraft.player.getGameProfile());
         this.player.setId(-2000000000);
         this.player.setPos(0.0, 0.0, 0.0);
         this.player.setOldPosAndRot();
         this.player.setOnGround(true);
         this.player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
         this.player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
         this.player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
         this.player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
         this.preview = new RecoveredPeClass(this.module, this.player);

         for (String var2 : this.effect.getModes()) {
            this.cards.add(new RecoveredWeClass.Card(this, var2));
         }
      }
   }

   @Override
   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (this.overModel(var1, var3)) {
         this.zoom = Mth.clamp(this.zoom + (float)var7 * 0.08F, 0.55F, 1.4F);
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   public float previewOpacity() {
      return this.opacity;
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.catalogStates.clear();

      for (RecoveredWeClass.Card var6 : this.cards) {
         var6.visible = false;
      }

      super.extractRenderState(var1, var2, var3, var4);
      if (this.player != null) {
         for (RecoveredWeClass.Card var20 : this.cards) {
            if (var20.visible) {
               EntityRenderState var7 = this.playerState();
               var20.preview.bind(var7);
               this.catalogStates.put(var7, var20);
               int var8 = Math.round(var20.x);
               int var9 = Math.round(var20.y);
               int var10 = Math.round(var20.size);
               int var11 = Math.round(Math.max(var20.y, var20.clipTop));
               int var12 = Math.round(Math.min(var20.y + var20.size, var20.clipBottom));
               if (var10 > 0 && var12 > var11) {
                  var1.enableScissor(var8, var11, var8 + var10, var12);

                  try {
                     var1.entity(
                        var7,
                        54.0F,
                        new Vector3f(0.0F, var7.boundingBoxHeight * 0.5F, 0.0F),
                        new Quaternionf().rotateZ((float) Math.PI).rotateX(0.12F).rotateY(0.35F),
                        null,
                        var8,
                        var9,
                        var8 + var10,
                        var9 + var10
                     );
                  } finally {
                     var1.disableScissor();
                  }
               }
            }
         }
      }
   }

   @Override
   public String cosmeticEquipmentActionLabel(boolean var1) {
      return "Reset view";
   }

   @Override
   public String cosmeticPreviewSubtitle() {
      return "Netherite armor";
   }

   @Override
   public void tick() {
      super.tick();
      if (this.player != null) {
         this.player.tickCount++;
      }
   }

   public void removed() {
      if (this.preview != null) {
         this.preview.close();
      }

      for (RecoveredWeClass.Card var2 : this.cards) {
         var2.preview.close();
         var2.renderer.close();
      }

      this.catalogStates.clear();
      this.config.save();
      super.removed();
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      RecoveredUpClass var3 = this.findRegion(var1.x(), var1.y());
      if (var1.button() == 0 && var3 != null) {
         if (var3.kind() == RecoveredUoClass.COSMETIC && var3.target() instanceof String var4) {
            this.effect.set(var4);
            this.config.save();
            return true;
         }

         if (var3.kind() == RecoveredUoClass.COSMETIC_EQUIPMENT_ACTION) {
            this.cosmeticRotationTarget = this.pitch = 0.0F;
            this.zoom = 1.0F;
            return true;
         }
      }

      if (var1.button() == 0 && this.overModel(var1.x(), var1.y())) {
         this.rotating = true;
         return true;
      } else {
         return super.mouseClicked(var1, var2);
      }
   }

   public static final class Card {
      public final String name;
      public float size;
      public float y;
      public boolean visible;
      public float x;
      public float clipBottom;
      public final RecoveredPeClass preview;
      public float clipTop;
      public final GuiEntityRenderer renderer;

      public Card(RecoveredWeClass param1, final String nullx) {
         Objects.requireNonNull(param1);
         super();
         this.name = nullx;
         this.preview = new RecoveredPeClass(param1.module, param1.player, nullx);

         class Anonymous1 extends GuiEntityRenderer {
            private GuiEntityRenderState destination;
            private boolean ready;

            public void prepare(GuiEntityRenderState var1, GuiRenderState var2, FeatureRenderDispatcher var3, int var4) {
               this.destination = var1;
               GuiEntityRenderState var5 = new GuiEntityRenderState(
                  var1.renderState(), var1.translation(), var1.rotation(), null, 0, 0, 192, 192, nullx.equals("Deadheads") ? 27.0F : 54.0F, null
               );
               super.prepare(var5, var2, var3, 1);
               this.ready = true;
            }

            public Anonymous1(final EntityRenderDispatcher nullxxx) {
               super(nullxxx);
            }

            public void blitTexture(GuiEntityRenderState var1, GuiRenderState var2) {
               super.blitTexture(this.destination, var2);
            }

            public boolean textureIsReadyToBlit(GuiEntityRenderState var1) {
               return this.ready;
            }
         }

         this.renderer = new Anonymous1(param1.minecraft.getEntityRenderDispatcher());
      }
   }
}
