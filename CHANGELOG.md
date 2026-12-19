# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added support for Argentum's entity instancing (Argentum 1.3.1 or newer), which drew 3D layers and skulls flat before
- Added slider ranges to the numeric config options

### Changed

- The on/off switch now uses OneConfig's shared `skinlayers3d` toggle, so one switch on the mod card covers both this mod and modern 3D Skin Layers
- Raised the minimum Fabric Loader version to 0.19.5
- Declared the Fabric Language Kotlin dependency the mod already needed

### Removed

- Removed the "Enabled" config option, so skin layers are always on without OneConfig

### Fixed

- Saving `skinlayers.json` no longer drops keys this mod doesn't use, so settings modern 3D Skin Layers adds are kept
- Fixed 3D layers missing for skins that Sarcio had already freed after uploading them to the GPU
- Fixed small dark wedges at the edges of 3D layers

## [1.0.2] - 2026-12-02

### Added

- Added OneConfig mod toggle support

## [1.0.1] - 2026-10-11

### Changed

- Switched to OSL

## [1.0.0] - 2026-09-03

### Added

- Initial release of Legacy SkinLayers
