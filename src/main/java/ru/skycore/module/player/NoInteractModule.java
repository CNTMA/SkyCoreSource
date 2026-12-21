package ru.skycore.module.player;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;

public final class NoInteractModule extends Module {
   public final BooleanSetting allBlocks;
   public final BooleanSetting noplacesphere = this.add(new BooleanSetting("Не ставить шар,сферу", false));
   public final ModeSetSetting ignoreInteract;
   private static final List<String> TYPES = List.of(
      "Стойки", "Сундуки", "Двери", "Кнопки", "Воронки", "Раздатчики", "Нотные блоки", "Верстаки", "Люки", "Печки", "Калитки", "Наковальни", "Рычаги"
   );
   public static final NoInteractModule INSTANCE = new NoInteractModule();

   private void addBlocksForInteractionType(Set<Block> var1, String var2, Block... var3) {
      if (this.ignoreInteract.isSelected(var2)) {
         Collections.addAll(var1, var3);
      }
   }

   private NoInteractModule() {
      super("No Interact", "Отменяет взаимодействие по выбранным сущностям и блокам", Category.PLAYER);
      this.allBlocks = this.add(new BooleanSetting("Все блоки", false));
      this.ignoreInteract = this.add(new ModeSetSetting("Объекты", TYPES, Set.copyOf(TYPES)));
      this.ignoreInteract.visibleWhen(() -> !this.allBlocks.get());
   }

   public boolean shouldCancel(LocalPlayer var1, InteractionHand var2, BlockHitResult var3) {
      if (this.isEnabled() && var1 != null && var3 != null) {
         return this.noplacesphere.get() && var2 == InteractionHand.OFF_HAND && var1.getOffhandItem().is(Items.PLAYER_HEAD)
            ? true
            : this.allBlocks.get() || this.getBlocks().contains(var1.level().getBlockState(var3.getBlockPos()).getBlock());
      } else {
         return false;
      }
   }

   public Set<Block> getBlocks() {
      HashSet var1 = new HashSet();
      this.addBlocksForInteractionType(
         var1,
         "Двери",
         Blocks.OAK_DOOR,
         Blocks.SPRUCE_DOOR,
         Blocks.BIRCH_DOOR,
         Blocks.JUNGLE_DOOR,
         Blocks.ACACIA_DOOR,
         Blocks.DARK_OAK_DOOR,
         Blocks.MANGROVE_DOOR,
         Blocks.CHERRY_DOOR,
         Blocks.BAMBOO_DOOR,
         Blocks.CRIMSON_DOOR,
         Blocks.WARPED_DOOR,
         Blocks.IRON_DOOR
      );
      if (this.ignoreInteract.isSelected("Двери")) {
         var1.addAll(Blocks.COPPER_DOOR.asList());
      }

      this.addBlocksForInteractionType(
         var1,
         "Кнопки",
         Blocks.OAK_BUTTON,
         Blocks.SPRUCE_BUTTON,
         Blocks.BIRCH_BUTTON,
         Blocks.JUNGLE_BUTTON,
         Blocks.ACACIA_BUTTON,
         Blocks.DARK_OAK_BUTTON,
         Blocks.MANGROVE_BUTTON,
         Blocks.CHERRY_BUTTON,
         Blocks.BAMBOO_BUTTON,
         Blocks.CRIMSON_BUTTON,
         Blocks.WARPED_BUTTON,
         Blocks.STONE_BUTTON,
         Blocks.POLISHED_BLACKSTONE_BUTTON
      );
      this.addBlocksForInteractionType(var1, "Сундуки", Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST);
      this.addBlocksForInteractionType(var1, "Воронки", Blocks.HOPPER);
      this.addBlocksForInteractionType(var1, "Раздатчики", Blocks.DISPENSER, Blocks.DROPPER);
      this.addBlocksForInteractionType(var1, "Нотные блоки", Blocks.NOTE_BLOCK);
      this.addBlocksForInteractionType(var1, "Верстаки", Blocks.CRAFTING_TABLE, Blocks.CARTOGRAPHY_TABLE, Blocks.SMITHING_TABLE, Blocks.LOOM);
      this.addBlocksForInteractionType(
         var1,
         "Люки",
         Blocks.OAK_TRAPDOOR,
         Blocks.SPRUCE_TRAPDOOR,
         Blocks.BIRCH_TRAPDOOR,
         Blocks.JUNGLE_TRAPDOOR,
         Blocks.ACACIA_TRAPDOOR,
         Blocks.DARK_OAK_TRAPDOOR,
         Blocks.MANGROVE_TRAPDOOR,
         Blocks.CHERRY_TRAPDOOR,
         Blocks.BAMBOO_TRAPDOOR,
         Blocks.CRIMSON_TRAPDOOR,
         Blocks.WARPED_TRAPDOOR,
         Blocks.IRON_TRAPDOOR
      );
      if (this.ignoreInteract.isSelected("Люки")) {
         var1.addAll(Blocks.COPPER_TRAPDOOR.asList());
      }

      this.addBlocksForInteractionType(var1, "Печки", Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER);
      this.addBlocksForInteractionType(
         var1,
         "Калитки",
         Blocks.OAK_FENCE_GATE,
         Blocks.SPRUCE_FENCE_GATE,
         Blocks.BIRCH_FENCE_GATE,
         Blocks.JUNGLE_FENCE_GATE,
         Blocks.ACACIA_FENCE_GATE,
         Blocks.DARK_OAK_FENCE_GATE,
         Blocks.MANGROVE_FENCE_GATE,
         Blocks.CHERRY_FENCE_GATE,
         Blocks.BAMBOO_FENCE_GATE,
         Blocks.CRIMSON_FENCE_GATE,
         Blocks.WARPED_FENCE_GATE
      );
      this.addBlocksForInteractionType(var1, "Наковальни", Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL);
      this.addBlocksForInteractionType(var1, "Рычаги", Blocks.LEVER);
      return var1;
   }
}
