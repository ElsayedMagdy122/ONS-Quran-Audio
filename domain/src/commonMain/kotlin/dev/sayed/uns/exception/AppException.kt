package dev.sayed.uns.exception

open class AppException(
    message: String? = null,
    cause: Throwable? = null
) : Exception(message, cause) {
    
    class EmptyDataException : AppException("No data available")
    
    class AuthException(message: String = "Authentication failed") : AppException(message)
    
    class ValidationException(message: String) : AppException(message)
    
    class DatabaseException(message: String, cause: Throwable? = null) : AppException(message, cause)

    class UnknownException(cause: Throwable) : AppException(cause.message, cause)
}