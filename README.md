# Mero Files

An Android file manager built for Amr Hassan.

Mero Files is a fork of [Amaze File Manager](https://github.com/TeamAmaze/AmazeFileManager),
Copyright (C) 2014-2026 Arpit Khurana, Vishal Nehra, Emmanuel Messulam, Raymond Lai and
contributors, used under the GNU General Public License v3.0. The full licence is in
[LICENSE.txt](LICENSE.txt); every source file keeps its original copyright header.

Builds are made by GitHub Actions: push to the `mero` branch, or run the
"Build Mero Files APK" workflow by hand. The APK is the `mero-files-apk` artifact.

## Licensing

Mero Files is GPL-3.0, inherited from Amaze File Manager. Every source file keeps its original
copyright header and the full licence is in LICENSE.txt.

RAR archives are read with [junrar](https://github.com/junrar/junrar), which is under the
**UnRAR license** (Alexander Roshal), not a free-software licence. That licence allows the code to
be used in any software that handles RAR archives, free of charge, and allows distributing it inside
other software, provided the documentation and source state that the code may not be used to develop
a RAR-compatible archiver. Mero Files only unpacks RAR archives; it never creates them.

Consequences, recorded here so a later build does not quietly drop them:

- The UnRAR notice is carried in the app (About -> open source libraries -> "UnRAR license") and in
  `app/build.gradle` next to the dependency. Do not remove either while junrar is a dependency.
- Because of that licence the app cannot be published on F-Droid. It is distributed to its owner
  directly, which the licence permits.
- Upstream Amaze keeps junrar in its Play flavour only for this reason; Mero Files carries it in
  every flavour so RAR works in the build its owner installs.
