package ru.skycore.command.impl;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.JsonOps;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.core.RegistryAccess;
import net.minecraft.locale.Language;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import ru.skycore.command.Command;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.ui.recovered.RecoveredUnClass;

public final class CraftCommand extends Command {
   private final Map<String, List<RecoveredUnClass.Page>> recipes = new TreeMap<>();
   private Language language;
   private Object registryAccess;

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      ((LiteralArgumentBuilder)var1.executes(var0 -> {
            RecoveredQqClass.displayInfo("Введи начало названия предмета и выбери подсказку клавишей Tab.");
            return 1;
         }))
         .then(
            arg("предмет", StringArgumentType.greedyString())
               .suggests(
                  (var1x, var2) -> {
                     String var3 = normalize(var2.getRemaining());
                     if (!var3.isEmpty()) {
                        this.load();
                        this.recipes
                           .entrySet()
                           .stream()
                           .filter(var1xx -> var1xx.getKey().startsWith(var3))
                           .forEach(var1xx -> var2.suggest(var1xx.getValue().getFirst().name()));
                     }

                     return var2.buildFuture();
                  }
               )
               .executes(var1x -> {
                  this.load();
                  List<RecoveredUnClass.Page> var2 = this.recipes.get(normalize(StringArgumentType.getString(var1x, "предмет")));
                  if (var2 == null) {
                     RecoveredQqClass.displayWarning("Рецепт не найден. Выбери полное название из подсказок.");
                     return 0;
                  } else {
                     Minecraft var3 = Minecraft.getInstance();
                     ClientLevel var4 = var3.level;
                     var3.schedule(() -> {
                        if (var3.level == var4) {
                           var3.setScreenAndShow(new RecoveredUnClass(var2));
                        }
                     });
                     return 1;
                  }
               })
         );
   }

   public CraftCommand() {
      super("craft");
   }

   private void load() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null) {
         RegistryAccess var2 = var1.level.registryAccess();
         if (this.registryAccess != var2 || this.language != Language.getInstance()) {
            ClientLanguage var3 = ClientLanguage.loadFrom(var1.getResourceManager(), List.of("ru_ru"), false);
            RegistryOps var4 = var2.createSerializationContext(JsonOps.INSTANCE);
            ContextMap var5 = SlotDisplayContext.fromLevel(var1.level);
            this.recipes.clear();
            VanillaPackResources var6 = ServerPacksSource.createVanillaPackSource();

            try {
               var6.listResources(
                  PackType.SERVER_DATA,
                  "minecraft",
                  "recipe",
                  (var4xx, var5xx) -> {
                     if (var4xx.getPath().endsWith(".json")) {
                        try (InputStreamReader var6x = new InputStreamReader((InputStream)var5xx.get(), StandardCharsets.UTF_8)) {
                           JsonObject var7 = JsonParser.parseReader(var6x).getAsJsonObject();
                           String var8 = var7.get("type").getAsString();
                           if (var8.equals("minecraft:crafting_shaped") || var8.equals("minecraft:crafting_shapeless")) {
                              for (Object recoveredElement110 : ((Recipe)Recipe.CODEC.parse(var4, var7).getOrThrow()).display()) {
                                 RecipeDisplay var10x = (RecipeDisplay)recoveredElement110;
                                 int var11;
                                 List<SlotDisplay> var12;
                                 if (var10x instanceof ShapedCraftingRecipeDisplay var14) {
                                    var11 = var14.width();
                                    var12 = var14.ingredients();
                                 } else {
                                    if (!(var10x instanceof ShapelessCraftingRecipeDisplay var13x)) {
                                       continue;
                                    }

                                    var11 = 3;
                                    var12 = var13x.ingredients();
                                 }

                                 ItemStack var23 = var10x.result().resolveForFirstStack(var5);
                                 if (!var23.isEmpty()) {
                                    String var15 = var3.getOrDefault(var23.getItem().getDescriptionId(), var23.getHoverName().getString());
                                    RecoveredUnClass.Page var16 = new RecoveredUnClass.Page(
                                       var15, var23, var11, var12.stream().map(var1xx -> var1xx.resolveForStacks(var5)).toList()
                                    );
                                    this.recipes.computeIfAbsent(normalize(var15), var0 -> new ArrayList<>()).add(var16);
                                 }
                              }
                           }
                        } catch (Exception var19) {
                        }
                     }
                  }
               );
            } catch (Throwable var10) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (var6 != null) {
               var6.close();
            }

            this.registryAccess = var2;
            this.language = Language.getInstance();
         }
      }
   }

   private static String normalize(String var0) {
      return var0.strip().replaceAll("^\"|\"$", "").strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
   }
}
