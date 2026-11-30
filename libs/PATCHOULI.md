# Patchouli compilation API

`patchouli-xplat-26.3-94+port.2.jar` is the unmodified developer artifact from
[gabmaybelle/patchouli v26.3-94+port.2](https://github.com/gabmaybelle/patchouli/releases/tag/v26.3-94%2Bport.2).

Upstream authors: Vazkii and williewillus; unofficial port: gabmaybelle.
License: CC BY-NC-SA 3.0; see [PATCHOULI-LICENSE](PATCHOULI-LICENSE).
Source: https://github.com/gabmaybelle/patchouli/tree/26.3

SHA-256: `206c9a2d74bae0e3a1a01cd2fad34414af03f374ba8489fe849e5a5a13d8574d`

Both loaders use this artifact as `compileOnly`; it must not be shaded or installed
as a player mod. Players install the corresponding Fabric / NeoForge release.
The port's Fabric release requires Fabric API >= 0.163.0; TLM's own version
baseline is intentionally unchanged. Installing Patchouli remains optional.
