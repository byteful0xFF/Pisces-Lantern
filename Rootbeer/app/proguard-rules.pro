# Keep the ADB protocol classes from libadb.
-keep class io.github.muntashirakon.adb.** { *; }
# BouncyCastle is located reflectively by the JCE provider and by the
# self-signed ADB key generator.
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**

# Obfuscation: rename everything else, flatten packages, strip the original
# file names so a decompiled listing says nothing about the structure.
-allowaccessmodification
-repackageclasses ''
-renamesourcefileattribute SourceFile
-overloadaggressively

# Signatures and annotations are needed by Compose and by kotlinx.serialization
# style reflection in the Compose runtime.
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,AnnotationDefault

# Keep the Kotlin metadata of the app's own entry points so the manifest
# components still resolve after renaming.
-keepnames class com.rootbeergroup.rootbeer.MainActivity
-keepnames class com.rootbeergroup.rootbeer.RootbeerApp
-keepnames class com.rootbeergroup.rootbeer.v59.V59XrActivity
-keepnames class com.rootbeergroup.rootbeer.v59.V59PersistenceService
-keepnames class com.rootbeergroup.rootbeer.v59.V59InterceptService
-keepnames class com.rootbeergroup.rootbeer.debug.DebugRootReceiver
