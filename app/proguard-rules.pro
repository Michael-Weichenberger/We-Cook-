# Absturzberichte behalten Zeilennummern; mit build/outputs/mapping/release/mapping.txt
# lassen sie sich zurückübersetzen. Der Name der Quelldatei wird dabei verborgen.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Retrofit, OkHttp, Room, Coil und kotlinx.serialization bringen ihre Regeln selbst mit.
