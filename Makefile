VERSION := $(shell grep versionName app/build.gradle.kts | head -1 | sed 's/.*"\([0-9.]*\)".*/\1/')

.PHONY: debug release debug-rename release-rename clean

debug:
	./gradlew assembleDebug --no-daemon

release:
	./gradlew assembleRelease --no-daemon

release-rename: release
	cp app/build/outputs/apk/release/app-release-unsigned.apk yarrand-v$(VERSION).apk

debug-rename: debug
	cp app/build/outputs/apk/debug/app-debug.apk yarrand-v$(VERSION)-debug.apk

clean:
	./gradlew clean
