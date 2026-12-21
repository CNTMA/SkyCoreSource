package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class RecoveredKqClass {
   public boolean mainSwingStarted;
   public boolean offSwingStarted;
   public boolean main;
   public SubmitNodeCollector collector;
   public float pitch;
   public boolean offEvent;
   public boolean offItemChanged;
   public float mainSwing;
   public int light;
   public boolean right;
   public boolean mainItemChanged;
   public int side;
   public boolean usingItem;
   public float delta;
   public ItemStack item;
   public AbstractClientPlayer player;
   public float partialTick;
   public float attackStrength = 1.0F;
   public float equip;
   public float swing;
   public InteractionHand hand;
   public boolean breakingBlock;
   public float offSwing;
   public boolean mainEvent;
   public PoseStack pose;

   public RecoveredKqClass() {
   }
}
