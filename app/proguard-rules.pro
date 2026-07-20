# Firestore deserializes this class via reflection (DocumentSnapshot#toObject); its
# constructor, fields and accessors must survive R8 or messages silently stop mapping.
-keepclassmembers class com.cynorra.tubespot.domain.model.Message {
    <init>(...);
    <fields>;
    <methods>;
}

# Keep line numbers so release-build crash reports stay readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Retrofit reflects on generic types (Call<Foo>) at runtime to build call adapters;
# without Signature, R8 erases the generic parameter and every request crashes in
# release builds with "Call return type must be parameterized as Call<Foo>".
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepattributes Exceptions

-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation,allowshrinking interface <1>

# Gson serializes/deserializes via reflection; keep Signature (above) plus the
# generic type token machinery it depends on.
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
