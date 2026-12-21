package ru.skycore.recovered;

public final class RecoveredMzClass {
   public static RecoveredNeClass watermarkLogo() {
      return skycoreNew();
   }

   public static RecoveredNeClass interSemibold() {
      return RecoveredMzClass.Holder.INTER_SEMIBOLD;
   }

   public static RecoveredNeClass forWeight(int var0) {
      if (var0 < 450) {
         return sfRoundedRegular();
      } else {
         return var0 < 600 ? sfRoundedMedium() : sfRoundedSemibold();
      }
   }

   public static RecoveredNeClass hudMedium() {
      return sfRoundedMedium();
   }

   public static RecoveredNeClass expensiveExtraBold() {
      return RecoveredMzClass.Holder.EXPENSIVE_INTER_EXTRABOLD;
   }

   public static RecoveredNeClass interMedium() {
      return RecoveredMzClass.Holder.INTER_MEDIUM;
   }

   public static RecoveredNeClass expensiveSemibold() {
      return RecoveredMzClass.Holder.EXPENSIVE_INTER_SEMI;
   }

   private RecoveredMzClass() {
   }

   public static RecoveredNeClass sfRoundedMedium() {
      return RecoveredMzClass.Holder.SF_ROUNDED_MEDIUM;
   }

   public static RecoveredNeClass clickGuiIcons() {
      return RecoveredMzClass.Holder.CLICK_GUI_ICONS;
   }

   public static RecoveredNeClass interExtraBold() {
      return RecoveredMzClass.Holder.INTER_EXTRABOLD;
   }

   public static RecoveredNeClass hudRegular() {
      return sfRoundedMedium();
   }

   public static RecoveredNeClass sfRoundedRegular() {
      return RecoveredMzClass.Holder.SF_ROUNDED_REGULAR;
   }

   public static RecoveredNeClass hudBold() {
      return sfRoundedSemibold();
   }

   public static RecoveredNeClass hudForWeight(int var0) {
      return forWeight(var0);
   }

   public static RecoveredNeClass csGuiIcons() {
      return RecoveredMzClass.Holder.CS_GUI_ICONS;
   }

   public static RecoveredNeClass socialIcons() {
      return RecoveredMzClass.SocialHolder.ICONS;
   }

   public static RecoveredNeClass hudSemibold() {
      return sfRoundedSemibold();
   }

   public static RecoveredNeClass skycoreNew() {
      return RecoveredMzClass.Holder.SKYCORE_NEW;
   }

   public static RecoveredNeClass skycoreIcons() {
      return skycore();
   }

   public static RecoveredNeClass skycore() {
      return RecoveredMzClass.Holder.SKYCORE;
   }

   public static RecoveredNeClass mediaControls() {
      return RecoveredMzClass.Holder.MEDIA_CONTROLS;
   }

   public static RecoveredNeClass expensiveMedium() {
      return RecoveredMzClass.Holder.EXPENSIVE_INTER_MEDIUM;
   }

   public static RecoveredNeClass sfRoundedSemibold() {
      return RecoveredMzClass.Holder.SF_ROUNDED_SEMIBOLD;
   }

   public static RecoveredNeClass expensiveBold() {
      return RecoveredMzClass.Holder.EXPENSIVE_INTER_BOLD;
   }

   public static RecoveredNeClass interBold() {
      return RecoveredMzClass.Holder.INTER_BOLD;
   }

   public static final class Holder {
      private static final RecoveredNeClass SF_ROUNDED_REGULAR = RecoveredNeClass.builder()
         .name("SF Pro Rounded Regular")
         .atlas("sf-rounded-regular")
         .data("sf-rounded-regular")
         .build();
      private static final RecoveredNeClass SF_ROUNDED_MEDIUM = RecoveredNeClass.builder()
         .name("SF Pro Rounded Medium")
         .atlas("sf-rounded-medium")
         .data("sf-rounded-medium")
         .build();
      private static final RecoveredNeClass SF_ROUNDED_SEMIBOLD = RecoveredNeClass.builder()
         .name("SF Pro Rounded Semibold")
         .atlas("sf-rounded-semi")
         .data("sf-rounded-semi")
         .build();
      private static final RecoveredNeClass INTER_MEDIUM = RecoveredNeClass.builder().name("Inter Medium").atlas("inter-medium").data("inter-medium").build();
      private static final RecoveredNeClass INTER_SEMIBOLD = RecoveredNeClass.builder().name("Inter Semibold").atlas("inter-semi").data("inter-semi").build();
      private static final RecoveredNeClass INTER_BOLD = RecoveredNeClass.builder().name("Inter Bold").atlas("inter-bold").data("inter-bold").build();
      private static final RecoveredNeClass INTER_EXTRABOLD = RecoveredNeClass.builder()
         .name("Inter ExtraBold")
         .atlas("inter-extrabold")
         .data("inter-extrabold")
         .build();
      private static final RecoveredNeClass EXPENSIVE_INTER_MEDIUM = new RecoveredMuClass()
         .name("Expensive Inter Medium")
         .atlas("expensive-inter-medium")
         .data("expensive-inter-medium")
         .build();
      private static final RecoveredNeClass EXPENSIVE_INTER_SEMI = new RecoveredMuClass()
         .name("Expensive Inter Semibold")
         .atlas("expensive-inter-semi")
         .data("expensive-inter-semi")
         .build();
      private static final RecoveredNeClass EXPENSIVE_INTER_BOLD = new RecoveredMuClass()
         .name("Expensive Inter Bold")
         .atlas("expensive-inter-bold")
         .data("expensive-inter-bold")
         .build();
      private static final RecoveredNeClass EXPENSIVE_INTER_EXTRABOLD = new RecoveredMuClass()
         .name("Expensive Inter ExtraBold")
         .atlas("expensive-inter-extrabold")
         .data("expensive-inter-extrabold")
         .build();
      private static final RecoveredNeClass MEDIA_CONTROLS = RecoveredNeClass.builder()
         .name("Lucide Media Controls")
         .atlas("media-controls")
         .data("media-controls")
         .build();
      private static final RecoveredNeClass CLICK_GUI_ICONS = RecoveredNeClass.builder()
         .name("ClickGUI Icons")
         .atlas("clickgui-icons")
         .data("clickgui-icons")
         .build();
      private static final RecoveredNeClass CS_GUI_ICONS = RecoveredNeClass.builder().name("CSGui Icons").atlas("csgui-icons").data("csgui-icons").build();
      private static final RecoveredNeClass SKYCORE = RecoveredNeClass.builder().name("Skycore").atlas("skycore").data("skycore").build();
      private static final RecoveredNeClass SKYCORE_NEW = RecoveredNeClass.builder().name("Skycorenew").atlas("skycorenew").data("skycorenew").build();

      private Holder() {
      }
   }

   public static final class SocialHolder {
      private static final RecoveredNeClass ICONS = RecoveredNeClass.builder().name("Minced Icons").atlas("iconsminced").data("iconsminced").build();

      private SocialHolder() {
      }
   }
}
