
const API_BASE_URL = (
    import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
).replace(/\/$/, '');

async function request(endpoint, options = {}) {
    let response;

    try {
        response = await fetch(`${API_BASE_URL}${endpoint}`, {
            ...options,
            headers: {
                Accept: 'application/json',
                ...(options.body ? { 'Content-Type': 'application/json' } : {}),
                ...options.headers,
            },
        });
    } catch (error) {
        throw new Error(
            'Cannot connect to the backend. Make sure Spring Boot is running on port 8080.'
        );
    }

    if (!response.ok) {
        let message = `Request failed with status ${response.status}.`;

        try {
            const errorData = await response.json();

            if (errorData.detail) {
                message = errorData.detail;
            } else if (errorData.message) {
                message = errorData.message;
            }
        } catch {
            // Keep the default HTTP error message.
        }

        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    const responseText = await response.text();

    if (!responseText) {
        return null;
    }

    return JSON.parse(responseText);
}

export function getNotes() {
    return request('/api/notes');
}

export function createNote(note) {
    return request('/api/notes', {
        method: 'POST',
        body: JSON.stringify(note),
    });
}

export function updateNote(id, note) {
    return request(`/api/notes/${encodeURIComponent(id)}`, {
        method: 'PUT',
        body: JSON.stringify(note),
    });
}

export function deleteNote(id) {
    return request(`/api/notes/${encodeURIComponent(id)}`, {
        method: 'DELETE',
    });
}
