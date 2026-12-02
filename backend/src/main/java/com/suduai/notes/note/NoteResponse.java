package com.suduai.notes.note;

import java.time.LocalDateTime;

public record NoteResponse(
    Long id,
    String title,
    String content,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}