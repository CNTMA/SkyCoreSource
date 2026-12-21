package ru.skycore.render;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset.DownloadedTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin.Patch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import ru.skycore.recovered.RecoveredRlClass;
import ru.skycore.recovered.RecoveredRmClass;

public final class PlayerHeadSkinCache {
   private static final Pattern EY_BASE64 = Pattern.compile("(eyJ[A-Za-z0-9_\\-/=+]{40,}|ewog[A-Za-z0-9_\\-/=+\\s]{40,})");
   private static final Pattern HTTP_URL = Pattern.compile("https?://[A-Za-z0-9._~:/?#\\[\\]@!$&'()*+,;=%\\-]+", 2);
   private static final int MAX_URL_HINTS = 64;
   private static final int MAX_IMAGE_PIXELS = 65536;
   private static final Pattern TEXTURE_HASH = Pattern.compile("/texture/([a-fA-F0-9]{32,128})");
   private static final ExecutorService IO = Executors.newFixedThreadPool(1, var0 -> {
      Thread var1 = new Thread(var0, "pasta-head-skin");
      var1.setDaemon(true);
      return var1;
   });
   private static final int MAX_REDIRECTS = 3;
   private static final Object READY_LOCK = new Object();
   private static final LinkedHashMap<String, Identifier> READY = new LinkedHashMap<>(32, 0.75F, true);
   private static final Map<String, String> HASH_TO_KEY = new ConcurrentHashMap<>();
   private static final int MAX_READY_SKINS = 24;
   private static final Map<String, Identifier> BY_NICK = new ConcurrentHashMap<>();
   private static final int MAX_NICK_BINDINGS = 48;
   private static final int MAX_FAILED = 64;
   private static final Map<String, String> NICK_URL = new ConcurrentHashMap<>();
   private static final Map<Identifier, PlayerSkin> SKIN_BY_ID = new ConcurrentHashMap<>();
   private static final Map<String, Long> PENDING = new ConcurrentHashMap<>();
   private static final Map<String, Long> FAILED = new ConcurrentHashMap<>();
   private static final Map<UUID, String> URL_BY_PROFILE = new ConcurrentHashMap<>();
   private static volatile String LAST_APPLIED_URL;
   private static final Map<String, String> URL_BY_NAME = new ConcurrentHashMap<>();
   private static final int MAX_DOWNLOAD_BYTES = 131072;
   private static final long PENDING_STALE_MS = 60000L;
   private static final long FAIL_RETRY_MS = 30000L;

   public static String extractUrl(GameProfile var0) {
      if (var0 != null && var0.properties() != null && !var0.properties().isEmpty()) {
         for (Property var2 : var0.properties().values()) {
            String var3 = urlFromProperty(var2);
            if (var3 != null) {
               return cleanUrl(var3);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static RenderInfo renderInfoForUrl(PlayerSkinRenderCache var0, String var1, ItemStack var2, RenderInfo var3) {
      if (var1 != null && var0 != null) {
         String var4 = nickFromStack(var2);
         if (var4 != null && BY_NICK.containsKey(var4)) {
            PlayerSkin var10 = skinForId(BY_NICK.get(var4), NICK_URL.getOrDefault(var4, var1));
            Objects.requireNonNull(var0);
            Objects.requireNonNull(var0);
            return var0.new RenderInfo(gameProfileForUrl(NICK_URL.get(var4), var2, var3), var10, Patch.EMPTY);
         }

         if (var4 != null && NICK_URL.containsKey(var4)) {
            var1 = NICK_URL.get(var4);
         }

         request(var1, var4);
         PlayerSkin var5 = skinIfReadyUrl(var1, var4);
         if (var5 == null) {
            return var3;
         }

         GameProfile var6 = gameProfileForUrl(var1, var2, var3);
         Objects.requireNonNull(var0);
         Objects.requireNonNull(var0);
         return var0.new RenderInfo(var6, var5, Patch.EMPTY);
      } else {
         return var3;
      }
   }

   public static PlayerSkin resolveSkinForSubmit(ItemStack var0, RenderInfo var1) {
      if (var0 != null) {
         PlayerSkin var2 = skinIfReady(var0);
         if (var2 != null) {
            return var2;
         }
      }

      if (var1 == null) {
         return null;
      }

      try {
         Identifier var8 = var1.playerSkin().body().texturePath();
         if (var8 != null && var8.getPath().startsWith("skins/pasta_")) {
            return var1.playerSkin();
         }
      } catch (Throwable var4) {
      }

      GameProfile var9 = var1.gameProfile();
      String var3 = var9 != null ? extractUrl(var9) : null;
      return var3 == null ? null : skinIfReadyUrl(var3);
   }

   public static String extractUrlFromBlob(String var0) {
      if (var0 != null && !var0.isBlank()) {
         Matcher var1 = HTTP_URL.matcher(var0.replace("\\/", "/"));

         while (var1.find()) {
            String var2 = cleanUrl(var1.group());
            String var3 = var2.toLowerCase(Locale.ROOT);
            if (var3.contains("texture") || var3.contains("skin") || var3.contains("minecraft.net")) {
               return var2;
            }
         }

         var1.reset();
         if (var1.find()) {
            return cleanUrl(var1.group());
         }

         Matcher var8 = EY_BASE64.matcher(var0);

         while (var8.find()) {
            String var9 = var8.group().replace(" ", "").replace("\n", "").replace("\r", "");
            String var4 = urlFromBase64Token(var9);
            if (var4 != null) {
               return cleanUrl(var4);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static String resolveUrlFromStack(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && var0.is(Items.PLAYER_HEAD)) {
         RecoveredRlClass.fixItemStack(var0);
         return resolveUrlFromStackInternal(var0);
      } else {
         return null;
      }
   }

   public static String extractUrlFromTextureValue(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         String var2 = var1.toLowerCase(Locale.ROOT);
         if (!var2.startsWith("http://") && !var2.startsWith("https://")) {
            return TEXTURE_HASH.matcher(var1).matches()
                  || var1.length() >= 32
                     && var1.length() <= 128
                     && var1.chars().allMatch(var0x -> var0x >= 48 && var0x <= 57 || var0x >= 97 && var0x <= 102 || var0x >= 65 && var0x <= 70)
               ? cleanUrl("https://textures.minecraft.net/texture/" + var1)
               : extractUrlFromBlob(var1);
         } else {
            return cleanUrl(var1);
         }
      } else {
         return null;
      }
   }

   private static void rememberProfileUrl(ItemStack var0, String var1) {
      if (var0 != null && var1 != null) {
         ResolvableProfile var2 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
         if (var2 != null && var2.partialProfile() != null) {
            noteAppliedUrl(var2.partialProfile(), var1);
         } else {
            noteAppliedUrl(null, var1);
         }
      }
   }

   public static String cleanUrl(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim().replace("\\/", "/");
      StringBuilder var2 = new StringBuilder(var1.length());

      for (int var3 = 0; var3 < var1.length(); var3++) {
         char var4 = var1.charAt(var3);
         if (var4 == '"' || var4 == '\'' || var4 == '}' || var4 == ']' || var4 == ' ' || var4 == '<' || var4 == '>' || var4 == '\\' || var4 == ',') {
            break;
         }

         var2.append(var4);
      }

      var1 = var2.toString();
      if (var1.regionMatches(true, 0, "http://", 0, 7)) {
         var1 = "https://" + var1.substring(7);
      }

      return var1;
   }

   public static GameProfile gameProfileForUrl(String var0, ItemStack var1, RenderInfo var2) {
      if (var0 == null) {
         return var2 != null ? var2.gameProfile() : null;
      }

      GameProfile var3 = null;
      if (var1 != null) {
         ResolvableProfile var4 = (ResolvableProfile)var1.get(DataComponents.PROFILE);
         if (var4 != null) {
            var3 = var4.partialProfile();
         }
      }

      if (var3 == null && var2 != null) {
         var3 = var2.gameProfile();
      }

      UUID var10 = profileIdForUrl(var0);
      String var5 = var3 != null && var3.name() != null && !var3.name().isBlank() ? var3.name() : "skycore";
      if (var3 != null && var10.equals(var3.id()) && var3.properties() != null && !var3.properties().isEmpty()) {
         return var3;
      }

      PropertyMap var6 = var3 != null && var3.properties() != null
         ? var3.properties()
         : new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", encodedTextures(var0))));
      return new GameProfile(var10, var5, var6);
   }

   private static NativeImage ensureSkinSize(NativeImage var0) {
      int var1 = var0.getWidth();
      int var2 = var0.getHeight();
      if (var1 != 64 || var2 != 32 && var2 != 64) {
         NativeImage var3 = new NativeImage(64, 64, true);

         try {
            if (var1 > 0 && var2 > 0) {
               for (int var4 = 0; var4 < 64; var4++) {
                  int var5 = Math.min(var2 - 1, var4 * var2 / 64);

                  for (int var6 = 0; var6 < 64; var6++) {
                     int var7 = Math.min(var1 - 1, var6 * var1 / 64);
                     var3.setPixel(var6, var4, var0.getPixel(var7, var5));
                  }
               }
            }

            var0.close();
            return var3;
         } catch (Throwable var11) {
            var3.close();
            return var0;
         }
      } else {
         return var0;
      }
   }

   private static String urlFromBase64Token(String var0) {
      try {
         byte[] var1 = RecoveredRlClass.decodeBase64(var0);
         if (var1 == null) {
            return null;
         }

         String var2 = new String(var1, StandardCharsets.UTF_8);
         Matcher var3 = HTTP_URL.matcher(var2.replace("\\/", "/"));
         if (var3.find()) {
            return var3.group();
         }
      } catch (Throwable var4) {
      }

      return null;
   }

   private static PlayerSkin skinForId(Identifier var0, String var1) {
      return SKIN_BY_ID.computeIfAbsent(var0, var1xx -> {
         String var2 = var1 != null && !var1.isBlank() ? var1 : var1xx.toString();
         DownloadedTexture var3 = new DownloadedTexture(var1xx, var2);
         return PlayerSkin.insecure(var3, null, null, PlayerModelType.WIDE);
      });
   }

   public static PlayerSkin skinIfReadyUrl(String var0) {
      return skinIfReadyUrl(var0, null);
   }

   public static Identifier getIfReady(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = normalizeKey(var0);
         String var2 = textureHash(var0);
         synchronized (READY_LOCK) {
            Identifier var4 = READY.get(var1);
            if (var4 != null) {
               return var4;
            }

            if (var2 != null) {
               String var5 = HASH_TO_KEY.get(var2);
               if (var5 != null) {
                  return READY.get(var5);
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private static void putReady(String var0, String var1, Identifier var2) {
      synchronized (READY_LOCK) {
         while (READY.size() >= 24 && !READY.isEmpty()) {
            evictEldestReady();
         }

         READY.put(var0, var2);
         String var4 = textureHash(var1);
         if (var4 != null) {
            HASH_TO_KEY.put(var4, var0);
         }
      }
   }

   private static byte[] download(String var0, int var1) throws Exception {
      if (var1 <= 3 && var0 != null && !var0.isBlank()) {
         Minecraft var2 = Minecraft.getInstance();
         Proxy var3 = var2 != null ? var2.getProxy() : Proxy.NO_PROXY;
         HttpURLConnection var4 = (HttpURLConnection)URI.create(var0).toURL().openConnection(var3);
         var4.setInstanceFollowRedirects(false);
         var4.setDoInput(true);
         var4.setDoOutput(false);
         var4.setConnectTimeout(15000);
         var4.setReadTimeout(15000);
         var4.setRequestProperty("User-Agent", "Mozilla/5.0 (Minecraft)");
         var4.setRequestProperty("Accept", "*/*");
         var4.connect();
         int var5 = var4.getResponseCode();
         if (var5 != 301 && var5 != 302 && var5 != 303) {
            if (var5 / 100 != 2) {
               var4.disconnect();
               return null;
            }

            int var27 = var4.getContentLength();
            if (var27 > 131072) {
               var4.disconnect();
               return null;
            }

            try (
               InputStream var7 = var4.getInputStream();
               ByteArrayOutputStream var8 = new ByteArrayOutputStream();
            ) {
               byte[] var9 = new byte[8192];
               int var10 = 0;

               int var11;
               while ((var11 = var7.read(var9)) >= 0) {
                  var10 += var11;
                  if (var10 > 131072) {
                     return null;
                  }

                  var8.write(var9, 0, var11);
               }

               return var8.toByteArray();
            } finally {
               var4.disconnect();
            }
         } else {
            String var6 = var4.getHeaderField("Location");
            var4.disconnect();
            return var6 != null && !var6.isBlank() ? download(cleanUrl(var6), var1 + 1) : null;
         }
      } else {
         return null;
      }
   }

   private static String normalizeKey(String var0) {
      return cleanUrl(var0).toLowerCase(Locale.ROOT);
   }

   public static String urlForProfile(GameProfile var0) {
      if (var0 == null) {
         return null;
      }

      if (var0.name() != null && !var0.name().isBlank()) {
         String var1 = NICK_URL.get(var0.name().toLowerCase(Locale.ROOT));
         if (var1 != null) {
            return var1;
         }
      }

      String var5 = extractUrl(var0);
      if (var5 != null) {
         return var5;
      }

      if (var0.id() != null) {
         var5 = URL_BY_PROFILE.get(var0.id());
         if (var5 != null) {
            return var5;
         }
      }

      return null;
   }

   public static void request(String var0, String var1) {
      if (var1 == null || !BY_NICK.containsKey(var1)) {
         String var2 = cleanUrl(var0);
         if (var2 != null && !var2.isBlank()) {
            if (var1 != null) {
               String var3 = NICK_URL.putIfAbsent(var1, var2);
               if (var3 != null) {
                  var2 = var3;
               }
            }

            String var15 = normalizeKey(var2);
            String var4 = textureHash(var2);
            synchronized (READY_LOCK) {
               Identifier var6 = READY.get(var15);
               if (var6 == null && var4 != null) {
                  String var7 = HASH_TO_KEY.get(var4);
                  if (var7 != null) {
                     var6 = READY.get(var7);
                  }
               }

               if (var6 != null) {
                  if (var1 != null) {
                     bindNick(var1, var2, var6);
                  }

                  return;
               }
            }

            long var16 = System.currentTimeMillis();
            Long var17 = FAILED.get(var15);
            if (var17 == null || var16 - var17 >= 30000L) {
               if (var4 != null) {
                  Long var8 = FAILED.get(var4);
                  if (var8 != null && var16 - var8 < 30000L) {
                     return;
                  }
               }

               Long var18 = PENDING.get(var15);
               if (var18 == null || var16 - var18 >= 60000L) {
                  PENDING.put(var15, var16);
                  FAILED.remove(var15);
                  if (var4 != null) {
                     FAILED.remove(var4);
                  }

                  String var9 = var2;
                  String var10 = var1;
                  IO.execute(() -> downloadAndRegister(var9, var15, var10));
               }
            }
         }
      }
   }

   private PlayerHeadSkinCache() {
   }

   private static void releaseTexture(Identifier var0) {
      SKIN_BY_ID.remove(var0);
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null) {
         try {
            var1.getTextureManager().release(var0);
         } catch (Throwable var3) {
         }
      }
   }

   private static void evictEldestReady() {
      Iterator<Entry<String, Identifier>> var0 = READY.entrySet().iterator();
      if (var0.hasNext()) {
         Entry var1 = var0.next();
         Identifier var2 = (Identifier)var1.getValue();
         if (BY_NICK.containsValue(var2)) {
            var0.remove();
            READY.put((String)var1.getKey(), var2);
            if (READY.size() > 48) {
               Iterator<Entry<String, Identifier>> var3 = READY.entrySet().iterator();

               while (var3.hasNext()) {
                  Entry var4 = var3.next();
                  if (!BY_NICK.containsValue(var4.getValue())) {
                     releaseTexture((Identifier)var4.getValue());
                     HASH_TO_KEY.entrySet().removeIf(var1x -> ((String)var4.getKey()).equals(var1x.getValue()));
                     var3.remove();
                     return;
                  }
               }
            }
         } else {
            var0.remove();
            HASH_TO_KEY.entrySet().removeIf(var1xx -> ((String)var1.getKey()).equals(var1xx.getValue()));
            releaseTexture(var2);
         }
      }
   }

   private static String resolveUrlFromStackInternal(ItemStack var0) {
      ResolvableProfile var1 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
      if (var1 != null) {
         String var2 = extractUrl(var1.partialProfile());
         if (var2 != null) {
            return cleanUrl(var2);
         }
      }

      String var7 = RecoveredRlClass.bestTextureValue(var0);
      if (var7 != null) {
         String var3 = extractUrlFromTextureValue(var7);
         if (var3 != null) {
            return cleanUrl(var3);
         }
      }

      return null;
   }

   private static void markFailed(String var0, String var1) {
      long var2 = System.currentTimeMillis();
      putCapped(FAILED, var0, var2, 64);
      String var4 = textureHash(var1);
      if (var4 != null) {
         putCapped(FAILED, var4, var2, 64);
      }

      PENDING.remove(var0);
   }

   public static String urlFromStack(ItemStack var0) {
      return resolveUrlFromStackInternal(var0);
   }

   private static String textureHash(String var0) {
      if (var0 == null) {
         return null;
      }

      Matcher var1 = TEXTURE_HASH.matcher(var0);
      return var1.find() ? var1.group(1).toLowerCase(Locale.ROOT) : null;
   }

   private static String encodedTextures(String var0) {
      String var1 = cleanUrl(var0);
      if (var1 == null) {
         var1 = var0;
      }

      return Base64.getEncoder().encodeToString(("{\"textures\":{\"SKIN\":{\"url\":\"" + var1.replace("\"", "") + "\"}}}").getBytes(StandardCharsets.UTF_8));
   }

   public static RenderInfo buildRenderInfo(PlayerSkinRenderCache var0, ItemStack var1, RenderInfo var2) {
      return renderInfoForStack(var0, var1, var2, true);
   }

   private static String urlFromProperty(Property var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.value();
      if (var1 == null || var1.isBlank()) {
         var1 = var0.signature();
      }

      if (var1 != null && !var1.isBlank()) {
         Property var2 = RecoveredRlClass.fixPropertyKeepSignature(new Property("textures", var1));
         MinecraftProfileTextures var3 = RecoveredRmClass.unpack(var2 != null ? var2 : var0);
         MinecraftProfileTexture var4 = var3 != null ? var3.skin() : null;
         return var4 != null && var4.getUrl() != null && !var4.getUrl().isBlank() ? var4.getUrl().trim().replace("\\/", "/") : extractUrlFromBlob(var1);
      } else {
         return null;
      }
   }

   public static PlayerSkin skinIfReadyUrl(String var0, String var1) {
      if (var0 != null && !var0.isBlank()) {
         if (var1 != null) {
            Identifier var2 = BY_NICK.get(var1);
            if (var2 != null) {
               return skinForId(var2, NICK_URL.getOrDefault(var1, var0));
            }
         }

         String var7 = cleanUrl(var0);
         request(var7, var1);
         Identifier var3 = getIfReady(var7);
         if (var3 == null) {
            return null;
         }

         if (var1 != null) {
            bindNick(var1, var7, var3);
         }

         return skinForId(var3, var7);
      } else {
         return null;
      }
   }

   private static void ensureProfileHasTextures(ItemStack var0, String var1) {
      try {
         ResolvableProfile var2 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
         if (var2 != null && extractUrl(var2.partialProfile()) != null) {
            RecoveredRlClass.ensureTextureUniqueProfile(var0);
            return;
         }

         String var3 = Base64.getEncoder()
            .encodeToString(("{\"textures\":{\"SKIN\":{\"url\":\"" + var1.replace("\"", "") + "\"}}}").getBytes(StandardCharsets.UTF_8));
         UUID var4 = profileIdForUrl(var1);
         PropertyMap var5 = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", var3)));
         var0.set(DataComponents.PROFILE, ResolvableProfile.createResolved(new GameProfile(var4, "skycore", var5)));
      } catch (Throwable var6) {
      }
   }

   public static PlayerSkin skinIfReady(ItemStack var0) {
      String var1 = nickFromStack(var0);
      Identifier var2 = var1 != null ? BY_NICK.get(var1) : null;
      if (var2 != null) {
         return skinForId(var2, NICK_URL.getOrDefault(var1, ""));
      }

      String var3 = resolveUrlFromStack(var0);
      if (var3 == null) {
         return null;
      }

      rememberProfileUrl(var0, var3);
      ensureProfileHasTextures(var0, var3);
      return skinIfReadyUrl(var3, var1);
   }

   private static void bindNick(String var0, String var1, Identifier var2) {
      if (var0 != null && var2 != null) {
         if (BY_NICK.size() >= 48 && !BY_NICK.containsKey(var0)) {
            Iterator<String> var3 = BY_NICK.keySet().iterator();
            if (var3.hasNext()) {
               String var4 = var3.next();
               var3.remove();
               NICK_URL.remove(var4);
            }
         }

         BY_NICK.putIfAbsent(var0, var2);
         if (var1 != null) {
            NICK_URL.putIfAbsent(var0, cleanUrl(var1));
         }
      }
   }

   private static NativeImage processLikeVanilla(NativeImage var0) {
      int var1 = var0.getHeight();
      int var2 = var0.getWidth();
      if (var2 == 64 && (var1 == 32 || var1 == 64)) {
         if (var1 == 32) {
            NativeImage var3 = new NativeImage(64, 64, true);
            var3.copyFrom(var0);
            var0.close();
            var0 = var3;
            var0.fillRect(0, 32, 64, 32, 0);
         }

         return var0;
      } else {
         return var0;
      }
   }

   public static void noteAppliedUrl(GameProfile var0, String var1) {
      if (var1 != null) {
         String var2 = cleanUrl(var1);
         LAST_APPLIED_URL = var2;
         if (var0 != null) {
            if (var0.id() != null) {
               putCapped(URL_BY_PROFILE, var0.id(), var2, 64);
            }

            if (var0.name() != null && !var0.name().isBlank() && !"skycore".equalsIgnoreCase(var0.name())) {
               String var3 = var0.name().toLowerCase(Locale.ROOT);
               NICK_URL.putIfAbsent(var3, var2);
               putCapped(URL_BY_NAME, var3, NICK_URL.get(var3), 64);
            }
         }
      }
   }

   public static void request(String var0) {
      request(var0, null);
   }

   private static <K, V> void putCapped(Map<K, V> var0, K var1, V var2, int var3) {
      var0.put(var1, var2);
      if (var0.size() > var3) {
         int var4 = var0.size() - var3 + var3 / 4;
         Iterator<K> var5 = var0.keySet().iterator();

         while (var4-- > 0 && var5.hasNext()) {
            var5.next();
            var5.remove();
         }
      }
   }

   public static RenderInfo renderInfoForStack(PlayerSkinRenderCache var0, ItemStack var1, RenderInfo var2, boolean var3) {
      if (var1 != null && var0 != null) {
         String var4 = nickFromStack(var1);
         if (var4 != null && BY_NICK.containsKey(var4)) {
            PlayerSkin var12 = skinForId(BY_NICK.get(var4), NICK_URL.getOrDefault(var4, ""));
            GameProfile var13 = gameProfileForUrl(NICK_URL.get(var4), var1, var2);
            Objects.requireNonNull(var0);
            Objects.requireNonNull(var0);
            return var0.new RenderInfo(var13, var12, Patch.EMPTY);
         }

         String var5 = resolveUrlFromStackInternal(var1);
         if (var5 == null) {
            return var2;
         }

         if (var4 != null && NICK_URL.containsKey(var4)) {
            var5 = NICK_URL.get(var4);
         }

         request(var5, var4);
         PlayerSkin var6 = skinIfReadyUrl(var5, var4);
         if (var6 == null && var3) {
            return null;
         }

         GameProfile var7 = gameProfileForUrl(var5, var1, var2);
         PlayerSkin var8 = var6 != null ? var6 : (var2 != null ? var2.playerSkin() : null);
         if (var8 == null) {
            return var2;
         }

         Objects.requireNonNull(var0);
         Objects.requireNonNull(var0);
         return var0.new RenderInfo(var7, var8, Patch.EMPTY);
      } else {
         return var2;
      }
   }

   public static void preloadFromStack(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && var0.is(Items.PLAYER_HEAD)) {
         String var1 = nickFromStack(var0);
         if (var1 == null || !BY_NICK.containsKey(var1)) {
            String var2 = resolveUrlFromStackInternal(var0);
            if (var2 != null) {
               rememberProfileUrl(var0, var2);
               request(var2, var1);
            }
         }
      }
   }

   private static void downloadAndRegister(String var0, String var1, String var2) {
      try {
         if (var2 != null && BY_NICK.containsKey(var2)) {
            PENDING.remove(var1);
            return;
         }

         byte[] var3 = download(var0, 0);
         if (var3 == null || var3.length < 100) {
            markFailed(var1, var0);
            return;
         }

         NativeImage var4 = NativeImage.read(var3);
         if (var4.getWidth() <= 0 || var4.getHeight() <= 0 || (long)var4.getWidth() * var4.getHeight() > 65536L) {
            var4.close();
            markFailed(var1, var0);
            return;
         }

         NativeImage var5 = processLikeVanilla(ensureSkinSize(var4));
         Minecraft var6 = Minecraft.getInstance();
         if (var6 == null) {
            var5.close();
            PENDING.remove(var1);
            return;
         }

         var6.execute(() -> {
            try {
               synchronized (READY_LOCK) {
                  if (READY.containsKey(var1) || var2 != null && BY_NICK.containsKey(var2)) {
                     var5.close();
                     return;
                  }
               }

               String var19 = Hashing.sha1().hashUnencodedChars(var1).toString();
               Identifier var6x = Identifier.withDefaultNamespace("skins/pasta_" + var19);
               DynamicTexture var7x = new DynamicTexture(var6x::toString, var5);
               var6.getTextureManager().register(var6x, var7x);
               putReady(var1, var0, var6x);
               if (var2 != null) {
                  bindNick(var2, var0, var6x);
               }

               FAILED.remove(var1);
               String var8 = textureHash(var0);
               if (var8 != null) {
                  FAILED.remove(var8);
               }
            } catch (Throwable var17) {
               var5.close();
               markFailed(var1, var0);
            } finally {
               PENDING.remove(var1);
            }
         });
      } catch (Throwable var10) {
         markFailed(var1, var0);
      }
   }

   private static String nickFromStack(ItemStack var0) {
      if (var0 == null) {
         return null;
      } else {
         ResolvableProfile var1 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
         if (var1 != null && var1.partialProfile() != null) {
            String var2 = var1.partialProfile().name();
            return var2 != null && !var2.isBlank() && !"skycore".equalsIgnoreCase(var2) ? var2.trim().toLowerCase(Locale.ROOT) : null;
         } else {
            return null;
         }
      }
   }

   public static UUID profileIdForUrl(String var0) {
      String var1 = cleanUrl(var0);
      return var1 != null && !var1.isBlank()
         ? UUID.nameUUIDFromBytes(("PastaSkull:url:" + var1.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8))
         : UUID.nameUUIDFromBytes("pasta-head".getBytes(StandardCharsets.UTF_8));
   }
}
