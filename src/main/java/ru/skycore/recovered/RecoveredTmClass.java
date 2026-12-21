package ru.skycore.recovered;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class RecoveredTmClass {
   private static final byte[] ENCODED_API_KEY = new byte[]{
      -118,
      123,
      125,
      4,
      -72,
      33,
      20,
      -53,
      -114,
      -17,
      4,
      126,
      95,
      -59,
      49,
      -82,
      -38,
      -5,
      123,
      75,
      75,
      3,
      -78,
      -92,
      95,
      127,
      28,
      -97,
      -17,
      -18,
      -26,
      -30,
      -50,
      39,
      54,
      4,
      -27,
      100,
      21,
      -42
   };
   private static final byte[] ENCODED_API_URL = new byte[]{
      -111, 100, 112, 23, -19, 124, 94, -41, -45, -22, 19, 43, 84, -107, 42, -86, -113, -80, 43, 78, 72, 92, -67, -95, 92, 125, 4
   };
   private static final byte[] ENCODED_SEND_MESSAGE = new byte[]{-118, 117, 106, 3, -120, 62, 20, -107, -103, -66, 90, 127};
   private static volatile String cachedOnlineCount;
   private static final byte[] ENCODED_SET_PREFIX = new byte[]{-118, 117, 112, 56, -89, 33, 20, -128, -125, -89};
   private static volatile String cachedApiUrl;
   private static final byte[] ENCODED_GET_UPDATES = new byte[]{-98, 117, 112, 56, -94, 35, 21, -121, -98, -70, 78};
   private static volatile String cachedGetPartyCoordinates;
   private static final byte[] ENCODED_PRESENCE = new byte[]{-119, 98, 97, 20, -78, 61, 18, -125};
   private static final byte[] ENCODED_PARTY_INVITE = new byte[]{-119, 113, 118, 19, -82, 12, 24, -120, -100, -74, 73, 127};
   private static final byte[] ENCODED_PARTY_ACCEPT = new byte[]{-119, 113, 118, 19, -82, 12, 16, -123, -119, -70, 77, 110};
   private static volatile String cachedJsonApiKey;
   private static final byte[] ENCODED_PARTY_DECLINE = new byte[]{-119, 113, 118, 19, -82, 12, 21, -125, -119, -77, 84, 116, 2};
   private static volatile String cachedPartyAccept;
   private static volatile String cachedApiKey;
   private static volatile String cachedUpdateCoordinates;
   private static volatile String cachedDisbandParty;
   private static final byte[] ENCODED_LEAVE_PARTY = new byte[]{-107, 117, 101, 17, -78, 12, 1, -121, -104, -85, 68};
   private static volatile String cachedPartyDecline;
   private static final byte[] ENCODED_DISBAND_PARTY = new byte[]{-99, 121, 119, 5, -74, 61, 21, -71, -102, -66, 79, 110, 30};
   private static volatile String cachedPartyInvite;
   private static volatile String cachedGetUpdates;
   private static volatile String cachedPresence;
   private static final byte[] ENCODED_ONLINE_COUNT = new byte[]{-106, 126, 104, 14, -71, 54, 46, -123, -123, -86, 83, 110};
   private static final byte[] ENCODED_SEND_PARTY_MESSAGE = new byte[]{-118, 117, 106, 3, -120, 35, 16, -108, -98, -90, 98, 119, 2, -43, 119, -3, -39, -5};
   private static volatile String cachedLeaveParty;
   private static final byte[] ENCODED_UPDATE_COORDINATES = new byte[]{-116, 96, 96, 6, -93, 54, 46, -123, -123, -80, 79, 126, 14, -56, 101, -24, -37, -19};
   private static volatile String cachedStatusOffline;
   private static volatile String cachedSendMessage;
   private static final byte[] ENCODED_GET_PARTY_COORDINATES = new byte[]{
      -98, 117, 112, 56, -89, 50, 3, -110, -109, -128, 94, 117, 8, -44, 96, -11, -48, -1, 109, 26, 12
   };
   private static volatile String cachedSetPrefix;
   private static final byte[] ENCODED_JSON_API_KEY = new byte[]{-104, 96, 109, 56, -68, 54, 8};
   private static volatile byte[] cachedStream;
   private static volatile String cachedSendPartyMessage;
   private static volatile String cachedStatusOnline;
   private static final byte[] ENCODED_STATUS_ONLINE = new byte[]{-106, 126, 104, 14, -71, 54};
   private static final byte[] ENCODED_STATUS_OFFLINE = new byte[]{-106, 118, 98, 11, -66, 61, 20};

   public static String pathPartyAccept() {
      String var0 = cachedPartyAccept;
      if (var0 == null) {
         var0 = decode(ENCODED_PARTY_ACCEPT);
         cachedPartyAccept = var0;
      }

      return var0;
   }

   private static byte[] xorDecode(byte[] var0) {
      byte[] var1 = sha256Stream();
      byte[] var2 = new byte[var0.length];

      for (int var3 = 0; var3 < var0.length; var3++) {
         var2[var3] = (byte)(var0[var3] ^ var1[var3 % var1.length]);
      }

      return var2;
   }

   private static String decode(byte[] var0) {
      if (var0 != null && var0.length != 0) {
         byte[] var1 = xorDecode(var0);
         if (var1 == null) {
            throw new IllegalStateException("IRC decode failed");
         } else {
            return new String(var1, StandardCharsets.UTF_8);
         }
      } else {
         throw new IllegalStateException("IRC ciphertext missing");
      }
   }

   public static String pathDisbandParty() {
      String var0 = cachedDisbandParty;
      if (var0 == null) {
         var0 = decode(ENCODED_DISBAND_PARTY);
         cachedDisbandParty = var0;
      }

      return var0;
   }

   public static String pathUpdateCoordinates() {
      String var0 = cachedUpdateCoordinates;
      if (var0 == null) {
         var0 = decode(ENCODED_UPDATE_COORDINATES);
         cachedUpdateCoordinates = var0;
      }

      return var0;
   }

   private RecoveredTmClass() {
   }

   public static String pathPresence() {
      String var0 = cachedPresence;
      if (var0 == null) {
         var0 = decode(ENCODED_PRESENCE);
         cachedPresence = var0;
      }

      return var0;
   }

   public static String decodeApiKey() {
      String var0 = cachedApiKey;
      if (var0 == null) {
         var0 = decode(ENCODED_API_KEY);
         cachedApiKey = var0;
      }

      return var0;
   }

   public static String pathSendPartyMessage() {
      String var0 = cachedSendPartyMessage;
      if (var0 == null) {
         var0 = decode(ENCODED_SEND_PARTY_MESSAGE);
         cachedSendPartyMessage = var0;
      }

      return var0;
   }

   public static String pathSetPrefix() {
      String var0 = cachedSetPrefix;
      if (var0 == null) {
         var0 = decode(ENCODED_SET_PREFIX);
         cachedSetPrefix = var0;
      }

      return var0;
   }

   public static String statusOnline() {
      String var0 = cachedStatusOnline;
      if (var0 == null) {
         var0 = decode(ENCODED_STATUS_ONLINE);
         cachedStatusOnline = var0;
      }

      return var0;
   }

   public static String pathLeaveParty() {
      String var0 = cachedLeaveParty;
      if (var0 == null) {
         var0 = decode(ENCODED_LEAVE_PARTY);
         cachedLeaveParty = var0;
      }

      return var0;
   }

   public static String pathSendMessage() {
      String var0 = cachedSendMessage;
      if (var0 == null) {
         var0 = decode(ENCODED_SEND_MESSAGE);
         cachedSendMessage = var0;
      }

      return var0;
   }

   public static String decodeApiUrl() {
      String var0 = cachedApiUrl;
      if (var0 == null) {
         var0 = decode(ENCODED_API_URL);
         cachedApiUrl = var0;
      }

      return var0;
   }

   public static String pathGetUpdates() {
      String var0 = cachedGetUpdates;
      if (var0 == null) {
         var0 = decode(ENCODED_GET_UPDATES);
         cachedGetUpdates = var0;
      }

      return var0;
   }

   private static byte[] sha256Stream() {
      byte[] var0 = cachedStream;
      if (var0 != null) {
         return var0;
      }

      byte[] var1 = nativeSha256Key();
      if (var1 != null && var1.length != 0) {
         try {
            MessageDigest var2 = MessageDigest.getInstance("SHA-256");
            var0 = var2.digest(var1);
         } catch (NoSuchAlgorithmException var6) {
            throw new IllegalStateException("SHA-256 unavailable", var6);
         }

         if (var0 != null && var0.length != 0) {
            cachedStream = var0;
            return var0;
         } else {
            throw new IllegalStateException("IRC SHA-256 returned empty");
         }
      } else {
         throw new IllegalStateException("IRC native key unavailable");
      }
   }

   public static String pathPartyInvite() {
      String var0 = cachedPartyInvite;
      if (var0 == null) {
         var0 = decode(ENCODED_PARTY_INVITE);
         cachedPartyInvite = var0;
      }

      return var0;
   }

   public static String pathGetPartyCoordinates() {
      String var0 = cachedGetPartyCoordinates;
      if (var0 == null) {
         var0 = decode(ENCODED_GET_PARTY_COORDINATES);
         cachedGetPartyCoordinates = var0;
      }

      return var0;
   }

   public static String pathPartyDecline() {
      String var0 = cachedPartyDecline;
      if (var0 == null) {
         var0 = decode(ENCODED_PARTY_DECLINE);
         cachedPartyDecline = var0;
      }

      return var0;
   }

   public static String statusOffline() {
      String var0 = cachedStatusOffline;
      if (var0 == null) {
         var0 = decode(ENCODED_STATUS_OFFLINE);
         cachedStatusOffline = var0;
      }

      return var0;
   }

   public static String pathOnlineCount() {
      String var0 = cachedOnlineCount;
      if (var0 == null) {
         var0 = decode(ENCODED_ONLINE_COUNT);
         cachedOnlineCount = var0;
      }

      return var0;
   }

   private static byte[] nativeSha256Key() {
      byte var0 = 90;
      byte[] var1 = new byte[]{9, 49, 35, 25, 53, 40, 63, 121, 51, 40, 57, 26, 104, 106, 104, 108};
      byte[] var2 = new byte[16];

      for (int var3 = 0; var3 < 16; var3++) {
         var2[var3] = (byte)(var1[var3] ^ var0);
      }

      return var2;
   }

   public static String jsonApiKey() {
      String var0 = cachedJsonApiKey;
      if (var0 == null) {
         var0 = decode(ENCODED_JSON_API_KEY);
         cachedJsonApiKey = var0;
      }

      return var0;
   }
}
