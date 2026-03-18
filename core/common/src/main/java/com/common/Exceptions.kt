package com.common

// Base Exception for app specific errors
sealed class AppException(message: String) : Exception(message){

    // Database related exceptions
    class DatabaseException(message: String = "Database error occurred") : AppException(message)

    // Network related exceptions
    class NetworksException(message: String = "Network error occurred") : AppException(message)

    // Validation related exceptions
    class ValidationException(message:String = "Validation failed") : AppException(message)

    //Not found exceptions
    class NotFoundException(message: String = "Resource not found"): AppException(message)

    //Permission exceptions
    class PermissionException(message : String = "Permission denied"): AppException(message)

    // Authentication exceptions
    class AuthenticationException(message: String = "Authentication failed"): AppException(message)

    // Unknown exceptions
    class UnknownException(message: String = "Unknown error occurred"): AppException(message)
}