# YESMIN AI — Girlfriend Interface + Ultimate Systems Upgrade

## User decisions
- Interface: Female AI companion / girlfriend-style presentation (not a JARVIS HUD).
- Adult conversation: optional 18+ mode, disabled by default.
- Scope: all planned systems, delivered in safe, testable phases.

## Changes implemented in this source update
1. Home screen now presents YESMIN as a warm AI companion, with a companion status header, animated orb, greeting, voice/chat actions, quick launch chips, device status and AI model status.
2. Added persistent `adultAgeConfirmed` and `adultModeEnabled` settings using DataStore.
3. Added a self-attested 18+ confirmation dialog. Adult mode cannot be switched on until the user confirms 18+; turning the age confirmation off also turns adult mode off.
4. Updated the system prompt: adult mode allows respectful discussion of mature relationship topics and consensual adult intimacy, while retaining boundaries against minors, coercion and non-consensual acts. With adult mode off, romantic chat stays non-explicit.
5. Adult mode is opt-in and off by default. The current age check is self-attestation only, not robust identity/age verification; production distribution needs an appropriate age-assurance and legal/privacy review.

## Existing implemented foundations found in the supplied project
- Gemini API key storage (encrypted) and model listing/test controls.
- Text chat, local chat history and memory foundation.
- Android speech recognition / text-to-speech voice screen.
- Basic app launching, YouTube launching and selected quick commands.
- Coding and gaming guidance screens.
- Settings for assistant name, language, personality, model, temperature, token limit, streaming and memory.

## Ultimate feature roadmap and honest status
| System | Status in this source | Next engineering work |
|---|---|---|
| Female companion home interface | Updated foundation | Optional illustrated/3D avatar, animation states, accessibility polish |
| Girlfriend personality | Existing prompt foundation, improved | User-tunable boundaries, relationship memory controls |
| 18+ conversation mode | Basic opt-in toggle + prompt | Real age assurance appropriate to target markets, parental/underage safeguards, privacy review |
| Voice assistant | Basic tap-to-talk and TTS foundation | Streaming speech, interruption handling, selectable voices, foreground service only with clear consent |
| Wake word | Not implemented | Explicit opt-in, Android foreground-service design, battery/privacy controls |
| Android control | Partial: app/YouTube launch | User-approved intents for supported settings/actions; no stealth control |
| Accessibility / screen understanding | Not implemented | AccessibilityService only for user-enabled, policy-compliant assistive use; prominent disclosure and stop control |
| Autonomous agent | Not implemented | Planner + allowlisted tools + approval gates + action log + cancellation |
| Browser research | Not implemented | Secure backend/tool integration, source citations, domain restrictions |
| Coding agent | Guidance screen only | Sandboxed workspace, file diff review, build/test pipeline |
| Gaming assistant | Guidance screen only | Strategy/coaching and screenshot analysis; no cheating or prohibited gameplay automation |
| Gaming auto-play | Not implemented | Do not implement anti-cheat bypass or unattended play; only official/allowed APIs and user-authorized accessibility where permitted |
| Vision / image understanding | Not implemented | Image picker/camera consent and Gemini multimodal requests |
| Image/video generation | Not implemented | Provider integrations, quotas, content controls and secure key handling |
| Smart home | Not implemented | Home Assistant/Matter or vendor integrations with explicit account linking and confirmation |
| Calendar/reminders | Not implemented | Android Calendar/Alarm intents and runtime permissions |
| Files/documents | Not implemented | SAF document picker, scoped storage, user-selected files only |
| Multi-provider AI | Not implemented | Provider interface, per-provider secure credentials, capability-aware model selector |
| Offline mode | Not implemented | Local command parser and optional on-device model; clear offline capability limits |
| Backup/sync | Not implemented | Encrypted export/import and opt-in cloud sync |
| Plugin system | Not implemented | Signed/allowlisted tool registry, permissions, audit log and revocation |

## Recommended architecture for the remaining phases
- Presentation: Compose screens, navigation, companion avatar states and accessible controls.
- Domain: AssistantEngine, permission-aware command router, task planner, policy/consent checks.
- Data: DataStore preferences, Room chat/memory, encrypted secrets, provider adapters.
- Android bridge: narrow allowlisted intents and explicit runtime permission requests; never promise unsupported actions.
- Agent tools: typed tool contracts, preview-before-execute, per-action approval for sensitive operations, cancellation and audit history.
- AI providers: provider-neutral interface; Gemini remains the configured provider until another provider is implemented and tested.

## Build and verification
Run the repository's GitHub Actions workflow after uploading these changes. A successful previous build does not prove this new revision compiles. Review the new Actions run and tests before installing. Adult mode is a conversation preference, not a legal age-verification system.
