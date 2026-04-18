package com.example.uno.feature.movements.data.remote.dto

data class MovementPageDto(
    val items: List<MovementDto>,
    val currentPage: Int,
    val nextPage: Int?,
    val totalCount: Int,
)
