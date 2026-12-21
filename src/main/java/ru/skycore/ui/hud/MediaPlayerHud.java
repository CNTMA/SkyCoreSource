package ru.skycore.ui.hud;

import com.mojang.blaze3d.platform.NativeImage;
import dev.redstones.mediaplayerinfo.IMediaSession;
import dev.redstones.mediaplayerinfo.MediaInfo;
import dev.redstones.mediaplayerinfo.MediaPlayerInfo;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.ui.DraggableElement;

public final class MediaPlayerHud {
   private volatile long seekGuardUntil;
   private String progressTrack;
   private static final String PLAY = "\ue020";
   private volatile String title;
   private static final String PREVIOUS = "\ue022";
   private boolean draggingSeek;
   private String lastSessionArtworkKey;
   private volatile String activePlayerName;
   private final AtomicBoolean started;
   private float expand;
   private float lastY;
   private static final float COMPACT_HEIGHT = 29.0F;
   private String dbusPlayer;
   private float animatedProgress;
   private volatile String activeTrackKey;
   private float lastHeight;
   private float lastScale;
   private static final long POLL_MS = 850L;
   private static final float EXPANDED_MIN_WIDTH = 185.0F;
   private volatile long position;
   private volatile IMediaSession currentSession;
   private final DraggableElement draggable = new DraggableElement("media_player", 0.56F, 0.045F);
   private volatile int coverVersion;
   private Identifier coverId;
   private float lastWidth;
   private final AtomicLong pendingWindowsSeek;
   private int uploadedVersion;
   private String dbusCoverKey;
   private volatile long duration;
   private volatile long positionSampleAt;
   private static final float MIN_WIDTH = 54.0F;
   private final AtomicBoolean windowsSeekWorkerStarted;
   private volatile String artist;
   private float lastX;
   private static final String PAUSE = "\ue021";
   private static final String NEXT = "\ue023";
   private volatile byte[] pendingCover;
   private volatile boolean playing;
   private static final float EXPANDED_HEIGHT = 112.0F;
   private boolean hovered;
   private long lastTick;
   private float visualWidth;
   private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");

   private static byte[] readArtwork(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            URI var1 = URI.create(var0.trim());
            if ("file".equalsIgnoreCase(var1.getScheme())) {
               Path var12 = Path.of(var1);
               return Files.size(var12) > 8000000L ? null : Files.readAllBytes(var12);
            }

            if (!"https".equalsIgnoreCase(var1.getScheme()) && !"http".equalsIgnoreCase(var1.getScheme())) {
               return null;
            }

            URLConnection var2 = var1.toURL().openConnection();
            var2.setConnectTimeout(1500);
            var2.setReadTimeout(1500);
            if (var2.getContentLengthLong() > 8000000L) {
               return null;
            }

            try (InputStream var3 = var2.getInputStream()) {
               byte[] var4 = var3.readNBytes(8000001);
               return var4.length > 8000000 ? null : var4;
            }
         } catch (Exception var11) {
            return null;
         }
      } else {
         return null;
      }
   }

   private String selectActivePlayer() {
      String var1 = playerctl("--list-all");
      if (var1 != null && !var1.isBlank()) {
         String var2 = null;

         for (String var6 : var1.split("\\R")) {
            String var7 = var6.trim();
            if (!var7.isEmpty()) {
               if (var2 == null || var7.equals(this.activePlayerName)) {
                  var2 = var7;
               }

               String var8 = playerctl("--player=" + var7, "status");
               if ("Playing".equalsIgnoreCase(var8)) {
                  return var7;
               }
            }
         }

         return var2;
      } else {
         return null;
      }
   }

   public void togglePlayback() {
      this.start();
      this.control(1);
   }

   private void startWindowsSeekWorker() {
      if (this.windowsSeekWorkerStarted.compareAndSet(false, true)) {
         Thread.ofVirtual()
            .name("skycore-media-windows-seek")
            .start(
               () -> {
                  Process var1 = null;

                  try {
                     String var2 = "Add-Type -AssemblyName System.Runtime.WindowsRuntime\n$type = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType=WindowsRuntime]\n$asTask = [System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.IsGenericMethodDefinition -and $_.GetParameters().Count -eq 1 } | Select-Object -First 1\n$manager = $asTask.MakeGenericMethod($type).Invoke($null, @($type::RequestAsync())).GetAwaiter().GetResult()\n$boolTask = $asTask.MakeGenericMethod([bool])\nwhile ($null -ne ($line = [Console]::ReadLine())) {\n    try {\n        $session = $manager.GetCurrentSession()\n        if ($null -eq $session) { continue }\n        $ticks = [long]::Parse($line) * 10000000L\n        $op = $session.TryChangePlaybackPositionAsync($ticks)\n        $null = $boolTask.Invoke($null, @($op)).GetAwaiter().GetResult()\n    } catch { }\n}\n";
                     var1 = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", var2).redirectErrorStream(true).start();

                     try (OutputStreamWriter var3 = new OutputStreamWriter(var1.getOutputStream(), StandardCharsets.UTF_8)) {
                        for (; !Thread.currentThread().isInterrupted() && var1.isAlive(); Thread.sleep(90L)) {
                           long var4 = this.pendingWindowsSeek.getAndSet(-1L);
                           if (var4 >= 0L) {
                              var3.write(Long.toString(var4));
                              var3.write("\n");
                              var3.flush();
                           }
                        }
                     }
                  } catch (Exception var13) {
                  } finally {
                     if (var1 != null) {
                        var1.destroy();
                     }

                     this.windowsSeekWorkerStarted.set(false);
                     if (this.pendingWindowsSeek.get() >= 0L) {
                        this.startWindowsSeekWorker();
                     }
                  }
               }
            );
      }
   }

   private boolean within(double var1, double var3) {
      return var1 >= this.lastX && var1 <= this.lastX + this.lastWidth && var3 >= this.lastY && var3 <= this.lastY + this.lastHeight;
   }

   private static String dbusArtist(String var0) {
      Matcher var1 = Pattern.compile("'xesam:artist'\\s*:\\s*<\\s*\\[\\s*'((?:[^'\\\\]|\\\\.)*)'").matcher(var0);
      return var1.find() ? var1.group(1).replace("\\'", "'") : "";
   }

   private static String playerctl(String... var0) {
      try {
         ArrayList var1 = new ArrayList();
         boolean var2 = isFlatpak();
         if (var2) {
            var1.add("flatpak-spawn");
            var1.add("--host");
         }

         var1.add("playerctl");
         Collections.addAll(var1, var0);
         ProcessBuilder var3 = new ProcessBuilder(var1).redirectErrorStream(true);
         if (!var2) {
            String var4 = var3.environment().getOrDefault("XDG_RUNTIME_DIR", "/run/user/1000");
            var3.environment().putIfAbsent("XDG_RUNTIME_DIR", var4);
            var3.environment().putIfAbsent("DBUS_SESSION_BUS_ADDRESS", "unix:path=" + var4 + "/bus");
         }

         Process var9 = var3.start();
         if (!var9.waitFor(1500L, TimeUnit.MILLISECONDS)) {
            var9.destroyForcibly();
            return null;
         } else {
            return var9.exitValue() != 0 ? null : new String(var9.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
         }
      } catch (Exception var8) {
         return null;
      }
   }

   public boolean seekScroll(double var1, double var3, double var5) {
      if (!(this.expand < 0.7F) && this.within(var1, var3)) {
         float var7 = (float)(var3 - this.lastY) / this.lastScale;
         if (!(var7 < 60.0F) && !(var7 > 80.0F)) {
            long var8 = Math.max(this.duration / 40L, 5L);
            this.seekTo(Math.clamp(this.position + Math.round(Math.signum(var5) * var8), 0L, this.duration));
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static long parseLong(String var0) {
      try {
         return Long.parseLong(var0.trim());
      } catch (Exception var5) {
         return 0L;
      }
   }

   private static void drawFadingText(float var0, float var1, float var2, String var3, float var4, float var5, int var6, int var7) {
      if (!(var4 <= 0.0F)) {
         float var8 = var0 + var4;
         float var9 = RecoveredMzClass.hudRegular().getWidth(var3, var2);
         float var10 = Math.max(var0, var8 - var5);
         float var11 = var1 - var2 * 0.35F;
         float var12 = var2 * 1.8F;
         RecoveredMfClass.pushScissor(var0, var11, Math.max(0.0F, var10 - var0), var12);

         try {
            RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.hudRegular()).color(var6).draw();
         } finally {
            RecoveredMfClass.popScissor();
         }

         if (var9 <= var4) {
            RecoveredMfClass.pushScissor(var10, var11, var8 - var10, var12);

            try {
               RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.hudRegular()).color(var6).draw();
            } finally {
               RecoveredMfClass.popScissor();
            }
         } else {
            for (float var13 = var10; var13 < var8; var13 += 0.5F) {
               float var14 = Math.min(0.5F, var8 - var13);
               float var15 = Math.clamp((var13 + var14 * 0.5F - var10) / Math.max(0.001F, var8 - var10), 0.0F, 1.0F);
               float var16 = 1.0F - var15 * var15 * (3.0F - 2.0F * var15);
               RecoveredMfClass.pushScissor(var13, var11, var14, var12);

               try {
                  RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.hudRegular()).color(withAlpha(var6, var16)).draw();
               } finally {
                  RecoveredMfClass.popScissor();
               }
            }
         }
      }
   }

   private static String dbusNumber(String var0, String var1) {
      Matcher var2 = Pattern.compile("'" + Pattern.quote(var1) + "'\\s*:\\s*<\\s*(?:int64|uint64)\\s+([0-9]+)").matcher(var0);
      return var2.find() ? var2.group(1) : null;
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private void start() {
      if (this.started.compareAndSet(false, true)) {
         Thread.ofVirtual().name("skycore-media-poll").start(() -> {
            if (WINDOWS) {
               this.pollWindows();
            } else {
               String var1 = "";

               while (true) {
                  while (true) {
                     if (Thread.currentThread().isInterrupted()) {
                        return;
                     }

                     try {
                        if (isFlatpak() && this.pollLinuxDbus()) {
                           Thread.sleep(850L);
                        } else {
                           String var2 = this.selectActivePlayer();
                           if (var2 != null) {
                              this.activePlayerName = var2;
                              String var3 = playerctl("--player=" + var2, "metadata", "--format", "{{title}}\t{{artist}}\t{{mpris:length}}");
                              String[] var4 = var3 == null ? new String[0] : var3.strip().split("\t", -1);
                              int var5 = var4.length >= 2 && !var4[0].isBlank() ? 1 : 0;
                              String var6 = var5 != 0 ? var4[0] : null;
                              String var7 = var5 != 0 ? var4[1] : null;
                              long var8 = var4.length > 2 ? parseDuration(var4[2]) : 0L;
                              if (var8 <= 0L) {
                                 String var10 = playerctl("--player=" + var2, "metadata", "--format", "{{mpris:length}}");
                                 var8 = parseDuration(var10);
                              }

                              if (var8 <= 0L) {
                                 String var29 = playerctl("--player=" + var2, "metadata", "mpris:length");
                                 var8 = parseDuration(var29);
                              }

                              String var30 = playerctl("--player=" + var2, "metadata", "--format", "{{mpris:artUrl}}");
                              String var11 = playerctl("--player=" + var2, "status");
                              String var12 = playerctl("--player=" + var2, "position");
                              String var13 = var5 != 0 ? var6 + "\u0000" + var7 : "";
                              int var14 = var5 != 0 && !var13.equals(this.title + "\u0000" + this.artist) ? 1 : 0;
                              if (var5 != 0) {
                                 if (var14 != 0) {
                                    this.duration = 0L;
                                    this.position = 0L;
                                    this.positionSampleAt = System.nanoTime();
                                    this.activeTrackKey = var13;
                                 }

                                 this.title = var6;
                                 this.artist = var7;
                                 if (var8 > 0L) {
                                    this.duration = var8;
                                 }
                              }

                              if (var11 != null) {
                                 this.playing = "Playing".equalsIgnoreCase(var11.strip());
                              }

                              if (var12 != null) {
                                 try {
                                    double var15 = Double.parseDouble(var12.strip().replace(',', '.'));
                                    if (Double.isFinite(var15) && var15 >= 0.0) {
                                       this.position = (long)var15;
                                       this.positionSampleAt = System.nanoTime();
                                    }
                                 } catch (NumberFormatException var26) {
                                 }
                              }

                              String var31 = var13 + "\u0000" + (var30 == null ? "" : var30);
                              byte[] var16 = null;
                              int var17 = var5 != 0 && (var14 != 0 || !var31.equals(var1)) ? 1 : 0;
                              if (var17 != 0) {
                                 var16 = readArtwork(var30);
                              }

                              try {
                                 List<IMediaSession> var18 = MediaPlayerInfo.Instance.getMediaSessions();
                                 IMediaSession var19 = null;
                                 MediaInfo var20 = null;

                                 for (Object recoveredElement373 : var18) {
                                    IMediaSession var22 = (IMediaSession)recoveredElement373;

                                    try {
                                       MediaInfo var23 = var22.getMedia();
                                       if (var23 != null && (var19 == null || var23.getPlaying())) {
                                          var19 = var22;
                                          var20 = var23;
                                          if (var23.getPlaying()) {
                                             break;
                                          }
                                       }
                                    } catch (Throwable var27) {
                                    }
                                 }

                                 if (var19 != null) {
                                    this.currentSession = var19;
                                 }

                                 if (var20 != null && var5 == 0) {
                                    var6 = var20.getTitle();
                                    var7 = var20.getArtist();
                                    var8 = var20.getDuration();
                                    var31 = var6 + "\u0000" + var7;
                                    var17 = !var31.equals(var1) ? 1 : 0;
                                 }

                                 if (var17 != 0 && (var16 == null || var16.length == 0) && var20 != null && (var6 == null || var6.equals(var20.getTitle()))) {
                                    var16 = var20.getArtworkPng();
                                 }

                                 if (var20 != null && var8 <= 0L && var20.getDuration() > 0L) {
                                    var8 = var20.getDuration();
                                 }

                                 if (var11 == null && var20 != null) {
                                    this.playing = var20.getPlaying();
                                 }

                                 if (var12 == null && var20 != null && var20.getPosition() > 0L) {
                                    this.position = var20.getPosition();
                                    this.positionSampleAt = System.nanoTime();
                                 }
                              } catch (Throwable var28) {
                              }

                              if (var17 != 0) {
                                 this.pendingCover = var16;
                                 this.coverVersion++;
                                 var1 = var31;
                              }

                              if (var6 != null && !var6.isBlank()) {
                                 this.title = var6;
                                 this.artist = var7 == null ? "" : var7;
                                 if (var8 > 0L) {
                                    this.duration = var8;
                                 }
                              } else if ("Stopped".equalsIgnoreCase(var11)) {
                                 this.title = "Nothing playing";
                                 this.artist = "";
                                 this.duration = this.position = 0L;
                                 this.positionSampleAt = System.nanoTime();
                                 this.activeTrackKey = "";
                              }

                              if (var11 != null) {
                                 this.playing = "Playing".equalsIgnoreCase(var11.strip());
                              }
                              break;
                           }

                           this.activePlayerName = "";
                           this.pollMediaSessionOnce();
                           Thread.sleep(850L);
                        }
                     } catch (Throwable var28) {
                        break;
                     }
                  }

                  try {
                     Thread.sleep(850L);
                  } catch (InterruptedException var24) {
                     Thread.currentThread().interrupt();
                  }
               }
            }
         });
      }
   }

   private static String dbusString(String var0, String var1) {
      Matcher var2 = Pattern.compile("'" + Pattern.quote(var1) + "'\\s*:\\s*<\\s*'((?:[^'\\\\]|\\\\.)*)'").matcher(var0);
      return var2.find() ? var2.group(1).replace("\\'", "'").replace("\\\\", "\\") : null;
   }

   private void uploadCover() {
      if (this.uploadedVersion != this.coverVersion) {
         this.uploadedVersion = this.coverVersion;
         byte[] var1 = this.pendingCover;
         this.coverId = null;
         if (var1 != null && var1.length != 0) {
            try {
               NativeImage var2 = NativeImage.read(new ByteArrayInputStream(var1));
               Identifier var3 = Identifier.fromNamespaceAndPath("skycore", "media/artwork_" + this.uploadedVersion);
               Minecraft.getInstance().getTextureManager().register(var3, new DynamicTexture(var3::toString, var2));
               this.coverId = var3;
            } catch (Exception var7) {
               this.coverId = null;
            }
         }
      }
   }

   public void render(float var1, boolean var2, double var3, double var5) {
      this.start();
      this.uploadCover();
      long var7 = System.nanoTime();
      float var9 = Math.clamp((float)(var7 - this.lastTick) / 1.0E9F, 0.0F, 0.05F);
      this.lastTick = var7;
      float var10 = this.draggable.x();
      float var11 = this.draggable.y();
      String var12 = limitTitle(this.title);
      float var13 = (10.0F + 1.5F * this.expand) * var1;
      float var14 = (8.5F + 1.5F * this.expand) * var1;
      float var15 = RecoveredMzClass.hudRegular().getWidth(var12, var13);
      float var16 = Math.max(54.0F * var1, var15 + 53.0F * var1);
      float var17 = Math.max(185.0F * var1, Math.max(var15, RecoveredMzClass.hudRegular().getWidth(this.artist, 10.0F * var1)) + 76.0F * var1);
      float var18 = var16 + (var17 - var16) * this.expand;
      float var19 = 1.0F - (float)Math.exp(-var9 * 12.0F);
      this.visualWidth = this.visualWidth <= 0.0F ? var18 : this.visualWidth + (var18 - this.visualWidth) * var19;
      float var20 = this.visualWidth;
      this.hovered = var2 && var3 >= var10 && var3 <= var10 + var20 && var5 >= var11 && var5 <= var11 + (29.0F + 83.0F * this.expand) * var1;
      float var21 = !this.hovered && !this.draggingSeek ? 0.0F : 1.0F;
      this.expand = this.expand + (var21 - this.expand) * (1.0F - (float)Math.exp(-var9 * 12.0F));
      float var22 = (29.0F + 83.0F * this.expand) * var1;
      this.draggable.setBounds(var20, var22);
      this.lastX = var10;
      this.lastY = var11;
      this.lastScale = var1;
      this.lastWidth = var20;
      this.lastHeight = var22;
      if (this.draggingSeek && var2) {
         this.seek(var3);
      }

      byte var23 = -1;
      float var24 = 12.0F * var1;
      RecoveredMfClass.rect(var10, var11, var20, var22)
         .color(HudPanelStyle.transparent() ? HudPanelStyle.background(1.0F) : HudPanelStyle.solidBackground(1.0F))
         .radius(var24)
         .hudGlow(false)
         .hudPanel(var1, 1.0F)
         .blur(HudPanelStyle.blurRadius(var1), 1.0F)
         .draw();
      HudPanelStyle.drawInvertedPanel(var10, var11, var20, var22, var24, 1.0F);
      RecoveredMfClass.rect(var10, var11, var20, var22).color(0).radius(var24).hudGlow(false).draw();
      float var25 = (18.0F + 27.0F * this.expand) * var1;
      float var26 = var10 + (4.7F + 2.3F * this.expand) * var1;
      float var27 = var11 + (5.5F + 2.5F * this.expand) * var1;
      float var28 = (7.0F + 6.0F * this.expand) * var1;
      RecoveredMfClass.rect(var26, var27, var25, var25).color(withAlpha(-1, 0.025F)).radius(var28).hudGlow(false).draw();
      if (this.coverId != null) {
         RecoveredMfClass.texture(var26, var27, var25, var25, this.coverId).managed().radius(var28).draw();
      } else {
         float var29 = (11.0F + 13.0F * this.expand) * var1;
         float var30 = RecoveredMzClass.mediaControls().getWidth("\ue020", var29);
         float var31 = RecoveredMzClass.mediaControls().textHeight(var29);
         RecoveredMfClass.text(var26 + (var25 - var30) * 0.5F, var27 + (var25 - var31) * 0.5F, var29, "\ue020")
            .font(RecoveredMzClass.mediaControls())
            .color(1728053247)
            .draw();
      }

      float var44 = var10 + (27.0F + 34.0F * this.expand) * var1;
      float var45 = var20 - (var44 - var10) - (23.0F + 9.0F * this.expand) * var1;
      float var46 = Math.max(0.0F, Math.min(var45, var15 + 1.0F * var1));
      drawFadingText(var44, var11 + (10.4F + 1.1F * this.expand) * var1 - 0.8F, var13, this.title, var46, 11.0F * var1, var23, 500);
      if (this.expand > 0.02F && !this.artist.isBlank()) {
         drawFadingText(
            var44,
            var11 + (29.0F - 2.5F * this.expand) * var1,
            var14,
            this.artist,
            Math.max(0.0F, var45),
            11.0F * var1,
            withAlpha(-1, 0.55F * this.expand),
            400
         );
      }

      float var32 = SkycoreClient.themes().accent() & 16777215 | 0xFF000000;

      for (int var33 = 0; var33 < 3; var33++) {
         float var34 = this.playing ? 0.5F + 0.5F * (float)Math.sin(var7 / 1.8E8 + var33 * 1.35) : 0.0F;
         float var35 = (3.0F + var34 * 10.0F) * var1;
         float var36 = var10 + var20 - (21 - var33 * 5) * var1;
         RecoveredMfClass.rect(var36, var11 + (14.5F + 3.0F * this.expand) * var1 - var35 * 0.5F, 2.2F * var1, var35)
            .color((int)var32)
            .radius(1.1F * var1)
            .hudGlow(false)
            .draw();
      }

      if (this.expand > 0.01F) {
         float var47 = this.expand;
         float var48 = var10 + 13.0F * var1;
         float var49 = var11 + 66.0F * var1;
         float var50 = var20 - 26.0F * var1;
         RecoveredMfClass.rect(var48, var49, var50, 3.0F * var1).color(withAlpha(-1, 0.18F * var47)).radius(1.5F * var1).hudGlow(false).draw();
         long var37 = this.position;
         if (!this.draggingSeek && this.playing && this.duration > 0L && this.positionSampleAt > 0L) {
            var37 += Math.max(0L, (System.nanoTime() - this.positionSampleAt) / 1000000000L);
         }

         if (this.duration > 0L) {
            var37 = Math.min(var37, this.duration);
         }

         float var39 = this.duration <= 0L ? 0.0F : Math.clamp((float)var37 / (float)this.duration, 0.0F, 1.0F);
         String var40 = this.title + "\u0000" + this.artist;
         if (!this.draggingSeek && !(this.animatedProgress < 0.0F) && var40.equals(this.progressTrack) && !(Math.abs(var39 - this.animatedProgress) > 0.35F)) {
            this.animatedProgress = this.animatedProgress + (var39 - this.animatedProgress) * (1.0F - (float)Math.exp(-var9 * 9.0F));
         } else {
            this.animatedProgress = var39;
            this.progressTrack = var40;
         }

         float var41 = var50 * this.animatedProgress;
         if (var41 > 0.0F) {
            RecoveredMfClass.rect(var48, var49, Math.max(0.1F, var41), 3.0F * var1)
               .color(withAlpha((int)var32, var47))
               .radius(1.5F * var1)
               .hudGlow(false)
               .draw();
            float var42 = (0.3F + 0.13F * (float)Math.sin(var7 / 2.4E8)) * var47;
            float var43 = Math.min(var41, 7.0F * var1);
            RecoveredMfClass.rect(var48 + var41 - var43, var49 + 0.3F * var1, var43, 2.4F * var1)
               .color(withAlpha(-1, var42))
               .radius(1.2F * var1)
               .hudGlow(false)
               .draw();
         }

         String var51 = formatTime(var37) + " / " + (this.duration > 0L ? formatTime(this.duration) : "--:--");
         RecoveredMfClass.text(var48, var49 + 8.0F * var1, 7.5F * var1, var51).font(RecoveredMzClass.hudRegular()).color(withAlpha(var23, 0.5F * var47)).draw();
         float var52 = var11 + 88.0F * var1;
         this.drawIcon("\ue022", var10 + var20 / 2.0F - 36.0F * var1, var52, 14.0F * var1, var47);
         this.drawIcon(this.playing ? "\ue021" : "\ue020", var10 + var20 / 2.0F - 7.0F * var1, var52, 14.0F * var1, var47);
         this.drawIcon("\ue023", var10 + var20 / 2.0F + 22.0F * var1, var52, 14.0F * var1, var47);
      }
   }

   private void control(int var1) {
      String var2 = switch (var1) {
         case 0 -> "previous";
         case 1 -> "play-pause";
         case 2 -> "next";
         default -> null;
      };
      if (var2 != null) {
         if (var1 == 1) {
            this.playing = !this.playing;
         }

         Thread.ofVirtual()
            .name("skycore-media-control")
            .start(
               () -> {
                  if (!WINDOWS && isFlatpak() && !this.dbusPlayer.isEmpty()) {
                     String var3 = switch (var1) {
                        case 0 -> "Previous";
                        case 1 -> "PlayPause";
                        case 2 -> "Next";
                        default -> null;
                     };
                     if (var3 != null
                        && gdbus("--dest", this.dbusPlayer, "--object-path", "/org/mpris/MediaPlayer2", "--method", "org.mpris.MediaPlayer2.Player." + var3)
                           != null) {
                        return;
                     }
                  }

                  if (WINDOWS) {
                     IMediaSession var10 = this.currentSession;
                     if (var10 == null) {
                        return;
                     }

                     try {
                        switch (var1) {
                           case 0:
                              var10.previous();
                              break;
                           case 1:
                              var10.playPause();
                              break;
                           case 2:
                              var10.next();
                        }
                     } catch (Throwable var6) {
                     }
                  } else if (!this.activePlayerName.isBlank()) {
                     playerctl("--player=" + this.activePlayerName, var2);
                  } else {
                     IMediaSession var11 = this.currentSession;
                     if (var11 == null) {
                        return;
                     }

                     try {
                        switch (var1) {
                           case 0:
                              var11.previous();
                              break;
                           case 1:
                              var11.playPause();
                              break;
                           case 2:
                              var11.next();
                        }
                     } catch (Throwable var5) {
                     }
                  }
               }
            );
      }
   }

   private static int withAlpha(int var0, float var1) {
      return var0 & 16777215 | Math.round((var0 >>> 24 & 0xFF) * Math.clamp(var1, 0.0F, 1.0F)) << 24;
   }

   public boolean mouse(double var1, double var3, boolean var5) {
      if (this.draggingSeek) {
         this.seek(var1);
         if (!var5) {
            this.draggingSeek = false;
         }

         return true;
      } else if (var5 && !(this.expand < 0.7F) && this.within(var1, var3)) {
         float var6 = (float)(var1 - this.lastX) / this.lastScale;
         float var7 = (float)(var3 - this.lastY) / this.lastScale;
         if (var7 >= 61.0F && var7 <= 76.0F) {
            this.draggingSeek = true;
            this.seek(var1);
            return true;
         }

         if (var7 >= 84.0F && var7 <= 108.0F) {
            float var8 = this.lastWidth / this.lastScale * 0.5F;
            if (var6 >= var8 - 45.0F && var6 <= var8 - 19.0F) {
               this.control(0);
            } else if (var6 >= var8 - 16.0F && var6 <= var8 + 16.0F) {
               this.control(1);
            } else if (var6 >= var8 + 19.0F && var6 <= var8 + 45.0F) {
               this.control(2);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isFlatpak() {
      return System.getenv("FLATPAK_ID") != null || Files.exists(Path.of("/.flatpak-info"));
   }

   private void drawIcon(String var1, float var2, float var3, float var4, float var5) {
      RecoveredMfClass.text(var2, var3, var4, var1).font(RecoveredMzClass.mediaControls()).color(withAlpha(-1, var5)).draw();
   }

   private static String dbusProperty(String var0, String var1) {
      return gdbus(
         "--dest", var0, "--object-path", "/org/mpris/MediaPlayer2", "--method", "org.freedesktop.DBus.Properties.Get", "org.mpris.MediaPlayer2.Player", var1
      );
   }

   private boolean pollLinuxDbus() {
      String var1 = gdbus("--dest", "org.freedesktop.DBus", "--object-path", "/org/freedesktop/DBus", "--method", "org.freedesktop.DBus.ListNames");
      if (var1 == null) {
         return false;
      }

      Matcher var2 = Pattern.compile("org\\.mpris\\.MediaPlayer2\\.[A-Za-z0-9_.-]+").matcher(var1);
      String var3 = null;

      while (var2.find()) {
         String var4 = var2.group();
         if (var3 == null || var4.equals(this.dbusPlayer)) {
            var3 = var4;
         }

         String var5 = dbusProperty(var4, "PlaybackStatus");
         if (var5 != null && var5.contains("Playing")) {
            var3 = var4;
            break;
         }
      }

      if (var3 == null) {
         return false;
      }

      this.dbusPlayer = var3;
      String var18 = dbusProperty(var3, "Metadata");
      if (var18 == null) {
         return false;
      }

      String var19 = dbusString(var18, "xesam:title");
      if (var19 != null && !var19.isBlank()) {
         String var6 = dbusArtist(var18);
         String var7 = var19 + "\u0000" + var6;
         String var8 = dbusString(var18, "mpris:artUrl");
         String var9 = var7 + "\u0000" + var8;
         int var10 = !var7.equals(this.activeTrackKey) ? 1 : 0;
         if (var10 != 0) {
            this.position = this.duration = 0L;
            this.positionSampleAt = System.nanoTime();
            this.activeTrackKey = var7;
         }

         this.title = var19;
         this.artist = var6;
         String var11 = dbusNumber(var18, "mpris:length");
         if (var11 != null) {
            this.duration = parseDuration(var11);
         }

         String var12 = dbusProperty(var3, "PlaybackStatus");
         if (var12 != null) {
            this.playing = var12.contains("Playing");
         }

         String var13 = dbusProperty(var3, "Position");
         if (var13 != null) {
            Matcher var14 = Pattern.compile("(?:int64|uint64)\\s+([0-9]+)").matcher(var13);
            if (var14.find()) {
               this.position = parseLong(var14.group(1)) / 1000000L;
               this.positionSampleAt = System.nanoTime();
            }
         }

         if (!var9.equals(this.dbusCoverKey)) {
            this.pendingCover = readArtwork(var8);
            this.coverVersion++;
            this.dbusCoverKey = var9;
         }

         this.activePlayerName = "";
         return true;
      } else {
         return false;
      }
   }

   private static long parseDuration(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            double var1 = Double.parseDouble(var0.strip().replace(",", "."));
            return Double.isFinite(var1) && var1 > 0.0 ? Math.max(1L, (long)(var1 / 1000000.0)) : 0L;
         } catch (NumberFormatException var6) {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   private static String limitTitle(String var0) {
      if (var0 == null) {
         return "";
      }

      int var1 = var0.codePointCount(0, var0.length());
      return var1 <= 20 ? var0 : var0.substring(0, var0.offsetByCodePoints(0, 20));
   }

   private static String gdbus(String... var0) {
      try {
         ArrayList var1 = new ArrayList();
         var1.add("gdbus");
         var1.add("call");
         var1.add("--session");
         Collections.addAll(var1, var0);
         Process var2 = new ProcessBuilder(var1).redirectErrorStream(true).start();
         if (!var2.waitFor(1200L, TimeUnit.MILLISECONDS)) {
            var2.destroyForcibly();
            return null;
         } else {
            return var2.exitValue() == 0 ? new String(var2.getInputStream().readAllBytes(), StandardCharsets.UTF_8) : null;
         }
      } catch (Exception var6) {
         return null;
      }
   }

   private static String formatTime(long var0) {
      long var2 = Math.max(0L, var0);
      return var2 / 60L + ":" + String.format(Locale.ROOT, "%02d", var2 % 60L);
   }

   private void pollMediaSessionOnce() {
      try {
         IMediaSession var1 = null;
         MediaInfo var2 = null;

         for (IMediaSession var4 : MediaPlayerInfo.Instance.getMediaSessions()) {
            try {
               MediaInfo var5 = var4.getMedia();
               if (var5 != null && (var1 == null || var5.getPlaying())) {
                  var1 = var4;
                  var2 = var5;
                  if (var5.getPlaying()) {
                     break;
                  }
               }
            } catch (Throwable var7) {
            }
         }

         this.currentSession = var1;
         if (var2 != null && var2.getTitle() != null && !var2.getTitle().isBlank()) {
            String var12 = var2.getTitle();
            String var13 = var2.getArtist() == null ? "" : var2.getArtist();
            String var14 = var12 + "\u0000" + var13;
            int var6 = !var14.equals(this.activeTrackKey) ? 1 : 0;
            if (var6 != 0) {
               this.duration = 0L;
               this.position = 0L;
               this.activeTrackKey = var14;
            }

            this.title = var12;
            this.artist = var13;
            this.playing = var2.getPlaying();
            this.duration = Math.max(0L, var2.getDuration());
            if (!this.draggingSeek && System.nanoTime() >= this.seekGuardUntil) {
               this.position = Math.max(0L, var2.getPosition());
               this.positionSampleAt = System.nanoTime();
            }

            if (var6 != 0 || !var14.equals(this.lastSessionArtworkKey)) {
               this.pendingCover = var2.getArtworkPng();
               this.coverVersion++;
               this.lastSessionArtworkKey = var14;
            }
         } else {
            this.currentSession = null;
            this.title = "Nothing playing";
            this.artist = "";
            this.playing = false;
            this.duration = this.position = 0L;
            this.positionSampleAt = System.nanoTime();
            this.activeTrackKey = "";
            if (!this.lastSessionArtworkKey.isEmpty()) {
               this.pendingCover = null;
               this.coverVersion++;
               this.lastSessionArtworkKey = "";
            }
         }
      } catch (Throwable var8) {
      }
   }

   private void pollWindows() {
      while (!Thread.currentThread().isInterrupted()) {
         this.pollMediaSessionOnce();

         try {
            Thread.sleep(850L);
         } catch (InterruptedException var5) {
            Thread.currentThread().interrupt();
         }
      }
   }

   private void seekTo(long var1) {
      if (this.duration > 0L) {
         var1 = Math.clamp(var1, 0L, this.duration);
         if (var1 != this.position || System.nanoTime() >= this.seekGuardUntil) {
            this.position = var1;
            this.positionSampleAt = System.nanoTime();
            this.seekGuardUntil = this.positionSampleAt + TimeUnit.SECONDS.toNanos(2L);
            if (WINDOWS) {
               this.pendingWindowsSeek.set(var1);
               this.startWindowsSeekWorker();
            } else {
               long var3 = var1;
               Thread.ofVirtual().start(() -> {
                  try {
                     if (!this.activePlayerName.isBlank()) {
                        playerctl("--player=" + this.activePlayerName, "position", Long.toString(var3));
                     }
                  } catch (Exception var4) {
                  }
               });
            }
         }
      }
   }

   private void seek(double var1) {
      if (this.duration > 0L) {
         float var3 = Math.clamp(((float)var1 - this.lastX - 13.0F * this.lastScale) / (this.lastWidth - 26.0F * this.lastScale), 0.0F, 1.0F);
         this.seekTo((long)((float)this.duration * var3));
      }
   }

   public MediaPlayerHud() {
      this.started = new AtomicBoolean();
      this.title = "Nothing playing";
      this.artist = "";
      this.positionSampleAt = System.nanoTime();
      this.activeTrackKey = "";
      this.activePlayerName = "";
      this.animatedProgress = -1.0F;
      this.progressTrack = "";
      this.pendingWindowsSeek = new AtomicLong(-1L);
      this.windowsSeekWorkerStarted = new AtomicBoolean();
      this.lastTick = System.nanoTime();
      this.lastSessionArtworkKey = "";
      this.dbusPlayer = "";
      this.dbusCoverKey = "";
   }
}
