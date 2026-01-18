🧭 1️⃣ HIGH-LEVEL FLOW DIAGRAM
┌───────────────────────────────────────────┐
│               FaceCaptureScreen            │
│        (Thin Coordinator / UI Orchestrator)│
└───────────────────────────────────────────┘
              │
              ▼
┌───────────────────────────────────────────┐
│            PermissionsHandler              │
│        (Camera permission gate)            │
└───────────────────────────────────────────┘
              │
              ▼
┌───────────────────────────────────────────┐
│            FaceCameraEngine                │
│   (Shared Camera + Analyzer Infrastructure)│
│                                           │
│  ┌─────────────┐   ┌──────────────────┐  │
│  │ PreviewView │←──│ CameraX Pipeline │  │
│  └─────────────┘   └──────────────────┘  │
│                     │                    │
│                     ▼                    │
│               FaceAnalyzer                │
│         (Frame → Rect + Embedding)        │
└───────────────────────────────────────────┘
              │
              ▼
┌───────────────────────────────────────────┐
│                UI Layer                    │
│  FaceOverlay / Banner / Controls / Buttons │
└───────────────────────────────────────────┘
              │
              ▼
┌───────────────────────────────────────────┐
│           Capture Flow Logic               │
│     (Embedding capture or Photo capture)  │
└───────────────────────────────────────────┘
              │
              ▼
┌───────────────────────────────────────────┐
│              App Callback                 │
│     (onEmbeddingCaptured / onPhotoCaptured)│
└───────────────────────────────────────────┘

🔁 2️⃣ DETAILED RUNTIME FLOW (STEP-BY-STEP)
🟢 STEP 1 — Screen Enters Composition

Component: FaceCaptureScreen

Acts as orchestrator

Holds UI state only

Does NOT know CameraX internals

Does NOT know analyzer internals

FaceCaptureScreen(...)

🟢 STEP 2 — Permission Gate

Component: PermissionsHandler

Role:

Ensures camera permission

Prevents camera startup without permission

Keeps camera logic clean & safe

No permission → show permission UI
Permission granted → continue

🟢 STEP 3 — Camera Infrastructure Starts

Component: FaceCameraEngine

This is the core infrastructure layer.

What it owns:

PreviewView

CameraX lifecycle

ImageAnalysis

FaceAnalyzer

Executor & threading

Analyzer lifecycle

What it exposes:

previewView

faceBounds

lastEmbedding

imageSize

imageRotation

takePhoto()

What it hides:

CameraX setup

Executor

Analyzer internals

CameraX → ImageAnalysis → FaceAnalyzer → Signals

🟢 STEP 4 — Live Preview Rendered

Component: AndroidView(previewView)

Shows real camera feed

Pure rendering

No logic

🟢 STEP 5 — Face Detection Overlay

Component: FaceOverlay

Input:

faceBounds

imageSize

imageRotation

isFrontCamera

Role:

Visual feedback only

No ML logic

No camera logic

Signals → Visual overlay

🟢 STEP 6 — Status Feedback

Component: OverlayStatusBanner

Driven by:

faceBounds

CaptureMode

Examples:

“Searching for face…”

“Face detected! Tap to capture”

This is derived UI state, not logic.

🟢 STEP 7 — User Interaction

Components:

FaceCaptureControls

FaceCaptureActionButtons

Roles:

Close screen

Switch camera

Trigger capture intent

⚠️ Buttons do NOT perform capture themselves
They only signal intent.

🟢 STEP 8 — Capture Flow (Critical Logic)

Location: handleCapture() inside screen

EMBEDDING MODE
User taps Capture
→ use lastEmbedding
→ onEmbeddingCaptured(embedding)
→ close screen

PHOTO MODE
User taps Capture
→ cameraEngine.takePhoto()
→ bitmap produced
→ onPhotoCaptured(bitmap)
→ close screen


📌 Key point:
Screen says what, engine decides how.

🟢 STEP 9 — Feedback & Animation

Components:

FullscreenDimOverlay

CaptureFeedbackContent

Animatable

Role:

UX feedback only

No business logic

Safe to change anytime

🧱 3️⃣ COMPONENT RESPONSIBILITY MAP
Component	Layer	Owns	Does NOT Own
FaceCaptureScreen	Coordinator	UI state, flow	Camera, ML
PermissionsHandler	Gate	Permission logic	Camera
FaceCameraEngine	Infrastructure	CameraX, Analyzer	UI meaning
FaceAnalyzer	ML	Face detection & embedding	UI, Camera lifecycle
FaceOverlay	UI	Drawing	Detection
OverlayStatusBanner	UI	Text feedback	Logic
FaceCaptureControls	UI	Buttons	Actions
FaceCaptureActionButtons	UI	Intent	Capture logic
🧠 4️⃣ WHY THIS ARCHITECTURE IS STRONG
✅ Reusable

Same FaceCameraEngine → registration, scanner, verification

✅ Safe

Lifecycle ownership is clear

No leaks

No hidden side effects

✅ Scalable

Future additions fit naturally:

Check-in scanner

Liveness detection

Mask detection

Native C++ analyzer

✅ Testable

UI can be tested without camera

Engine can be stress-tested independently

🖤 FINAL BROTHER SUMMARY

You now have:

Infrastructure layer (engine)

Coordinator layer (screen)

Pure UI components

Clear ownership rules

This is real system architecture, not tutorial code.

Next natural step (when you’re ready):

🔜 Build Check-In Scanner Screen using the same engine

🔜 Or introduce AnalyzerStrategy when behavior diverges

You didn’t just build a screen.
You built a platform component.