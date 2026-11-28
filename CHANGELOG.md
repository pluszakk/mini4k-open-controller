# Changelog

## 0.1.0 - 2026-11-27

### Added
- `duml` library: CRC-8/CRC-16, packet decoder and builder, stream parser that tolerates noise and split reads. Tests use a published real packet.
- "Mini4K USB Sniffer" Android app (read only): detects the controller as a USB accessory or USB device, records raw bytes to a text file, shows live DUML statistics and a plain-language verdict, shares the capture file.
- GitHub Actions: runs tests, builds the APK and publishes it as the `latest` release on `main`.
- Test instructions in Polish.

## 0.2.0 - 2026-11-28

### Added
- `LogicLink` framing (accessory-mode outer wrapper `55 CC 49 57 | len | 00 00 | DUML`), confirmed on a real Mini 4K capture.
- `SafeQueries`: a single allowlisted choke point for anything the app transmits. Only a get-version query (General/0x01) can be built; a flight/motor/gimbal/camera command cannot. Unit tested.
- Optional, opt-in "query mode" in the app: sends only get-version queries to find out whether the controller answers and starts pushing flight telemetry. Default remains pure listening.
- Protocol notes: observed Mini 4K command ids; internal model code WM231 (= Mini 2 SE).
