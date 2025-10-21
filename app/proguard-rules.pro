# Add project specific ProGuard rules here.
# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }
# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
# Navigation Safe Args
-keepnames class * extends android.os.Parcelable
-keepnames class * extends java.io.Serializable
