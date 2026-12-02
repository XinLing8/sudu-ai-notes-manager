package com.suduai.notes.note;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<NoteResponse> getAllNotes() {

        return noteRepository.findAll(
            Sort.by(Sort.Direction.DESC, "updatedAt")
        ).stream()
         .map(this::toResponse)
         .toList();
    }

    public NoteResponse getNoteById(Long id) {

        Note note = findNote(id);

        return toResponse(note);
    }

    public NoteResponse createNote(NoteRequest request) {

        Note note = new Note(
            request.title().trim(),
            request.content()
        );

        Note savedNote = noteRepository.save(note);

        return toResponse(savedNote);
    }

    public NoteResponse updateNote(Long id, NoteRequest request) {

        Note note = findNote(id);

        note.updateDetails(
            request.title().trim(),
            request.content()
        );

        Note updatedNote = noteRepository.save(note);

        return toResponse(updatedNote);
    }

    public void deleteNote(Long id) {

        Note note = findNote(id);

        noteRepository.delete(note);
    }

    private Note findNote(Long id) {

        return noteRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Note not found."
            ));
    }

    private NoteResponse toResponse(Note note) {

        return new NoteResponse(
            note.getId(),
            note.getTitle(),
            note.getContent(),
            note.getCreatedAt(),
            note.getUpdatedAt()
        );
    }
}