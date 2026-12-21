package ru.skycore.recovered;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.component.TypedEntityData;
import ru.skycore.render.PlayerHeadSkinCache;

public final class RecoveredRlClass {
   private static final ThreadLocal<Boolean> FIXING = ThreadLocal.withInitial(() -> false);

   public static Property fixPropertyKeepSignature(Property var0) {
      return fixProperty(var0, false);
   }

   private static RecoveredRlClass.TextureHit extractFromSkullOwner(CompoundTag var0) {
      if (var0 == null) {
         return null;
      }

      UUID var1 = readUuid(var0.get("Id"));
      if (var1 == null) {
         var1 = readUuid(var0.get("id"));
      }

      CompoundTag var2 = getCompound(var0, "Properties", "properties");
      if (var2 != null) {
         Tag var3 = var2.get("textures");
         if (var3 == null) {
            var3 = var2.get("Textures");
         }

         if (var3 instanceof ListTag) {
            for (Tag var7 : (ListTag)var3) {
               if (var7 instanceof CompoundTag var8) {
                  String var10 = firstString(var8, "Value", "value");
                  if (var10 != null && looksLikeTexturePayload(var10)) {
                     return new RecoveredRlClass.TextureHit(var10, var1);
                  }

                  String var11 = firstString(var8, "Signature", "signature");
                  if ((var10 == null || var10.isBlank()) && var11 != null && looksLikeTexturePayload(var11)) {
                     return new RecoveredRlClass.TextureHit(var11, var1);
                  }
               } else if (var7 instanceof StringTag var9 && looksLikeTexturePayload(var9.value())) {
                  return new RecoveredRlClass.TextureHit(var9.value(), var1);
               }
            }
         } else if (var3 instanceof StringTag var5 && looksLikeTexturePayload(var5.value())) {
            return new RecoveredRlClass.TextureHit(var5.value(), var1);
         }
      }

      String var15 = firstString(var0, "Value", "value");
      if (var15 != null && looksLikeTexturePayload(var15)) {
         return new RecoveredRlClass.TextureHit(var15, var1);
      }

      String var16 = findTextureInTag(var0);
      return var16 != null ? new RecoveredRlClass.TextureHit(var16, var1) : null;
   }

   public static String padBase64(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.length() % 4;
         return var1 == 0 ? var0 : var0 + "=".repeat(4 - var1);
      } else {
         return var0;
      }
   }

   private static String encodeTexturesJson(String var0) {
      String var1 = "{\"textures\":{\"SKIN\":{\"url\":\"" + var0.replace("\"", "") + "\"}}}";
      return padBase64(Base64.getEncoder().encodeToString(var1.getBytes(StandardCharsets.UTF_8)));
   }

   private static RecoveredRlClass.TextureHit findTextureInCompound(CompoundTag var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = findTextureInTag(var0);
      if (var1 == null) {
         return null;
      }

      UUID var2 = null;
      CompoundTag var3 = getCompound(var0, "SkullOwner", "Owner", "profile", "Profile");
      if (var3 != null) {
         var2 = readUuid(var3.get("Id"));
         if (var2 == null) {
            var2 = readUuid(var3.get("id"));
         }
      }

      CompoundTag var4 = getCompound(var0, "BlockEntityTag", "block_entity_data");
      if (var2 == null && var4 != null) {
         CompoundTag var5 = getCompound(var4, "profile", "Profile", "SkullOwner");
         if (var5 != null) {
            var2 = readUuid(var5.get("id"));
            if (var2 == null) {
               var2 = readUuid(var5.get("Id"));
            }
         }
      }

      return new RecoveredRlClass.TextureHit(var1, var2);
   }

   private static UUID readUuid(Tag var0) {
      if (var0 instanceof StringTag var11) {
         try {
            return UUID.fromString(var11.value());
         } catch (IllegalArgumentException var10) {
            return null;
         }
      } else if (var0 instanceof IntArrayTag var1) {
         int[] var2 = var1.getAsIntArray();
         if (var2.length != 4) {
            return null;
         }

         long var3 = (long)var2[0] << 32 | var2[1] & 4294967295L;
         long var5 = (long)var2[2] << 32 | var2[3] & 4294967295L;
         return new UUID(var3, var5);
      } else {
         return null;
      }
   }

   private static void applyTextureProfile(ItemStack var0, String var1, UUID var2) {
      String var3 = sanitizeTextureValue(var1);
      UUID var4 = profileIdForTextureValue(var1);
      PropertyMap var5 = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", var3)));
      GameProfile var6 = new GameProfile(var4, "skycore", var5);
      var0.set(DataComponents.PROFILE, ResolvableProfile.createResolved(var6));
      String var7 = PlayerHeadSkinCache.extractUrl(var6);
      if (var7 == null) {
         var7 = PlayerHeadSkinCache.extractUrlFromTextureValue(var1);
      }

      if (var7 == null) {
         var7 = PlayerHeadSkinCache.extractUrlFromTextureValue(var3);
      }

      if (var7 != null) {
         PlayerHeadSkinCache.noteAppliedUrl(var6, var7);
         PlayerHeadSkinCache.request(var7);
      }
   }

   private static boolean isAlreadyModernList(Tag var0) {
      return var0 instanceof ListTag var1 && !var1.isEmpty()
         ? var1.get(0) instanceof CompoundTag var3
            && (var3.contains("name") || var3.contains("Name"))
            && (var3.contains("value") || var3.contains("Value") || var3.contains("signature") || var3.contains("Signature"))
         : false;
   }

   private static boolean isRawTextureUrl(String var0) {
      if (var0 != null && var0.length() >= 12) {
         String var1 = var0.toLowerCase();
         return var1.startsWith("http://") || var1.startsWith("https://");
      } else {
         return false;
      }
   }

   private static boolean sanitizeModernProperties(CompoundTag var0) {
      if (var0.get("properties") instanceof ListTag var2 && !var2.isEmpty()) {
         byte var3 = 0;

         for (int var4 = 0; var4 < var2.size(); var4++) {
            if (var2.get(var4) instanceof CompoundTag var6) {
               String var7 = firstString(var6, "value", "Value");
               String var8 = firstString(var6, "signature", "Signature");
               if ((var7 == null || var7.isBlank()) && var8 != null && looksLikeTexturePayload(var8)) {
                  var7 = var8;
                  var6.remove("signature");
                  var6.remove("Signature");
                  var3 = 1;
               }

               if (var7 != null) {
                  var6.remove("Value");
                  var6.putString("value", sanitizeTextureValue(var7));
                  var3 = 1;
               }

               if (var6.contains("signature") || var6.contains("Signature")) {
                  var6.remove("signature");
                  var6.remove("Signature");
                  var3 = 1;
               }

               if (!var6.contains("name") && var6.contains("Name")) {
                  var6.getString("Name").ifPresent(var1x -> var6.putString("name", var1x));
                  var6.remove("Name");
                  var3 = 1;
               }

               if (!var6.contains("name")) {
                  var6.putString("name", "textures");
                  var3 = 1;
               }
            }
         }

         return var3 != 0;
      } else {
         return false;
      }
   }

   public static UUID profileIdForTextureValue(String var0) {
      String var1 = sanitizeTextureValue(var0);
      return UUID.nameUUIDFromBytes(("PastaSkull:" + var1).getBytes(StandardCharsets.UTF_8));
   }

   private static String sanitizeTextureValue(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      if (isRawTextureUrl(var1)) {
         return encodeTexturesJson(var1);
      }

      if (isTextureHash(var1)) {
         return encodeTexturesJson("https://textures.minecraft.net/texture/" + var1);
      }

      String var2 = padBase64(var1.replace("\r", "").replace("\n", "").replace(" ", ""));
      byte[] var3 = decodeBase64(var2);
      if (var3 == null) {
         return var2;
      }

      String var4 = new String(var3, StandardCharsets.UTF_8);
      String var5 = var4.replace("http://textures.minecraft.net", "https://textures.minecraft.net")
         .replace("http:\\/\\/textures.minecraft.net", "https:\\/\\/textures.minecraft.net");
      return padBase64(Base64.getEncoder().encodeToString(var5.getBytes(StandardCharsets.UTF_8)));
   }

   private static IntArrayTag intArrayFromUuid(UUID var0) {
      long var1 = var0.getMostSignificantBits();
      long var3 = var0.getLeastSignificantBits();
      return new IntArrayTag(new int[]{(int)(var1 >> 32), (int)var1, (int)(var3 >> 32), (int)var3});
   }

   private static String findTextureInTag(Tag var0) {
      ArrayList var1 = new ArrayList();
      collectTextureCandidates(var0, var1);
      String var2 = null;

      for (Object recoveredElement275 : var1) {
         String var4 = (String)recoveredElement275;
         if (looksLikeTexturePayload(var4)) {
            var2 = var4;
         }
      }

      return var2;
   }

   private static void collectTextureCandidates(Tag var0, List<String> var1) {
      if (var0 != null) {
         if (var0 instanceof StringTag var10) {
            String var13 = var10.value();
            if (looksLikeTexturePayload(var13)) {
               var1.add(var13);
            }
         } else if (var0 instanceof CompoundTag var9) {
            for (String var14 : List.of("value", "Value", "textures", "Textures")) {
               Tag var5 = var9.get(var14);
               if (var5 != null) {
                  collectTextureCandidates(var5, var1);
               }
            }

            for (String var15 : var9.keySet()) {
               if (!var15.equals("value") && !var15.equals("Value") && !var15.equals("textures") && !var15.equals("Textures")) {
                  collectTextureCandidates(var9.get(var15), var1);
               }
            }
         } else if (var0 instanceof ListTag) {
            for (Tag var4 : (ListTag)var0) {
               collectTextureCandidates(var4, var1);
            }
         }
      }
   }

   private static boolean normalizeId(CompoundTag var0) {
      Tag var1 = var0.get("id");
      String var2 = "id";
      if (var1 == null) {
         var1 = var0.get("Id");
         var2 = "Id";
      }

      if (var1 instanceof StringTag var3) {
         UUID var4;
         try {
            var4 = UUID.fromString(var3.value());
         } catch (IllegalArgumentException var9) {
            return false;
         }

         if (!"id".equals(var2)) {
            var0.remove(var2);
         }

         var0.put("id", intArrayFromUuid(var4));
         return true;
      } else {
         return false;
      }
   }

   private static CompoundTag profileTagFromTexture(String var0, UUID var1) {
      CompoundTag var2 = new CompoundTag();
      UUID var3 = profileIdForTextureValue(var0);
      var2.put("id", intArrayFromUuid(var3));
      ListTag var4 = new ListTag();
      CompoundTag var5 = new CompoundTag();
      var5.putString("name", "textures");
      var5.putString("value", sanitizeTextureValue(var0));
      var4.add(var5);
      var2.put("properties", var4);
      return var2;
   }

   private static boolean hasTextureProperty(PropertyMap var0) {
      for (Property var2 : var0.values()) {
         Property var3 = fixPropertyKeepSignature(var2);
         if (var3 != null && looksLikeTexturePayload(var3.value())) {
            return true;
         }
      }

      return false;
   }

   private static boolean looksLikeTexturePayload(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         if (!isRawTextureUrl(var1) && !isTextureHash(var1)) {
            if (var1.length() < 20) {
               return false;
            }

            if (!var1.startsWith("eyJ") && !var1.startsWith("ewog")) {
               byte[] var2 = decodeBase64(var1);
               if (var2 == null) {
                  return false;
               }

               String var3 = new String(var2, StandardCharsets.UTF_8);
               return var3.contains("textures") && (var3.contains("SKIN") || var3.contains("url"));
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static List<String> orderedBlobParts(ItemStack var0) {
      ArrayList var1 = new ArrayList();
      CustomData var2 = (CustomData)var0.get(DataComponents.CUSTOM_DATA);
      if (var2 != null) {
         var1.add(var2.copyTag().toString());
      }

      TypedEntityData var3 = (TypedEntityData)var0.get(DataComponents.BLOCK_ENTITY_DATA);
      if (var3 != null) {
         var1.add(var3.copyTagWithoutId().toString());
      }

      ItemLore var4 = (ItemLore)var0.get(DataComponents.LORE);
      if (var4 != null) {
         StringBuilder var5 = new StringBuilder();

         for (Component var7 : var4.lines()) {
            var5.append(var7.getString()).append('\n');
         }

         var1.add(var5.toString());
      }

      Component var13 = (Component)var0.get(DataComponents.CUSTOM_NAME);
      if (var13 != null) {
         var1.add(var13.getString());
      }

      try {
         StringBuilder var14 = new StringBuilder(512);
         var14.append(var0);

         for (TypedDataComponent var8 : var0.getComponents()) {
            var14.append(var8.type()).append('=').append(var8.value()).append(';');
         }

         ResolvableProfile var16 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
         if (var16 != null) {
            var14.append(var16);
         }

         var1.add(var14.toString());
      } catch (Throwable var9) {
      }

      return var1;
   }

   private static RecoveredRlClass.TextureHit findTextureViaBlob(ItemStack var0) {
      try {
         String var1 = null;
         String var2 = null;
         Pattern var3 = Pattern.compile("(eyJ[A-Za-z0-9_\\-/=+]{40,}|ewog[A-Za-z0-9_\\-/=+]{40,})");
         Pattern var4 = Pattern.compile("https?://textures\\.minecraft\\.net/texture/[a-fA-F0-9]{32,128}", 2);

         for (String var6 : orderedBlobParts(var0)) {
            if (var6 != null && var6.length() >= 20) {
               String var7 = var6.replace("\\/", "/");
               Matcher var8 = var4.matcher(var7);

               while (var8.find()) {
                  var2 = var8.group();
               }

               Matcher var9 = var3.matcher(var7);

               while (var9.find()) {
                  String var10 = var9.group().replace(" ", "");
                  if (looksLikeTexturePayload(var10)) {
                     var1 = var10;
                  }
               }
            }
         }

         if (var1 != null) {
            return new RecoveredRlClass.TextureHit(var1, null);
         }

         if (var2 != null) {
            return new RecoveredRlClass.TextureHit(var2, null);
         }
      } catch (Throwable var11) {
      }

      return null;
   }

   public static String bestTextureValue(ItemStack var0) {
      RecoveredRlClass.TextureHit var1 = findBestTextureHit(var0);
      return var1 != null ? var1.value() : null;
   }

   private static RecoveredRlClass.TextureHit findTextureFromProfileOnly(ItemStack var0) {
      ResolvableProfile var1 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
      if (var1 == null) {
         return null;
      }

      PropertyMap var2 = var1.partialProfile().properties();
      if (var2 == null) {
         return null;
      }

      for (Property var4 : var2.values()) {
         Property var5 = fixProperty(var4);
         if (var5 != null && looksLikeTexturePayload(var5.value())) {
            return new RecoveredRlClass.TextureHit(var5.value(), var1.partialProfile().id());
         }
      }

      return null;
   }

   public static GameProfile withTextureUniqueId(GameProfile var0) {
      if (var0 == null) {
         return null;
      }

      PropertyMap var1 = var0.properties();
      if (var1 != null && !var1.isEmpty()) {
         String var2 = null;

         for (Property var4 : var1.values()) {
            Property var5 = fixPropertyKeepSignature(var4);
            if (var5 != null && looksLikeTexturePayload(var5.value())) {
               var2 = var5.value();
               break;
            }
         }

         if (var2 == null) {
            String var10 = PlayerHeadSkinCache.extractUrl(var0);
            if (var10 == null) {
               return var0;
            }

            UUID var12 = PlayerHeadSkinCache.profileIdForUrl(var10);
            if (var12.equals(var0.id())) {
               return var0;
            }

            String var13 = var0.name();
            if (var13 == null || var13.isBlank()) {
               var13 = "skycore";
            }

            return new GameProfile(var12, var13, var1);
         } else {
            UUID var9 = profileIdForTextureValue(var2);
            if (var9.equals(var0.id())) {
               return var0;
            }

            String var11 = var0.name();
            if (var11 == null || var11.isBlank()) {
               var11 = "skycore";
            }

            return new GameProfile(var9, var11, var1);
         }
      } else {
         return var0;
      }
   }

   public static void normalize(CompoundTag var0) {
      if (var0 != null) {
         String var1 = findTextureInTag(var0);
         if (var1 != null) {
            UUID var7 = readUuid(var0.get("id"));
            if (var7 == null) {
               var7 = readUuid(var0.get("Id"));
            }

            CompoundTag var3 = profileTagFromTexture(var1, var7);
            var0.remove("SkullOwner");
            var0.remove("Owner");
            var0.remove("Profile");
            var0.put("profile", var3);
         } else {
            CompoundTag var2 = getCompound(var0, "profile", "Profile");
            if (var2 != null) {
               normalizeProfileCompound(var2);
            }
         }
      }
   }

   private static RecoveredRlClass.TextureHit textureHitFromText(String var0) {
      if (var0 != null && !var0.isBlank()) {
         Matcher var1 = Pattern.compile("(eyJ[A-Za-z0-9_\\-/=+]{40,}|ewog[A-Za-z0-9_\\-/=+]{40,})").matcher(var0);
         String var2 = null;

         while (var1.find()) {
            String var3 = var1.group().replace(" ", "");
            if (looksLikeTexturePayload(var3)) {
               var2 = var3;
            }
         }

         if (var2 != null) {
            return new RecoveredRlClass.TextureHit(var2, null);
         }

         String var7 = PlayerHeadSkinCache.extractUrlFromBlob(var0);
         return var7 != null ? new RecoveredRlClass.TextureHit(var7, null) : null;
      } else {
         return null;
      }
   }

   public static Property fixProperty(Property var0) {
      return fixProperty(var0, true);
   }

   private static Property fixProperty(Property var0, boolean var1) {
      if (var0 == null) {
         return null;
      }

      String var2 = var0.name();
      String var3 = var0.value();
      String var4 = var0.signature();
      byte var5 = 0;
      if ((var3 == null || var3.isBlank()) && var4 != null && looksLikeTexturePayload(var4)) {
         var3 = var4;
         var4 = null;
         var2 = "textures";
         var5 = 1;
      }

      if (!"textures".equals(var2) && looksLikeTexturePayload(var3)) {
         var2 = "textures";
         var5 = 1;
      }

      if ("textures".equals(var2) && var3 != null) {
         String var6 = sanitizeTextureValue(var3);
         if (!var6.equals(var3)) {
            var3 = var6;
            var4 = null;
            var5 = 1;
         }
      }

      if (var1 && var4 != null) {
         var4 = null;
         var5 = 1;
      }

      if (var5 == 0) {
         return var0;
      } else {
         return var4 != null ? new Property(var2, var3, var4) : new Property(var2, var3);
      }
   }

   private static RecoveredRlClass.TextureHit scanLegacyTag(CompoundTag var0) {
      if (var0 == null) {
         return null;
      }

      RecoveredRlClass.TextureHit var1 = extractFromSkullOwner(getCompound(var0, "SkullOwner", "Owner", "profile", "Profile"));
      if (var1 != null) {
         return var1;
      }

      CompoundTag var2 = getCompound(var0, "tag", "Tag");
      if (var2 != null) {
         var1 = extractFromSkullOwner(getCompound(var2, "SkullOwner", "Owner", "profile", "Profile"));
         if (var1 != null) {
            return var1;
         }

         RecoveredRlClass.TextureHit var3 = findTextureInCompound(var2);
         if (var3 != null) {
            return var3;
         }
      }

      CompoundTag var10 = getCompound(var0, "BlockEntityTag", "block_entity_data", "blockEntityTag");
      if (var10 != null) {
         var1 = extractFromSkullOwner(getCompound(var10, "SkullOwner", "Owner", "profile", "Profile"));
         if (var1 != null) {
            return var1;
         }

         RecoveredRlClass.TextureHit var4 = findTextureInCompound(var10);
         if (var4 != null) {
            return var4;
         }
      }

      return findTextureInCompound(var0);
   }

   private RecoveredRlClass() {
   }

   private static RecoveredRlClass.TextureHit findTextureInLegacyComponents(ItemStack var0) {
      CustomData var1 = (CustomData)var0.get(DataComponents.CUSTOM_DATA);
      if (var1 != null) {
         CompoundTag var2 = var1.copyTag();
         RecoveredRlClass.TextureHit var3 = scanLegacyTag(var2);
         if (var3 != null) {
            return var3;
         }
      }

      TypedEntityData var7 = (TypedEntityData)var0.get(DataComponents.BLOCK_ENTITY_DATA);
      return var7 != null ? scanLegacyTag(var7.copyTagWithoutId()) : null;
   }

   private static RecoveredRlClass.TextureHit findTextureInDisplay(ItemStack var0) {
      ItemLore var1 = (ItemLore)var0.get(DataComponents.LORE);
      if (var1 != null) {
         for (Component var3 : var1.lines()) {
            RecoveredRlClass.TextureHit var4 = textureHitFromText(var3.getString());
            if (var4 != null) {
               return var4;
            }
         }
      }

      Component var8 = (Component)var0.get(DataComponents.CUSTOM_NAME);
      return var8 != null ? textureHitFromText(var8.getString()) : null;
   }

   public static void ensureTextureUniqueProfile(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && var0.is(Items.PLAYER_HEAD)) {
         ResolvableProfile var1 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
         if (var1 != null) {
            GameProfile var2 = withTextureUniqueId(var1.partialProfile());
            if (var2 != null && var2 != var1.partialProfile()) {
               var0.set(DataComponents.PROFILE, ResolvableProfile.createResolved(var2));
            }
         }
      }
   }

   private static String firstString(CompoundTag var0, String... var1) {
      for (String var5 : var1) {
         if (var0.get(var5) instanceof StringTag var7) {
            return var7.value();
         }
      }

      return null;
   }

   public static byte[] decodeBase64(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().replace("\r", "").replace("\n", "").replace(" ", "");
         String var2 = padBase64(var1);

         try {
            return Base64.getDecoder().decode(var2);
         } catch (IllegalArgumentException var8) {
            try {
               return Base64.getUrlDecoder().decode(var2);
            } catch (IllegalArgumentException var7) {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static CompoundTag getCompound(CompoundTag var0, String... var1) {
      for (String var5 : var1) {
         if (var0.get(var5) instanceof CompoundTag var7) {
            return var7;
         }
      }

      return null;
   }

   private static boolean isTextureHash(String var0) {
      if (var0 != null && var0.length() >= 32 && var0.length() <= 128) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            char var2 = var0.charAt(var1);
            int var3 = var2 >= '0' && var2 <= '9' || var2 >= 'a' && var2 <= 'f' || var2 >= 'A' && var2 <= 'F' ? 1 : 0;
            if (var3 == 0) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static RecoveredRlClass.TextureHit findBestTextureHit(ItemStack var0) {
      RecoveredRlClass.TextureHit var1 = findTextureInLegacyComponents(var0);
      if (var1 == null) {
         var1 = findTextureFromProfileOnly(var0);
      }

      if (var1 == null) {
         var1 = findTextureInDisplay(var0);
      }

      if (var1 == null) {
         var1 = findTextureViaBlob(var0);
      }

      return var1;
   }

   public static void fixItemStack(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && var0.is(Items.PLAYER_HEAD) && !Boolean.TRUE.equals(FIXING.get())) {
         FIXING.set(true);

         try {
            RecoveredRlClass.TextureHit var1 = findBestTextureHit(var0);
            if (var1 != null) {
               applyTextureProfile(var0, var1.value(), var1.uuid());
               PlayerHeadSkinCache.preloadFromStack(var0);
               return;
            }

            ResolvableProfile var2 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
            if (var2 != null) {
               ResolvableProfile var3 = fixResolvableProfile(var2);
               if (var3 != null && var3 != var2) {
                  var0.set(DataComponents.PROFILE, var3);
               }

               ensureTextureUniqueProfile(var0);
               PlayerHeadSkinCache.preloadFromStack(var0);
               return;
            }
         } finally {
            FIXING.set(false);
         }
      }
   }

   private static PropertyMap fixPropertyMap(PropertyMap var0) {
      Builder var1 = ImmutableMultimap.builder();
      byte var2 = 0;

      for (Property var4 : var0.values()) {
         Property var5 = fixProperty(var4);
         if (var5 != var4) {
            var2 = 1;
         }

         var1.put(var5.name(), var5);
      }

      return var2 != 0 ? new PropertyMap(var1.build()) : var0;
   }

   private static boolean normalizeProperties(CompoundTag var0) {
      String var1 = var0.contains("properties") ? "properties" : (var0.contains("Properties") ? "Properties" : null);
      if (var1 == null) {
         return false;
      } else {
         Tag var2 = var0.get(var1);
         if (isAlreadyModernList(var2)) {
            return false;
         } else if (!(var2 instanceof CompoundTag var3)) {
            return false;
         } else {
            ListTag var4 = new ListTag();

            for (String var6 : var3.keySet()) {
               Tag var7 = var3.get(var6);
               if (var7 instanceof ListTag) {
                  for (Tag var12 : (ListTag)var7) {
                     addRewritten(var4, var6, var12);
                  }
               } else if (var7 instanceof CompoundTag var9) {
                  addRewritten(var4, var6, var9);
               } else if (var7 instanceof StringTag var10) {
                  CompoundTag var11 = new CompoundTag();
                  var11.putString("name", var6);
                  var11.putString("value", sanitizeTextureValue(var10.value()));
                  var4.add(var11);
               }
            }

            if (var4.isEmpty()) {
               return false;
            }

            var0.remove(var1);
            var0.put("properties", var4);
            return true;
         }
      }
   }

   private static void addRewritten(ListTag var0, String var1, Tag var2) {
      if (var2 instanceof CompoundTag var3) {
         String var4 = firstString(var3, "value", "Value");
         String var5 = firstString(var3, "signature", "Signature");
         if ((var4 == null || var4.isBlank()) && var5 != null && looksLikeTexturePayload(var5)) {
            var4 = var5;
         }

         if (var4 != null) {
            CompoundTag var6 = new CompoundTag();
            var6.putString("name", var1);
            var6.putString("value", sanitizeTextureValue(var4));
            var0.add(var6);
         }
      }
   }

   private static void normalizeProfileCompound(CompoundTag var0) {
      normalizeId(var0);
      normalizeProperties(var0);
      sanitizeModernProperties(var0);
   }

   private static ResolvableProfile fixResolvableProfile(ResolvableProfile var0) {
      GameProfile var1 = var0.partialProfile();
      PropertyMap var2 = var1.properties();
      String var3 = var1.name();
      int var4 = var3 != null && !var3.isBlank() ? 0 : 1;
      PropertyMap var5 = var2 != null && !var2.isEmpty() ? fixPropertyMap(var2) : var2;
      int var6 = var5 != var2 ? 1 : 0;
      if (var4 == 0 && var6 == 0) {
         return var0;
      }

      String var7 = var4 != 0 ? "skycore" : var3;
      PropertyMap var8 = var5 != null ? var5 : (var2 != null ? var2 : new PropertyMap(ImmutableMultimap.of()));
      return ResolvableProfile.createResolved(new GameProfile(var1.id(), var7, var8));
   }

   public record TextureHit(String value, UUID uuid) {
      public TextureHit {
      }
   }
}
