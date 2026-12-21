package ru.skycore.recovered;

import net.minecraft.resources.Identifier;

public enum RecoveredNnClass {
   PENGUIN("Mama ptica", "penguin_mesh.json", "penguin.png", 0.75F, false, false),
   MINUN("Minun", "minun_mesh.json", "minun.png", 0.9F, false, false),
   SPIKE("Spike", "spike_mesh.json", "spike.png", 1.18F, false, false),
   DOG("Dog", "dog_mesh.json", "dog.png", 1.0F, false, true),
   ANGRY_BIRD("AngryBird", "angry_birds_mesh.json", "angry_birds.png", 0.85F, false, false),
   RAT("Rat", "animals.json", "animal_atlas.png", 1.0F, false, false),
   DRAGON("Dragon", "dragon_mesh.json", "dragon.png", 1.0F, true, true);

   private final boolean legacyRig;
   private final String label;
   private final float modelScale;
   private final Identifier texture;
   private final Identifier mesh;
   private final boolean flying;

   public boolean flying() {
      return this.flying;
   }

   public boolean legacyRig() {
      return this.legacyRig;
   }

   public static RecoveredNnClass fromLabel(String var0) {
      if (var0 != null) {
         for (RecoveredNnClass var4 : values()) {
            if (var4.label.equalsIgnoreCase(var0)) {
               return var4;
            }
         }
      }

      return DOG;
   }

   public Identifier texture() {
      return this.texture;
   }

   public Identifier mesh() {
      return this.mesh;
   }

   public String label() {
      return this.label;
   }

   RecoveredNnClass(String nullxx, String nullxxx, String nullxxxx, float nullxxxxx, boolean nullxxxxxx, boolean nullxxxxxxx) {
      this.label = nullxx;
      this.mesh = Identifier.parse("skycore:models/pet/" + nullxxx);
      this.texture = Identifier.parse("skycore:textures/pet/" + nullxxxx);
      this.modelScale = nullxxxxx;
      this.flying = nullxxxxxx;
      this.legacyRig = nullxxxxxxx;
   }

   public float modelScale() {
      return this.modelScale;
   }
}
