# SoundVisualizer standalone adapter for 26.2

Input: sound_visualizer-1.0.2-fabric-26.1.jar, DGNeoS, MIT according to embedded metadata.

Implemented: native SoundEventListener, directional icon badges around the crosshair, custom HUD subtitles using localized vanilla subtitle labels, distance and vertical hints, theme colors, fade-in/out, category filters, own-sound suppression, configurable radius/size/lifetime/range/row count. Repeated nearby sound events merge, the queue is bounded to 64 entries. Listener removal and world-change cleanup are wired to module lifecycle.

Retained assets: all seven original dsi_icons PNGs under the original namespace. Original Java binaries, entrypoint, RenderType/ItemInHandRenderer mixins and Minecraft shader overrides are not used. No separate Sound Visualizer installation or JAR dependency is required.

This is a native adapter, not a complete one-to-one port. Original per-sound configuration editor, favorites, texture editor, world-space subtitles, locked rotations, and the original full configuration interpreter are not implemented. Directional badges are screen-space and use player yaw; world-space text/shader behavior is replaced by Skycore HUD rendering.

Validation: static source/API inspection only; no compilation, Gradle, or Minecraft launch.
