# Keep Android entry points, receivers, and services intact under R8 minification
-keep class com.htbm.shield.MainActivity { *; }
-keep class com.htbm.shield.admin.** { *; }
-keep class com.htbm.shield.accessibility.** { *; }
-keep class com.htbm.shield.vpn.** { *; }
-keepclassmembers enum com.htbm.shield.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
