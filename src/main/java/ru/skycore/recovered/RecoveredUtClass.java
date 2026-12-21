package ru.skycore.recovered;

import java.util.List;

public final class RecoveredUtClass {
   public static List<RecoveredUtClass.Action> actionsFor(RecoveredUtClass.Tab var0) {
      return switch (var0) {
         case IRC -> List.of();
         case PARTY -> List.of(
            new RecoveredUtClass.Action("Создать пати"),
            new RecoveredUtClass.Action("Принять приглашение"),
            new RecoveredUtClass.Action("Отклонить приглашение"),
            new RecoveredUtClass.Action("Выйти из пати")
         );
         case FRIENDS -> List.of(new RecoveredUtClass.Action("Включить общий чат"), new RecoveredUtClass.Action("Выключить общий чат"));
      };
   }

   private RecoveredUtClass() {
   }

   public record Action(String label) {
      public Action {
      }
   }

   public enum Tab {
      IRC("Общий чат"),
      PARTY("Party"),
      FRIENDS("Друзья");

      private final String label;

      Tab(String nullxx) {
         this.label = nullxx;
      }

      public String label() {
         return this.label;
      }
   }
}
