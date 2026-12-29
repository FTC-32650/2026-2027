# 🐝 BioBuzz — FTC Team #32650

**Robot code for the 2026–2027 FIRST Tech Challenge season.**

![FTC SDK](https://img.shields.io/badge/FTC%20SDK-12.0-orange)
![Language](https://img.shields.io/badge/language-Java-blue)
![Drivetrain](https://img.shields.io/badge/drivetrain-mecanum-green)
![Vision](https://img.shields.io/badge/vision-Limelight%203A-purple)

---

## 📍 Where we are

| Subsystem | Status | Notes |
|---|---|---|
| 🚗 Mecanum drive | ✅ Working | Robot-centric TeleOp on gamepad 1 |
| 🧲 Intake | ✅ Working | **Square** toggles it on and off |
| 🔄 Transfer | ✅ Working | **Cross** toggles it on and off |
| 🚀 Launcher | ✅ Working | **Circle** toggles it on and off |
| 📐 Launcher ramp | 🧪 Testing | REV Smart Robot Servo V2 (`rampServo`); **D-pad Up** = forward (small balls), **D-pad Down** = back (big balls) |
| 🧭 Flywheel position | 🧪 Testing | Magnet sensor test OpMode (`Flywheel Position Test`) |
| 🎯 Turret | 🧪 Testing | Auto-calibrates forward on TeleOp START via `mag_switch` (bounded sweep), manual D-pad control, magnet-sensor test (`Turret Alignment`), and Limelight AprilTag aiming (`Turret AprilTag Aim`) |
| 🎯 Auto-aim | 🧪 Testing | Shared `TurretAimer` helper aims the turret CRServo at AprilTags (used in `Turret AprilTag Aim` and `Blue Park + Turret Aim`). Older `AprilTagAlignerBlue` is commented out in TeleOp. |
| 👁️ Limelight vision | 🧪 Testing | Pollen tracking (pipeline 1) and AprilTags (pipeline 2) |
| 🗺️ Pedro Pathing | 🔧 Tuning | Pinpoint odometry + Foresight follower; in Gradle and compiling, tuned values saved |
| 🤖 Autonomous routines | 🧪 Testing | `red_park`, `Blue Park`, and `Blue Park + Turret Aim` (need on-robot testing) plus vision test OpModes |

---

## 🎮 OpModes

These show up on the Driver Station.

### TeleOp
| Name | File | What it does |
|---|---|---|
| **Mecanum Drive Robot Centric** | `MecanumDrive.java` | Main driving code; auto-homes the turret forward on START using `mag_switch` (non-blocking, D-pad cancels). See the controls below. |
| **Turret Alignment** | `TurretAlignment.java` | Auto-aligns the turret forward using the AndyMark magnetic sensor on **Cross (✕)**; **Circle (◯)** cancels and **D-pad Left/Right** turns manually. |
| **Turret AprilTag Aim** | `TurretAprilTagAim.java` | Aims the turret at a visible AprilTag using `TurretAimer`. **D-pad Left/Right** provides manual override. |
| **Flywheel Position Test** | `FlywheelPosition.java` | Shows on telemetry whether the magnet (hall-effect) sensor `mag_switch` sees the magnet. |
| **Ramp Servo Tuner** | `RampServoTuner.java` | Centers `rampServo` at `0.50` for physical zeroing and nudges by `±0.01`/`±0.05` to calibrate small-ball and big-ball positions. |
| **Servo Test** | `ServoTest.java` | Toggles a test servo (`servo`) between `0.0` and `1.0` when **Triangle** is pressed. |

**Controls (gamepad 1 — `Mecanum Drive Robot Centric`)**

| Input | Does |
|---|---|
| Left stick | Drive forward/back and strafe |
| Right stick (X) | Turn |
| **Square** | Toggle the intake on/off |
| **Cross** | Toggle the transfer on/off |
| **Circle** | Toggle the launcher on/off |
| **D-pad Left / Right** | Hold to rotate the turret manually (also cancels startup homing), release to stop |
| **D-pad Up / Down** | Move launcher ramp forward (small balls) / back (big balls) |

### Autonomous
| Name | File | What it does |
|---|---|---|
| **red_park** | `pedro/red_park.java` | Pedro Pathing red-alliance park path (needs testing). |
| **Blue Park** | `pedro/blue_park.java` | Pedro Pathing blue-alliance park path (needs testing). |
| **Blue Park + Turret Aim** | `pedro/BlueParkAim.java` | Runs the Blue Park path while continuously aiming the turret at a visible AprilTag via `TurretAimer` (needs testing). |

### Autonomous (tests)
| Name | File | What it does |
|---|---|---|
| **PollenTrackingTest** | `PollenTrackingTest.java` | Finds a game piece with the Limelight, drives toward it, and runs the intake once it's close. |
| **AprilTagTrackerBlue** | `AprilTagTrackerBlue.java` | Turns to center the largest AprilTag, then drives toward it and stops once it's close. Start of blue-alliance scoring logic. |
| **LimelightTest** | `LimelightTest.java` | Just prints what the Limelight sees (TX, TY, area) to telemetry. Good for checking the camera. |

### Helper classes (not OpModes)
| Class | File | What it does |
|---|---|---|
| **TurretAimer** | `TurretAimer.java` | Shared non-blocking Limelight 3A AprilTag turret-aiming helper (tuning constants in one place). Used by `TurretAprilTagAim` and `BlueParkAim`. |
| **AprilTagAlignerBlue** | `AprilTagAlignerBlue.java` | Older Limelight auto-aim stub; currently commented out in `MecanumDrive.java` and not active. Not the same thing as `AprilTagTrackerBlue`. |

### Pedro Pathing tuners
Found in `pedro/Tuning.java`: **Mecanum Tuner**, **Pinpoint Tuner**, **Foresight Tuner**, and **Tests** (hold, line, and curve tests).

---

## 🔌 Hardware config names

The names in the Robot Controller config **must match these exactly**.

| Device | Config name | Port |
|---|---|---|
| Front left motor | `left_front` | 0 |
| Back left motor | `left_back` | 1 |
| Front right motor | `right_front` | 2 |
| Back right motor | `right_back` | 3 |
| Intake motor | `intake` | — |
| Transfer motor | `transfer` | — |
| Launcher motor | `launcher` | — |
| Turret CRServo *(continuous-rotation mode)* | `turretServo` | — |
| Launcher ramp servo *(standard/position mode)* | `rampServo` | — |
| Test servo (`Servo Test` only) | `servo` | — |
| Limelight 3A | `limelight` | — |
| goBILDA Pinpoint | `pinpoint` | — |
| Magnet sensor (digital — turret forward homing & flywheel test) | `mag_switch` | — |

**Limelight pipelines:** `1` = pollen / game piece · `2` = AprilTags

---

## 📁 Where the code lives

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
├── MecanumDrive.java          ← main TeleOp
├── TurretAimer.java           ← shared Limelight AprilTag turret-aiming helper
├── TurretAprilTagAim.java     ← TeleOp test: AprilTag turret aiming
├── TurretAlignment.java       ← TeleOp test: turret auto-alignment with magnet sensor
├── FlywheelPosition.java      ← flywheel magnet sensor test
├── RampServoTuner.java        ← launcher ramp servo zeroing & endpoint tuner
├── ServoTest.java             ← simple servo toggle test
├── AprilTagAlignerBlue.java   ← older auto-aim stub (commented out in TeleOp)
├── PollenTrackingTest.java    ← vision: drive to game piece
├── AprilTagTrackerBlue.java   ← vision: drive to AprilTag
├── LimelightTest.java         ← vision: camera check
└── pedro/
    ├── Constants.java         ← drive, odometry & follower settings
    ├── Tuning.java            ← list of tuner OpModes
    ├── red_park.java          ← red-alliance park auto
    ├── blue_park.java         ← blue-alliance park auto
    ├── BlueParkAim.java       ← blue park auto + live turret aiming
    └── procedures/            ← tuner code
```

Everything outside `TeamCode/` is the official FTC SDK — don't edit it.

---

## 🚀 Getting started

1. Install [Android Studio](https://developer.android.com/studio).
2. Clone this repo and open the folder in Android Studio.
3. Wait for Gradle to sync.
4. Plug in the Control Hub (or connect over Wi-Fi) and press **Run ▶**.

Building from the command line (needs the Android SDK and `ANDROID_HOME` set):

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties     # only if local.properties is missing
./gradlew --no-daemon -q --max-workers=1 :TeamCode:compileDebugJavaWithJavac   # quick compile check
./gradlew --no-daemon -q --max-workers=1 assembleDebug                         # full Robot Controller APK
```

If the first build fails with HTTP 429 from Maven Central, just run it again.

---

## 🤖 Working with Agents

`AGENTS.md` has the build steps, config names and coding rules for the repo. `agents/` adds four agent helpers: **ftc-reviewer** (reviews code changes), **repo-explorer** (finds where things are), **doc-writer** (docs) and **test-writer** (tests for logic that doesn't need hardware).

---

## ⚠️ Known issues

- **`turretServo` must be programmed to continuous-rotation mode.** In standard (position) mode, `setPower(0)` means "go to center", so the turret snaps back on D-pad release.
- **`TurretAimer` tracks any largest visible AprilTag** when `TARGET_TAG_ID = -1` (default in `TurretAprilTagAim` and `BlueParkAim`), including red-alliance tags.
- **`AprilTagTrackerBlue` follows any AprilTag**, red-alliance ones included, not just blue.
- **`AprilTagAlignerBlue` is currently commented out in `MecanumDrive.java`.** If re-enabled, `align()` is still a stub and it reads `BlocksOpModeCompanion.hardwareMap` instead of the TeleOp's `hardwareMap`, which would likely crash during init.
- **`mag_switch` is shared in config** between `MecanumDrive.java`, `TurretAlignment.java`, and `FlywheelPosition.java`.

---

## ✅ To do

- [x] Add Pedro Pathing to Gradle
- [x] Fix AprilTag tracking (turning and stopping)
- [x] Give the launcher a button again (**Circle**)
- [x] Add transfer toggle (**Cross**)
- [x] Build initial turret code (manual control, magnet alignment, and AprilTag aiming)
- [ ] Test `red_park`, `Blue Park`, `Blue Park + Turret Aim`, and turret OpModes on the robot
- [ ] Integrate `TurretAimer` into `MecanumDrive` TeleOp (optional auto-aim button alongside manual D-pad)
- [ ] Only track blue-alliance AprilTags
- [ ] Expand autonomous routines beyond parking + aiming
- [ ] Field-centric drive option

---

<sub>Built on the [FTC Robot Controller SDK](https://github.com/FIRST-Tech-Challenge/FtcRobotController) v12.0.</sub>
