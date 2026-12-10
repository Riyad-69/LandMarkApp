package com.cse489.landmarkapp

import android.net.Uri
import androidx.core.net.toUri

object LandmarkImageUrl {
    private const val IMAGE_BASE_URL = "https://labs.anontech.info/cse489/t3/"
    private const val API_HOST = "labs.anontech.info"

    fun resolve(image: String?): String? {
        val value = image?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val uri = value.toUri()

        if (uri.scheme != null) {
            return value.takeIf {
                uri.scheme.equals("https", ignoreCase = true) &&
                    uri.host?.equals(API_HOST, ignoreCase = true) == true
            }
        }

        return IMAGE_BASE_URL + Uri.encode(value.trimStart('/'), "/")
    }
}
