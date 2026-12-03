# Keep JNI and NCNN native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

-keep class com.orion.navigator.ai.NativeInference { *; }
-keep class com.orion.navigator.ai.DetectionResult { *; }
-keep class com.tencent.ncnn.** { *; }
