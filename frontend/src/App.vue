<script setup>
import { computed, onMounted, reactive, ref } from 'vue';

import {
  getNotes,
  createNote,
  updateNote,
  deleteNote,
} from './services/noteService.js';

// Application state
const notes = ref([]);
const loading = ref(true);
const loadError = ref('');
const searchQuery = ref('');

const editorOpen = ref(false);
const editingId = ref(null);
const saving = ref(false);
const formError = ref('');

const feedbackMessage = ref('');
const feedbackType = ref('success');

const form = reactive({
  title: '',
  content: '',
});

// Filter notes using their title or content.
const filteredNotes = computed(() => {
  const query = searchQuery.value.trim().toLowerCase();

  return [...notes.value]
    .filter((note) => {
      if (!query) {
        return true;
      }

      return (
        note.title.toLowerCase().includes(query) ||
        note.content.toLowerCase().includes(query)
      );
    })
    .sort((a, b) => {
      return (
        new Date(b.updatedAt).getTime() -
        new Date(a.updatedAt).getTime()
      );
    });
});

// Calculate the total number of words across all notes.
const totalWords = computed(() => {
  return notes.value.reduce((total, note) => {
    const words = note.content.trim().split(/\s+/).filter(Boolean);
    return total + words.length;
  }, 0);
});

// Retrieve notes from Spring Boot.
async function loadNotes() {
  loading.value = true;
  loadError.value = '';

  try {
    const result = await getNotes();

    if (!Array.isArray(result)) {
      throw new Error('The backend returned an unexpected notes response.');
    }

    notes.value = result;
  } catch (error) {
    loadError.value = error.message;
  } finally {
    loading.value = false;
  }
}

// Open the editor for a new note.
function openNewNote() {
  editingId.value = null;
  form.title = '';
  form.content = '';
  formError.value = '';
  feedbackMessage.value = '';
  editorOpen.value = true;
}

// Open the editor for an existing note.
function openEditNote(note) {
  editingId.value = note.id;
  form.title = note.title;
  form.content = note.content;
  formError.value = '';
  feedbackMessage.value = '';
  editorOpen.value = true;
}

function closeEditor() {
  if (saving.value) {
    return;
  }

  editorOpen.value = false;
  formError.value = '';
}

// Create or update a note.
async function saveNote() {
  const title = form.title.trim();
  const content = form.content.trim();

  if (!title || !content) {
    formError.value = 'Please complete both the title and content.';
    return;
  }

  if (title.length > 100) {
    formError.value = 'The title cannot exceed 100 characters.';
    return;
  }

  if (content.length > 20000) {
    formError.value = 'The content cannot exceed 20,000 characters.';
    return;
  }

  saving.value = true;
  formError.value = '';

  try {
    let savedNote;

    if (editingId.value !== null) {
      savedNote = await updateNote(editingId.value, {
        title,
        content,
      });

      notes.value = notes.value.map((note) =>
        note.id === savedNote.id ? savedNote : note
      );

      feedbackMessage.value = 'Your note has been updated successfully.';
    } else {
      savedNote = await createNote({
        title,
        content,
      });

      notes.value.unshift(savedNote);

      feedbackMessage.value = 'Your note has been created successfully.';
    }

    feedbackType.value = 'success';
    editorOpen.value = false;
  } catch (error) {
    formError.value = error.message;
  } finally {
    saving.value = false;
  }
}

// Delete an existing note.
async function removeNote(note) {
  const confirmed = window.confirm(
    `Are you sure you want to delete "${note.title}"? This action cannot be undone.`
  );

  if (!confirmed) {
    return;
  }

  try {
    await deleteNote(note.id);

    notes.value = notes.value.filter(
      (item) => item.id !== note.id
    );

    feedbackMessage.value = 'The note has been deleted successfully.';
    feedbackType.value = 'success';
  } catch (error) {
    feedbackMessage.value = error.message;
    feedbackType.value = 'error';
  }
}

// Format timestamps for display.
function formatDate(value) {
  if (!value) {
    return 'Date unavailable';
  }

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return 'Date unavailable';
  }

  return new Intl.DateTimeFormat('en-MY', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  }).format(date);
}

// Load notes when the application opens.
onMounted(loadNotes);
</script>

<template>
  <div class="app-shell">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-icon">S</div>

        <div>
          <h2>SuDu<span>AI</span></h2>
          <p>NOTES WORKSPACE</p>
        </div>
      </div>

      <div class="sidebar-section">
        <p class="sidebar-label">WORKSPACE</p>

        <button class="nav-item active" type="button">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <rect x="4" y="3" width="16" height="18" rx="2" />
            <path d="M8 8h8M8 12h8M8 16h5" />
          </svg>

          <span>All notes</span>
          <span class="nav-count">{{ notes.length }}</span>
        </button>
      </div>

      <div class="sidebar-spacer"></div>

      <div class="sidebar-card">
        <div class="sidebar-card-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <path d="M12 3v3m0 12v3M3 12h3m12 0h3" />
            <circle cx="12" cy="12" r="7" />
          </svg>
        </div>

        <strong>A little space for big ideas.</strong>
        <p>Keep your thoughts organised and easy to find.</p>
      </div>

      <div class="sidebar-footer">
        <span class="status-dot"></span>
        YOUR PERSONAL WORKSPACE
      </div>
    </aside>

    <!-- Main content -->
    <main class="main-content">
      <header class="page-header">
        <div>
          <p class="eyebrow">PERSONAL WORKSPACE</p>
          <h1>Your notes</h1>
          <p class="page-description">
            Capture ideas, organise your thoughts and keep everything in one place.
          </p>
        </div>

        <div class="profile-chip">
          <div class="profile-avatar">N</div>
          <span>My workspace</span>
        </div>
      </header>

      <!-- Search and create -->
      <section class="toolbar">
        <label class="search-box">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <circle cx="11" cy="11" r="7" />
            <path d="m16 16 4 4" />
          </svg>

          <input
            v-model="searchQuery"
            type="search"
            placeholder="Search your notes..."
            aria-label="Search notes"
          />

          <span class="search-shortcut">SEARCH</span>
        </label>

        <button class="primary-button" type="button" @click="openNewNote">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <path d="M12 5v14M5 12h14" />
          </svg>
          New note
        </button>
      </section>

      <!-- Summary -->
      <section class="summary-panel">
        <div class="summary-copy">
          <p class="eyebrow">YOUR COLLECTION</p>
          <h2>Everything worth remembering.</h2>
          <p>Your ideas deserve a place of their own.</p>
        </div>

        <div class="summary-stat">
          <span>TOTAL NOTES</span>
          <strong>{{ notes.length }}</strong>
        </div>

        <div class="summary-stat">
          <span>TOTAL WORDS</span>
          <strong>{{ totalWords.toLocaleString() }}</strong>
        </div>
      </section>

      <!-- Notes heading -->
      <section class="notes-section">
        <div class="section-heading">
          <div>
            <p class="eyebrow">YOUR LIBRARY</p>

            <h2>
              All notes
              <span class="notes-count">{{ filteredNotes.length }}</span>
            </h2>
          </div>

          <span class="sort-label">Recently updated first</span>
        </div>

        <!-- Feedback -->
        <div
          v-if="feedbackMessage"
          class="feedback-message"
          :class="feedbackType"
          role="status"
        >
          <span>{{ feedbackMessage }}</span>

          <button
            type="button"
            aria-label="Dismiss message"
            @click="feedbackMessage = ''"
          >
            ×
          </button>
        </div>

        <!-- Loading state -->
        <div v-if="loading" class="state-panel">
          <div class="loading-spinner"></div>
          <p>Loading your notes...</p>
        </div>

        <!-- Error state -->
        <div v-else-if="loadError" class="state-panel error-state">
          <div class="state-icon">!</div>
          <h3>Unable to load your notes</h3>
          <p>{{ loadError }}</p>

          <button class="secondary-button" type="button" @click="loadNotes">
            Try again
          </button>
        </div>

        <!-- Notes list -->
        <div v-else-if="filteredNotes.length > 0" class="notes-grid">
          <article
            v-for="note in filteredNotes"
            :key="note.id"
            class="note-card"
          >
            <div class="note-card-top">
              <div class="note-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M7 3h7l5 5v13H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z" />
                  <path d="M14 3v5h5M9 13h6M9 17h6" />
                </svg>
              </div>

              <span class="note-date">
                {{ formatDate(note.updatedAt) }}
              </span>
            </div>

            <div class="note-content">
              <h3>{{ note.title }}</h3>
              <p>{{ note.content }}</p>
            </div>

            <div class="note-card-footer">
              <span>{{ note.content.length.toLocaleString() }} characters</span>

              <div class="note-actions">
                <button
                  class="icon-button"
                  type="button"
                  aria-label="Edit note"
                  title="Edit note"
                  @click="openEditNote(note)"
                >
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                    <path d="m15 5 4 4M4 20l4-.8L19 8a2.8 2.8 0 0 0-4-4L4 15Z" />
                  </svg>
                </button>

                <button
                  class="icon-button delete-button"
                  type="button"
                  aria-label="Delete note"
                  title="Delete note"
                  @click="removeNote(note)"
                >
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                    <path d="M4 7h16M10 11v6m4-6v6M6 7l1 14h10l1-14M9 7V4h6v3" />
                  </svg>
                </button>
              </div>
            </div>
          </article>
        </div>

        <!-- Empty state -->
        <div v-else class="state-panel empty-state">
          <div class="empty-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M7 3h7l5 5v13H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z" />
              <path d="M14 3v5h5M9 13h6M9 17h3" />
            </svg>
          </div>

          <h3>{{ searchQuery ? 'No matching notes' : 'Your notebook is empty' }}</h3>

          <p>
            {{
              searchQuery
                ? 'Try another keyword or clear your search.'
                : 'Start by creating your first note. Your ideas will appear here.'
            }}
          </p>

          <button
            v-if="!searchQuery"
            class="primary-button"
            type="button"
            @click="openNewNote"
          >
            <span>+</span> Create your first note
          </button>

          <button
            v-else
            class="secondary-button"
            type="button"
            @click="searchQuery = ''"
          >
            Clear search
          </button>
        </div>
      </section>

      <footer class="main-footer">
        <span>SuDu AI Notes Manager</span>
        <span>Made for your ideas.</span>
      </footer>
    </main>

    <!-- Create / Edit modal -->
    <div
      v-if="editorOpen"
      class="modal-backdrop"
      @click.self="closeEditor"
    >
      <section
        class="editor-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="editor-title"
      >
        <header class="modal-header">
          <div>
            <p class="eyebrow">{{ editingId !== null ? 'EDIT NOTE' : 'NEW NOTE' }}</p>

            <h2 id="editor-title">
              {{ editingId !== null ? 'Update your note' : 'Capture a thought' }}
            </h2>
          </div>

          <button
            class="icon-button modal-close"
            type="button"
            aria-label="Close editor"
            @click="closeEditor"
          >
            ×
          </button>
        </header>

        <form class="note-form" @submit.prevent="saveNote">
          <div class="form-field">
            <div class="field-heading">
              <label for="note-title">Title</label>
              <span>{{ form.title.length }}/100</span>
            </div>

            <input
              id="note-title"
              v-model="form.title"
              type="text"
              maxlength="100"
              placeholder="Give your note a title..."
              required
            />
          </div>

          <div class="form-field">
            <div class="field-heading">
              <label for="note-content">Content</label>
              <span>{{ form.content.length.toLocaleString() }}/20,000</span>
            </div>

            <textarea
              id="note-content"
              v-model="form.content"
              maxlength="20000"
              rows="10"
              placeholder="Start writing your thoughts..."
              required
            ></textarea>
          </div>

          <p v-if="formError" class="form-error" role="alert">
            {{ formError }}
          </p>

          <div class="modal-actions">
            <button
              class="secondary-button"
              type="button"
              :disabled="saving"
              @click="closeEditor"
            >
              Cancel
            </button>

            <button class="primary-button" type="submit" :disabled="saving">
              {{ saving ? 'Saving...' : editingId !== null ? 'Save changes' : 'Create note' }}
            </button>
          </div>
        </form>
      </section>
    </div>
  </div>
</template>
