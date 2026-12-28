package com.example.wecook.data.model

enum class ErrorKind {
    NO_CONNECTION,
    NOT_FOUND,
    UNKNOWN,
}

/** Der einzige Fehlertyp, den die Datenschicht nach außen gibt. */
class RecipeException(val kind: ErrorKind, cause: Throwable? = null) : Exception(kind.name, cause)
