package com.example.uno.feature.movements.data.mapper

import com.example.uno.feature.movements.data.local.MovementEntity
import com.example.uno.feature.movements.data.remote.dto.MovementDto
import com.example.uno.feature.movements.domain.model.Movement

fun MovementDto.toEntity(): MovementEntity = MovementEntity(
    id = id,
    accountId = accountId,
    title = title,
    description = description,
    amount = amount,
    balanceAfter = balanceAfter,
    bookedAtMillis = bookedAtMillis,
    type = type,
)

fun MovementEntity.toDomain(): Movement = Movement(
    id = id,
    accountId = accountId,
    title = title,
    description = description,
    amount = amount,
    balanceAfter = balanceAfter,
    bookedAtMillis = bookedAtMillis,
    type = type,
)
