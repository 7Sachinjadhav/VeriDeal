# VeriDeal — Capability-to-Contract B2B SaaS Platform

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material_Design_3-7C3AED)](https://m3.material.io/)
[![Firebase](https://img.shields.io/badge/Backend-Firebase_Firestore_%26_Auth-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![License](https://img.shields.io/badge/Hackathon-RG_HACKFEST_2026-blue)](https://github.com/7Sachinjadhav/VeriDeal)

> **"Verified Capabilities. Transparent Proposals. Trusted Agreements."**  
> Problem Statement: **FS-PS03 – Capability-to-Contract B2B SaaS Platform** (RG HACKFEST 2026)

---

## 📌 Executive Summary

**VeriDeal** is an enterprise-grade native Android B2B SaaS platform that seamlessly connects software engineering agencies (*Service Providers*) with enterprise clients (*Business Buyers*). 

Traditional IT procurement is plagued by inflated CVs, endless email revision loops with static PDFs, and zero post-signature file integrity. VeriDeal unifies the entire procurement lifecycle into a single audited workflow:
1. **Audited Digital Identity:** Agencies showcase verified skills backed by real project evidence and case studies.
2. **Modular Proposal Generation:** Proposals are built using standardized LEGO-style service blocks with dynamic math and native vector A4 PDF generation.
3. **Real-Time Collaboration:** Shared Digital Deal Room with live Firestore event streaming, revision requests, and side-by-side **Version 1 vs Version 2 Diffing**.
4. **Cryptographic Sign-Off:** Simulated 6-digit OTP verification + on-device **SHA-256 contract fingerprinting** with live tamper detection.

---

## 🏛️ System Architecture

VeriDeal is engineered strictly following **Clean Architecture** and **MVVM** design principles with reactive `StateFlow` streams and an offline-first repository pattern.

```mermaid
graph TD
    subgraph Presentation_Layer["Presentation Layer (Jetpack Compose & Material 3)"]
        UI_Provider["Provider Workspace<br/>(Passport, Blocks, Proposal Wizard)"]
        UI_Buyer["Buyer Workspace<br/>(RFP Matcher, Deal Room, Contract Vault)"]
        UI_Auth["Authentication & Onboarding<br/>(Firebase Auth & Role Selector)"]
    end

    subgraph Domain_Layer["Domain & Business Logic Layer (Clean MVVM)"]
        RFP_Engine["Requirement Matcher Engine"]
        Diff_Engine["Proposal Version Diffing (v1 vs v2)"]
        Crypto_Engine["SHA-256 Digest & OTP Engine"]
        Pdf_Engine["Native A4 PdfDocument Generator"]
    end

    subgraph Data_Layer["Data & Repository Layer (StateFlow Reactive Sync)"]
        Repo["AppRepository (Single Source of Truth)"]
        Cache["Local Persistence Manager (JSON Fallback)"]
    end

    subgraph Cloud_Layer["Cloud Backend (Firebase Ecosystem)"]
        Auth["Firebase Authentication (User Isolation)"]
        Firestore["Cloud Firestore (Real-Time Snapshot Listeners)"]
        Storage["Firebase Storage (Evidence Attachments)"]
    end

    UI_Provider --> Repo
    UI_Buyer --> Repo
    UI_Auth --> Repo
    Repo --> RFP_Engine
    Repo --> Diff_Engine
    Repo --> Crypto_Engine
    Repo --> Pdf_Engine
    Repo --> Cache
    Repo --> Cloud_Layer
```

---

## 🔄 End-to-End B2B Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Agency as Service Provider (PixelCraft Studios)
    actor Cloud as Cloud Firestore & Auth
    actor Buyer as Business Buyer (FreshMart Global)

    Agency->>Cloud: 1. Setup Capability Passport with verified evidence & case studies
    Buyer->>Cloud: 2. Submit RFP query ("Mobile shopping app with cloud backend & push")
    Cloud-->>Buyer: 3. Intelligent Matcher scores 96% compatibility & suggests service blocks
    Agency->>Cloud: 4. Construct Proposal v1 ($3,600) via 6-Step Wizard & export vector PDF
    Buyer->>Cloud: 5. Review v1 in Deal Room & request milestone terms adjustment
    Agency->>Cloud: 6. Issue revised Proposal v2 ($3,780) with side-by-side Visual Diff
    Buyer->>Cloud: 7. Authenticate sign-off via Simulated 6-Digit OTP
    Cloud-->>Buyer: 8. Lock SHA-256 fingerprint in immutable Contract Vault with live Tamper Detection
```

---

## 🚀 Key Features by Phase

### Phase 0: Design System & Dual Workspaces
- Enterprise palette: Navy (`#14213D`), Blue (`#2457A6`), Teal (`#0F766E`), Surface White (`#FFFFFF`).
- One-tap workspace switcher in the top app bar between **Provider** and **Buyer** personas.
- Material Design 3 cards, stat badges, and phone-friendly responsive layouts.

### Phase 1: Firebase Authentication & Organization Onboarding
- Real email/password registration with validation, forgot password dialog, and session restoration.
- Email verification gate with real-time reload status check and demo instant-bypass.
- Dual onboarding: **Service Provider (Agency)** vs. **Business Buyer (Client)**.
- Atomic Firestore creation of organization profile and owner membership with strict user isolation rules.
- 1-click Fast-Track demo access for hackathon judging evaluation.

### Phase 2: Capability Passport & Verification Integrity
- Agency profile editor: Company name, description, website, size, location, and verified trust score.
- **Strict Verification Taxonomy:**
  - `SELF_DECLARED`: Internal claims (strictly 0 evidence files allowed).
  - `EVIDENCE_BACKED`: Linked to project artifacts and repository proof.
  - `VERIFIED`: Audited skills with verified evidence counts.
- Google Cloud & Meta certification management with credential IDs.
- Buyer-facing public preview mode.

### Phase 3: Case Studies & Reusable Service Blocks
- Project portfolio detailing Problem Statement, Solution Delivered, and Measurable Outcomes (*e.g., +310% mobile order growth for FreshMart*).
- LEGO-style service blocks with transparent unit pricing, duration, deliverables, and prerequisites.

### Phase 4: Intelligent Proposal Builder & PDF Generation
- Guided 6-step proposal creation wizard:
  1. *Project Details* (Client selection, timeline)
  2. *Service Blocks* (Interactive `+` / `-` quantity adjusters)
  3. *Scope of Work* (Objectives, deliverables, exclusions)
  4. *Commercial Terms* (Payment milestones, revision policy, warranty)
  5. *Pricing & Tax Breakdown* (Subtotal, customizable discount %, tax %, grand total)
  6. *Review & Export* (Snapshotting immutable **Version 1** and exporting native vector A4 PDF).

### Phase 5: Buyer Discovery & Intelligent Requirement Matcher
- Deterministic token matcher + AI advisory notes scoring agency compatibility.
- Suggests matching reusable service blocks and identifies skill gaps transparently.
- Received Proposals Inbox for enterprise procurement review.

### Phase 6: Digital Deal Room & Version Diff Viewer
- Real-time shared messaging channel synchronized with Cloud Firestore snapshot listeners.
- Structured revision requests.
- **Side-by-Side Visual Diff Viewer:** Compares Version 1 ($3,600) vs Version 2 ($3,780), highlighting exact scope additions and price deltas.

### Phase 7: Simulated OTP Approval Workflow
- Generates 6-digit OTP verification code with 60-second countdown timer and attempt-limiting safeguard.
- Automatically transitions proposal status to `APPROVED` and records immutable audit metadata.

### Phase 8: SHA-256 Contract Integrity & Live Tamper Detection
- Generates a deterministic cryptographic SHA-256 fingerprint for the executed contract.
- **Live Tamper Simulation:**
  - Tapping *"Simulate File Tampering"* modifies document bytes in real-time, immediately alerting with `CONTENT_MISMATCH_DETECTED`.
  - Tapping *"Restore Original"* re-validates the authentic hash to confirm cryptographic `VERIFIED_INTEGRITY`.

---

## 🛠️ Technology Stack

| Component | Technology | Description |
|---|---|---|
| **Language** | Kotlin 2.0.21 | Modern type-safe programming language |
| **UI Toolkit** | Jetpack Compose | Declarative UI framework with Compose BoM 2024.11.00 |
| **Design System** | Material Design 3 | Enterprise Navy/Teal design tokens |
| **Architecture** | Clean Architecture + MVVM | StateFlow reactive streams & Coroutines |
| **Cloud Database** | Cloud Firestore | Real-time snapshot event streams & offline fallback |
| **Authentication** | Firebase Authentication | Token-based auth & user isolation rules |
| **Cloud Storage** | Firebase Storage | Evidence artifacts & PDF storage |
| **Cryptography** | Java MessageDigest | Deterministic SHA-256 hashing |
| **PDF Engine** | Android `PdfDocument` | Zero-dependency on-device vector A4 generation |

---

## 🧪 Testing & Verification

The project includes an exhaustive unit test suite achieving a **100% pass rate**:

```bash
./gradlew test --no-daemon
```

- `PhaseZeroVerificationTest`: Theme tokens, colors, navigation setup.
- `PhaseOneAuthVerificationTest`: Registration, login validation, owner role assignment, session restoration.
- `PhasesTwoThreeFourVerificationTest`: Verification taxonomy, LEGO block calculations, proposal math.
- `PhasesFiveSixSevenEightVerificationTest`: RFP matcher, Deal Room messaging, simulated OTP, SHA-256 tamper detection.

---

## 📦 Build & Installation

### Prerequisites
- Android Studio Ladybug / Meerkat (or JDK 17 / 21)
- Android SDK API 35 (Min SDK: 26)

### Building the Debug APK
```bash
# Clone the repository
git clone https://github.com/7Sachinjadhav/VeriDeal.git
cd VeriDeal

# Compile and assemble debug APK
./gradlew assembleDebug --no-daemon
```
The output APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk` (~22.9 MB).

---

## 📊 Presentation & Pitch Resources
- **PowerPoint Presentation:** [`VeriDeal_Pitch_Deck.pptx`](./VeriDeal_Pitch_Deck.pptx) *(8 executive slides with 5-minute timing cues)*
- **Presentation Script & Q&A:** Located in the project documentation directory.

---

## 👥 Authors
Developed for **RG HACKFEST 2026** by the **VeriDeal Engineering Team**.
