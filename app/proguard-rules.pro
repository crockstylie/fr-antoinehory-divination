# Règles R8 / ProGuard pour Oraknium (Divination)

# Conservation EdgeToEdge pour l'analyseur Play Console API 35+ (ADR-011)
-keepclassmembers class androidx.activity.EdgeToEdge {
    public static void enable*(...);
}

# Conservation des entités, modèles et convertisseurs Room
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class fr.antoinehory.divination.data.database.** {
    *;
}
-keepclassmembers class fr.antoinehory.divination.data.model.** {
    *;
}
