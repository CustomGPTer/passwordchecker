# zxcvbn loads its dictionaries and messages by resource name.
-keep class com.nulabinc.zxcvbn.** { *; }
-keepclassmembers class * { @androidx.annotation.Keep *; }
-keep class uk.jj.passwordchecker.CheckerTile { *; }
-dontwarn org.jspecify.annotations.**
-dontwarn javax.annotation.**
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable
