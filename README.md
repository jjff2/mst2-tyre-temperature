# MST2 Tyre Temperature (Delphi MIB2 Standard)

Shows the temperature of all four tyres on the factory tyre pressure screen of VW Delphi MST2 head units.

This is an **add-on** to [tetesh/mst2-delphi-mod](https://github.com/tetesh/mst2-delphi-mod), not an official release of that project. For the map, CarPlay and other features, see the original project.

## Credits
- [tetesh/mst2-delphi-mod](https://github.com/tetesh/mst2-delphi-mod): installer and map mod (see that project's LICENSE.md for its licence)
- [omono](https://github.com/omono): provided the original tyre temperature files, which this project modifies

## What is in this repository
| File | Purpose |
|---|---|
| `tools/Patcher.java` | Uses ASM to insert hook calls into factory classes |
| `src/vw/ui/tyretemperature/Hook.java` | Bridge code called by the inserted hooks |

**Not included:** factory firmware files, patched factory classes, the tyre temperature jar, and the installer package. This repository alone **cannot yet be built or installed**.
The source here is an earlier version and does not exactly match the package currently running in the car.

## Tested on
- Software MST2_CN_VW_P0890D, HMI H29.319.58, variant 17265 (Asia)
- Requires direct TPMS (a sensor inside each tyre)
- No temperature right after getting in is normal. It appears after driving for a while.

Other software versions have not been tested.

## How it works
- One call inserted into the tyre data callback of the factory `HsmTargetCarService` reads the temperatures
- Calls inserted into the screen lifecycle of the factory `View` draw them on the tyre pressure screen only
- The patched classes must be placed ahead of the factory ones with `-Xbootclasspath/p:`

## Packaging note
The version numbers in `release.json` and `mst2-menu-info.conf` **must be changed together**. If only one is changed, the install reports success but the CarPlay menu disappears.

## Risk
Modifying head unit firmware can leave the unit unable to boot. Make a full backup first and proceed at your own risk. This project is not affiliated with Volkswagen or Delphi.
