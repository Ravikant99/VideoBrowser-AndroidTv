# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Keep ViewModels and their factories
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.ViewModelProvider$Factory {
    <init>(...);
}
-keep class com.ravi.videobrowser.viewmodel.** { *; }
-keep class com.ravi.videobrowser.repository.** { *; }

# Keep Fragment constructors and methods
-keepclassmembers class * extends androidx.fragment.app.Fragment {
    public <init>(...);
    *** getViewModelFactory();
}

# Keep Kotlin metadata for ViewModels
-keep class kotlin.Metadata { *; }
-keepattributes *Annotation*

# Keep ExoPlayer classes
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep data classes
-keep class com.ravi.videobrowser.model.** { *; }

# Keep lambda expressions used in Fragment ViewModels
-keepclassmembers class * extends androidx.fragment.app.Fragment {
    synthetic <methods>;
}

# Prevent obfuscation of ViewBinding classes
-keep class * extends androidx.viewbinding.ViewBinding {
    <init>(...);
    public static * inflate(...);
    public static * bind(...);
}