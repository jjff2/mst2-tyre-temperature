# MST2 Tyre Temperature (Delphi MIB2 Standard)

Shows the temperature of all four tyres on the factory tyre pressure screen of a VW Delphi MST2 head unit.

This is an **add-on** for [tetesh/mst2-delphi-mod](https://github.com/tetesh/mst2-delphi-mod), not an official part of that project. For the map and CarPlay features, see the original project.

## Credits
- [tetesh/mst2-delphi-mod](https://github.com/tetesh/mst2-delphi-mod): installer and map mod (see its LICENSE.md for licensing)
- [omono](https://github.com/omono): provided the original tyre temperature files, which this project is modified from

## What is included
| File | Purpose |
|---|---|
| `tools/Patcher.java` | Uses ASM to insert calls into factory classes |
| `src/vw/ui/tyretemperature/Hook.java` | Bridge code called from the inserted points |

**Not included:** factory firmware files, patched factory classes, the tyre temperature jar, and the installer package. This repository alone **cannot be installed or compiled**.
The source here is an earlier version and does not exactly match the package currently running in the car.

## Tested on
- Software MST2_CN_VW_P0890D, HMI H29.319.58, variant 17265 (Asia)
- Requires direct TPMS (sensors inside the tyres)
- No temperature right after getting in the car is normal; the values appear after driving for a while

Other software versions have not been tested.

## How it works
- A call inserted into the factory `HsmTargetCarService` tyre data callback reads the tyre temperatures
- Calls inserted into the factory `View` screen lifecycle draw the temperatures on the tyre pressure screen only
- The patched classes must be placed ahead of the factory ones with `-Xbootclasspath/p:`

## Packaging note
The version numbers in `release.json` and `mst2-menu-info.conf` **must be changed together**. If only one is changed, the install reports success but the CarPlay menu disappears.

## Risk
Modifying head unit firmware can stop the unit from booting. Make a full backup first and proceed at your own risk. This project is not affiliated with Volkswagen or Delphi.
