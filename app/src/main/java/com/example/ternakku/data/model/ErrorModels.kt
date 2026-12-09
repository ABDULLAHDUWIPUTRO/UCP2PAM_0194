package com.example.ternakku.data.model

// Bentuk error dari backend:
// {"message": "..."}  atau  {"success": false, "message": "..."}
// atau error validasi: {"success": false, "errors": [{"msg": "...", "path": "..."}]}
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationError>? = null
)

data class ValidationError(
    val msg: String? = null,
    val path: String? = null
)