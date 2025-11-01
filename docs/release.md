git push --tags

# Release Process for Yarrand

This document describes the steps to prepare and publish a new release of Yarrand, including APK generation, renaming, and GitHub release management.

## 1. Prepare the environment

- Make sure you have installed:
  - JDK 17+
  - Android SDK
  - Gradle
  - [gh CLI](https://cli.github.com/) for managing GitHub releases

## 2. Update the version

- Edit `app/build.gradle.kts` and update `versionName` and `versionCode` as needed.
- Update any relevant documentation.

## 3. Build APKs

Use the Makefile to build and prepare the APKs:

```bash
make clean
make release-rename   # Builds and renames the release APK to yarrand-vX.Y.Z.apk
make debug-rename     # (Optional) Builds and renames the debug APK to yarrand-vX.Y.Z-debug.apk
```

## 4. Create the release tag

```bash
git tag -a vX.Y.Z -m "Release vX.Y.Z: <summary of changes>"

```

## 5. Create/update the release on GitHub

- Prepare the release notes using the information from the git log, comparing with the previous tag-
- Upload the renamed release APK:

```bash
gh release create vX.Y.Z yarrand-vX.Y.Z.apk --title "Yarrand vX.Y.Z" --notes-file release-notes.md
```

- If the release already exists and you want to update the APK:

```bash
gh release upload vX.Y.Z yarrand-vX.Y.Z.apk --clobber
```

## 6. Verify and publish

- Check that the GitHub release has the correct APK and complete notes
- Perform final tests on a real device

## 7. Checklist for each release

- [ ] Version updated in Gradle and docs
- [ ] README reviewed
- [ ] Release APK built and renamed
- [ ] Tag created and pushed
- [ ] Release created/updated on GitHub with APK and notes
- [ ] Final tests performed

---

This process ensures consistent, reproducible releases that are easy to install for users and collaborators.
