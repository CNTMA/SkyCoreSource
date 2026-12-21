package ru.skycore.recovered;

public final class RecoveredKpClass {
   public static double о(double var0) {
      return 1.0 - Math.pow(1.0 - var0, 5.0);
   }

   public static double б(double var0) {
      double var2 = Math.PI * 4.0 / 9.0;
      if (var0 == 0.0) {
         return 0.0;
      } else if (var0 == 1.0) {
         return 1.0;
      } else {
         return var0 < 0.5
            ? -(Math.pow(2.0, 20.0 * var0 - 10.0) * Math.sin((20.0 * var0 - 11.125) * var2)) / 2.0
            : Math.pow(2.0, -20.0 * var0 + 10.0) * Math.sin((20.0 * var0 - 11.125) * var2) / 2.0 + 1.0;
      }
   }

   public static double 西(double var0) {
      return 1.0 - Math.pow(1.0 - var0, 3.0);
   }

   public static double й(double var0) {
      double var2 = 1.70158F;
      double var4 = var2 + 1.0;
      return var4 * var0 * var0 * var0 - var2 * var0 * var0;
   }

   public static double П(double var0) {
      return -(Math.cos(Math.PI * var0) - 1.0) / 2.0;
   }

   public static double Э(double var0) {
      return var0 < 0.5 ? 2.0 * var0 * var0 : 1.0 - Math.pow(-2.0 * var0 + 2.0, 2.0) / 2.0;
   }

   public static double в(double var0) {
      return 1.0 - (1.0 - var0) * (1.0 - var0);
   }

   public static double m_7(double var0) {
      return var0 * var0 * var0;
   }

   public static double л(double var0) {
      return 1.0 - Math.sqrt(1.0 - Math.pow(var0, 2.0));
   }

   public static double m_5(double var0) {
      return var0 < 0.5 ? 16.0 * var0 * var0 * var0 * var0 * var0 : 1.0 - Math.pow(-2.0 * var0 + 2.0, 5.0) / 2.0;
   }

   public static double Й(double var0) {
      return var0 * var0 * (3.0 - 2.0 * var0);
   }

   public static double 衣(double var0) {
      return var0 < 0.5 ? 8.0 * var0 * var0 * var0 * var0 : 1.0 - Math.pow(-2.0 * var0 + 2.0, 4.0) / 2.0;
   }

   public static double д(double var0) {
      return var0 < 0.5 ? (1.0 - М(1.0 - 2.0 * var0)) / 2.0 : (1.0 + М(2.0 * var0 - 1.0)) / 2.0;
   }

   public static double Д(double var0) {
      return var0 < 0.5 ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * var0, 2.0))) / 2.0 : (Math.sqrt(1.0 - Math.pow(-2.0 * var0 + 2.0, 2.0)) + 1.0) / 2.0;
   }

   public static double Г(double var0) {
      double var2 = Math.PI * 2.0 / 3.0;
      if (var0 == 0.0) {
         return 0.0;
      } else {
         return var0 == 1.0 ? 1.0 : Math.pow(2.0, -10.0 * var0) * Math.sin((var0 * 10.0 - 0.75) * var2) + 1.0;
      }
   }

   public static double я(double var0) {
      return Math.sqrt(1.0 - Math.pow(var0 - 1.0, 2.0));
   }

   public static double I(double var0) {
      return var0 * var0;
   }

   public static double m_4(double var0) {
      double var2 = 1.70158F;
      double var4 = var2 + 1.0;
      return 1.0 + var4 * Math.pow(var0 - 1.0, 3.0) + var2 * Math.pow(var0 - 1.0, 2.0);
   }

   public static double с(double var0) {
      return 1.0 - Math.pow(1.0 - var0, 4.0);
   }

   public static double ы(double var0) {
      return var0 == 0.0 ? 0.0 : Math.pow(2.0, 10.0 * var0 - 10.0);
   }

   public static double ъ(double var0) {
      return var0 == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * var0);
   }

   public static double К(double var0) {
      return Math.sin(var0 * Math.PI / 2.0);
   }

   public static double М(double var0) {
      double var2 = 7.5625;
      double var4 = 2.75;
      if (var0 < 1.0 / var4) {
         return var2 * var0 * var0;
      } else if (var0 < 2.0 / var4) {
         double var11;
         return var2 * (var11 = var0 - 1.5 / var4) * var11 + 0.75;
      } else {
         double var9;
         double var10;
         return var0 < 2.5 / var4 ? var2 * (var9 = var0 - 2.25 / var4) * var9 + 0.9375 : var2 * (var10 = var0 - 2.625 / var4) * var10 + 0.984375;
      }
   }

   public static double х(double var0) {
      double var2 = Math.PI * 2.0 / 3.0;
      if (var0 == 0.0) {
         return 0.0;
      } else {
         return var0 == 1.0 ? 1.0 : -Math.pow(2.0, 10.0 * var0 - 10.0) * Math.sin((var0 * 10.0 - 10.75) * var2);
      }
   }

   public static double Е(double var0) {
      return 1.0 - М(1.0 - var0);
   }

   public static double Р(double var0) {
      return var0 * var0 * var0 * var0 * var0;
   }

   public static double ArmPose(double var0) {
      return var0 < 0.5 ? 4.0 * var0 * var0 * var0 : 1.0 - Math.pow(-2.0 * var0 + 2.0, 3.0) / 2.0;
   }

   private RecoveredKpClass() {
   }

   public static double У(double var0) {
      return var0 * var0 * var0 * var0;
   }

   public static double е(double var0) {
      return 1.0 - Math.cos(var0 * Math.PI / 2.0);
   }

   public static double Ц(double var0) {
      double var2 = 1.70158F;
      double var4 = var2 * 1.525F;
      return var0 < 0.5
         ? Math.pow(2.0 * var0, 2.0) * ((var4 + 1.0) * 2.0 * var0 - var4) / 2.0
         : (Math.pow(2.0 * var0 - 2.0, 2.0) * ((var4 + 1.0) * (var0 * 2.0 - 2.0) + var4) + 2.0) / 2.0;
   }

   public static double Я(double var0) {
      if (var0 == 0.0) {
         return 0.0;
      } else if (var0 == 1.0) {
         return 1.0;
      } else {
         return var0 < 0.5 ? Math.pow(2.0, 20.0 * var0 - 10.0) / 2.0 : (2.0 - Math.pow(2.0, -20.0 * var0 + 10.0)) / 2.0;
      }
   }
}
