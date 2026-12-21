package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import ru.skycore.command.Command;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredUeClass;

public final class PvpBlacklistCommand extends Command {
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skycore/pvp_blacklist.txt");
   private static final Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
   private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9_]+");

   public static boolean blocksHead(ItemStack var0) {
      if (!names.isEmpty() && var0.is(Items.PLAYER_HEAD)) {
         ResolvableProfile var1 = (ResolvableProfile)var0.get(DataComponents.PROFILE);
         if (var1 != null && var1.name().filter(names::contains).isPresent()) {
            return true;
         }

         if (mentionsName(var0.getHoverName().getString())) {
            return true;
         }

         ItemLore var2 = (ItemLore)var0.get(DataComponents.LORE);
         return var2 != null && var2.lines().stream().anyMatch(var0x -> mentionsName(var0x.getString()));
      } else {
         return false;
      }
   }

   public PvpBlacklistCommand() {
      super("pvp_blacklist");

      try {
         if (Files.exists(FILE)) {
            Files.readAllLines(FILE).stream().filter(RecoveredUeClass::isValidName).forEach(names::add);
         }
      } catch (IOException var2) {
      }
   }

   private static boolean mentionsName(String var0) {
      Matcher var1 = TOKEN.matcher(ChatFormatting.stripFormatting(var0));

      while (var1.find()) {
         if (names.contains(var1.group())) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      for (String var5 : new String[]{"add", "remove"}) {
         var1.then(literal(var5).then(arg("nick", StringArgumentType.string()).suggests((var1x, var2) -> {
            Collection<String> var3 = var5.equals("add") ? ((ClientSuggestionProvider)var1x.getSource()).getOnlinePlayerNames() : names;
            String var4 = var2.getRemaining();
            boolean var5x = var4.startsWith("\"");
            String var6 = var5x ? var4.substring(1) : var4;

            for (Object recoveredElement81 : var3) {
               String var8 = (String)recoveredElement81;
               if (var8.regionMatches(true, 0, var6, 0, var6.length())) {
                  var2.suggest(var5x ? "\"" + var8 + "\"" : var8);
               }
            }

            return var2.buildFuture();
         }).executes(var1x -> {
            String var2 = StringArgumentType.getString(var1x, "nick");
            if (!RecoveredUeClass.isValidName(var2)) {
               RecoveredQqClass.displayError("Нужен игровой ник (1–16 символов).");
               return 0;
            }

            TreeSet var3 = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            var3.addAll(names);
            if (var5.equals("add")) {
               var3.add(var2);
            } else {
               var3.remove(var2);
            }

            try {
               Files.createDirectories(FILE.getParent());
               Path var4 = Files.createTempFile(FILE.getParent(), "pvp_blacklist", ".tmp");

               try {
                  Files.write(var4, var3);
                  Files.move(var4, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
               } finally {
                  Files.deleteIfExists(var4);
               }

               names.clear();
               names.addAll(var3);
               RecoveredQqClass.displayInfo(var5.equals("add") ? var2 + " в чёрном списке PvP." : var2 + " удалён из списка PvP.");
               return 1;
            } catch (IOException var12) {
               RecoveredQqClass.displayError("Не удалось сохранить список PvP.");
               return 0;
            }
         })));
      }

      var1.then(literal("list").executes(var0 -> {
         RecoveredQqClass.displayInfo(names.isEmpty() ? "Список PvP пуст." : String.join(", ", names));
         return 1;
      }));
   }
}
