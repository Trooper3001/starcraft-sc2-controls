# StarCraft: Remastered with SC2 controls

A changed copy of [SC4J](https://github.com/fogofwarlabs/sc4j-scr), the open-source engine for StarCraft: Remastered. It adds the controls of StarCraft II, with keys modelled on TheCore Lite. It is made for single player: the changed rules do not match the original game, so do not use it for online or LAN games with other players.

You need your own installation of StarCraft: Remastered. This repository contains no game files, and the installer does not change your installation.

## Install (Linux)

You need JDK 25 and a StarCraft: Remastered folder, for example from Lutris.

```bash
git clone https://github.com/Trooper3001/starcraft-sc2-controls.git
cd starcraft-sc2-controls
sc2/install.sh
```

The installer looks in the usual Lutris, Wine, Bottles and Steam folders. Otherwise name the folder with `--data "/path/to/StarCraft"`. `--to <folder>` changes the install folder (`~/Games/starcraft-sc2`). Start the game with `start.sh` or `StarCraft-SC2.desktop` in the install folder.

If you own StarCraft: Cartooned, add `--cartooned`. `SKIN=default ./start.sh` shows the normal graphics once, and `NATIVE=1 ./start.sh` plays with the original controls.

Windows and macOS have no installer here and are not tested.

## What is different

- Workers mine by themselves: rally a town hall to minerals or gas. New workers without a rally point mine too.
- Several production buildings can be selected; each press trains one unit in the building with the shortest queue.
- Up to 60 units per selection and control group instead of 12.
- Smart casting: one press, one caster.
- With several workers selected, only the nearest one builds.
- A bar above the console shows the control groups with key, icon and unit count.
- Command buttons show their key.
- StarCraft: Cartooned also covers terrain, menus, videos and briefing rooms.

## Keys

Letters follow the keyboard layout, so Y and Z are right on a German keyboard.

| Control groups | Keys |
|---|---|
| Groups | `1` `2` `3` `Q` `W` `A` `S` `Y` `X` `CapsLock` |
| Select | the key |
| Add selection, taking the units out of other groups | `Ctrl` + key |
| Replace group, taking the units out of other groups | `Ctrl+Shift` + key |
| Add / replace, keeping other groups | `Ctrl+Alt` / `Shift+Alt` + key |

| Cameras and selection | Keys |
|---|---|
| Save / jump to camera | `Alt` / `Shift` + `1` `2` `3` `W` `A` `S` `Y` `X` |
| Next idle worker / all idle workers | `F1` / `Ctrl+F1` |
| Whole army | `Ctrl+Tab` |
| Next unit type in the selection | `Tab` |
| Next base | `B` |

| Command | Key | Command | Key |
|---|---|---|---|
| Attack | `D` | Gather | `Z` |
| Move | `H` | Return cargo | `F` |
| Stop | `V` | Repair | `R` |
| Hold | `G` | Rally | `0` |
| Patrol | `T` | Lift off / land | `5` / `4` |

Basic buildings are under `Space`, advanced ones under `E`. `Space` on a hatchery selects its larvae. All other keys are on the buttons.

## Known limits

- The selection panel shows the first 12 units of a larger selection.
- A saved game keeps at most 12 units of the selection and of each control group.
- Campaign episodes unlock in order, as in the original game.

## Licence

[Apache License 2.0](../LICENSE), like SC4J. The changes to SC4J are in the commits after version 0.3.0. StarCraft is a trademark of Blizzard Entertainment, Inc. This project is not affiliated with or endorsed by Blizzard Entertainment or the makers of SC4J and TheCore.
