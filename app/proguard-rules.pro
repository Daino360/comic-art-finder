# kotlinx.serialization and Room ship their own consumer rules.
# Keep model classes' serializers (used by reflection-free generated code, but kept for safety).
-keep,includedescriptorclasses class io.github.daino360.comicart.model.**$$serializer { *; }
-keepclassmembers class io.github.daino360.comicart.model.** {
    *** Companion;
}
