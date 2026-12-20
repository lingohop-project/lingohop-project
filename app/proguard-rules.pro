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

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Firestore data models used via DocumentSnapshot.toObject()
-keepclassmembers class com.example.data.** {
    public <init>();
    <fields>;
    public get*();
    public set*(...);
    public is*();
}

# Preserve Firebase AI Logic & Google Play Billing classes
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep class com.android.billingclient.api.** { *; }
