# Victus Client mod (Fabric 1.21.1 → 1.21.11)

* **Right Shift** in game → Victus menu (sidebar tabs, animated switches, info panel, profiles, settings)
* Victus title screen (animated background + logo)
* Minimap, FPS Boost, Entity Culling, Particle Limiter, Inventory Overhaul, Friends system
* Dozens of HUD / PvP / utility modules
* Multi-version builds (see `versions/`)

## Highlights in this build

### Minimap
Live circular/square minimap with rotation, zoom, and coordinates.

### Performance
- **FPS Boost** — one-toggle profile (particles, clouds, shadows, view-distance cap)
- **Entity Culling** — distance limits per entity type
- **Particle Limiter** — hard cap on particle count

### Inventory Overhaul
Smoother inventory open with animation and optional dimmed background while keeping more world context. (Full free-look 3D floating inventory requires deeper engine work.)

### Friends
Local friends list, join notifications, helpers for LAN play.  
**Note:** Online-mode servers still require valid Microsoft accounts. Victus does not and cannot bypass authentication.

### UI
Refreshed dark Unbox-inspired theme (violet accent, elevated cards, cleaner hierarchy).

## Build
Push to GitHub, tag `vX.Y.Z`; Actions builds one jar per Minecraft range (see `versions/`).

Or locally:
```bash
./gradlew build -Ptarget=1.21.11
```


## What's new in this build

**New menu design (animated)** - title screen, Select World, Multiplayer and Options follow the new purple design,
and every other vanilla menu (pause menu, world creation, video/controls/language settings, resource packs, etc.)
gets the same look: animated night-valley backdrop, glowing buttons, Victus header. Toggle in the Victus menu:
*Custom Menus* (all menus), *Title Screen*, *Animations*.

**All former "coming soon" modules are now active** (Visual: Motion Blur, Color Saturation, Custom Fog, Glint,
Hitbox, ViewModel, Block Overlay, Item Physic, Loot Beams, Nametags, Custom Crosshair, Perspective, Snaplook;
Movement/World: Elytras, Time Changer, TNT Timer, Waypoints; Utility: Custom Chat, Discord, Nick Hider,
Scoreboard, Shulker Tooltips, Tablist, Voice).

New keybinds (Controls menu): Perspective (hold, default Left Alt), Snaplook (hold, default G), Waypoint add (default B).
Discord Rich Presence needs your own Discord application id in `config/victusclient-discord.json`.


## Start-up screen and account switcher

- **Start-up screen:** replaces the red Mojang loading screen with an animated Victus one (logo scale-in, orbiting light
  ring, pixel wordmark, glowing progress bar). When loading finishes, the logo glides into its title-screen position.
  Turn off with *Custom Title Screen*.
- **Account switcher:** click your name chip (top-right of the title screen). Pick the launcher account you started the
  game with, or add offline accounts (just a name). Offline accounts work in singleplayer and on offline-mode servers;
  premium servers need the launcher account. No passwords or tokens are stored (`config/victusclient-accounts.json`
  only holds names).
- Modded menus (Sodium, Iris, config screens...) now get the Victus backdrop/tint and skinned buttons too.


## Real renderer effects (Minecraft 1.21.1 only)

On 1.21.1 these modules use real rendering hooks (other versions keep the lightweight versions):

- **Motion Blur** - frame-blending post-processing shader (same look at any FPS).
- **Color Saturation** - post-processing shader, 0% (black & white) to 250% (very vivid).
- **Custom Fog** - real terrain fog distance, fog start and fog color.
- **ViewModel** - move / scale / rotate the item in each hand.
- **Block Overlay** - colored outline + translucent fill on the targeted block (rainbow option).
- **Item Physic** - dropped items stop bobbing and lie flat on the ground.
- **Loot Beams** - colored light beam (by rarity) above dropped items.

Code lives in `src/compat/tex_old` (version-specific) and `src/main/java/com/victusclient/fx/FxState.java` (shared settings).
Shader programs: `src/compat/tex_old/resources/assets/minecraft/shaders/program/victus_*`.
If a shader cannot start (some shader packs / drivers), the module prints a chat message and turns the effect off instead of crashing.


## Build target: Minecraft 1.21.1 only

The project now builds only for **1.21.1** (`versions/1.21.1.properties`; the GitHub workflow builds whatever is in `versions/`).
The other targets were moved to `versions_disabled/` - move a file back into `versions/` to build that version again
(it will use the lightweight versions of the effects; the real renderer effects are 1.21.1 only).


## New look + Freecam

- **Theme:** calm glass UI - ink background with drifting aurora light (indigo / violet / a touch of teal), soft bokeh and star dust,
  frosted-glass buttons with hairline borders that light up in violet on hover, a light that follows your mouse on the title screen.
  Same look on every menu, the Victus menu, the account switcher and the start-up screen.
- **Freecam (1.21.1 build):** module "Freecam", toggle with **F6** (rebindable in Controls). Fly a detached camera with WASD / Space / Shift
  (Ctrl = faster). Your character stays put: mouse look and movement go to the camera, attack/use are blocked, so the game sends what it
  would send for a player standing still. Check your server's rules - some ban freecam.
