# Re:ANIME Android architecture

Status: home catalogue, anime details, and episode metadata are implemented and
smoke-tested on an Android emulator. Physical-device and media verification are pending.

This document records agreed requirements, recommended implementation choices,
and outstanding validation. `AGENTS.md` provides day-to-day contribution rules.

## 1. Product and scope

Build an unofficial native Kotlin Android application for Re:ANIME, not a WebView
wrapper. Use one catalogue source with verified alternate domains. Inspiration
from other streaming clients concerns interaction and polish, not a multi-provider
plugin system.

### Confirmed application identity

- Display name: **ReAnime**.
- Release application ID: **com.reanime.app**.
- Debug application ID: **com.reanime.app.debug**.
- GitHub repository: `https://github.com/Act-Aks/reanime` (public, default branch `main`).
  Release publishing/signing and update discovery remain unconfigured.
- Application naming does not establish permission to use website branding/assets.

### Version-one requirements

- Home/catalogue, search, details, and episode browsing.
- Native streaming with available server, quality, audio, and subtitle selection.
- Local watchlist, history, resume progress, and continue watching.
- PiP and appropriate Android media controls.
- Offline downloads, queue management, storage controls, and offline playback.
- Public GitHub Releases distribution and a protected automated release pipeline.
- Native update discovery/download/installation for stable and opt-in beta channels.
- Accessible dark-first UI, useful error states, and dependable data migrations.

### Deferred or undecided

- Website-account login/synchronization: not yet committed to version one.
- Background audio with screen off: product decision outstanding; distinct from PiP.
- Casting, Android TV, social/community/chat, watch parties, cloud sync, and trackers:
  deferred.
- External/SAF download destinations and architecture-specific APKs: deferred.
- Intro/outro skipping: only if reliable timestamp data is confirmed.

No custom backend or KMP target is needed initially. Minimum Android API 26 is
configured; device validation is still required.

## 2. Source findings and feasibility gate

During initial inspection, `https://reanime.cz/home` returned server-rendered
catalogue content and structured bootstrap objects containing source anime IDs,
titles, artwork, episode counts, and AniList references. These observations do
not establish a supported public API or permission to redistribute content.

The site-linked `https://restatus.me/` listed `.cz`, `.bz`, and `.wtf` domains,
a Re:ANIME API monitor, and Flixcloud/HD-1/HD-2 monitors. The following homepages
returned matching content during that inspection:

- `https://reanime.cz/home`
- `https://reanime.bz/home`
- `https://reanime.wtf/home`

Revalidate before implementation. This is not a permanent availability guarantee.
Do not treat analytics references to `.to` as verification of another mirror.

The footer says media is hosted by third parties. A sample watch-page HTML response
reported no streaming servers; browser-side source loading was not validated.
A direct Python request received HTTP 403 while the page-fetch tool could read
the page. Android access, API contracts, media URLs, subtitles, and downloads
remain unverified. Mirrors may share failing backend dependencies.

### Catalogue integration proof

- Rechecked `/home`, `/robots.txt`, and `/terms` during this milestone. The terms
  describe personal/noncommercial transitory viewing and prohibit reverse
  engineering; they do not establish authorization to distribute this client,
  branding, media, or offline copies. Distribution/content permissions remain open.
- Implemented the observed server-rendered `main section` / `h2` / card `h3`
  structure using Ksoup, without reverse engineering JavaScript/API internals.
- The opt-in `:source:reanime:probeCatalogue` task made one direct Ktor/OkHttp
  request and parsed **3 sections / 36 cards** successfully. This supersedes the
  earlier Python 403 observation for this particular JVM client/environment only.
- Home metadata is real when fetched; synthetic fixtures are used only in tests.
  Never replace blocked/error states with fabricated catalogue results.
- Automatic redirects/retries, cookie persistence, script execution, browser
  challenge handling, and automatic mirror fallback are disabled/not implemented.
- Manual CZ/BZ/WTF selection exists. Only CZ was live-probed in this milestone;
  do not infer fresh availability or identity equivalence for every mirror.
- The parser allows source IDs only from HTTPS verified mirror URLs and poster
  URLs only from the observed HTTPS CDN allowlist. It rejects credential-bearing
  URLs, nonstandard ports, arbitrary hosts, and encoded/invalid catalogue paths.
- HTML reads are bounded to 2 MiB plus one overflow byte, have explicit timeouts,
  validate HTTP/content type, and parse off the main thread. Failures map to typed
  errors without exposing raw responses, exception messages, or sensitive URLs.
- This initial proof covered catalogue HTML. Later milestone notes record
  Android catalogue/artwork and details/episode verification. Search, stream
  resolution, playback, and offline downloading require separate validation.

### Gate before full feature investment

1. Verify permitted access/terms, branding, and distribution/content rights.
2. Confirm catalogue/search/details/episodes from an emulator and physical phone.
3. Identify supported endpoints and map source identities across mirrors.
4. Play available authorized content in Media3 and verify seeking/tracks/subtitles.
5. Download representative supported content and play it with networking disabled.
6. Exercise source expiry, interruptions, low storage, and restart/resume behavior.

Record evidence and limitations. Do not bypass anti-bot, access-control, or DRM
restrictions or assume a browser-only player can be used natively.

## 3. Technology decisions

| Concern | Decision |
| --- | --- |
| Platform | Native Android, Kotlin, single-activity Compose UI |
| Presentation | Lightweight MVI; ViewModel + Coroutines + immutable StateFlow state |
| UI | Compose + Material 3 + app-owned design tokens/components |
| Navigation | AndroidX Navigation 3 |
| Requests | Ktor Client 3 + kotlinx.serialization |
| HTML | Fleeksoft Ksoup core, after fetching through Ktor |
| DI | Koin with constructor injection and explicit scopes |
| Database | AndroidX Room 3 + KSP + SQLite driver |
| Preferences | DataStore |
| Artwork | Latest compatible stable Coil 3 + Ktor 3 network integration |
| Playback/offline | AndroidX Media3 |
| Deferred jobs | WorkManager where appropriate |
| Build | Gradle Kotlin DSL, version catalog, included convention-plugin build |
| Quality | ktlint, Android Lint, Kotlin-compatible Detekt, tests |

### Recommended choices awaiting initial build verification

- Ktor's OkHttp engine for Android HTTP/2 support; app request code remains Ktor.
  If avoiding OkHttp entirely becomes a requirement, evaluate CIO and its limitations.
- BundledSQLiteDriver for consistent SQLite behavior, accepting binary-size cost.
- Ordinary Navigation 3 entry providers with Koin ViewModel injection; no requirement
  to adopt Koin's experimental Navigation 3 registration DSL.
- A stable-compatible Compose/toolchain baseline. Recheck exact versions at setup
  rather than freezing discovery-time version numbers in this document.

### Styles evaluation

Compose Styles was experimental and undergoing redesign when checked; official
documentation said it would remain experimental in Compose 1.13. Do not use the
old Style API from outdated examples or couple all feature APIs to it.

Begin with theme tokens, component parameters, and modifiers. If approved,
evaluate the current API in an anime card and a player button, considering state
styling, accessibility, previews, scroll performance, and migration burden.
Keep experimentation inside the design-system boundary and record the outcome.

## 4. Module layout and dependency direction

The implemented modules are:

```text
:app                     Application startup, production Koin graph, Navigation 3 root
:core:domain             Shared Result/Error, catalogue identities, and read-only app preferences
:core:network            NetworkClient, Ktor policy and lifecycle, catalogue/artwork bindings
:core:designsystem       Theme tokens and reusable Compose components
:core:screen             Shared ScreenViewModel, ScreenState, and ScreenAction contracts
:source:reanime          Website endpoints, host allowlists, HTML parsers, source records
:feature:home:domain     Catalogue models, errors, and repository contract
:feature:home:data       Catalogue repository, source mapping, per-mirror cache
:feature:home:presentation  Home MVI, Compose, route key, serializers, and entries
:feature:details:domain  Anime details and episode models, errors, and repository contracts
:feature:details:data    Details and episode repository adapter and source mapping
:feature:details:presentation  Details MVI, Compose, route key, serializers, and entries
:feature:settings:domain  Settings repository and write errors
:feature:settings:data    Preferences DataStore adapter and shared preference bindings
:feature:settings:presentation  Settings MVI, Compose, route key, serializers, and entry
build-logic/:convention  Included build for catalog-driven Gradle conventions
```

```mermaid
flowchart TD
    App[App composition] --> Presentation[Feature presentation]
    App --> Data[Feature data]
    App --> Source[Re:ANIME source]
    App --> Network[Core network]
    Presentation --> Domain[Its own feature domain]
    Presentation --> Design[Core design system]
    Presentation --> Screen[Core screen]
    Data --> Domain
    Data --> Source
    Domain --> Shared[Core domain]
    Source --> Network
    Source --> Shared
    Network --> Shared
```

- Domain is Kotlin/JVM and contains no Android, storage, source, or DI implementation.
  Catalogue data adapters are Kotlin/JVM; Settings data uses Android Preferences DataStore.
- Features have no dependencies on one another. Shared core and source modules
  never depend on app or feature modules. `verifyModuleDependencies` checks declared
  project edges. Create the layer modules for new features when their work lands.
- Home data keeps a monotonic-clock, five-minute per-mirror cache. A mutex serializes
  fills; failures are not cached. Settings data stores the selected mirror, bottom-tab
  layout, and accent color in Preferences DataStore.

### Composition and client ownership

`ReAnimeApplication` installs the production Koin module list from
[`AppModules.kt`](../app/src/main/kotlin/com/reanime/app/di/AppModules.kt).
Each network, source, data, and presentation module owns its bindings; the app
assembles them. Registration is lazy and starts no I/O. Resolve a ViewModel at its
Navigation 3 entry; inject repositories and sources through constructors. Shared
value types and Compose components are normal compile-time dependencies.

`NetworkClient.getHtml` is the narrow transport boundary. The network module owns
bounded reads, timeouts, redirect/retry policy, response validation, and transport
failures. The source owns hostnames, URLs, parsing, and source-level errors. Feature
repositories map those into feature-owned models and errors. The app supplies a
version-derived user agent. Coil resolves only the separately qualified artwork
client. Neither client persists credentials or follows redirects/retries automatically;
closing the graph closes its created clients and their engines.

### Navigation and feature entry points

Feature presentation exposes typed keys, generated serializers, and entry registration.
`ReAnimeNavigationRoot` owns independent saveable stacks for Home, Search, Library,
and Settings, with one `NavDisplay` and per-stack saveable-state and ViewModel-store
decorators. `AppSerializers` combines feature and app serializers for restoration;
`ReAnimeEntries` connects callbacks. A floating translucent dock overlays root screens;
their scroll content reserves clearance based on its measured height and system insets.
An upward content drag slides the dock lower and narrows it into an icons-only bar;
a downward drag restores labels. A spring moves the selection pill between tabs.
Back pops the active stack, returns from the other tab roots to Home, and exits from
the Home root. The Settings tab editor previews a draft before saving. Users can reorder
every tab and hide Search or Library; Home and Settings are always available. Settings
data stores stable tab IDs independently of route serializers, and the app observes the
saved layout through a shared read-only contract. A hidden restored selection falls back
to Home. Search and Library are app-owned landing screens until their features are implemented.

The design system provides dark palettes, sculpted shapes, translucent layers, and shared
UI under `core/designsystem`'s `components` package. Home and Details share a card-wide
artwork gradient with stops that follow the caption height and protect text contrast.
Panels, filters, notices, and the floating dock reuse the same shape and color tokens.
The app root observes the saved accent through a read-only shared domain contract and applies
it to the active Material theme. Settings owns writes; missing or unknown values read as lavender.
The dock uses a tint and backdrop gradient for contrast. Five full-height
columns, each about one fifth of the placeholder's width, brighten and fade in sequence.
A single phase is read during drawing; each skeleton clips the wave to its shape.
With animations disabled, placeholders stay static. Home and Details share a
Material pull-to-refresh overlay with themed colors and an accessibility action.
Existing cards stay visible during refresh, with a themed sweep over dimmed artwork.
Details extends its artwork behind the status bar and pins an elevated back action.
The pinned toolbar shows the title once the hero passes behind it.
Home leads with a full-width pager of up to five distinct titles with artwork. It loops
through those titles and pauses auto-advance offscreen, during interaction and refresh,
and when the system animation scale is zero.

For example, Home reports an anime ID and mirror identity. The app pushes
`AnimeDetailsKey`; its entry validates both values before resolving the entry-scoped
Details ViewModel. The ViewModel calls the two domain repository interfaces; the data
adapter calls the Re:ANIME source using the injected catalogue transport. Results return
as domain models, enter pure state transitions, and render through Compose. Route names
and fields stay compatible with the prior keys; malformed IDs or unknown mirrors go to
the app's invalid-destination UI without resolving a ViewModel or starting a request.
Long-pressing a Home card opens a temporary Details-owned preview sheet, wired through the
app entry. It shows the existing catalogue artwork first and requests metadata without
loading episodes. Dismissal clears the sheet's ViewModel; View details opens the normal route.

## 5. MVI presentation contract

```text
Compose interaction -> ScreenAction -> ScreenViewModel -> repository/platform call
                                         |
                                   internal result
                                         |
                                    pure reducer
                                         |
                              StateFlow<ScreenState> -> Compose
```

Home, Details, and Settings extend `:core:screen`'s `ScreenViewModel<S, A>`.
It owns the private mutable state flow, exposes a read-only `StateFlow`, and
provides atomic state updates and a typed `onAction` entry point. Each feature
owns its contracts, deterministic transitions, operation-specific concurrency,
and saved inputs. Keep state transforms pure; persistence and I/O run outside
them. The base does not allocate a transient event channel.

Contract names are feature-prefixed: `HomeScreenState`, `HomeScreenAction`,
`HomeScreenViewModel`, and, only when needed, `HomeScreenEvent`. ScreenActions
are incoming UI actions; ScreenEvents are transient outgoing UI commands. This
naming replaces UiState/UiIntent/UiEffect terminology. Internal async results can
remain separate from user actions. Put each screen state, action, and event
contract in its own named Kotlin file; do not generate empty ScreenEvent contracts.

- Model loading/content/error states without contradictory flags.
- Debounce/cancel superseded searches; reject stale results.
- Serialize conflicting queue/library mutations as needed.
- Keep cancellation exceptional; use typed app errors for actual failures.
- Collect state with `collectAsStateWithLifecycle()`.
- Use SavedStateHandle for small inputs and Room/DataStore for durable data.
- Reserve effects for transient actions with explicit delivery semantics. Critical
  outcomes must survive lifecycle changes as state; exactly-once is not assumed.
- Navigation/platform installation is performed at an appropriate UI/platform
  boundary. Do not launch it unpredictably from background collectors.
- Media3 owns player/download state machines. Observe progress at an appropriate
  rate; do not duplicate them as global reducers.

Test reducer transitions, races/cancellation, restoration, and effect handling.

## 6. Source and network boundaries

Suggested app-owned models include AnimeSummary, AnimeDetails, Episode,
EpisodeIdentity, PlaybackSource, SubtitleTrack, WatchProgress, and SourceError.
Keep external response details out of these contracts where possible.

### Request policy

- Explicit Ktor engine, content negotiation, timeouts, response validation,
  bounded retries, cancellation, and redacted diagnostics.
- Separate catalogue/authenticated traffic, public artwork, update discovery,
  and media-host credential contexts. Sharing a transport does not justify
  sharing authorization or domain cookies.
- Validate URLs and redirect destinations before attaching credentials.
- Fetch HTML through Ktor, parse with Ksoup core into source records, and map
  those records to domain models in feature data.
- Prefer confirmed permitted JSON APIs; do not mistake bootstrap JavaScript
  object syntax for JSON or execute arbitrary scripts.
- Parser fixture tests are deterministic; live health probes are opt-in/scheduled,
  small, permitted, and not part of ordinary pull-request checks.

### Mirrors

Begin with a bundled verified allowlist and a manual selector. Use bounded
automatic fallback for safe requests only. Persist source IDs independently of
the base URL, do not forward credentials between domains blindly, and distinguish
domain/API/media-host failure. A remotely updated signed mirror registry is deferred.

Settings persists the user-selected mirror; Home observes it through a read-only
shared domain contract and cancels any superseded request. Already-open details use
their route's fixed mirror. A local preference read failure preserves the current Home
mirror (CZ on cold start), while Settings shows the read failure and retries locally.

### Details and episode-metadata slice

- `AnimeRequest` contains the source anime ID and a fixed mirror enum. Details'
  serializable `AnimeDetailsKey` stores only the ID and mirror name. Unknown mirror
  names or invalid IDs produce a safe destination error before any request.
- Home navigation callbacks pass identifiers to the app composition root. Home
  and details do not depend on each other. Navigation 3 entry decorators scope
  ViewModels/saveable state; the details ViewModel additionally uses a route-derived
  key. Immediate duplicate pushes and popping the root entry are guarded.
- `AnimeDetailsRepository` and `EpisodeRepository` are separate Details domain
  contracts, implemented by `DefaultAnimeRepository` in Details data. The adapter
  does not cache metadata; each new details entry fetches two
  pages. ViewModel state retains results across rotation. Home's existing five-minute
  cache remains in memory; durable catalogue and library data still await Room.
- The details source requests `/anime/{id}`; the episode source requests
  `/watch/{id}?ep=1` only to read server-rendered listing metadata. No player,
  JavaScript, embed, stream URL, or third-party media host is loaded/executed.
- Parsers verify canonical anime identity and challenge/layout markers. Details
  use the title attributes, nearby synopsis, CDN artwork, genre links, and labelled
  information fields. Missing optional fields are omitted, not invented.
- Episode identity must agree between the trusted same-anime watch link's single
  numeric `ep` query and `data-episode`. Supported zero/decimal specials sort
  numerically. Foreign IDs, malformed/ambiguous queries, duplicates, unsafe artwork,
  and inconsistent counts are rejected or excluded with partial-list reporting.
- Only an explicit zero count with no cards is a valid empty listing; missing
  structure/positive-count empty lists are errors. Parsed counts smaller than the
  reported total produce a partial-list notice. No episodes are synthesized from
  totals, and no pagination/range crawling is implemented.
- DetailsScreenViewModel has independent jobs, request generations, loading/content/
  error states, refresh retention, and targeted retries for metadata/episodes.
  Filter, synopsis expansion, and selected visible episode are small saved inputs.
  A failing or pending request does not replace the other request's successful data.
- Episode taps expand information; they do not play media. Sub/dub labels are
  website tags, not verified audio/subtitle tracks. Error messages and quantity
  notices use native string/plural resources. Full accessibility and predictive-back
  interaction still need device/instrumented validation.

### Error taxonomy

Use the common `com.reanime.core.domain.result.Result<out D, out E : Error>`:

- `Result.Success(data)` and `Result.Failure(error)` are the only outcome variants.
- `Error` is a public marker interface, not Throwable. It stays open so domain
  modules can implement it with enums/sealed types. There is no catch-all message
  string, stack trace, or network implementation dependency on this contract.
- `NetworkError` is a sealed transport error with connection, timeout, request,
  response, size, and HTTP status variants. The source maps it into
  `ReAnimeSourceError`. Feature data maps source errors into `CatalogueError`,
  `DetailsError`, or `EpisodeError` as appropriate.
- Repositories return domain outcomes such as
  `Result<CatalogueHome, CatalogueError>`, `Result<AnimeDetails, DetailsError>`, and
  `Result<EpisodeListing, EpisodeError>`. There are no separate result hierarchies
  or compatibility aliases per feature.
- `map` transforms success and `mapError` transforms failures without swallowing
  exceptions or invoking the wrong branch. Import Result explicitly to distinguish
  it from kotlin.Result. Details/episode failures now have concrete invalid-ID,
  not-found, identity-mismatch, layout, and transport cases using this contract.
- Cancellation, programming defects, and fatal errors are not normal result values.
  Do not introduce a blanket Throwable/Exception catch to force everything into
  Result.Failure. Screen events remain transient UI commands, not result wrappers.

At minimum: offline, timeout, rate limited, access blocked, remote contract changed,
missing source, expired source, unsupported format/decoder, media-host failure,
storage failure, verification failure, and installation failure/cancellation.
Preserve actionable recovery choices without exposing sensitive request data.

## 7. Persistence and identity

Room 3 stores watchlist entries, watch history/progress, cached metadata, and the
catalogue relationships needed for offline use. DataStore stores channel choice,
network/download preferences, appearance, and playback defaults.

- Use source anime and episode identities, not stream URLs, as durable keys.
- Include language/version dimensions where they distinguish episode variants.
- Keep AniList IDs as optional cross-references; no separate metadata API is
  required to browse initially.
- Export schemas, commit them, and test upgrades from shipped database versions.
- No routine destructive fallback for user data. Disposable metadata caches may
  have separate recovery policies.
- Define backup/data-extraction rules and credential exclusions explicitly.
- Plan a versioned export/import format; cloud sync is out of scope initially.

## 8. Playback ownership

Resolve playable sources near playback time and pass supported media information
to Media3. Media3 media requests use their own data-source configuration: Ktor
cookies/headers are not automatically inherited.

The player lifetime must survive supported UI transitions without being created
or released by incidental recomposition. Establish the exact owner during the
playback proof. If background audio is approved, use an appropriately configured
MediaSessionService; otherwise explicitly handle foreground/PiP lifecycle rules.

Support available tracks/subtitles, seek/speed, audio focus, headphone disconnects,
PiP, safe next-episode behavior, and progress restoration. Save progress periodically
and at important lifecycle/playback transitions without excessive DB writes.

Intro skipping requires actual timestamps. Casting and DRM support are not
implied by using Media3.

## 9. Offline download subsystem

Use Media3 DownloadManager, DownloadIndex, DownloadService, DownloadHelper where
needed, and matching offline cache/data-source configuration. WorkManager is not
the media download loop. Validate restart/scheduling behavior for supported Android
versions, including foreground-service and notification constraints.

DownloadIndex is authoritative for execution state. Room associates source/episode
metadata and library information with stable Media3 download IDs; reconcile
orphaned records rather than maintain two competing status machines.

### Version-one behavior

- Queue episodes; select available quality, audio, and subtitles before downloading.
- Pause/resume/retry/cancel and configure Wi-Fi/network requirements/concurrency.
- Show determinate progress when known and sensible indeterminate state otherwise.
- Surface storage usage, low-space errors, and explicit deletion controls.
- Retain offline media separately from disposable streaming cache.
- Store in app-specific storage without broad storage permission; clearly explain
  removal on uninstall/clear-data. Arbitrary external folders are deferred.
- Play completed content and its supported tracks with networking disabled.

Source-expiry recovery must preserve verified content identity. Do not append
fresh, potentially different media to partial content. Some sources may require
a safe restart or be unsupported. Encrypted/offline-license content requires
authorized host-specific validation; it is not automatically supported.

## 10. Native update subsystem

### Distribution and channels

Initially distribute one universal APK from a public GitHub repository. Do not
embed GitHub credentials. One application ID and APK-signing identity span stable
and beta installs. A separate debug ID avoids replacing a real installation.

- Stable is default and accepts only eligible published non-prereleases.
- Beta is opt-in and accepts eligible published beta and stable releases.
- Ignore drafts and incompatible/minimum-Android releases.
- Select by verified monotonic versionCode, not tag text or date alone.
- Stable-only `/releases/latest` is insufficient for beta discovery; filter the
  release listing and handle pagination, API errors, caching, ETags, and rate limits.
- Switching back to stable waits for a compatible newer stable build; never
  automatically downgrade or uninstall user data.

### Release assets

```text
reanime-<version>-universal.apk
update-manifest.json
update-manifest.json.sig
SHA256SUMS
```

Define the exact manifest schema and cryptographic algorithm before updater code.
It should bind schema version, application ID, channel, versionName, versionCode,
minimum Android version, asset identity/URL, byte size, SHA-256, signing-certificate
identity/policy, and release-notes reference. Sign exact published bytes, with
unambiguous detached-signature encoding. Unknown schemas/algorithms fail closed.

The app's embedded trust policy authenticates the manifest key and permitted APK
signer; the manifest must not be able to authorize an arbitrary replacement signer.
Choose a vetted signature implementation supported on the minimum Android version.
Manifest signing uses a separate key from APK signing. Document trusted-key
rotation/recovery before the first public release.

### Update flow

1. Discover eligible releases without trusting unverified metadata as instructions.
2. Verify manifest signature against an embedded trusted key.
3. Validate package, channel, versionCode, minimum OS, and asset constraints.
4. Download the APK to controlled temporary storage with progress/cancellation.
5. Check size/hash and actual APK package/version/signer against trusted policy.
6. Request installation through Android with explicit user consent.
7. Let Android enforce signature/update compatibility; clean up temporary artifacts.

Handle denied install authorization, cancellation, interrupted transfers, low storage,
GitHub outages/rate limits, and app restarts. On supported Android versions users
must authorize this installer source. No silent updates or surprise background
installation UI. Use narrow FileProvider paths or a suitable PackageInstaller session.
Do not store APK update payloads in the retained episode-download cache.

## 11. Build, CI, and release engineering

### Build foundation

Follow the build-logic structure reviewed in `Act-Aks/kswallet` at commit
`69f096d323f37f53460a8e9ca81597fea29cf758`, adapted to ReAnime rather than copied
wholesale:

- `build-logic/settings.gradle.kts` imports the root catalog and includes `:convention`.
- `build-logic/convention` contains compiled `Plugin<Project>` classes and catalog
  access/configuration helpers, not precompiled script plugins.
- Plugin implementation dependencies and registration IDs come from the catalog.
- Modules apply versionless `reanime-*` convention aliases through `libs.plugins`.
- SDK levels, JVM toolchain, application metadata, and external dependency/plugin
  versions are maintained in `gradle/libs.versions.toml`.
- Use type-safe `projects.*` accessors for module dependencies.
- Only introduce conventions actually needed; Room/network conventions land with
  their implementing modules. Do not copy template alpha dependencies or wallet logic.

JDK 17 is the sole Gradle runtime, build-logic toolchain, compilation target, and
JVM test runtime. The version catalog pins the tools, compile SDK 37.1, target
SDK 36, and min SDK 26. The wrapper pins Gradle 9.9.4 and its distribution
checksum; CI also validates the wrapper JAR. The daemon JVM criteria pin major
version 17. Compose and Coil declare API 37.1 as their minimum compile SDK.

ktlint and Detekt run through the Gradle build. Kotlin compilation and Android Lint
remain required for compiler and Android API checks.

- Gradle wrapper, Kotlin DSL, centralized repositories, version catalog, and
  compatible pinned toolchain/JDK.
- Included `build-logic` for application/library/Compose/Room/quality conventions
  as needed, without generating unused scaffolding.
- Debug, minified/resource-shrunk release, and later profileable benchmark builds.
- No product flavors until distinct products/environments justify them.
- Dependency verification and appropriate locking/update automation.
- No secrets in BuildConfig; no signing artifacts or machine-local SDK paths in git.

### Quality

`.editorconfig` is authoritative. Pin ktlint plugin/engine versions; check Kotlin,
Gradle scripts, and convention plugins while excluding generated output. Apply
formatting only through explicit `ktlintFormat`; CI runs `ktlintCheck` without edits.
Use Android Lint and a focused compatible Detekt configuration without competing
formatting rules. Fix issues instead of silently expanding baselines.

Dependency/tool upgrade advice remains visible at informational severity so an
unchanged commit does not fail merely because upstream publishes a newer version.
Correctness, API, and security warnings remain blocking. Dependabot definitions
cover reviewed Gradle/action upgrades. No warning baseline is used.

### Pull-request CI

Validate wrapper/toolchain, formatting, static analysis, all relevant JVM unit tests,
Android Lint, and debug assembly. Non-Android/build-logic tests must not be omitted
just because `:app:testDebugUnitTest` passes. Publish useful sanitized test reports.
Run instrumented tests on an appropriate separate job as they become available.

Current workflow improvements:

- PR (including title edits), `main` push, merge-group, and manual triggers.
- An independent conventions job tests the Python helpers and validates PR titles
  using an environment variable, not untrusted shell interpolation.
- A dependent Android job reads validated catalog values before Gradle setup;
  explicitly installs command-line tools/licenses and the canonical SDK package
  (`platforms;android-37.1`, not `platforms;android-37`).
- Set `setup-android@v4`'s package list explicitly to `platform-tools`. The v3
  default included the obsolete `tools` package and caused GitHub job
  `134816321387` to fail before Gradle. A workflow regression test guards the
  explicit package list; the compile platform is installed separately.
- CI installs a single JDK 17 from the validated version catalog setting and
  opts into `setup-java`'s Java compiler annotations.
- Checksum-pinned wrapper distribution, wrapper-JAR validation, major-version action tags,
  read-only contents permission, and cache writes restricted to `main` pushes.
- `verifyFoundation` checks every current Android module's debug unit-test task,
  plus existing formatting/Detekt/lint/debug assembly and included-build checks.
- `verifyRelease` checks full release lint and unsigned minified/resource-shrunk
  assembly. It does not publish or access signing secrets.
- Failure reports are retained for seven days unless cancelled; only successful
  `main` pushes upload a debug APK, not PR or unsigned release APKs.
- Dependabot uses Conventional Commit prefixes so its PR titles pass the same
  validation. The final `CI` job requires both conventions and Android verification
  to succeed, preventing a skipped dependent job from hiding an earlier failure.
  Configure that stable `CI` check as required in GitHub after it first runs.
- Add new module report/test tasks when modules land. Device/emulator tests remain
  pending, and required checks/merge settings must be configured by a repo admin.
- The catalogue JVM modules now have explicit formatting, Detekt, JUnit, and
  standalone Android Lint tasks in `verifyFoundation`, with reports collected by
  CI. No live probe is attached to these checks. Standalone lint lets the app's
  dependency lint analyze JVM sources instead of treating them as opaque libraries.

### Protected release pipeline

1. Select/validate a version tag and trusted source revision.
2. Allocate/check a globally increasing versionCode across stable/beta/hotfixes.
3. Run release validation/tests and build the release APK.
4. Sign and verify the APK; generate hash and detached signed manifest.
5. Upload all assets/release notes to a draft release.
6. Verify published asset bytes/metadata and completeness.
7. Publish as stable release or beta prerelease only after validation.

Use protected environments/approvals, serialized release execution, minimal
GITHUB_TOKEN permissions, readable major-version action tags, and explicit trusted-ref policy.
Major-version tags are mutable rather than immutable SHA pins; this is the owner's
explicit preference. Retain artifact checksums and review Dependabot major updates.
Do not use PR-controlled workflows/code in a secrets-bearing context. Avoid
unnecessary long-lived personal access tokens and do not log secret material.

Version names follow SemVer-like labels, e.g. `1.0.0-beta.1`, `1.0.0`,
`1.1.0-beta.1`. The allocator mechanism must be selected and documented in the
build milestone; dates/tag strings alone are not sufficient. Promotion semantics
must distinguish publishing the identical artifact from building a newer stable
artifact; never assign different bytes the same package/versionCode.

Back up APK/manifest signing keys independently of GitHub. Losing APK-signing
identity can strand installations. A bad release is repaired by a higher-version
release, not a forced downgrade. Document revocation/withdrawal and key-rotation policy.

## 12. Verification and nonfunctional requirements

- Unit: MVI reducers/concurrency, repositories, Ktor MockEngine, parser fixtures,
  error mappings, update selection/signature/hash validation, Koin wiring.
- Persistence: schema/migration tests and restoration of real shipped data shapes.
- UI: entry-scoped ViewModels, independent detail entries, tabs, predictive back,
  loading/errors, permission/installer cancellation, accessibility/font scaling.
- Device: playback formats/tracks, PiP, rotation, interruptions, process death,
  actual offline playback, download restart, network changes, and low storage.
- Upgrade: signed beta-to-stable progression, channel switching, tampered manifests/
  APKs, wrong signers/packages, interrupted transfers, preserved DB/offline media.
- Performance: startup/scroll baselines, sized artwork, lazy-list keys, sampled
  progress, Baseline Profiles/Macrobenchmark once real flows exist.
- Privacy: minimal diagnostics; no secrets/signed URLs in logs; user-controlled
  sharing; explicit cache/history/library deletion behavior.

## 13. Implementation milestones

1. **Governance:** establish these documents and preserve confirmed/open decisions.
2. **Foundation:** scaffold minimal modules, toolchain, MVI contracts, DI, ktlint,
   static analysis, initial tests, and PR CI. Document runnable verification tasks.
3. **Feasibility:** permitted source access -> catalogue -> native playback ->
   offline download proof, including mirror/expiry behavior on physical Android.
4. **Browse/library:** home, search, details, episodes, Room persistence, settings.
5. **Playback:** polished controls, tracks/subtitles, resume, media/PiP lifecycle.
6. **Offline:** queue UI, network/storage policies, resilience, offline verification.
7. **Updates/releases:** finalized signed manifest, updater, protected signing/publishing,
   and beta-to-stable end-to-end installation tests.
8. **Hardening:** accessibility, performance, migration/release checks, public beta,
   then stable release.

Do not interpret the milestone list as existing functionality. Update status with
actual evidence as implementation proceeds.

### Earlier foundation verification

- Native home rows, manual mirror controls, loading/refresh/error states, Coil
  artwork wiring, and cancellation-safe MVI. Home cards open native details and
  episode metadata; they are not playback buttons. Search/playback/downloads remain pending.
- Parser/URL validation, bounded requests, HTTP/content-type/errors/cancellation,
  cache expiry/refresh/concurrency, reducers/restoration/stale results, and app DI
  have deterministic unit coverage, not Android process-death instrumentation.
- The earlier documented compatibility baseline passed `./gradlew verifyFoundation`
  locally, including convention checks, formatting, syntax-only Detekt, unit tests,
  Android Lint, and debug assembly.
- During initial Git setup, the upgraded snapshot (Gradle 9.9.1, AGP 9.5.1, Kotlin
  2.4.21, Compose BOM 2026.09.00, Lifecycle 2.11.0, JVM 17) failed AAR metadata checks:
  Compose/Lifecycle require compile SDK 37+, but the catalog still specifies 36.
  These existing configuration changes were preserved at initialization. The CI
  refinement raises compile SDK to 37.0 without changing target SDK or reverting
  the user's dependency upgrades.
- GitHub run `44305245950` failed before Gradle because `sdkmanager` was absent from
  PATH. After SDK setup and obsolete-package fixes, main run `44310599309` passed
  on commit `926e39c`. New catalogue changes need their own hosted validation.
- Earlier foundation verification passed `./gradlew verifyFoundation verifyRelease
  --console=plain --continue`, including all five browse tests, debug/release lint,
  debug assembly, R8, and release resource shrinking with compile SDK 37.0.
- All 12 CI-helper test methods passed. Actionlint 1.7.12 validated workflow syntax,
  expressions, and action inputs. ShellCheck was unavailable and its integration
  was not run. These local checks do not claim a successful hosted SDK installation
  or Linux build for the catalogue changes; those need a new GitHub run after push.
- No release workflow, release signing, or updater is implemented.
- No emulator/physical-device, source playback, download, database, or upgrade
  compatibility results are claimed yet.

### Catalogue milestone verification

- `./gradlew verifyFoundation verifyRelease --console=plain --continue` passes
  after adding all three catalogue JVM modules, standalone lint, and app wiring.
- **28 Kotlin/JVM tests** pass: app DI (1), browse reducers/ViewModel (10), source
  parsing/network safety (13), repository cache/concurrency (4).
- **13 CI-helper tests**, actionlint (without unavailable ShellCheck), and Git
  whitespace checks pass. The new module tests/reports are included in CI.
- Explicit live JVM probe: **3 home sections / 36 cards** fetched and parsed.
  The probe is opt-in and is never part of ordinary CI/test tasks.
- `adb devices -l` reported no connected device. Native UI, Android network/CDN
  behavior, saved-state process recreation, and media still need device validation.
- Existing toolchain/ktlint/Detekt dependencies emit deprecation warnings. Checks
  were not disabled or baselined to accommodate the new code.

### Networking / shared-result refactor verification

- `./gradlew verifyFoundation verifyRelease --console=plain --continue` passes
  with `:core:network` and the renamed `:feature:home` included in checks/reports.
- **40 Kotlin/JVM tests** pass: shared Result mapping (5), network transport/DI
  lifecycle (11), home state/ViewModel (10), source mapping/parsing (9), repository
  cache (4), and app DI/source/parser integration with fake transport (1).
- **13 CI-helper tests**, actionlint (without unavailable ShellCheck), and Git
  whitespace checks pass. No checks/baselines were relaxed for the refactor.
- Re-ran the opt-in JVM probe through the shared client: **3 sections / 36 cards**.
- No direct Ktor imports/client factories remain in source main code; no old
  CatalogueResult or Browse contracts/module references remain in executable code.
- The developer reported that the previous app build launched on a device. Full
  device tests for this refactor, source/artwork access, playback, and downloads
  remain separate verification steps; this report is not treated as proof of them.

### Details / episode-metadata milestone verification

- `./gradlew verifyFoundation verifyRelease --console=plain --continue` passes
  with details checks and reports included in CI; no checks or baselines were relaxed.
- **71 Kotlin/JVM tests** pass: app routing/DI (5), Home (10), Details MVI (11),
  shared Result (5), shared network (11), cache (4), source parsing/mapping/safety (25).
- **13 CI-helper tests**, actionlint (without unavailable ShellCheck), Git whitespace,
  handwritten XML, and local documentation-link checks pass.
- The explicit live JVM metadata probe fetched **6 facts, 5 genres, a synopsis,
  and 20 episode cards** for the sample title. Reported total was 20 and the parsed
  page was not partial. This verifies these two HTML responses, not every anime,
  mirror, page/range, or any playable stream.
- New tests cover invalid IDs before transport, canonical mismatch, challenge and
  missing layouts, untrusted artwork, omitted optional fields, zero/decimal episode
  identities, duplicate/foreign/ambiguous links, partial/inconsistent counts, independent
  outcomes/retries/stale responses, filters/selection restoration, and typed route
  serialization. App DI uses fake transport to exercise the real sources/repositories.
- `adb devices -l` reported no connected device. Actual tap/navigation/back/rotation,
  entry scoping, TalkBack, large fonts, and this build's Android network/image behavior
  still need device/instrumented testing. A previous app-launch report is not proof
  of these new interactions. No media host, iframe, JavaScript, or video was executed.
- No changes have been published by this milestone; a new hosted run is required
  after a later authorized commit/push.

### Feature-layer and Java 17 migration verification

- On JDK 17, Gradle 9.8.1 and AGP 9.4.1 passed `verifyFoundation verifyRelease`,
  ktlint, Detekt, and Android/JVM lint with compile SDK 37.1. Debug and unsigned
  minified release APKs assembled. ReAnime class files use Java 17 bytecode.
- **73 Kotlin/JVM tests** and **13 CI-helper tests** passed locally. The app tests
  use the production Koin module list and the combined navigation serializer
  configuration. Transport fixtures verify the source flow without live requests.
  `verifyModuleDependencies` rejected a test-only Home presentation → data edge.
- The API 37 emulator loaded live home cards, artwork, details, and episodes.
  Smoke testing covered CZ/BZ selection, About, separate title entries, toolbar/system
  and edge-gesture back, rotation, Details route and episode-filter restoration after
  process death, and an offline-refresh failure followed by a successful retry.
  This did not validate physical phones, full predictive-back animation behavior,
  playback, or offline media. Hosted CI for this migration has not run yet.

## 14. Decisions still required

- Branding permissions (display name and application ID are confirmed above).
- Release approvers, signing-key custody, and repository protection settings
  (GitHub repository and Ubuntu CI runner are now configured in source).
- Final compatible toolchain/dependency versions and minimum Android support.
- Confirmed permitted catalogue/playback/download contracts and supported hosts.
- Background audio and website-account support scope.
- Exact versionCode allocation, manifest schema/signature algorithm, and key-rotation policy.
- Download default quality, concurrency/storage limits, and update-check preferences.

Do not invent repository coordinates, credentials, signing keys, or verified source
capabilities to fill these gaps. Use explicit placeholders only in nonfunctional
examples; ask for decisions when implementation depends on them.
