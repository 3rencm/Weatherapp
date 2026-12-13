# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /home/volkan/Android/Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# Moshi uses generated adapters, but the reflective lookup of the adapter
# class needs to stay intact.
-keep class com.faskn.app.weatherapp.domain.model.** { *; }

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
