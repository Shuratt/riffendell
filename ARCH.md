# Riffendell — Architettura

## Descrizione generale
**Riffendell** è un'app Android nativa (Kotlin + Jetpack Compose) per chitarristi che genera spartiti leggibili (titolo, artista, fascia diagrammi accordi e testo con accordi allineati in stile ChordPro) partendo da un URL YouTube.
La pipeline evita API AI cloud a pagamento: estrae i metadati video da YouTube oEmbed, recupera il testo autentico da **LRCLIB** (open-source, senza API key) e usa un **modello LLM On-Device** per annotare gli accordi sopra il testo.
I diagrammi sono risolti localmente da un dizionario offline e resi via `Canvas`; i preferiti sono persistiti in Room per consultazione 100% offline.

## Requisiti e restrizioni
- **Piattaforma:** Android nativo, Kotlin, Jetpack Compose (Material 3 custom Apple-inspired, Light/Dark), `minSdk 26`, `targetSdk 35`, portrait prioritario.
- **Stack:** Hilt (DI), Room (persistenza offline-first), Ktor Client + Kotlinx Serialization, `android-youtube-player` (IFrame ToS-compliant), Compose `Canvas`.
- **Inferenza On-Device:** MediaPipe LLM Inference (`tasks-genai`) con modello quantizzato `Qwen2.5-0.5B-Instruct` (`.task`) incluso in `assets/models/` (estratto in `filesDir` al primo avvio) e rilascio memoria post-generazione; consigliati dispositivi >= 6 GB RAM.
- **Dati & Privacy:** nessuna API AI esterna; uniche chiamate di rete per generazione sono YouTube (`oEmbed`/IFrame) e `LRCLIB` (`GET` testo brano).
- **Offline-first:** libreria Preferiti, parsing ChordPro e diagrammi `Canvas` operano senza rete; mini-player disponibile solo online nel rispetto dei ToS YouTube (player visibile durante playback).
- **Fuori scope MVP:** autenticazione/sync cloud, trasposizione/capotasto, auto-scroll sincronizzato, editing manuale accordi, export PDF/social.

## Architettura directory e file principali
```text
riffendell/
├── .gitignore                        # Esclusione build, cache Gradle/IDE e pesi modelli locali
├── ARCH.md                           # Specifica architetturale sintetica del progetto
├── build.gradle.kts                  # Configurazione Gradle root e plugin
├── settings.gradle.kts               # Definizione modulo :app e repository dipendenze
├── gradle/libs.versions.toml         # Version catalog centralizzato
└── app/
    ├── build.gradle.kts              # Config Android (minSdk 26, targetSdk 35), Compose, Hilt, Room, Ktor, LLM SDK
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml   # Permessi INTERNET/ACCESS_NETWORK_STATE, RiffendellApp
        │   ├── assets/
        │   │   ├── chords_guitar.json # Dizionario offline voicing chitarra (tasti, dita, corde o/x, barre)
        │   │   └── models/            # Modello LLM quantizzato (.task) incluso nell'APK (non tracciato in Git)
        │   └── java/com/shuratt/riffendell/
        │       ├── RiffendellApp.kt  # Entry point Hilt (@HiltAndroidApp)
        │       ├── MainActivity.kt   # Single-Activity host Compose + tema Light/Dark
        │       ├── di/               # Moduli Hilt (NetworkModule, DatabaseModule, LlmModule, RepositoryModule)
        │       ├── domain/
        │       │   ├── model/        # Modelli puri: SongSheet, SheetSection, SheetLine, ChordLyricSegment, ChordVoicing
        │       │   ├── parser/       # YouTubeUrlParser, TitleNormalizer, ChordProParser
        │       │   └── repository/   # Contratti: SheetRepository, ChordDictionaryRepository, SheetGeneratorGateway
        │       ├── data/
        │       │   ├── local/
        │       │   │   ├── db/       # AppDatabase, SongDao, SongEntity (persiste ChordPro raw + metadati)
        │       │   │   ├── assets/   # AssetChordDictionaryDataSource (lettura chords_guitar.json)
        │       │   │   └── llm/      # ModelManager (storage/download modello), OnDeviceLlmEngine, LocalLlmSheetGateway
        │       │   ├── remote/
        │       │   │   ├── dto/      # OEmbedDto, LrcLibDto
        │       │   │   └── service/  # YouTubeOEmbedService, LrcLibService (Ktor)
        │       │   ├── network/      # ConnectivityObserver (Flow<Boolean> stato rete)
        │       │   └── repository/   # SheetRepositoryImpl, ChordDictionaryRepositoryImpl
        │       └── ui/
        │           ├── theme/        # Token colori, tipografia e forme minimali Apple-inspired
        │           ├── navigation/   # RiffendellNavHost e route type-safe (@Serializable)
        │           ├── components/   # ChordDiagramCanvas, ChordProFlowRenderer, YouTubeMiniPlayer
        │           ├── home/         # HomeScreen (input URL YouTube + stato modello + Preferiti), HomeViewModel
        │           └── sheet/        # SheetScreen (MiniPlayer + fascia accordi + testo ChordPro), SheetViewModel
        └── test/java/com/shuratt/riffendell/
            ├── domain/parser/        # Unit test YouTubeUrlParser, TitleNormalizer, ChordProParser
            └── ui/                   # Unit test ViewModel e stati UI
```
