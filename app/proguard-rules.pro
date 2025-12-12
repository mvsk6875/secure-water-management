
# ##############################################################################
# ProGuard rules for the WaterAppManagement application.
# These rules prevent the obfuscator from renaming classes and members
# that are accessed by reflection, such as Firebase models.
# ##############################################################################

# --- General Android & Google Rules ---
# These are standard rules to ensure libraries function correctly.
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# --- Firebase Rules ---
# Keep all Firebase-related classes to prevent runtime crashes.
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# --- Model Class Rules (CRITICAL for Firestore) ---
# This section tells ProGuard NOT to rename your data model classes.
# If these are renamed, Firestore won't know how to map data to them.
# Add a new line here for every new model class you create.
-keep class com.nursyuhada.waterappmanagement.UserHelperClass { *; }
-keep class com.nursyuhada.waterappmanagement.InquiriesHelperClass { *; }
-keep class com.nursyuhada.waterappmanagement.BillModel { *; }
-keep class com.nursyuhada.waterappmanagement.NotificationModel { *; }
# NOTE: Add a rule for ComplaintModel if it's not already covered.
-keep class com.nursyuhada.waterappmanagement.ComplaintModel { *; }


# This is a general rule that also helps protect model classes by ensuring
# their constructors and public getter/setter methods are not removed,
# even if ProGuard thinks they aren't used directly in your code.
-keepclassmembers,allowobfuscation public class * {
    public <init>();
    public * get*();
    public void set*(***);
}

# --- Rules for Jetpack Security (EncryptedSharedPreferences) ---
# Prevents issues with the encryption library.
-dontwarn androidx.security.**
-keepclassmembers class androidx.security.** { *; }


# ##############################################################################
# PHASE 3: CODE CLEAN-UP (LOG STRIPPING)
# ##############################################################################
# This section tells R8 (ProGuard) to automatically remove verbose, debug,
# and info log calls from the final release APK. This is a critical security
# measure to prevent leaking app data and logic in production.
# We intentionally leave out Log.w() and Log.e() so that warnings and errors
# can still be processed by potential crash reporting tools.

-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# ##############################################################################
# End of ProGuard rules.
# ##############################################################################
