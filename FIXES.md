# Исправления после декомпиляции

Vineflower декомпилировал классы клиента без потерь методов, но оставил
типичные для декомпилятора артефакты. Ниже — что именно исправлено.

## 1. Некорректные выражения/операторы

- `com/adl/nativeprotect/NativeLoader.java` — декомпилятор выдал строку
  `"[adl-native] " + var4;` как отдельный оператор (не является statement в Java).
  По байткоду восстановлено `System.err.println("[adl-native] " + var4);`.

## 2. Потерянные generic-типы и raw-типы

- `ru/skycore/module/player/AutoFarmerModule.java` — `Settings.Setting<Consumer<Component>>`
  и `Consumer<Component>` для настройки логгера Baritone.
- `ru/skycore/module/player/AutoToolModule.java`, `ru/skycore/recovered/RecoveredEmClass.java` —
  `Entry<Holder<Enchantment>>` вместо raw `Entry`/`Holder`.
- `ru/skycore/recovered/RecoveredDpClass.java` — `HashMap<BlockPos, Float>`.
- `ru/skycore/recovered/RecoveredRwClass.java` — вынесен
  `Consumer<MsaDeviceCode> deviceCodeCallback`, иначе `JavaAuthManager.Builder.login(...)`
  не выводил тип.
- `ru/skycore/mixin/OptionsMixin_ae.java` — `new OptionInstance<Integer>(...)`.

## 3. Приведения `this` в mixin-классах

Mixin-классы не наследуют целевой класс, поэтому `javac` запрещает `(Target)this`
и `this == target` / `this instanceof Target`. По байткоду возвращены приведения
через `Object`:

- `(Target)(Object)this` в 32 mixin-файлах;
- `(Object)this instanceof ...` и `(Object)this == ...` в соответствующих mixin;
- аналогичные приведения `(ModelPartMixin_t)(Object)modelPart` в
  `TargetHudHud`, `RecoveredPbClass`, `RecoveredOxClass`, `RecoveredQgClass`
  (класс `ModelPart` в 26.2 `final`, напрямую привести его к интерфейсу нельзя).

## 4. Внутренний класс `PlayerSkinRenderCache.RenderInfo`

`RenderInfo` — нестатический внутренний класс Minecraft. `new RenderInfo(outer, ...)`
в Java недопустим; исправлено на `outer.new RenderInfo(...)`:

- `ru/skycore/render/PlayerHeadSkinCache.java` (4 места);
- `ru/skycore/mixin/PlayerSkinRenderCacheMixin_fd.java`;
- `ru/skycore/recovered/RecoveredNtClass.java`.

## 5. Прочее

- `ru/skycore/input/KeyInput.java` — удалены недостижимые `break` /
  `break label217` после `yield` в switch-выражениях (14 мест).
- `ru/skycore/recovered/RecoveredKiClass.java` — в локальных анонимных классах
  восстановлены ссылки на захваченные переменные (`var0` — модель,
  `var1`/`var2` — спрайты).
- `ru/skycore/recovered/RecoveredRpClass.java` — `JNI.callPPPI(var0, (long)var2, ...)`,
  иначе вызов неоднозначен.
- `fabric.mod.json` — удалён статический список `jars`: Loom теперь сам добавляет
  nested-jar'ы в `META-INF/jars` и в `jars`.

## Замена сторонних библиотек

Декомпилированные копии `net/raphimc`, `net/lenni0451`, `eu/donyka`, `dev/redstones`
не включались в проект: в оригинальном jar они были зашиты и обфусцированы
(control-flow flattening + string encryption через `invokedynamic`, часть методов
не декомпилировалась). Вместо них используются оригинальные артефакты из
Maven/JitPack/локального `repo/`.
