# TV ProGuard Rules for Vidzy

# Keep attributes
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Essential Android classes
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# Hilt & Dagger
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
}
-keep @dagger.hilt.android.AndroidEntryPoint class *
-keep @dagger.hilt.EntryPoint class *
-keep interface * extends dagger.hilt.internal.GeneratedComponent { *; }
-keep class dagger.hilt.android.internal.** { *; }

# Retrofit & OkHttp
-keep interface ir.vidzy.data.api.** { *; }
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okio.**

# Room Database
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.Dao { *; }
-keep @androidx.room.Entity class *
-keep class **_Impl { *; }

# Data models & Gson
-keep class ir.vidzy.core.data.** { *; }
-keep class ir.vidzy.core.domain.** { *; }
-keep class ir.vidzy.tv.common.model.** { *; }
-keep class ir.vidzy.data.model.** { *; }
-keep class ir.vidzy.domain.base.** { *; }
-keep class ir.vidzy.domain.model.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Media3 (ExoPlayer)
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Firebase & Play Services
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Third-party SDKs
-keep class ir.cafebazaar.poolakey.** { *; }
-keep class com.github.alexzhirkevich.qrose.** { *; }
-keep class io.github.alexzhirkevich.qrose.** { *; }
-keep class com.airbnb.lottie.** { *; }
-keep class com.facebook.shimmer.** { *; }

# Parcelable & Serializable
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

# Preserve native methods
-keepclasseswithmembers class * {
    native <methods>;
}

-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
