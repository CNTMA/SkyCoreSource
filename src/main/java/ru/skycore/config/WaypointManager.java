package ru.skycore.config;

import java.util.ArrayList;
import java.util.List;

public final class WaypointManager {
   private final List<WaypointManager.Waypoint> waypoints = new ArrayList<>();
   private WaypointManager.Waypoint playerWaypoint;

   public WaypointManager() {
   }

   public synchronized void clearAll() {
      this.waypoints.clear();
      this.playerWaypoint = null;
   }

   public synchronized List<WaypointManager.Waypoint> getWaypoints() {
      return List.copyOf(this.waypoints);
   }

   public synchronized void setPlayerWaypoint(WaypointManager.Waypoint var1) {
      this.playerWaypoint = var1;
   }

   public synchronized boolean removeByName(String var1) {
      return this.waypoints.removeIf(var1xx -> var1xx.getDisplayName().equalsIgnoreCase(var1));
   }

   public synchronized void add(WaypointManager.Waypoint var1) {
      if (var1 != null) {
         String var2 = var1.getDisplayName();
         this.waypoints.removeIf(var1x -> var1x.getDisplayName().equalsIgnoreCase(var2));
         this.waypoints.add(var1);
      }
   }

   public synchronized boolean removeAt(int var1) {
      int var2 = var1 - 1;
      if (var2 >= 0 && var2 < this.waypoints.size()) {
         this.waypoints.remove(var2);
         return true;
      } else {
         return false;
      }
   }

   public synchronized boolean isEmpty() {
      return this.waypoints.isEmpty();
   }

   public synchronized void clearPlayerWaypoint() {
      this.playerWaypoint = null;
   }

   public synchronized void set(WaypointManager.Waypoint var1) {
      if (var1 != null) {
         this.waypoints.clear();
         this.waypoints.add(var1);
      }
   }

   public synchronized boolean isEmptyPlayerWaypoint() {
      return this.playerWaypoint == null;
   }

   public synchronized WaypointManager.Waypoint getActivePlayerWaypoint() {
      return this.playerWaypoint;
   }

   public synchronized int size() {
      return this.waypoints.size();
   }

   public synchronized WaypointManager.Waypoint resolveActive() {
      return this.waypoints.isEmpty() ? this.playerWaypoint : this.waypoints.getFirst();
   }

   public synchronized List<WaypointManager.Waypoint> resolveAll() {
      ArrayList<WaypointManager.Waypoint> var1 = new ArrayList<>(this.waypoints);
      if (this.playerWaypoint != null) {
         var1.add(this.playerWaypoint);
      }

      return List.copyOf(var1);
   }

   public record Waypoint(String name, double x, double y, double z) {
      public Waypoint {
      }

      public String getDisplayName() {
         return this.name != null && !this.name.isBlank() ? this.name.trim() : "Метка";
      }
   }
}
