# Gryphou's Morphe Patches

Morphe patch bundle for Crunchyroll, De'Longhi Comfort, Grindr, PETKIT, and Smart Life.

## About

This repository contains Morphe patches that:

- Enable Android Picture-in-Picture for Crunchyroll (`com.crunchyroll.crunchyroid`).
- Hide the `GetReceivedShares-003` incident popup, remove the login location requirement, and suppress notification permission and app review prompts in De'Longhi Comfort (`com.ddsx_ayla_android`).
- Hide banner, native, and full-screen ads in Grindr (`com.grindrapp.android`, version `26.26.0`).
- Remove the Explore (Explorer) section from the home page in PETKIT (`com.petkit.oversea`, version `13.10.1`).
- Seven independent Smart Life UI patches (`com.tuya.smartlife`, version `7.12.0`), with native **Settings → Morphe** toggles. Only selected patches appear in Settings, all defaulting to on. See [implementation and validation notes](docs/smartlife.md).

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.4.0-dev.3](https://github.com/NekoGryphou/gryphous-morphe-patches/releases/tag/v1.4.0-dev.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;15 patches total
<details open>
<summary>📦 Grindr&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 26.26.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass Play Store requirement](#bypass-play-store-requirement) | Lets the patched app run when it was not installed from the Play Store, by neutralizing PairIP's signature and license checks. |  |
| [Hide ads](#hide-ads) | Hides banner, native, and full-screen ads in Grindr. |  |

</details>

<details open>
<summary>📦 De'Longhi Comfort&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 5.1.5 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable login location requirement](#disable-login-location-requirement) | Allows login and registration without granting location permission. |  |
| [Disable notification permission prompt](#disable-notification-permission-prompt) | Prevents De'Longhi Comfort from asking to enable notifications. |  |
| [Disable review request dialog](#disable-review-request-dialog) | Prevents De'Longhi Comfort from asking to rate the app. |  |
| [Hide shared-devices incident popup](#hide-shared-devices-incident-popup) | Prevents the GetReceivedShares-003 incident popup from appearing. |  |

</details>

<details open>
<summary>📦 Crunchyroll&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.125.0 | 3.112.2 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Enable Picture-in-Picture](#enable-picture-in-picture) | Enables automatic Android Picture-in-Picture when leaving Crunchyroll playback. |  |

</details>

<details open>
<summary>📦 Smart Life&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

**🎯 Supported versions:**

| 7.12.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide AI Input Bar](#hide-ai-input-bar) | Adds a setting to hide the shared AI input bar and its floating/Home containers throughout the app. |  |
| [Hide Centre d’avantages](#hide-centre-d-avantages) | Adds an independent setting to hide the Centre d’avantages (Rewards Hub) Profile entry. |  |
| [Hide Explorer Tab](#hide-explorer-tab) | Adds a setting to remove Explorer from navigation, with safe selection and fragment restoration. |  |
| [Hide Home Plus](#hide-home-plus) | Adds a setting to hide the Home header Plus badge while keeping the separate add (+) button. |  |
| [Hide Home Recommendations](#hide-home-recommendations) | Adds a setting to remove the Home Recommended card group, including its header and spacing. |  |
| [Hide Intelligence Recommendations](#hide-intelligence-recommendations) | Adds an independent setting to hide the Intelligence Recommended page. |  |
| [Hide Tuya AI Web Version](#hide-tuya-ai-web-version) | Adds a setting to hide only the Tuya AI Web Version entry in Profile. |  |

</details>

<details open>
<summary>📦 PETKIT&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 13.10.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide Explore section](#hide-explore-section) | Removes the Explore (Explorer) section from the PETKIT home page. |  |

</details>

<!-- PATCHES_END -->

#### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=NekoGryphou/gryphous-morphe-patches

Or manually add this repository url as a patch source in Morphe: https://github.com/NekoGryphou/gryphous-morphe-patches

### Building

To build Gryphou's Morphe Patches,
you can follow the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation).

## License

Gryphou's Patches are licensed under the [GNU General Public License v3.0](LICENSE)
