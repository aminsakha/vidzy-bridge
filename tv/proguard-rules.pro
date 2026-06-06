# General optimization settings
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions
-keepattributes InnerClasses,EnclosingMethod

# Prevent logging in release mode
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# Essential Android classes
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# Hilt & Dagger
-keep class dagger.hilt.android.internal.** { *; }
-keep class * implements dagger.hilt.internal.GeneratedComponent { *; }
-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel
-keepclassmembers class * { @dagger.hilt.android.lifecycle.HiltViewModel <init>(...); }

# Retrofit & Moshi
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-keep class com.squareup.moshi.** { *; }
-keepnames class com.squareup.moshi.** { *; }
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okio.**

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.Dao { *; }
-keep class * { @androidx.room.Entity *; }
-keep class * { @androidx.room.TypeConverters *; }

# Data models
-keepclasseswithmembers class ir.vidzy.tv.coreUi.model.** { *; }
-keepclasseswithmembers class ir.vidzy.data.model.** { *; }
-keepclasseswithmembers class ir.vidzy.domain.base.** { *; }
-keepclasseswithmembers class ir.vidzy.domain.model.** { *; }

# Media3 (ExoPlayer)
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Firebase & Play Services
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Project specific libraries
-keep class ir.cafebazaar.poolakey.** { *; }
-keep class com.github.alexzhirkevich.qrose.** { *; }
-keep class com.airbnb.lottie.** { *; }
-keep class com.facebook.shimmer.** { *; }

# Keep Serializable and Parcelable (Essential for navigation and data passing)
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

# Prevent removal of native methods
-keepclasseswithmembers class * {
    native <methods>;
}
