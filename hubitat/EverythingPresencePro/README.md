# Everything Presence Pro (ESPHome) for Hubitat

Connects an [Everything Presence Pro](https://github.com/EverythingSmartHome/everything-presence-pro)
directly to Hubitat using the ESPHome native API. Home Assistant is not required.

Version 1.1 (beta)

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
**Everything Presence Pro**.

If it doesn't appear in the search, choose **Install**, then **From a URL**, and
enter:

```
https://raw.githubusercontent.com/mluckolson/public/main/hubitat/EverythingPresencePro/packageManifest.json
```

**By hand:** first install the
[ESPHome API library bundle](https://raw.githubusercontent.com/bradsjm/hubitat-public/main/ESPHome/ESPHome-API-Library-Bundle.zip)
(in Hubitat's **Bundles** page), then add
[the driver](ESPHome-EverythingPresencePro.groovy) in **Drivers Code**.

## Set up a device

1. In Hubitat, add a new virtual device and set its type to
   **ESPHome Everything Presence Pro**.
2. Under **Preferences**, enter the **Device IP Address** and save.
3. Check that **networkStatus** changes to **online**.

Add one Hubitat device for each Everything Presence Pro. Don't add two devices
for the same one on the same hub: the library identifies each device by its
hardware address.

**Changing an existing device to this driver:** after saving the new type, click
**Initialize**. If no readings appear, click **Refresh**.

## What you get

| Attribute | Meaning |
|---|---|
| `motion` | Overall occupancy (the device's combined result) |
| `pir`, `mmwave`, `staticPresence`, `trackingPresence` | Individual detection types |
| `zone1`–`zone4`, `entry1`, `entry2` | Zone and entry presence (zones are set up on the device itself) |
| `zone1Targets`–`zone4Targets` | Number of targets in each zone |
| `temperature`, `humidity`, `illuminance` | Environmental readings |
| `carbonDioxide` | CO2 firmware only |
| `switch` | The device's relay output |
| `networkStatus` | `connecting`, `online` or `offline` |

## Settings

- **Occupancy Timeout** and **PIR Motion Timeout** are sent to the device when
  you save. Leave a box blank to keep the device's value; the driver then fills
  it in with that value.
- Changing a timeout changes it **on the device**, so it also applies to anything
  else that uses the device.

## Commands

- `refresh` – reconnect to the device's information and rebuild the list of its features
- `restart` – restart the device
- `listEntities` – write the names of all the device's features to the log
- `setNumber`, `setSwitch`, `setSelect` – change any other setting, using the
  exact name shown by `listEntities`
- `on` / `off` – control the relay output

## What has been tested

Tested by the author on two Everything Presence Pro units with firmware 1.3.0
(ESPHome 2026.11.1), connected to Hubitat and Home Assistant at the same time:

- connecting, and motion and presence reporting
- changing the Occupancy Timeout
- changing an existing device to this driver, then clicking **Initialize**

Installing with HPM's **From a URL** option was tested on a development hub, both
with the ESPHome library already present and without it. No sensor was connected
to that hub.

Zone reporting was checked with an earlier build. **Not tested:** CO2 readings,
the relay, `restart`, `setNumber`/`setSwitch`/`setSelect` as typed commands, the
PIR Motion Timeout with a new value, and installing by hand using the steps above.

## Known issues

- The log occasionally shows an ESPHome message-decoding error. In one case the
  timeout settings were then sent a second time, with the same values.
- The log may show `received unhandled message type` warnings. Motion reporting
  worked while they appeared.

## Uninstalling

**If you use other ESPHome drivers, take care.** The ESPHome library is shared.
HPM tries to remove a package's bundles when you uninstall it, which may include
this library. If another driver stops working afterward, reinstall the library:
in HPM, install **ESPHome Native API Library**, or add the bundle linked above.

## Credits and license

Built on Jonathan Bradshaw's ESPHome library; the driver's structure is derived
from Bradshaw's
[Everything Presence One driver](https://github.com/bradsjm/hubitat-public/blob/main/ESPHome/ESPHome-EverythingPresenceOne.groovy).
Thank you to Jonathan Bradshaw, and to the contributors who have kept the library
updated. MIT License — see
[LICENSE](../../LICENSE). This is a community driver, not affiliated with
Everything Smart Technology or Hubitat.
