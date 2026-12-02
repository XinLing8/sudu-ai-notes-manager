package com.suduai.notes.note;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequest(

    @NotBlank(message = "Title is required.")
    @Size(max = 100, message = "Title cannot exceed 100 characters.")
    String title,

    @NotBlank(message = "Content is required.")
    @Size(max = 20000, message = "Content cannot exceed 20000 characters.")
    String content

) {
}