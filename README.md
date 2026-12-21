# Skycore — восстановленные исходники

Исходники клиента Skycore для Minecraft **26.2** (Fabric), восстановленные из `SKYCORE.jar`
(файл `skycore.zip` из «Загрузок»).

Проект собирается и запускается как обычный Fabric-мод.

## Требования

- **JDK 25** (в системе: `/usr/lib/jvm/java-25-openjdk`)
- Minecraft 26.2 устанавливать вручную не нужно — Loom скачает его сам
- Доступ в интернет при первой сборке (зависимости и ассеты)

## Запуск

```bash
cd /home/biwer/Documents/Skycore-Source
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk
./gradlew runClient
```

## Сборка мода

```bash
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk
./gradlew build
```

Готовый мод появится в `build/libs/skycore-1.0-SNAPSHOT.jar`
(все вложенные библиотеки и моды, включая Fabric API, уже упакованы внутрь).

## Структура

```
src/main/java/ru/skycore/...   — восстановленный код клиента (декомпиляция)
src/main/java/com/adl/...      — NativeProtect-обвязка из исходного jar
src/main/resources/            — ассеты, mixins, fabric.mod.json
repo/                          — локальные jar/POM для CreativeCore, ItemPhysic, Baritone, MediaPlayerInfo
```

## Что было сделано

1. `skycore.zip` распакован, `SKYCORE.jar` извлечён.
2. Все 1369 классов декомпилированы Vineflower 1.12.0 (полный дамп лежит в
   `/home/biwer/Documents/skycore/decompiled`).
3. Собран Gradle-проект под Fabric Loom 1.17.12:
   - Minecraft 26.2, Fabric Loader 0.19.3, Fabric API 0.161.0+26.2, Java 25;
   - Minecraft 26.2 поставляется без обфускации, поэтому маппинги не используются
     и подключён плагин `net.fabricmc.fabric-loom` (не `-remap`).
4. Сторонние библиотеки, которые в оригинальном jar были зашиты и обфусцированы,
   **заменены на оригинальные артефакты**, а не декомпилированы:
   - `net.raphimc:MinecraftAuth:5.0.0` (+ `net.lenni0451.commons:httpclient/gson:1.9.0`)
   - `com.github.donyka:discord-rpc:1.0.0`
   - `dev.redstones.mediaplayerinfo:MediaPlayerInfo:0.1.0`
   - `com.github.weisj:jsvg:2.1.0`
   - `junixsocket`, `kotlin-stdlib`, `kotlinx-serialization-core`, `netty-*`
5. Исправлены однотипные ошибки декомпиляции (подробнее — `FIXES.md`).

## Важно

- **Нативная защита `nativo4ka`** в jar отсутствует. `NativeLoader.ensureNativeClassInitialized`
  пустой, а помеченные `@Native` методы содержат обычные Java-тела — защитный слой
  фактически отключён, исходники работают без нативной библиотеки.
- Классы `com.adl.nativeprotect` оставлены в исходниках как есть (декомпилированы).
- Сторонние библиотеки в `src` не включены намеренно: их обфусцированные версии
  декомпилировались с ошибками, а оригинальные артефакты дают корректный код.
- Функциональность сохранена как в оригинальном jar.
