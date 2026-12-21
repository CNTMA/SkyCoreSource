package ru.skycore.module.misc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.KeybindSetting;

public final class ReallyWorldHelperModule extends Module {
   private final BooleanSetting close = this.add(new BooleanSetting("Close menu", false));
   private final Set<String> bannedWords;
   private boolean trapRequested;
   private final BooleanSetting bindTrap;
   private long actionGeneration;
   public static final ReallyWorldHelperModule INSTANCE = new ReallyWorldHelperModule();
   private int returnDelayTicks;
   private final KeybindSetting bindTrapKey;
   private final BooleanSetting filter = this.add(new BooleanSetting("Chat filter", false));
   private int queuedReturnSlot;
   private boolean swapRequested;
   private final KeybindSetting antiPoletKey = this.add(new KeybindSetting("Anti flight key", -1));
   private boolean returnSwapRequested;
   private final BooleanSetting grimBypass;
   private int sneakTicks;

   private ReallyWorldHelperModule() {
      super("ReallyWorld Helper", "ReallyWorld QoL helpers", Category.MISC);
      this.bindTrap = this.add(new BooleanSetting("Trap bind", false));
      this.bindTrapKey = this.add(new KeybindSetting("Trap key", 1002));
      this.grimBypass = this.add(new BooleanSetting("Grim bypass", true));
      this.queuedReturnSlot = -1;
      this.bannedWords = new HashSet<>(
         Arrays.asList(
            "акриен(а|у|ом|е|чик)?",
            "рич(а|у|ом|ей|е)?",
            "ньюкод(ом|а|у|ами|ик|е)?",
            "экспенсив(ом|а|у|ами|е)?",
            "импакт(ом|а|у|ами|ик|е)?",
            "экселлент(ом|а|у|ами|ик|е)?",
            "экселент(ом|а|у|ами|ик)?",
            "катлаван(ом|а|у|ами|чик)?",
            "катлован(ом|а|у|ами|чик)?",
            "целестиал(ом|а|у|ами|е)?",
            "целк(ой|а|у|ами|очка|е)?",
            "матикс(ом|а|у|ами|е)?",
            "инерти(я|ей|ю|ями|е)?",
            "эксп(а|ой|ою|у|уличка|е)?",
            "флюгер(ом|а|у|ами)?",
            "рикер(а|у|ом|очек)?",
            "фанпе(й|ю|я|ем|е|йчик)?",
            "вексайд(ом|а|у|ами|ик|е)?",
            "нурсултан(а|у|е|ом|чик)?",
            "нурик(а|у|ом|е)?",
            "нурлан(а|у|ом|чик|е)?",
            "векс(ом|у|а|ами|ик|е)?",
            "релейк(ом|у|а|ами|е)?",
            "арбуз(ом|а|у|ами|ик|е)?",
            "вилд(ом|у|а|ами|ик|е)?",
            "фантайм(е|а|у)?",
            "холик(е|а|у)?",
            "холиворлд(а|у|е)?",
            "рокстар(ом|а|у|ами|чик|е)?",
            "рогалик(а|у|ом|е)?",
            "тандерхак(ом|у|и|ами|а|е)?",
            "ликвидбаунс(а|у|ами|е)?",
            "expensive",
            "celestial",
            "newcode",
            "arbuz",
            "akrien",
            "nursultan",
            "relake",
            "wild",
            "wurst",
            "catlovan",
            "excellent",
            "rockstar",
            "catlavan",
            "impact",
            "matix",
            "inertia",
            "wex",
            "wexside",
            "nurik",
            "nurlan",
            "rich",
            "funpay",
            "fluger",
            "riker",
            "funtime",
            "holyworld",
            "wwe",
            "hvh",
            "rogalik",
            "thunderhack",
            "liquidbounce"
         )
      );
      this.bindTrapKey.visibleWhen(this.bindTrap::get);
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onInput);
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> {
         if (this.isEnabled()) {
            this.newTick();
         }
      });
   }

   private void onKey(KeyInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         this.handleBind(var1.key().key());
      }
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   public boolean shouldCloseMenu(ClientboundOpenScreenPacket var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      return this.closeMenuEnabled() && var2 != null && var2.tickCount < 100 && var1.getTitle().getString().contains("ꈁꀀꈂꌁꈂꀁ§0ꈃꄀ");
   }

   public void cancelPendingAction() {
      this.actionGeneration++;
      this.trapRequested = false;
      this.swapRequested = false;
      this.returnSwapRequested = false;
      this.queuedReturnSlot = -1;
      this.sneakTicks = 0;
      this.returnDelayTicks = 0;
      if (Minecraft.getInstance().options != null) {
         Minecraft.getInstance().options.keyShift.setDown(false);
      }
   }

   private ItemStack itemIcon(Item var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return ItemStack.EMPTY;
      }

      if (var2.getMainHandItem().is(var1)) {
         return var2.getMainHandItem().copy();
      }

      if (var2.getOffhandItem().is(var1)) {
         return var2.getOffhandItem().copy();
      }

      int var3 = RecoveredQxClass.getSlot(var1);
      return var3 < 0 ? ItemStack.EMPTY : var2.getInventory().getItem(var3).copy();
   }

   private void onMouse(MouseInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         this.handleBind(1000 + var1.button().button());
      }
   }

   private void onInput(MovementInputEvent var1) {
      if (this.isEnabled() && var1 != null && this.sneakTicks > 0) {
         var1.setShift(true);
         Minecraft var2 = Minecraft.getInstance();
         if (var2.options != null) {
            var2.options.keyShift.setDown(true);
         }
      }
   }

   @Override
   public void onDisable() {
      this.cancelPendingAction();
   }

   private void notifyUsed(String var1, ItemStack var2) {
      SkycoreClient.modules().get(InterfaceModule.class).ifPresent(var2xx -> var2xx.notifications().onItemUsed(var1, var2));
   }

   private void handleBind(int var1) {
      if (var1 == this.antiPoletKey.get() && this.antiPoletKey.get() != -1) {
         this.requestAntiPolet();
      }

      if (this.bindTrap.get() && var1 == this.bindTrapKey.get()) {
         this.requestBindTrap();
      }
   }

   private void requestBindTrap() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null
         && var1.level != null
         && !this.trapRequested
         && !var2.getCooldowns().isOnCooldown(Items.HEART_OF_THE_SEA.getDefaultInstance())
         && RecoveredQxClass.getItemSlot(Items.HEART_OF_THE_SEA) != -1) {
         this.trapRequested = true;
         long var3 = this.actionGeneration;
         RecoveredWoClass.schedule(() -> {
            if (this.isEnabled() && var3 == this.actionGeneration) {
               this.handlePendingTrap();
            }
         });
      }
   }

   private void executeAntiPolet() {
      if (RecoveredQxClass.getSlot(Items.FIREWORK_STAR) == -1) {
         RecoveredQqClass.displayInfo(RecoveredUuClass.text("No anti-flight item (firework star)."));
      } else {
         ItemStack var1 = this.itemIcon(Items.FIREWORK_STAR);
         int var2 = RecoveredQxClass.antipoletToOffhand(Items.FIREWORK_STAR);
         if (var2 != -1) {
            this.notifyUsed("Использован Антиполёт", var1);
            this.queuedReturnSlot = var2;
            this.returnDelayTicks = 6;
            this.sneakTicks = 4;
            Minecraft var3 = Minecraft.getInstance();
            if (var3.options != null) {
               var3.options.keyShift.setDown(true);
            }
         }
      }
   }

   public boolean shouldBlockChat(String var1) {
      if (this.isEnabled() && this.filter.get() && var1 != null) {
         String var2 = var1.toLowerCase(Locale.ROOT);

         for (String var4 : this.bannedWords) {
            if (var2.matches(".*" + var4 + ".*")) {
               RecoveredQqClass.displayWarning("В вашем сообщении найдено запрещённое слово, отправка отменена!");
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void handlePendingTrap() {
      if (this.trapRequested) {
         ItemStack var1 = this.itemIcon(Items.HEART_OF_THE_SEA);
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var2 != null && !var1.isEmpty() && !var2.getCooldowns().isOnCooldown(var1)) {
            RecoveredQxClass.inventorySwapClick(Items.HEART_OF_THE_SEA);
            this.notifyUsed("Использована трапка", var1);
         }

         this.trapRequested = false;
      }
   }

   public void requestAntiPolet() {
      if (!this.swapRequested && !this.returnSwapRequested && this.queuedReturnSlot == -1) {
         this.swapRequested = true;
         long var1 = this.actionGeneration;
         RecoveredWoClass.schedule(() -> {
            if (this.isEnabled() && var1 == this.actionGeneration && this.swapRequested) {
               this.swapRequested = false;
               if (Minecraft.getInstance().player != null) {
                  this.executeAntiPolet();
               }
            }
         });
      }
   }

   public void newTick() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var1.connection != null) {
         if (this.returnDelayTicks > 0) {
            this.returnDelayTicks--;
            if (this.returnDelayTicks == 0 && this.queuedReturnSlot != -1) {
               this.returnSwapRequested = true;
               int var2 = this.queuedReturnSlot;
               long var3 = this.actionGeneration;
               RecoveredWoClass.schedule(() -> {
                  if (this.isEnabled() && var3 == this.actionGeneration && this.returnSwapRequested) {
                     if (Minecraft.getInstance().player != null) {
                        RecoveredQxClass.moveItem(45, var2);
                     }

                     this.returnSwapRequested = false;
                     this.queuedReturnSlot = -1;
                  }
               });
            }
         }

         if (this.sneakTicks > 0) {
            this.sneakTicks--;
            if (this.sneakTicks == 0 && Minecraft.getInstance().options != null) {
               Minecraft.getInstance().options.keyShift.setDown(false);
            }
         }
      }
   }

   public boolean closeMenuEnabled() {
      return this.isEnabled() && this.close.get();
   }
}
