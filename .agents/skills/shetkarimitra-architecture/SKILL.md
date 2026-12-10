---
name: shetkarimitra-architecture
description: >-
  Project-specific architecture and domain modeling guide for ShetkariMitra
  (KMP + Compose Multiplatform + Firebase). Use when designing features,
  data models, offline sync, family/business workspaces, or KMP module boundaries.
---

# ShetkariMitra Architecture & Domain Guide

## Platform & Target Boundaries
- **Shared UI & Logic (`shared/src/commonMain`)**: Domain models, use cases/repositories (interfaces), state management, Compose Multiplatform UI, Kotlin Serialization, Coroutines/Flow.
- **Platform Implementations (`androidMain`, `iosMain`, `jvmMain`, `jsMain`/`wasmJsMain`)**: Platform-specific Firebase SDK bindings, local persistence drivers, file/camera/notification APIs, and native navigation/permissions wrappers.
- Never import Android-only (`android.*`, `com.google.firebase.*` Android SDK) or iOS-only (`UIKit`, `Foundation`) packages inside `commonMain`.

## Multi-Tenant Family & Business Domain Separation
- **Family Workspace**: Top-level tenant containing `familyId`, members, and role-based permissions (`Owner`, `Admin`, `Member`, `Viewer` / business-scoped roles).
- **Business Workspaces**: Isolated domain modules scoped under a family (`businessId`, `businessType`: `AGRICULTURE`, `DAIRY`, `GOAT_SHEEP`, extensible for future verticals).
- **Cross-Cutting Capabilities**: Finance/ledger, reports, reminders, operational records, and offline-first sync queue with conflict-safe timestamps and user attribution.

## Verification Checklist
- Confirm every new dependency supports all active targets (Android, iOS) and does not block planned Desktop/Web targets.
- Keep business logic pure Kotlin in `commonMain` so it is unit-testable via `commonTest`.
- Pair any Firestore schema change with `firestore-rules-creation` / `firebase-security-rules-auditor` review.
