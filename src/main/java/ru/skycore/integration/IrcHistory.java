package ru.skycore.integration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class IrcHistory {
   private static final List<IrcHistory.Entry> ENTRIES = new ArrayList<>();
   private static final int MAX_ENTRIES = 400;

   public static List<IrcHistory.Entry> snapshotForView(String var0) {
      synchronized (ENTRIES) {
         if (var0 != null && !var0.isBlank()) {
            String var2 = var0.trim().toLowerCase(Locale.ROOT);
            return ENTRIES.stream()
               .filter(var1 -> var1.type() == IrcHistory.Type.DM && var1.peer() != null && var1.peer().trim().toLowerCase(Locale.ROOT).equals(var2))
               .toList();
         } else {
            return ENTRIES.stream().filter(var0x -> var0x.type() == IrcHistory.Type.PUBLIC || var0x.type() == IrcHistory.Type.SYSTEM).toList();
         }
      }
   }

   public static void addSystem(String var0) {
      if (var0 != null && !var0.isBlank()) {
         add(new IrcHistory.Entry(IrcHistory.Type.SYSTEM, null, null, var0));
      }
   }

   private static void add(IrcHistory.Entry var0) {
      synchronized (ENTRIES) {
         ENTRIES.add(var0);

         while (ENTRIES.size() > 400) {
            ENTRIES.remove(0);
         }
      }
   }

   private IrcHistory() {
   }

   public static List<IrcHistory.Entry> snapshot() {
      synchronized (ENTRIES) {
         return List.copyOf(ENTRIES);
      }
   }

   public static void addPublic(String var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         add(new IrcHistory.Entry(IrcHistory.Type.PUBLIC, var0 == null ? "?" : var0, null, var1));
      }
   }

   public static void addDm(String var0, String var1, String var2, boolean var3) {
      if (var2 != null && !var2.isBlank()) {
         String var4 = var3 ? var1 : var0;
         add(new IrcHistory.Entry(IrcHistory.Type.DM, var0, var4, var2));
      }
   }

   public record Entry(IrcHistory.Type type, String author, String peer, String message) {
      public Entry {
      }
   }

   public enum Type {
      PUBLIC,
      DM,
      SYSTEM;

      Type() {
      }
   }
}
