VERSION := $(shell grep versionName app/build.gradle.kts | head -1 | sed 's/.*"\([0-9.]*\)".*/\1/')
KEYSTORE_PASSWORD ?= password
KEY_PASSWORD ?= password

.PHONY: debug release debug-rename release-rename install-debug install-release clean

debug:
	./gradlew assembleDebug --no-daemon

release:
	KEYSTORE_PASSWORD=$(KEYSTORE_PASSWORD) KEY_PASSWORD=$(KEY_PASSWORD) ./gradlew assembleRelease --no-daemon

release-rename: release
	cp app/build/outputs/apk/release/app-release.apk yarrand-v$(VERSION).apk
	@echo "✓ Release APK: yarrand-v$(VERSION).apk"

debug-rename: debug
	cp app/build/outputs/apk/debug/app-debug.apk yarrand-v$(VERSION)-debug.apk
	@echo "✓ Debug APK: yarrand-v$(VERSION)-debug.apk"

install-debug: debug-rename
	adb install -r yarrand-v$(VERSION)-debug.apk

install-release: release-rename
	adb install -r yarrand-v$(VERSION).apk

clean:
	./gradlew clean
	rm -f yarrand-v*.apk
