package com.example.delivery.repository

import com.example.delivery.entity.ProcessedEvent
import org.springframework.data.jpa.repository.JpaRepository


interface ProcessedEventRepository : JpaRepository<ProcessedEvent, String>
