package dev.sayed.uns.exception

open class AppException(
    message: String? = null,
    cause: Throwable? = null
) : Exception(message, cause) {
    
    class EmptyDataException : AppException("No data available")
    
    open class AuthException(message: String = "Authentication failed") : AppException(message) {
        class InvalidCredentialsException : AuthException("Invalid email or password")
        class EmailAlreadyExistsException : AuthException("Email already exists")
        class WeakPasswordException : AuthException("Password is too weak")
        class UserNotFoundException : AuthException("User not found")
        class InvalidOtpException : AuthException("Invalid or expired verification code")
        class TooManyRequestsException : AuthException("Too many requests, please wait")
        class SamePasswordException : AuthException("New password must be different from old password")
        class WrongCurrentPasswordException : AuthException("Current password is incorrect")
    }
    
    class ValidationException(message: String) : AppException(message)
    
    class DatabaseException(message: String, cause: Throwable? = null) : AppException(message, cause)

    class UnknownException(cause: Throwable) : AppException(cause.message, cause)
}