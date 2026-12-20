# MedMate Proguard / R8 Optimization Rules

# Keep Firestore Models and their properties from name mangling
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class com.example.mayuranddhyeyinternshipproject.data.model.** { *; }

# Keep Android Jetpack Security Crypto
-keepclassmembers class * extends androidx.security.crypto.MasterKey { *; }
-keep class androidx.security.crypto.** { *; }

# Keep Firebase Firestore reflection
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
    @com.google.firebase.firestore.ServerTimestamp <methods>;
    @com.google.firebase.firestore.IgnoreExtraProperties <fields>;
    @com.google.firebase.firestore.IgnoreExtraProperties <methods>;
}

# Keep Moshi JSON models & generated adapters
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class com.squareup.moshi.** { *; }
-keep class com.example.mayuranddhyeyinternshipproject.data.remote.** { *; }
-keep class com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.VerifiedMedicineGuide { *; }
-keep class com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.MedicineVideoItem { *; }

# Keep Retrofit service interfaces
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Keep Room entities & database constructors
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class com.example.mayuranddhyeyinternshipproject.data.local.** { *; }

# Keep Coroutines and Kotlin serialization
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Avoid warnings for debug-only App Check class referenced dynamically in MedMateApp
-dontwarn com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
