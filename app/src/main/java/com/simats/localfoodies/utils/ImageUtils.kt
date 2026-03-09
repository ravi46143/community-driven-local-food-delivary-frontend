package com.simats.localfoodies.utils

import com.simats.localfoodies.network.RetrofitClient

object ImageUtils {
    fun getFullUrl(path: String?): String? {
        if (path.isNullOrEmpty()) return null
        
        val baseUrl = RetrofitClient.BASE_URL
        val cleanBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        // If it's already a full URL, it might have the wrong IP (e.g. server returning internal IP)
        // We should "repair" it by ensuring it uses the SAME base URL as the API calls
        if (path.startsWith("http")) {
            // Find where the path starts after the domain/port
            // Usually after the first 3 slashes (http://host:port/path...)
            val parts = path.split("/")
            if (parts.size >= 4) {
                // Take everything from the 4th part onwards (the actual file path)
                val relativePath = parts.subList(3, parts.size).joinToString("/")
                return cleanBaseUrl + relativePath
            }
            return path // Fallback
        }
        
        // If it's a relative path, just append it
        val cleanPath = if (path.startsWith("/")) path.substring(1) else path
        return cleanBaseUrl + cleanPath
    }
}
