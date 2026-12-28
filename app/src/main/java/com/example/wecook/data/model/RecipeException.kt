package com.example.wecook.data.model

enum class ErrorKind {
    /** Kein Schlüssel hinterlegt oder Spoonacular lehnt ihn ab. */
    API_KEY,

    /** Tageskontingent des Schlüssels ist aufgebraucht. */
    QUOTA_EXCEEDED,
    NO_CONNECTION,
    NOT_FOUND,
    UNKNOWN,
}

/** Der einzige Fehlertyp, den die Datenschicht nach außen gibt. */
class RecipeException(val kind: ErrorKind, cause: Throwable? = null) : Exception(kind.name, cause)
