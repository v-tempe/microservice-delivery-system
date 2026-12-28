package com.example.delivery.entity

import jakarta.persistence.*
import java.time.Instant


@Entity
@Table(name = "processed_events")
data class ProcessedEvent(
    @Id
    val eventId: String,
    val processedAt: Instant = Instant.now()
)
