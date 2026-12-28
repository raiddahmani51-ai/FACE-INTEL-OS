# FACE INTEL CORE

Version: 1.0.0
Project: FACE INTEL OS

## Mission
Provide the foundation for FACE INTEL OS services.

## Core responsibilities
- System identity and version management
- Service lifecycle management
- Permission and security coordination
- System event handling
- Health and diagnostics
- Update coordination

## Architecture
- Core: system foundation
- Services: background system capabilities
- Security: permissions and protection
- Update: verified system updates
- Apps: built-in system applications
- Platform: Android and future AOSP integration

## Safety rules
- Never modify Android partitions from the app layer.
- Never install unsigned system updates.
- Keep user data separate from system files.
- Require explicit authorization for privileged operations.
- Support recovery and rollback for system updates.

## Current platform
- Device target: Infinix HOT 60i 4G (X6728)
- Android base: Android 15
- Architecture: ARM64
- Bootloader: Locked
- Current stage: Architecture and service foundation
