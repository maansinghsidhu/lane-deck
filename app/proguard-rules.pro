# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.lanedeck.**$$serializer { *; }
-keepclassmembers class com.northfield.lanedeck.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.lanedeck.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic & Auth / Firestore
-keepattributes Signature
-keepattributes Exceptions
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.ai.**
-dontwarn com.google.android.gms.**

# Jetpack Glance
-keep class androidx.glance.** { *; }
