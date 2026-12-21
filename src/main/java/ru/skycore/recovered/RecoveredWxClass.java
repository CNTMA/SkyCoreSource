package ru.skycore.recovered;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public final class RecoveredWxClass {
   private static final ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(2);
   private static final ConcurrentHashMap<String, RecoveredWyClass> MEMBERS = new ConcurrentHashMap<>();
   private static final AtomicBoolean COORD_PUSH_IN_FLIGHT = new AtomicBoolean(false);
   private static final AtomicBoolean COORD_PULL_IN_FLIGHT = new AtomicBoolean(false);
   private static volatile String partyCode = "";
   private static volatile int partyMemberCount;
   private static volatile String partyName = "";
   private static final long COORD_SYNC_INTERVAL_MS = 1000L;
   private static long lastChatAtMs;
   private static volatile String partyLeader = "";
   private static volatile String lastTimestamp = "";
   private static volatile String pendingInviteFrom = "";
   private static volatile long lastCoordSyncAtMs;
   private static volatile String pendingInvitePartyName = "";
   private static final List<String> partyMemberNames = Collections.synchronizedList(new ArrayList<>());
   private static final long CHAT_COOLDOWN_MS = 4000L;

   private static String eventString(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5) && !var0.get(var5).isJsonNull()) {
            String var6 = var0.get(var5).getAsString();
            if (var6 != null && !var6.isBlank()) {
               return var6;
            }
         }
      }

      return "";
   }

   public static String getPendingInviteFrom() {
      return pendingInviteFrom == null ? "" : pendingInviteFrom;
   }

   private static void partySystem(String var0) {
   }

   public static void accept() {
   }

   public static String getPendingInvitePartyName() {
      return pendingInvitePartyName == null ? "" : pendingInvitePartyName;
   }

   private static boolean isSuccess(JsonObject var0) {
      return var0 != null && var0.has("status") && "success".equals(var0.get("status").getAsString());
   }

   private static void applyPartyMembers(JsonObject var0) {
   }

   public static void leave() {
   }

   public static boolean hasPendingInvite() {
      return pendingInviteFrom != null && !pendingInviteFrom.isBlank();
   }

   private static void scheduleCoordinateSync(String var0, Runnable var1) {
   }

   private static boolean isInviteAccepted(String var0) {
      return false;
   }

   private static boolean isInviteDeclined(String var0) {
      return false;
   }

   public static boolean isMetkaEnabled() {
      return false;
   }

   private static void resetCursor() {
   }

   public static void kick(String var0) {
   }

   private static void runOnMain(Runnable var0) {
   }

   public static boolean isLeader() {
      return false;
   }

   private static JsonObject baseJson() {
      JsonObject var0 = new JsonObject();
      var0.addProperty(RecoveredTmClass.jsonApiKey(), RecoveredWhClass.getApiKey());
      var0.addProperty("username", RecoveredWzClass.resolveUsername());
      return var0;
   }

   private static void showInvite(String var0, String var1) {
   }

   private static void tick() {
   }

   private static void syncCoordinatesTick() {
   }

   public static void sendChat(String var0) {
   }

   public static void leaveOnExit() {
   }

   public static List<String> getMemberNames() {
      return Collections.emptyList();
   }

   private static String errorMessage(JsonObject var0) {
      return var0 != null && var0.has("message") ? var0.get("message").getAsString() : "ошибка";
   }

   private static void clearLocalParty() {
   }

   public static void invite(String var0) {
   }

   private static String readBody(HttpURLConnection var0) {
      return "";
   }

   private static void pollUpdates(String var0) {
   }

   public static String getPartyName() {
      return partyName != null && !partyName.isBlank() ? partyName : getPartyCode();
   }

   private RecoveredWxClass() {
   }

   private static void snapshotAndPushCoordinates() {
   }

   private static void scheduleCoordinateSync(String var0) {
   }

   public static boolean hasParty() {
      return false;
   }

   public static void disband() {
   }

   private static void displayPartyMessage(String var0, String var1) {
   }

   public static void decline() {
   }

   private static JsonObject parseJson(String var0) {
      return var0 != null && !var0.isBlank() ? JsonParser.parseString(var0).getAsJsonObject() : new JsonObject();
   }

   public static List<RecoveredWyClass> getMembersForRender() {
      return Collections.emptyList();
   }

   public static void create(String var0) {
   }

   private static MutableComponent actionButton(String var0, ChatFormatting var1, String var2, String var3) {
      Style var4 = Style.EMPTY.withColor(var1).withBold(true).withClickEvent(new RunCommand(var2)).withHoverEvent(new ShowText(Component.literal(var3)));
      return Component.literal("[" + var0 + "]").setStyle(var4);
   }

   private static JsonObject post(String var0, JsonObject var1) throws Exception {
      JsonObject var10000 = new JsonObject();
      var10000.addProperty("success", Boolean.FALSE);
      var10000.addProperty("error", "SkyCore services are disabled");
      return var10000;
   }

   public static String getLeader() {
      return partyLeader == null ? "" : partyLeader;
   }

   private static void leaveInternal(boolean var0) {
   }

   public static String getPartyCode() {
      return partyCode == null ? "" : partyCode;
   }

   private static void pullCoordinates() {
   }

   public static void init() {
   }

   static {
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {}));
   }
}
