# برومبت إكمال مشروع لانشر الذكاء الاصطناعي — أعلى جودة

انسخ البرومبت الإنجليزي بالأسفل كاملاً والصقه في Codex أو في مساعد الذكاء الاصطناعي داخل Android Studio بعد فتح مشروع `android-ai-launcher`.

---

```
You are a senior Android engineer. Complete this project to production quality, highest quality available, free only.

PROJECT: android-ai-launcher — a complete Android launcher that turns the phone into a personal AI device, like the Muse device idea.
Stack: Kotlin 2.0.21, AGP 8.7.3, compileSdk/targetSdk 35, minSdk 26. Free dependencies only. No paid APIs, no paid libraries.

CURRENT STATE (already built, not yet compiled):
- MainActivity.kt — app grid via LauncherApps + search + mic button
- CharacterView.kt — animated character in the center (silent looping video if present, otherwise pulsing Canvas fallback)
- VoiceAssistant.kt — free SpeechRecognizer + TextToSpeech
- ChatGptVoiceBridge.kt — opens the installed ChatGPT app voice mode via Intent only
- HomeAccessibilityService.kt — watches window changes, basic version only
- activity_main.xml — Liquid Glass style UI, glass_card.xml, launcher_background.xml
- AndroidManifest.xml — HOME/DEFAULT + QUERY_ALL_PACKAGES + RECORD_AUDIO
- scripts/adb-inspect-phone.sh — ADB phone inspection script
- scripts/prepare-character-video.sh — FFmpeg script for a seamless silent 8s loop

YOUR JOB — finish everything, leave no TODO, no placeholder, no fake feature:
1. Audit every file. Fix all imports, missing resources, manifest errors, and Kotlin compile errors.
2. Polish the Liquid Glass UI: clean, simple, beautiful, fast. Animated character large in the center of the screen. App grid below, search on top, mic button clear.
3. Character video: implement a truly seamless silent loop with VideoView/ExoPlayer (free). If res/raw/character_loop.mp4 is missing, keep the animated fallback but make it beautiful and alive, not a static circle. Add the FFmpeg command in README for cutting a user video into a silent seamless loop.
4. Voice: complete VoiceAssistant — tap the character starts listening, SpeechRecognizer (Arabic + English), TextToSpeech replies, handles permission denied, no-network, and timeout gracefully. Keep the conversation in the foreground UI.
5. ChatGPT voice: complete ChatGptVoiceBridge — try to open ChatGPT voice mode via Intent, fall back to opening the ChatGPT app normally if the voice action changed, and always return to this launcher. Never claim an embedded ChatGPT voice — it is an app-to-app handoff. Document this honestly in README.
6. LauncherApps: complete app list, launch on tap, search filter, hide system bloat optionally, handle uninstall/reinstall refresh.
7. AccessibilityService: complete auto-return to the launcher home screen after a voice session ends, only after user consent, plus a clear manual toggle in settings. Do not do any forced action without consent.
8. Permissions: request RECORD_AUDIO at runtime, explain why, handle denial without crashing. Launcher must work as default HOME launcher.
9. BUILD: run ./gradlew assembleDebug on a LOCAL computer (do NOT build on a cloud VM where the Gradle daemon loopback is intercepted — that build fails there). Fix errors until the build succeeds. Deliver app-debug.apk.
10. Quality gate: no warnings that break the build, no dead code, no hardcoded secrets, no paid service. Test the manual flow: install APK, set as default launcher, grant mic, tap character, speak, launch an app, search, return home.

DELIVER:
- All fixed source files in place
- app-debug.apk built successfully
- A short report in Arabic: what you fixed, what you completed, APK path, and exact manual test steps on a real phone
- Update README.md and INSTALL-AR.md if anything changed

Work step by step, verify each file after editing, and do not stop at the first error — fix until assembleDebug passes.
```

---

## كيف تستعمله

1. ارفع ملفات المشروع إلى مستودع GitHub من متصفح الهاتف، مع تضمين `.github/workflows/build-apk.yml`.
2. ادفع الملفات إلى فرع `main` أو شغّل **Build debug APK** من تبويب **Actions**.
3. نزّل artifact `app-debug` من التشغيل الناجح، واستخرج APK وثبّته على الهاتف.
4. اتبع [دليل التثبيت العربي](INSTALL-AR.md) لاختيار اللانشر وضبط الأذونات.
