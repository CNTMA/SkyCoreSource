package ru.skycore.module.misc;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.recovered.RecoveredWvClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.StringSetting;

public final class AutoDuelModule extends Module implements RecoveredRaClass {
   private String queuedMoneyDuel;
   private double lastPosZ;
   private static final long SPAM_WAIT_MS = 8000L;
   private long nextBet;
   private final HashMap<String, Long> duelTimestamps;
   private final List<String> sent;
   private String pendingBal;
   private final BooleanSetting bet;
   private final RecoveredWvClass counter2;
   private final RecoveredWvClass counterChoice;
   private static final Pattern PLAYER_NAME = Pattern.compile("^\\w{3,16}$");
   private double lastPosY;
   private final BooleanSetting noFriends;
   private double lastPosX;
   private final StringSetting minBalance;
   private final RecoveredWvClass counter;
   private long betEscAt;
   private long spamUntil;
   private final StringSetting betAmount;
   private final RecoveredWvClass counterTo;
   private static final Pattern BALANCE_LINE = Pattern.compile("(?iu)баланс\\s*»\\s*(?:баланс\\s+)?(\\w{3,16})\\s*:\\s*([\\d\\s,\\.\\u00a0]+)");
   private String queuedDuel;
   private static final List<String> KIT_MODES = List.of(
      "Shield", "Thorns III", "Bow", "Totems", "Healing", "Heads", "Classic", "Cheater Paradise", "Netherite"
   );
   private final ModeSetSetting mode = this.add(new ModeSetSetting("Kit", KIT_MODES, new LinkedHashSet<>(KIT_MODES)));
   public static final AutoDuelModule INSTANCE = new AutoDuelModule();
   private String pendingBetEsc;

   private long peekNextBet() {
      return Math.max(this.baseBet(), this.nextBet);
   }

   private boolean containsAny(String var1, String... var2) {
      for (String var6 : var2) {
         if (var1.contains(var6)) {
            return true;
         }
      }

      return false;
   }

   private void resetQueue() {
      this.sent.clear();
      this.pendingBal = null;
      this.queuedDuel = null;
      this.pendingBetEsc = null;
      this.queuedMoneyDuel = null;
      this.betEscAt = 0L;
      this.spamUntil = 0L;
      this.nextBet = this.baseBet();
      this.counter.reset();
      this.counter2.reset();
   }

   private String strip(String var1) {
      if (var1 == null) {
         return "";
      }

      String var2 = ChatFormatting.stripFormatting(var1);
      if (var2 == null) {
         var2 = var1;
      }

      return var2.replaceAll("§.", "").replace(' ', ' ').trim();
   }

   private boolean looksLikeBalanceSpam(String var1) {
      return var1.contains("баланс") && (var1.contains("»") || var1.contains(":"));
   }

   private List<String> getOnlinePlayers() {
      return mc.player != null && mc.player.connection != null
         ? mc.player
            .connection
            .getOnlinePlayers()
            .stream()
            .map(PlayerInfo::getProfile)
            .<String>map(GameProfile::name)
            .filter(var0 -> PLAYER_NAME.matcher(var0).matches())
            .collect(Collectors.toList())
         : List.of();
   }

   private boolean canChallenge(String var1) {
      if (this.sent.contains(var1) || var1.equals(mc.getUser().getName())) {
         return false;
      } else if (this.noFriends.get() && RecoveredUeClass.INSTANCE.isFriend(var1)) {
         return false;
      } else {
         return !this.duelTimestamps.containsKey(var1) ? true : System.currentTimeMillis() - this.duelTimestamps.get(var1) >= 31000L;
      }
   }

   private long commandDelayMs() {
      return this.useMoneyBet() ? 1000L : 800L;
   }

   @Override
   public void onDisable() {
      this.resetQueue();
      super.onDisable();
   }

   private long baseBet() {
      return Math.max(0L, this.parseAmount(this.betAmount.get()));
   }

   private long takeNextBet() {
      long var1 = this.peekNextBet();
      this.nextBet = var1 == Long.MAX_VALUE ? var1 : var1 + 1L;
      return var1;
   }

   private boolean useMoneyBet() {
      return this.bet.get() && !this.betDigits().isEmpty();
   }

   private long requiredBalance() {
      long var1 = this.parseAmount(this.minBalance.get());
      if (this.useMoneyBet()) {
         var1 = Math.max(var1, this.peekNextBet());
      }

      return Math.max(0L, var1);
   }

   private String digits(String var1) {
      return var1 != null && !var1.isEmpty() ? var1.replaceAll("\\D", "") : "";
   }

   private String betDigits() {
      return this.digits(this.betAmount.get());
   }

   private void closeDuelScreen() {
      if (mc.player != null) {
         mc.player.closeContainer();
      } else {
         mc.gui.setScreen(null);
      }
   }

   private AutoDuelModule() {
      super("Auto Duel", "Automatically challenges players to duels", Category.MISC);
      this.noFriends = this.add(new BooleanSetting("Skip Friends", true));
      this.bet = this.add(new BooleanSetting("Bet", true));
      this.sent = Lists.newArrayList();
      this.counter = new RecoveredWvClass();
      this.counter2 = new RecoveredWvClass();
      this.counterChoice = new RecoveredWvClass();
      this.counterTo = new RecoveredWvClass();
      this.duelTimestamps = new HashMap<>();
      this.minBalance = this.add(new StringSetting("Min Balance", "0", 12));
      this.betAmount = this.add(new StringSetting("Amount", "1000000", 12));
      this.minBalance.visibleWhen(this::useMoneyBet);
      this.betAmount.visibleWhen(this::useMoneyBet);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
   }

   private void onPreTick(PlayerEventBj var1) {
      if (this.isEnabled() && mc.player != null && mc.level != null) {
         List<String> var2 = this.getOnlinePlayers();
         double var3 = Math.sqrt(
            Math.pow(this.lastPosX - mc.player.getX(), 2.0) + Math.pow(this.lastPosY - mc.player.getY(), 2.0) + Math.pow(this.lastPosZ - mc.player.getZ(), 2.0)
         );
         if (var3 > 500.0) {
            this.setEnabled(false);
         } else {
            this.lastPosX = mc.player.getX();
            this.lastPosY = mc.player.getY();
            this.lastPosZ = mc.player.getZ();
            if (this.counter2.finished(80L * Math.max(1, var2.size()))) {
               this.sent.clear();
               this.counter2.reset();
            }

            boolean var5 = mc.gui.screen() instanceof AbstractContainerScreen;
            if (this.useMoneyBet() && this.pendingBetEsc != null) {
               if (var5) {
                  this.closeDuelScreen();
                  this.queuedMoneyDuel = this.pendingBetEsc;
                  this.pendingBetEsc = null;
                  this.betEscAt = System.currentTimeMillis();
                  this.counter.reset();
                  return;
               }

               if (this.counter.finished(1500L)) {
                  this.queuedMoneyDuel = this.pendingBetEsc;
                  this.pendingBetEsc = null;
                  this.betEscAt = System.currentTimeMillis();
                  this.counter.reset();
               }
            }

            if (!var5 && System.currentTimeMillis() >= this.spamUntil && this.counter.finished(this.commandDelayMs())) {
               if (this.useMoneyBet()) {
                  if (this.queuedMoneyDuel != null && System.currentTimeMillis() - this.betEscAt >= 250L) {
                     this.sendMoneyDuel(this.queuedMoneyDuel);
                     this.queuedMoneyDuel = null;
                  } else if (this.queuedDuel != null) {
                     this.sendDuel(this.queuedDuel);
                     this.queuedDuel = null;
                  } else if (this.pendingBal != null && this.counter.finished(2500L)) {
                     this.sent.add(this.pendingBal);
                     this.pendingBal = null;
                     this.counter.reset();
                  } else if (this.pendingBal == null && this.pendingBetEsc == null && this.queuedMoneyDuel == null) {
                     this.sendNextBal(var2);
                  }
               } else {
                  this.sendNextPlainDuel(var2);
               }
            }

            if (!this.useMoneyBet() && mc.player.containerMenu instanceof ChestMenu && mc.gui.screen() instanceof AbstractContainerScreen var6) {
               String var13 = var6.getTitle().getString();
               if (var13.contains("Выбор набора (1/1)")) {
                  ArrayList var9 = new ArrayList();
                  int var10 = 0;

                  for (String var12 : KIT_MODES) {
                     if (this.mode.isSelected(var12)) {
                        var9.add(var10);
                     }

                     var10++;
                  }

                  Collections.shuffle(var9);
                  if (!var9.isEmpty() && this.counterChoice.finished(80L)) {
                     RecoveredQxClass.clickSlotId((Integer)var9.getFirst(), 0, ContainerInput.QUICK_MOVE, true);
                     this.counterChoice.reset();
                  }
               } else if (var13.contains("Настройка поединка") && this.counterTo.finished(80L)) {
                  RecoveredQxClass.clickSlotId(0, 0, ContainerInput.QUICK_MOVE, true);
                  this.counterTo.reset();
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.resetQueue();
      if (mc.player != null) {
         this.lastPosX = mc.player.getX();
         this.lastPosY = mc.player.getY();
         this.lastPosZ = mc.player.getZ();
      }
   }

   private void sendNextPlainDuel(List<String> var1) {
      for (String var3 : var1) {
         if (this.canChallenge(var3)) {
            this.sent.add(var3);
            this.sendDuel(var3);
            return;
         }
      }
   }

   private long parseAmount(String var1) {
      String var2 = this.digits(var1);
      if (var2.isEmpty()) {
         return 0L;
      }

      try {
         return Long.parseLong(var2);
      } catch (NumberFormatException var7) {
         return 0L;
      }
   }

   private void sendDuel(String var1) {
      if (mc.player != null && mc.player.connection != null) {
         if (this.useMoneyBet()) {
            mc.player.connection.sendCommand("duel " + var1);
            this.pendingBetEsc = var1;
         } else {
            mc.player.connection.sendCommand("duel " + var1);
            this.duelTimestamps.put(var1, System.currentTimeMillis());
         }

         this.counter.reset();
      }
   }

   private void onPacket(PacketEventBe var1) {
      if (this.isEnabled() && var1.getPacket() instanceof ClientboundSystemChatPacket var2) {
         String var13 = this.strip(var2.content() == null ? null : var2.content().getString());
         if (!var13.isEmpty()) {
            String var4 = var13.toLowerCase(Locale.ROOT);
            if (BALANCE_LINE.matcher(var13).find() || this.looksLikeBalanceSpam(var4)) {
               var1.cancel();
               if (!this.useMoneyBet()) {
                  return;
               }
            }

            if ((!var4.contains("начало") || !var4.contains("через") || !var4.contains("секунд"))
               && !var4.contains("дуэли » во время поединка запрещено использовать команды")) {
               if (this.containsAny(var4, "не спамь", "подождите", "не так быстро", "кулдаун", "cooldown")) {
                  this.spamUntil = System.currentTimeMillis() + 8000L;
                  this.counter.reset();
               } else if (this.useMoneyBet()) {
                  Matcher var5 = BALANCE_LINE.matcher(var13);
                  if (!var5.find()) {
                     if (this.pendingBal != null && this.containsAny(var4, "не найден", "не в сети", "оффлайн", "offline")) {
                        this.sent.add(this.pendingBal);
                        this.pendingBal = null;
                        this.counter.reset();
                     }
                  } else {
                     String var6 = var5.group(1);
                     long var7 = this.parseAmount(var5.group(2));
                     if (var6 != null && var7 >= 0L && this.pendingBal != null && this.pendingBal.equalsIgnoreCase(var6)) {
                        this.sent.add(this.pendingBal);
                        String var9 = this.pendingBal;
                        this.pendingBal = null;
                        this.counter.reset();
                        if (var7 > this.requiredBalance()) {
                           this.queuedDuel = var9;
                        }
                     }
                  }
               }
            } else {
               this.setEnabled(false);
            }
         }
      }
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   private void sendNextBal(List<String> var1) {
      for (String var3 : var1) {
         if (this.canChallenge(var3)) {
            mc.player.connection.sendCommand("bal " + var3);
            this.pendingBal = var3;
            this.counter.reset();
            return;
         }
      }
   }

   private void sendMoneyDuel(String var1) {
      if (mc.player != null && mc.player.connection != null) {
         long var2 = this.takeNextBet();
         mc.player.connection.sendCommand("duel " + var1 + " " + var2);
         this.duelTimestamps.put(var1, System.currentTimeMillis());
         this.counter.reset();
      }
   }
}
