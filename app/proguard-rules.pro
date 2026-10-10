# Application ProGuard Rules for Vidzy

# Keep attributes required for reflection, annotations, generics, and stack traces
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Android components instantiated by the system
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class com.android.vending.licensing.ILicensingService
-dontnote com.android.vending.licensing.ILicensingService

# Keep Custom Views instantiated from XML
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
}

# Preserve native method names
-keepclasseswithmembers class * {
    native <methods>;
}

# Preserve R class fields if accessed via reflection
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Preserve Enum methods
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve Parcelable and Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Project Data & Domain Models
-keep class ir.vidzy.core.data.** { *; }
-keep class ir.vidzy.core.domain.** { *; }
-keep class ir.vidzy.app.model.** { *; }
-keep class ir.vidzy.data.model.** { *; }
-keep class ir.vidzy.domain.base.** { *; }
-keep class ir.vidzy.domain.model.** { *; }
-keep class ir.vidzy.tv.common.model.** { *; }

# Keep all Gson @SerializedName fields
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Retrofit
-keep interface ir.vidzy.data.api.** { *; }
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# OkHttp & Okio
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontnote okhttp3.**
-dontwarn okio.**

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

# Room Database
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.Dao { *; }
-keep @androidx.room.Entity class *
-keep class **_Impl { *; }
-dontwarn androidx.room.paging.**

# Media3 (ExoPlayer)
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Glide & Coil
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep class com.bumptech.glide.GeneratedAppGlideModuleImpl
-dontwarn com.bumptech.glide.**

# Third-party SDKs
-keep class io.adtrace.sdk.** { *; }
-keep class com.github.cafebazaar.poolakey.** { *; }
-keep class ir.cafebazaar.poolakey.** { *; }
-keep class com.github.myketstore.** { *; }
-keep class ir.mservices.market.** { *; }
-keep class com.daimajia.easing.** { *; }
-keep class com.daimajia.androidanimations.** { *; }
-keep class com.airbnb.lottie.** { *; }
-keep class com.facebook.shimmer.** { *; }
-keep class com.ericktijerou.koleton.** { *; }
-keep class org.imaginativeworld.whynotimagecarousel.** { *; }
-keep class com.github.alexzhirkevich.qrose.** { *; }
-keep class io.github.alexzhirkevich.qrose.** { *; }
-keep class saman.zamani.persiandate.** { *; }
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken