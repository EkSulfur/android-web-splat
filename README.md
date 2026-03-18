# Android WebSplat

An Android application that brings 3D Gaussian Splatting (3DGS) rendering to mobile devices using WebView, WebAssembly and web-splat.

## Overview

Android WebSplat is a minimal proof-of-concept app that demonstrates running web-splat's WebAssembly renderer inside an Android WebView. It loads 3DGS scene files (.npz) and renders them interactively using WebGPU.

**Key Technologies:**
- **Android Native Layer**: Kotlin + WebView
- **Resource Loading**: WebViewAssetLoader (secure local resource serving)
- **Rendering Core**: web-splat (Rust/WASM) with WebGPU
- **Target**: Android 12+ (API 31+) recommended

## Features

- **Local WASM Rendering**: Runs web-splat's high-performance 3D Gaussian Splatting renderer directly in Android WebView
- **WebGPU Support**: Leverages modern GPU acceleration via WebGPU API
- **Touch Interaction**: Full touch support for rotating, zooming, and navigating 3D scenes
- **Secure Asset Loading**: Uses WebViewAssetLoader instead of legacy `file://` protocol
- **Remote Debugging**: Chrome DevTools support for debugging WebView content

## Project Structure

```
android-web-splat/
├── app/
│   ├── build.gradle.kts              # App-level Gradle configuration
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml   # App manifest with permissions
│           ├── assets/               # Frontend assets
│           │   └── web-splat/
│           │       ├── index.html    # Frontend entry point
│           │       ├── web_splats.js # WASM glue code
│           │       ├── web_splats_bg.wasm  # WASM binary
│           │       └── scenes/
│           │           └── model.npz # Your 3DGS scene file
│           └── java/com/eksulfur/android_web_splat/
│               └── MainActivity.kt   # Main Activity with WebView setup
├── web-splat/                        # web-splat source (submodule)
│   ├── Cargo.toml
│   ├── build_wasm.sh                 # WASM build script
│   └── ...
├── build.gradle.kts                  # Project-level configuration
├── settings.gradle.kts               # Project settings
└── gradle/libs.versions.toml         # Dependency version catalog
```

## Prerequisites

### System Requirements
- Android Studio
- Android SDK with API 36
- JDK 11 or higher

### For Building WASM

**Note:** This repository already includes pre-built WASM files (`web_splats.js` and `web_splats_bg.wasm`), so you don't need to build them yourself to get started.

If you want to build from source:
- [Rust](https://rustup.rs/) toolchain
- wasm32 target: `rustup target add wasm32-unknown-unknown`
- wasm-bindgen-cli: `cargo install wasm-bindgen-cli`

### Device Requirements
- Android 12+ (API 31+) recommended
- Android System WebView 121+ (for WebGPU support)
- WebGPU-capable GPU

## Quick Start

### 1. Clone the Repository

```bash
git clone git@github.com:eksulfur/android-web-splat.git
cd android-web-splat

# Initialize and update submodules (web-splat)
git submodule update --init --recursive
```

### 2. Build the WASM Module

```bash
cd web-splat
./build_wasm.sh
```

This generates:
- `web-splat/public/web_splats.js`
- `web-splat/public/web_splats_bg.wasm`

### 3. Copy Assets to Android

The repository already includes the WASM files and a sample `.npz` scene file in `app/src/main/assets/web-splat/`.

If you want to use your own scene file, simply replace the existing one:

```bash
# Replace with your own 3DGS scene file
cp your_scene.npz app/src/main/assets/web-splat/scenes/model.npz
```

Or if you rebuilt the WASM module:

```bash
# Copy WASM files
cp web-splat/public/web_splats.js app/src/main/assets/web-splat/
cp web-splat/public/web_splats_bg.wasm app/src/main/assets/web-splat/
```

## Route Map

- [ ] Support .ply 3DGS format

## References

- [web-splat](https://github.com/KeKsBoTer/web-splat) - Original web-splat repository
- [WebGPU on Android](https://developer.chrome.com/docs/web-platform/webgpu) - Chrome WebGPU documentation
- [WebViewAssetLoader](https://developer.android.com/reference/androidx/webkit/WebViewAssetLoader) - Android documentation

## Acknowledgments

### web-splat

This project would not be possible without **[web-splat](https://github.com/KeKsBoTer/web-splat)** by [KeKsBoTer](https://github.com/KeKsBoTer). The web-splat project provides:

- **High-performance 3D Gaussian Splatting renderer** written in Rust
- **WebAssembly target support** enabling browser-based rendering
- **WebGPU integration** for modern GPU acceleration
- **NPZ format support** for efficient scene file loading

The WASM module (`web_splats_bg.wasm`) and JavaScript bindings (`web_splats.js`) are directly derived from the web-splat project. We are grateful to the author for making this impressive rendering technology open source.

### Other Contributors

- The Rust/WASM community for excellent tooling and documentation
- The Android WebView team for WebViewAssetLoader and modern WebView capabilities
- The WebGPU working group for bringing modern graphics APIs to the web
