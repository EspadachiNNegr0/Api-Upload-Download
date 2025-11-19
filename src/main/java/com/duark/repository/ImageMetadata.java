package com.duark.repository;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document
public record ImageMetadata(
        String originalname,
        String storedName,
        String mimeType,
        String ownerId,
        long size,
        Instant createdAt,
        @Id ObjectId id
        ) {
}
