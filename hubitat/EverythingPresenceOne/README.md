# Everything Presence One (ESPHome) for Hubitat

Connects an [Everything Presence One](https://github.com/EverythingSmartHome/everything-presence-one)
directly to Hubitat using the ESPHome native API. Home Assistant is not required.

Version 1.0 (beta)

**This is a beta.** Some features haven't been tested, so see
[What has been tested](#what-has-been-tested) and try it before relying on it for
anything important.

## Before you install

- **ESPHome API encryption must be off.** The library this driver uses does not
  support it. If your device's ESPHome `api:` section has an `encryption:` key,
  you need to remove it and re-flash the device. Without encryption, the
  connection between the device and your hub is not encrypted, so consider
  whether that is acceptable on your network.
- You need the device's IP address. Give the device a fixed address (a DHCP
  reservation in your router) so it doesn't change.
- This driver depends on the ESPHome API library by Jonathan Bradshaw. Hubitat
  Package Manager (HPM) installs it with this package.
  [The author's repository](https://github.com/bradsjm/hubitat-public) is marked
  as legacy and no longer actively maintained, but the author says contributions
  are still reviewed and accepted, and the library was updated as recently as
  August 2026.
- **Already have the library?** You don't need to remove it. HPM installs the
  library bundle again, from the author's current download, which should replace
  your copy. If you have edited your copy, back it up first. Other drivers that
  use the library will then use the installed version.

## Install

**With HPM (recommended):** choose **Install**, then search by keyword for
**Everything Presence One**.

If it doesn't appear in the search, choose **Install**, then **From a URL**, and
enter:

```
https://raw.githubusercontent.com/mluckolson/public/main/hubitat/EverythingPresenceOne/packageManifest.json
```

**By hand:** first install the
[ESPHome API library bundle](https://raw.githubusercontent.com/bradsjm/hubitat-public/main/ESPHome/ESPHome-API-Library-Bundle.zip)
(in Hubitat's **Bundles** page), then add
[the driver](ESPHome-EverythingPresenceOne.groovy) in **Drivers Code**.

## Set up a device

1. In Hubitat, add a new virtual device and set its type to
   **ESPHome Everything Presence One**.
2. Under **Preferences**, enter the **Device IP Address** and save.
3. Check that **networkStatus** changes to **online**.

Add one Hubitat device for each Everything Presence One. Don't add two devices
for the same one on the same hub: the library identifies each device by its
hardware address.

**Changing an existing device to this driver:** after saving the new type, click
**Initialize**. If no readings appear, click **Refresh**.

## What you get

| Attribute | Meaning |
|---|---|
| `motion` | Overall occupancy (the device's combined result) |
| `pir`, `mmwave` | Individual detection types |
| `temperature`, `humidity`, `illuminance` | Environmental readings |
| `carbonDioxide` | Only with the CO2 module fitted |
| `networkStatus` | `connecting`, `online` or `offline` |

## Settings

- **Occupancy Off Latency** (1-600 s) and **PIR Off Latency** (1-120 s) are sent to
  the device when you save. Leave a box blank to keep the device's value; the
  driver then fills it in with that value.
- Changing a latency changes it **on the device**, so it also applies to anything
  else that uses the device.

## Commands

- `refresh` – reconnect to the device's information and rebuild the list of its features
- `restart` – restart the device
- `listEntities` – write the names of all the device's features to the log
- `setNumber`, `setSwitch`, `setSelect` – change any other setting, using the
  exact name shown by `listEntities`

## What has been tested

Tested by the author on an Everything Presence One connected to Hubitat, where it works. The firmware version and sensor variant tested are not recorded here, so treat other variants, CO2 readings and the manual setting commands as untested.

## Known issues

- The log may show ESPHome message-decoding errors or `received unhandled message
  type` warnings. These were also seen with the Everything Presence Pro driver and
  did not stop motion reporting there.

## Uninstalling

**If you use other ESPHome drivers, take care.** The ESPHome library is shared.
HPM tries to remove a package's bundles when you uninstall it, which may include
this library. If another driver stops working afterward, reinstall the library:
in HPM, install **ESPHome Native API Library**, or add the bundle linked above.

## Credits and license

Built on Jonathan Bradshaw's ESPHome library; the driver's structure is derived
from Bradshaw's
[Everything Presence One driver](https://github.com/bradsjm/hubitat-public/blob/main/ESPHome/ESPHome-EverythingPresenceOne.groovy), which also supports the One.
Thank you to Jonathan Bradshaw, and to the contributors who have kept the library
updated. MIT License — see
[LICENSE](../../LICENSE). This is a community driver, not affiliated with
Everything Smart Technology or Hubitat.
