package ru.skycore.module.misc;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Chat;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.impl.PvpBlacklistCommand;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.BossHealthOverlayMixin_d;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.GuiMoveModule;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredSpClass;
import ru.skycore.recovered.RecoveredUeClass;

public final class PvPFounderModule extends Module implements RecoveredRaClass {
   private ClientLevel world;
   public static final PvPFounderModule INSTANCE = new PvPFounderModule();
   private String pendingAuthor;
   private static final Pattern INVITE = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_/])/pvp(?=$|\\s|[!?,.])");
   private boolean commandSent;
   private static final int CONFIRM_SWORD_SLOT = 22;
   private static final Pattern CHAT = Pattern.compile("^([^:»➥→<>]{0,100}?)<?([A-Za-z0-9_]{1,16})(?:%vault_suffix%)?\\s*(?:>|:|»|➥|→)\\s*(.+)$");
   private long nextCommand;
   private static final Pattern PVP = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_])(?:pvp|пвп)(?![\\p{L}\\p{N}_])");
   private static final Pattern INACTIVE = Pattern.compile(
      "(?iu)не\\s*актив|отключ|выключ|заверш|окончен|законч|ист[её]к|disabled|inactive|expired|ended|\\boff\\b"
   );
   private boolean swordClicked;
   private long overlayUntil;
   private long waitUntil;
   private static final Pattern SECONDS = Pattern.compile("(?iu)(\\d{1,4})\\s*(?:сек|с\\b|sec|s\\b)");

   private static boolean matchesHead(ItemStack var0, String var1) {
      if (!var0.is(Items.PLAYER_HEAD)) {
         return false;
      }

      Component var2 = (Component)var0.get(DataComponents.CUSTOM_NAME);
      if (var2 == null) {
         var2 = (Component)var0.get(DataComponents.ITEM_NAME);
      }

      if (var2 != null) {
         String var3 = ChatFormatting.stripFormatting(var2.getString()).strip();
         if (var3.equalsIgnoreCase(var1)) {
            return true;
         }

         if (RecoveredUeClass.isValidName(var3)) {
            return false;
         }
      }

      ResolvableProfile var7 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
      return var7 != null && var7.name().filter(var1::equalsIgnoreCase).isPresent();
   }

   private boolean combatActive() {
      if (mc.level.getGameTime() < this.overlayUntil) {
         return true;
      }

      BossHealthOverlayMixin_d var1 = (BossHealthOverlayMixin_d)mc.gui.hud.getBossOverlay();
      return var1.skycore$getBossEvents().values().stream().anyMatch(var0 -> {
         String var1x = ChatFormatting.stripFormatting(var0.getName().getString());
         return PVP.matcher(var1x).find() && !INACTIVE.matcher(var1x).find();
      });
   }

   private void tick(PlayerEventBj var1) {
      this.syncWorld();
      if (this.isEnabled() && mc.player != null && mc.level != null) {
         if (this.pendingAuthor != null
            && (mc.level.getGameTime() >= this.waitUntil || RecoveredUeClass.INSTANCE.isFriend(this.pendingAuthor) || this.combatActive())) {
            this.pendingAuthor = null;
         }

         if (this.pendingAuthor != null && !this.commandSent) {
            if (mc.player.containerMenu != mc.player.inventoryMenu || mc.gui.screen() != null && !(mc.gui.screen() instanceof ChatScreen)) {
               this.pendingAuthor = null;
               return;
            }

            if (RecoveredSpClass.hasPlayerMovement() || mc.player.isSprinting() || GuiMoveModule.INSTANCE.hasPendingInventoryActions()) {
               return;
            }

            this.commandSent = true;
            this.waitUntil = mc.level.getGameTime() + 80L;
            mc.player.connection.sendCommand("pvp");
         }

         if (mc.gui.screen() instanceof AbstractContainerScreen var2 && mc.player.containerMenu instanceof ChestMenu var3 && var2.getMenu() == var3) {
            String var14 = ChatFormatting.stripFormatting(var2.getTitle().getString()).strip();
            int var5 = var3.getRowCount() == 5 && var14.equalsIgnoreCase("ВНИМАНИЕ!") ? 1 : 0;
            if (var5 == 0 && !PVP.matcher(var14).find()) {
               this.pendingAuthor = null;
            } else if (var5 == 0 || this.pendingAuthor != null || var3.getSlot(22).getItem().is(Items.DIAMOND_SWORD)) {
               int var6 = var5 == 0 && var14.toLowerCase(Locale.ROOT).contains("ожидание") ? 1 : 0;
               int var7 = -1;
               byte var8 = 0;
               int var9 = -1;
               byte var10 = 0;

               for (int var11 = 0; var11 < var3.getRowCount() * 9; var11++) {
                  ItemStack var12 = var3.getSlot(var11).getItem();
                  if (PvpBlacklistCommand.blocksHead(var12)) {
                     this.pendingAuthor = null;
                     mc.player.closeContainer();
                     return;
                  }

                  if (var6 != 0 && this.pendingAuthor != null && matchesHead(var12, this.pendingAuthor)) {
                     if (var7 >= 0) {
                        var8 = 1;
                     }

                     var7 = var11;
                  }

                  if (var5 != 0 ? var11 == 22 && var12.is(Items.DIAMOND_SWORD) : var12.is(ItemTags.SWORDS)) {
                     if (var9 >= 0) {
                        var10 = 1;
                     }

                     var9 = var11;
                  }
               }

               if (this.pendingAuthor != null && !GuiMoveModule.INSTANCE.hasPendingInventoryActions() && var3.getCarried().isEmpty() && mc.gameMode != null) {
                  if (var6 != 0) {
                     if (var7 < 0 || var8 != 0) {
                        return;
                     }

                     mc.gameMode.handleContainerInput(var3.containerId, var7, 0, ContainerInput.PICKUP, mc.player);
                     this.setEnabled(false);
                  } else if (!this.swordClicked && var9 >= 0 && var10 == 0) {
                     this.swordClicked = true;
                     this.waitUntil = mc.level.getGameTime() + 80L;
                     mc.gameMode.handleContainerInput(var3.containerId, var9, 0, ContainerInput.PICKUP, mc.player);
                  }
               }
            }
         }
      }
   }

   private PvPFounderModule() {
      super("PvPFounder", "Opens PvP invitations from chat", Category.MISC);
      ClientReceiveMessageEvents.CHAT.register((Chat)(var1, var2, var3, var4, var5) -> {
         if (var3 != null && var2 != null) {
            this.invite(var3.name(), var2.signedContent());
         } else {
            this.formatted(var1.getString());
         }
      });
      ClientReceiveMessageEvents.GAME.register((Game)(var1, var2) -> {
         if (var2) {
            this.updateOverlay(var1.getString());
         } else {
            this.formatted(var1.getString());
         }
      });
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::tick);
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   @Override
   public void onDisable() {
      this.pendingAuthor = null;
      super.onDisable();
   }

   private void invite(String var1, String var2) {
      if (this.isEnabled() && mc.level != null && mc.player != null && INVITE.matcher(var2).find()) {
         this.syncWorld();
         if (!RecoveredUeClass.INSTANCE.isFriend(var1)
            && !var1.equalsIgnoreCase(mc.player.getGameProfile().name())
            && !this.combatActive()
            && this.pendingAuthor == null
            && mc.level.getGameTime() >= this.nextCommand
            && mc.player.containerMenu == mc.player.inventoryMenu
            && !GuiMoveModule.INSTANCE.hasPendingInventoryActions()
            && (mc.gui.screen() == null || mc.gui.screen() instanceof ChatScreen)) {
            this.pendingAuthor = var1;
            this.commandSent = false;
            this.swordClicked = false;
            this.waitUntil = mc.level.getGameTime() + 80L;
            this.nextCommand = this.waitUntil;
         }
      }
   }

   private void updateOverlay(String var1) {
      if (mc.level != null) {
         this.syncWorld();
         String var2 = ChatFormatting.stripFormatting(var1);
         if (PVP.matcher(var2).find()) {
            Matcher var3 = SECONDS.matcher(var2);
            this.overlayUntil = INACTIVE.matcher(var2).find() ? 0L : mc.level.getGameTime() + (var3.find() ? 20L * Integer.parseInt(var3.group(1)) : 60L);
         }
      }
   }

   private void formatted(String var1) {
      if (this.isEnabled() && mc.player != null && INVITE.matcher(var1).find()) {
         Matcher var2 = CHAT.matcher(ChatFormatting.stripFormatting(var1).strip());
         if (var2.matches() && mc.getConnection() != null) {
            String var3 = var2.group(2);
            if (mc.getConnection().getPlayerInfo(var3) != null) {
               this.invite(var3, var2.group(3));
            }
         }
      }
   }

   private void syncWorld() {
      if (this.world != mc.level) {
         this.world = mc.level;
         this.waitUntil = this.nextCommand = this.overlayUntil = 0L;
         this.pendingAuthor = null;
      }
   }
}
