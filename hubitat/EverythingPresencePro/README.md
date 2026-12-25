# Everything Presence Pro (ESPHome) for Hubitat

Connects an [Everything Presence Pro](https://github.com/EverythingSmartHome/everything-presence-pro)
directly to Hubitat using the ESPHome native API. Home Assistant is not required.

Version 0.9.2 (beta)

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
- This driver uses `espHomeApiEverythingPresence`, a modified copy of Jonathan Bradshaw's
  ESPHome API library. Hubitat Package Manager (HPM) installs it with this
  package. It has only been tested with the Everything Presence drivers here.
  It installs alongside Bradshaw's library and does not replace it.

## Install

**With HPM (recommended):** choose **Install**, then search by keyword for
**Everything Presence Pro**.

If it doesn't appear in the search, choose **Install**, then **From a URL**, and
enter:

```
https://raw.githubusercontent.com/mluckolson/public/main/hubitat/EverythingPresencePro/packageManifest.json
```

**By hand:** first install the
[library bundle](https://raw.githubusercontent.com/mluckolson/public/main/hubitat/EverythingPresenceLibrary/espHomeApiEverythingPresence-bundle.zip)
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

### 0.9.2

Tested on one Hubitat C-8 running eleven sensors (three Lite, three Pro, five
One). All were switched to the new drivers and kept reporting.

- Processing time per message was roughly 110-360 ms before and 2-14 ms after.
- All sensors together used about 1.9 seconds of processing per second before
  (average since the hub restarted) and about 0.05 after (a 30-second sample).

Importing the library bundle from its URL worked on that hub, which already had
the library.

Updating in place with HPM completed on a development hub with no sensors (Lite
and One) and on the C-8 above (all three).

**Not tested with 0.9.2:** a fresh HPM install,
changing the timeout settings, and long-term load.

### Earlier testing (0.9.1, previously numbered 1.1)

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

- After updating from an earlier version, click **Initialize**.
- If the hub has blocked a device with `generates excessive hub load`, restart the
  hub, then click **Initialize**.
- The log may show `received unhandled message type` warnings.

## Uninstalling

The Lite, One and Pro packages share the `espHomeApiEverythingPresence` library. HPM
tries to remove a package's bundles when you uninstall it, so if you keep one of
the other packages, check the library is still there. If not, add the
[library bundle](https://raw.githubusercontent.com/mluckolson/public/main/hubitat/EverythingPresenceLibrary/espHomeApiEverythingPresence-bundle.zip) again.

## Version history

- **0.9.2** - much lower hub load.
- **0.9.1** - first public release, previously numbered 1.1
  ([driver as released](https://github.com/mluckolson/public/blob/c31fc00bb946afb68d64625dd8b4fbe5bfa9e73f/hubitat/EverythingPresencePro/ESPHome-EverythingPresencePro.groovy)).

## Credits and license

The library is a modified copy of Jonathan Bradshaw's ESPHome library; the driver's structure is derived
from Bradshaw's
[Everything Presence One driver](https://github.com/bradsjm/hubitat-public/blob/main/ESPHome/ESPHome-EverythingPresenceOne.groovy).
Thank you to Jonathan Bradshaw, and to the contributors who have kept the library
updated. MIT License — see
[LICENSE](../../LICENSE). This is a community driver, not affiliated with
Everything Smart Technology or Hubitat.
