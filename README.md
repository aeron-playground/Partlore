# Partlore

**What the datasheet doesn't tell you.**

Partlore is an offline Android reference for microcontroller boards, chips and modules.
Tap any pin to see what it does, filter pins by function, and read the gotchas that cost
people an afternoon: strapping pins, flash pins, input-only pins, ADC limits. Every number
links to the document it came from.

> **Status: early version.** The app works, but it covers only a few boards so far. Follow the
> [roadmap](https://github.com/orgs/aeron-playground/projects/2) to see what's being built.

## Download

Every [release](https://github.com/aeron-playground/Partlore/releases) has an installable APK:
`partlore-<version>-foss.apk`. It is the open-source build with no Google libraries, so it works on
any Android 8+ phone. Updates install over it as long as you keep downloading from here. While the
version starts with 0, releases are marked as pre-releases.

To get updates automatically, use [Obtainium](https://github.com/ImranR98/Obtainium): tap
**Add app**, paste `https://github.com/aeron-playground/Partlore` as the **App source URL**, and turn
on **Include prereleases**.

To check the file is genuine, compare its checksum, or verify that this repository's CI built it:

```bash
sha256sum -c partlore-<version>-foss.apk.sha256
gh attestation verify partlore-<version>-foss.apk --repo aeron-playground/Partlore
```

Every release is signed with the same key. Its certificate SHA-256 fingerprint is:

```text
a7ca842a88200f88bd182b71f86a1dbbfc02e4acca5c3cabffea02eed68571a9
```

Compare it with the output of `apksigner verify --print-certs partlore-<version>-foss.apk`.

## What makes it different

- **Pins are data, not pictures.** Pinouts are drawn from structured files, so every pin can be
  tapped, searched, filtered and read by a screen reader.
- **Every fact has a source.** Each spec, pin and gotcha points to a datasheet page or official
  document, and shows how well it has been checked.
- **Works offline.** All content ships inside the app. No account, no ads, no tracking.
- **One GPIO, every name.** See the chip name, module pad, board label and Arduino pin number
  side by side.

## How it's built

| Part | Tech |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3 |
| Content | YAML and Markdown in [`content/`](content/), checked by a schema |
| Content pack | One SQLite file built by CI and bundled with the app |

Big decisions are written down in [`docs/adr/`](docs/adr/).

## Build from source

Needs JDK 21 and the Android SDK (platform 37).

```bash
git clone https://github.com/aeron-playground/Partlore.git
cd Partlore
./gradlew check               # format, lint and tests
./gradlew assemblePlayDebug   # APK in app/build/outputs/apk/
```

There are two flavors: `play` for Google Play and `foss` for F-Droid. See
[CONTRIBUTING.md](CONTRIBUTING.md#setup) for the full setup.

## Contributing

Pin data, fixes and code are all welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) first.
Found a security problem? Please follow [SECURITY.md](SECURITY.md) and don't open a public issue.

## Licence

- Code: [Apache-2.0](LICENSE)
- Content in [`content/`](content/): [CC BY-SA 4.0](content/LICENSE)
- Fonts in `core/designsystem`: [SIL Open Font License 1.1](core/designsystem/src/main/assets/licenses/fonts/) (licence texts ship with the app)

Partlore is not affiliated with or endorsed by Arduino, Espressif, Raspberry Pi or any other
manufacturer. Product names are used only to describe the parts they refer to.
