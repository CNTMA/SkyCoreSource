package ru.skycore.ui.recovered;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import ru.skycore.recovered.RecoveredXaClass;

public final class RecoveredWdClass extends Screen {
   private String feedback = "";
   private final Screen parent;
   private boolean testing;
   private EditBox address;
   private EditBox username;
   private String proxyType;
   private boolean enabled;
   private EditBox password;

   private RecoveredXaClass.Profile profile(boolean var1) {
      String var2 = this.address.getValue().trim();
      if (var2.isEmpty()) {
         if (var1) {
            throw new IllegalArgumentException("Укажи IP:PORT");
         } else {
            return new RecoveredXaClass.Profile(false, this.proxyType, "", 1080, this.username.getValue(), this.password.getValue());
         }
      } else {
         RecoveredXaClass.Address var3 = RecoveredXaClass.validate(var2);
         return new RecoveredXaClass.Profile(var1, this.proxyType, var3.host(), var3.port(), this.username.getValue(), this.password.getValue());
      }
   }

   public RecoveredWdClass(Screen var1) {
      super(Component.literal("Proxy"));
      this.parent = var1;
      RecoveredXaClass.Profile var2 = RecoveredXaClass.current();
      this.enabled = var2.enabled();
      this.proxyType = var2.type();
   }

   public void init() {
      RecoveredXaClass.Profile var1 = RecoveredXaClass.current();
      int var2 = this.width / 2 - 110;
      int var3 = Math.max(18, this.height / 2 - 105);
      this.address = new EditBox(this.font, var2, var3 + 52, 220, 20, Component.literal("IP:PORT"));
      this.address.setMaxLength(260);
      this.address.setHint(Component.literal("IP:PORT"));
      this.address.setValue(var1.address());
      this.addRenderableWidget(this.address);
      this.username = new EditBox(this.font, var2, var3 + 84, 220, 20, Component.literal("Логин"));
      this.username.setHint(Component.literal("Логин (необязательно)"));
      this.username.setMaxLength(100);
      this.username.setValue(var1.username());
      this.addRenderableWidget(this.username);
      this.password = new EditBox(this.font, var2, var3 + 116, 220, 20, Component.literal("Пароль"));
      this.password.setHint(Component.literal("Пароль (необязательно)"));
      this.password.setMaxLength(150);
      this.password.setValue(var1.password());
      this.password.addFormatter((var0, var1x) -> FormattedCharSequence.forward("•".repeat(var0.length()), Style.EMPTY));
      this.addRenderableWidget(this.password);
      this.addRenderableWidget(Button.builder(Component.literal("Тип: " + this.proxyType), var1x -> {
         this.proxyType = "SOCKS4".equals(this.proxyType) ? "SOCKS5" : "SOCKS4";
         var1x.setMessage(Component.literal("Тип: " + this.proxyType));
      }).bounds(var2, var3 + 19, 108, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal(this.enabled ? "Прокси: ВКЛ" : "Прокси: ВЫКЛ"), var1x -> {
         this.enabled = !this.enabled;
         var1x.setMessage(Component.literal(this.enabled ? "Прокси: ВКЛ" : "Прокси: ВЫКЛ"));
      }).bounds(var2 + 112, var3 + 19, 108, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Применить"), var1x -> this.saveAndReturn()).bounds(var2, var3 + 157, 72, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Проверить"), var1x -> this.testProxy()).bounds(var2 + 74, var3 + 157, 72, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Назад"), var1x -> this.onClose()).bounds(var2 + 148, var3 + 157, 72, 20).build());
      this.setInitialFocus(this.address);
   }

   private void testProxy() {
      if (!this.testing) {
         final RecoveredXaClass.Profile var1;
         try {
            var1 = this.profile(true);
         } catch (IllegalArgumentException var8) {
            this.feedback = var8.getMessage();
            return;
         }

         this.testing = true;
         this.feedback = "Проверка соединения...";

         class Anonymous1 extends ChannelInitializer<SocketChannel> {
            public Anonymous1() {
            }

            public void initChannel(SocketChannel var1x) {
               var1x.pipeline().addFirst("skycore-proxy-test", RecoveredXaClass.newHandler(var1));
            }
         }

         NioEventLoopGroup var2 = new NioEventLoopGroup(1, var0 -> {
            Thread var1x = new Thread(var0, "skycore-proxy-check");
            var1x.setDaemon(true);
            return var1x;
         });

         try {
            ((Bootstrap)((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(var2)).channel(NioSocketChannel.class))
                     .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 6000))
                  .handler(new Anonymous1()))
               .connect("example.com", 80)
               .addListener((ChannelFutureListener)var2xx -> {
                  boolean var3 = var2xx.isSuccess();
                  var2xx.channel().close();
                  var2.shutdownGracefully(0L, 1L, TimeUnit.SECONDS);
                  this.minecraft.execute(() -> {
                     this.testing = false;
                     this.feedback = var3 ? "Прокси работает" : diagnostic(var2xx.cause());
                  });
               });
         } catch (RuntimeException var7) {
            var2.shutdownGracefully(0L, 1L, TimeUnit.SECONDS);
            this.testing = false;
            this.feedback = "Ошибка проверки прокси";
         }
      }
   }

   private static String diagnostic(Throwable var0) {
      Throwable var1 = var0;

      while (var1 != null) {
         String var2 = var1.getClass().getSimpleName();
         if (!var2.equals("UnresolvedAddressException") && !var2.equals("UnknownHostException")) {
            if (!var2.equals("ConnectTimeoutException") && !var2.equals("TimeoutException")) {
               if (var2.equals("ConnectException")) {
                  return "Прокси не принимает подключение";
               }

               if (var2.equals("ProxyConnectException")) {
                  String var3 = String.valueOf(var1.getMessage()).toLowerCase(Locale.ROOT);
                  if (!var3.contains("auth") && !var3.contains("password") && !var3.contains("407")) {
                     if (var3.contains("timeout")) {
                        return "Тайм-аут SOCKS";
                     }

                     return "SOCKS не установил соединение";
                  }

                  return "Ошибка авторизации SOCKS";
               }

               var1 = var1.getCause();
               continue;
            }

            return "Тайм-аут соединения с прокси";
         }

         return "Адрес прокси не найден (DNS)";
      }

      return "Прокси не прошёл проверку";
   }

   public void onClose() {
      this.minecraft.setScreenAndShow(this.parent);
   }

   private void saveAndReturn() {
      try {
         RecoveredXaClass.apply(this.profile(this.enabled));
         this.minecraft.setScreenAndShow(this.parent);
      } catch (IllegalArgumentException | IOException var5) {
         this.feedback = var5.getMessage() == null ? "Ошибка сохранения" : var5.getMessage();
      }
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      int var5 = Math.max(18, this.height / 2 - 105);
      var1.centeredText(this.font, "Настройки прокси", this.width / 2, var5 - 1, -1);
      var1.text(this.font, "IP:PORT", this.width / 2 - 110, var5 + 43, -4737097);
      var1.text(this.font, "Логин", this.width / 2 - 110, var5 + 75, -4737097);
      var1.text(this.font, "Пароль", this.width / 2 - 110, var5 + 107, -4737097);
      if (!this.feedback.isEmpty()) {
         var1.centeredText(this.font, this.feedback, this.width / 2, var5 + 188, -1);
      }

      super.extractRenderState(var1, var2, var3, var4);
   }
}
