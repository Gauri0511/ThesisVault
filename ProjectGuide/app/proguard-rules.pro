# ProjectGuide maps Firestore documents manually (no reflection-based toObject),
# so no model keep rules are needed. Firebase/Compose ship their own consumer rules.
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.projectguide.app.worker.** { *; }
-keep class com.projectguide.app.service.** { *; }
