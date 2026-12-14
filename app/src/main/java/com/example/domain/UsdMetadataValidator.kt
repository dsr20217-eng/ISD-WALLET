package com.example.domain

import java.net.URI

sealed interface UsdValidationResult {
    data class Valid(
        val name: String,
        val description: String,
        val endpoint: String,
        val protocols: List<String>
    ) : UsdValidationResult

    data class Invalid(
        val nameError: String? = null,
        val descriptionError: String? = null,
        val endpointError: String? = null,
        val summary: String = "Invalid USD metadata"
    ) : UsdValidationResult
}

object UsdMetadataValidator {
    private val allowedSchemes = setOf("http", "https", "ws", "wss", "genisis-hub-app")

    fun validate(
        rawName: String,
        rawDescription: String,
        rawEndpoint: String,
        rawProtocols: String
    ): UsdValidationResult {
        val name = rawName.trim()
        val description = rawDescription.trim()
        val endpoint = rawEndpoint.trim()

        val nameError = if (name.isEmpty()) "Service name is required." else null
        val descriptionError = if (description.isEmpty()) "Service description is required." else null
        val endpointError = if (!isValidUri(endpoint)) {
            "Endpoint must be a valid https, wss, or genisis-hub-app URI."
        } else {
            null
        }

        if (nameError != null || descriptionError != null || endpointError != null) {
            return UsdValidationResult.Invalid(
                nameError = nameError,
                descriptionError = descriptionError,
                endpointError = endpointError
            )
        }

        val protocols = rawProtocols
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { listOf("USD-JSON", "HTTPS") }

        return UsdValidationResult.Valid(
            name = name,
            description = description,
            endpoint = endpoint,
            protocols = protocols
        )
    }

    fun isValidUri(uriText: String): Boolean {
        if (uriText.isBlank()) return false
        return try {
            val parsed = URI(uriText)
            val scheme = parsed.scheme?.lowercase()
            val host = parsed.host
            val authority = parsed.authority
            scheme != null && scheme in allowedSchemes && (!host.isNullOrBlank() || !authority.isNullOrBlank())
        } catch (_: Exception) {
            false
        }
    }
}
