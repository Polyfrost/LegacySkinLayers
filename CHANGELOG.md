# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Raised the minimum Fabric Loader version to 0.19.5
- Declared the Fabric Language Kotlin dependency the mod already needed
- Skins are no longer read back from the GPU when a player or player head first gets 3D layers, which could stall a frame
- With Argentum, player heads in menus with many different heads no longer rebuild geometry that is never drawn

### Fixed

- Fixed the game freezing when switching worlds or lobbies with player heads nearby

## [1.1.1] - 2026-12-24

### Changed

- Improved performance when many player heads are visible

## [1.1.0] - 2026-12-21

### Added

- Added support for Argentum's entity instancing (Argentum 1.3.2 or newer), which drew 3D layers and skulls flat before; the game no longer starts with older Argentum versions
- Added slider ranges to the numeric config options

### Changed

- The on/off switch now uses OneConfig's shared `skinlayers3d` toggle, so one switch on the mod card covers both this mod and modern 3D Skin Layers

### Removed

- Removed the "Enabled" config option, so skin layers are always on without OneConfig

### Fixed

- Saving `skinlayers.json` no longer drops keys this mod doesn't use, so settings modern 3D Skin Layers adds are kept
- Fixed 3D layers missing for skins that Sarcio had already freed after uploading them to the GPU
- Fixed FPS drops with many different skins nearby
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
