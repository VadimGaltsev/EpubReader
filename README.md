# EPUB Reader

Android application for importing, storing and reading EPUB books using **Jetpack Compose** for the app shell and **Readium Kotlin Toolkit** for EPUB parsing and rendering.

The project is intentionally split into two modules:

- `app` — application layer, Compose UI, navigation, state management, DI and local persistence orchestration.
- `epub_readium` — isolated integration layer over Readium (`AssetRetriever`, `PublicationOpener`, `EpubNavigatorFragment`) and reader-specific Android Fragment code.

This separation keeps the reader engine replaceable and prevents the main app module from being tightly coupled to low-level Readium setup.

---

## Main capabilities

- import EPUB from the system file picker
- persist access to the selected document URI
- extract and store book metadata:
  - title
  - cover
  - table of contents
- display a local bookshelf
- open a book in a full-screen reader
- restore last reading position
- create bookmarks during reading
- navigate through table of contents and bookmarks

---

## Architecture and technical decisions

### Architectural style

The project uses a lightweight layered architecture:

- **presentation** — Compose UI, ViewModel, screen state, navigation effects
- **domain** — use-case level contracts (`BookInteractor`, `BooksDatasource`) and domain models
- **data** — repository and local file persistence implementation
- **reader integration** — separate `epub_readium` module for Readium-specific code

This is not “clean architecture for the sake of clean architecture”. The split is used to isolate responsibilities that change at different speeds:

- UI and navigation can evolve independently from EPUB engine details
- storage strategy can be replaced without rewriting reader UI
- Readium integration is encapsulated and can be swapped or upgraded with minimal impact on the rest of the app

### Why a separate `epub_readium` module

Readium is the most infrastructure-heavy part of the project. It brings:

- publication parsing
- navigator setup
- content protection checks
- locator-based navigation
- fragment-based rendering

Placing this in a dedicated module keeps the app module focused on product behavior rather than toolkit wiring. It also reduces accidental dependency spread: the bookshelf screen does not need to know how `EpubNavigatorFragment` is created.

### Dependency injection

The project uses **Dagger 2** with a minimal setup:

- `ActivityComponent`
- module bindings for data/domain/viewmodel
- `ViewModelProvider.Factory` backed by a multibinding map

Why Dagger here:

- dependencies are explicit
- construction is deterministic
- no hidden global service locator is required
- the project stays compatible with plain Android tooling and test replacement strategies

For a project of this size, this is already enough. The DI graph is intentionally small and created at activity level.

### UI and state management

The application shell is implemented with **Jetpack Compose**, while Readium rendering stays in a Fragment hosted inside Compose via `AndroidFragment`.

This hybrid approach was chosen deliberately:

- Compose is used where it is strongest: bookshelf UI, overlays, app bars, drawer, navigation and state-driven rendering
- Readium is used where it is strongest: EPUB rendering and navigator lifecycle
- the bridge between them is kept narrow through `ReaderController`

`ReaderViewModel` acts as the orchestration point for:

- bookshelf data loading
- import flow
- open/close book actions
- bookmark mutations
- current locator persistence
- navigation effects
- overlay and drawer visibility state

### Reader-controller bridge

`ReaderController` is the contract between the app layer and the Fragment-based reader. It exposes only the interactions the reader actually needs:

- save current locator
- provide saved locator
- handle center-tap overlay toggle
- register navigation callback for TOC/bookmark jumps

This is preferable to letting UI and fragment internals call each other directly. It keeps the reader module reusable and reduces lifecycle coupling.

---

## EPUB approach: rendering, storage and processing

### Rendering

EPUB rendering is handled by **Readium Kotlin Toolkit**.

Flow:

1. user selects a document through `OpenDocument`
2. the app persists URI read permission using `takePersistableUriPermission`
3. `AssetRetriever` resolves the selected EPUB asset
4. `PublicationOpener` parses the publication
5. metadata is extracted for shelf presentation
6. `ReaderFragment` creates an `EpubNavigatorFragment`
7. saved locator is restored if available
8. current locator stream is observed and stored back through `ReaderController`

Why this approach:

- Readium provides standards-based EPUB support instead of ad-hoc parsing
- locator-based navigation gives stable resume behavior
- table of contents and bookmarks can be represented in a normalized way
- rendering stays delegated to a proven engine rather than a custom WebView-based EPUB implementation

### Storage model

The project currently uses **local file persistence + CBOR metadata persistence**.

Stored artifacts:

- a copied local EPUB file inside app storage under `cacheDir/books`
- a separate `*_metadata.cbor` file containing serialized book state:
  - name
  - original path/URI string
  - last page locator
  - bookmarks
  - serialized cover bytes
  - serialized content table JSON

Why this approach:

- simple implementation with low setup cost
- no database migration burden during early product iteration
- book binary and book metadata are separated
- state can be reloaded quickly for shelf rendering without reopening every EPUB

### Why CBOR

CBOR is used for compact binary serialization of the `Book`/`BookModel` payload.

Benefits:

- smaller and faster than verbose JSON for local internal storage
- straightforward serialization with Kotlin serialization
- good fit for binary fields such as cover image bytes

### Metadata extraction strategy

At import time the app extracts and caches only the information needed for the local shelf and reading resume:

- title
- cover bitmap
- table of contents
- source URI reference

This avoids reopening every book just to draw the bookshelf.

### Bookmark and locator representation

Bookmarks and last-read position are stored using Readium’s own locator model serialized as JSON strings.

Why:

- locators are already the canonical Readium abstraction for location in publication content
- this keeps resume/bookmark behavior aligned with the underlying rendering engine
- it avoids inventing a parallel custom format for chapters, offsets or positions

---

## Error handling and edge cases

### Current behavior in the project

The project already covers several important failure points:

- missing reader URI fails fast
- asset retrieval failures are surfaced as `IllegalStateException`
- publication opening failures are surfaced as `IllegalStateException`
- restricted/protected publications are blocked explicitly
- zero-byte copy result causes imported file cleanup
- metadata write is wrapped in `runCatching` and partially written metadata is removed on failure
- empty/blank saved locators and bookmarks are tolerated and converted to empty state

### Non-standard scenarios considered

- book without cover → a generated gray placeholder bitmap is used
- book without title → fallback title `Unknown book`
- empty table of contents → reader opens normally without navigation items
- no saved locator → book opens from the beginning
- app overlay toggle is driven by center-tap only, so accidental navigation gestures remain delegated to Readium

### Recommended production improvements

For a production rollout, the current error model should be evolved from fail-fast exceptions to explicit user-facing result states:

- show import/read failures as UI messages rather than uncaught exceptions
- separate recoverable errors from fatal ones
- classify failures such as:
  - invalid EPUB
  - permission revoked
  - corrupted metadata cache
  - unsupported DRM / restricted publication
  - storage I/O failure

A practical next step would be a sealed error model, for example `ReaderError`, mapped to UI messages and telemetry events.

---

## Performance approach

### What is done in the current implementation

The project uses several pragmatic performance decisions:

- I/O-heavy work is dispatched to `Dispatchers.IO`
- bookshelf metadata is cached locally, so the shelf does not need to parse every EPUB on every app start
- cover images are stored once and restored from bytes
- TOC is persisted after import, avoiding repeated publication parsing for shelf-only flows
- Readium rendering is delegated to a dedicated navigator optimized for publication navigation
- Compose is used for lightweight surrounding UI only

### Why this matters

EPUB parsing is significantly heavier than rendering a local shelf grid. Precomputing and caching import metadata reduces cold-start work and improves perceived performance when reopening the app.

### Production performance roadmap

The main future optimizations would be:

- move persistence from `cacheDir` to a more durable app-private location for predictable lifecycle
- add image downsampling / thumbnail generation for large covers
- debounce or batch locator persistence if write frequency grows
- migrate shelf metadata to Room when collection size grows and sorting/filtering/search become necessary
- introduce background integrity checks for broken cached entries
- profile large books and memory usage during repeated open/close cycles

---

## Production operations: monitoring, logging, error handling and releases

### Monitoring and logging approach

The current project contains debug logging and clear failure boundaries, but production exploitation requires a more formal setup.

Recommended production stack:

- structured logs with log levels (`debug`, `info`, `warn`, `error`)
- centralized crash reporting (for example Crashlytics or Sentry)
- reader-specific analytics events:
  - import started / succeeded / failed
  - book opened
  - resume from locator succeeded / failed
  - bookmark added
  - restricted publication encountered
- performance traces for import time and book-open time

### Error handling in production

Recommended policy:

- never crash on a malformed user document unless the process is unrecoverable
- fail one book, not the whole shelf
- isolate metadata corruption per title
- provide user-visible recovery actions:
  - retry import
  - remove broken cached copy
  - re-import from source

### Release management

For production releases the following should be added:

- release build with shrinking/obfuscation validation
- mapping file upload for crash symbolication
- reproducible versioning strategy (`versionCode`, `versionName`, changelog)
- CI pipeline with at least:
  - assembleDebug
  - assembleRelease
  - lint
  - unit tests
  - instrumentation smoke test for import/open/close flow

### Observability recommendations

The most valuable operational signals for this app are:

- percentage of failed imports
- percentage of failed book openings
- average import time
- average open-book time
- bookmark persistence failures
- metadata decode failures after app restart
- frequency of permission-revoked errors

---

## Risks and limitations

### Current technical limitations

1. **Storage is based on `cacheDir`**  
   Cache storage is easy to implement, but Android may clear it under storage pressure. For long-lived user libraries, `filesDir` or a database-backed library index would be safer.

2. **Metadata file naming is title-based**  
   File names are derived from `book.name.replace(" ", "_")`. This is simple, but it can lead to collisions when different books share the same title.

3. **URI lifecycle depends on persisted permission**  
   The app requests persisted read access, but user-side document/provider behavior can still affect long-term accessibility.

4. **No explicit DRM/LCP flow yet**  
   The project checks restricted publications and blocks them, but does not yet implement a user flow for licensed/protected books.

5. **Error states are still coarse-grained**  
   The sealed UI state contains `Error`, but the code path still uses fail-fast exceptions in a few reader operations. This is acceptable during prototyping, but should be hardened for store distribution.

6. **No formal database/index yet**  
   For a modest local library, file-based persistence is enough. For a large shelf with search, sort, sync or multi-device ambitions, Room or another indexed store will be preferable.

7. **Hybrid Compose + Fragment complexity**  
   This is the right trade-off for Readium integration, but it requires extra lifecycle discipline and explicit communication contracts.

### Product-level constraints

- EPUB support is the primary scope; other formats are out of scope for now
- bookshelf currently assumes local on-device books only
- sync, cloud backup and cross-device continuity are not part of the current implementation

---

## Build and run instructions

### Requirements

- Android Studio with modern AGP/Kotlin support
- JDK 11
- Android SDK 36
- Android device or emulator with API 26+

### Project setup

1. Clone or unpack the repository.
2. Open the root project in Android Studio.
3. Let Gradle sync complete.
4. Ensure SDK 36 and required build tools are installed.
5. Run the `app` configuration on a device or emulator.

### Command line build

```bash
./gradlew assembleDebug
```

To install on a connected device:

```bash
./gradlew installDebug
```

### How to use the app

1. Launch the app.
2. On the bookshelf screen, tap **Add new book**.
3. Select an EPUB document from the system picker.
4. The app imports the book, extracts metadata and shows it on the shelf.
5. Tap a book cover to open it.
6. Tap the center area of the reader to show/hide overlay controls.
7. Use the menu icon to open table of contents and bookmarks.
8. Use the add icon to store a bookmark.
9. Close the reader to persist the current location.

---

## Why this implementation is a reasonable baseline

This project is optimized for a strong first production-capable baseline rather than premature complexity.

It deliberately chooses:

- Readium for standards-compliant EPUB rendering
- Compose for modern Android UI
- a dedicated integration module for reader engine isolation
- local metadata caching for fast shelf loading
- simple, explicit DI and state orchestration

The current solution is therefore best understood as:

- **already functional for local EPUB reading**, and
- **well-positioned for hardening into production** with improved storage durability, richer error states, telemetry and CI/release automation.

---

## Potential next steps

- migrate library persistence from `cacheDir` to `filesDir` + indexed metadata store
- introduce explicit `Result`/error state mapping in ViewModel
- add unit tests for import/save/load locator flows
- add instrumentation smoke tests for reader lifecycle
- add crash reporting and structured analytics
- support book deletion and metadata repair
- support search/sort on shelf

