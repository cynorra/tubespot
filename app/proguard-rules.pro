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
