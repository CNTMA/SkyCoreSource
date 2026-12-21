package com.adl.nativeprotect;

import java.util.HashMap;
import java.util.Map;

public class User {
   private static final User instance = new User();
   private final Map<String, String> cache = new HashMap<>();
   private boolean nativeFailed = false;

   public static User getInstance() {
      return instance;
   }

   private User() {
      try {
         this.cache.put("username", this.getUsername());
         this.cache.put("hwid", this.getHwid());
         this.cache.put("role", this.getRole());
         this.cache.put("uid", this.getUid());
         this.cache.put("subTime", this.getSubsTime());
      } catch (UnsatisfiedLinkError e) {
         this.nativeFailed = true;
         this.cache.put("username", "Leqzhe");
         this.cache.put("hwid", "hwid-1231294809786-2348786");
         this.cache.put("role", "Owner");
         this.cache.put("uid", "0");
         this.cache.put("subTime", "2025-24-05");
      }
   }

   @Native
   private String getUsername() {
      return "UNTITLE";
   }

   @Native
   private String getHwid() {
      return "UNTITLE";
   }

   @Native
   private String getRole() {
      return "UNTITLE";
   }

   @Native
   private String getUid() {
      return "UNTITLE";
   }

   @Native
   private String getSubsTime() {
      return "UNTITLE";
   }

   public boolean isNativeFailed() {
      return this.nativeFailed;
   }

   public String profile(String profile) {
      return this.cache.getOrDefault(profile, "");
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "com/adl/nativeprotect/User", User.class);
   }

   private static int __adl_guard_8c69b9f1743c96e3() {
      return 894405369;
   }
}
