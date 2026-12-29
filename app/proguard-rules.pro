# Liquid Glass Launcher ProGuard / R8 rules
-keepattributes *Annotation*
-keepclassmembers class com.liquidglass.launcher.data.** { *; }
-dontwarn androidx.compose.**
-dontwarn org.jetbrains.kotlin.**
