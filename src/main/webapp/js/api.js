// ===== API CLIENT =====
const API_BASE = '/thesis-management/api';

const api = {
    getToken() {
        return localStorage.getItem('thesis_token');
    },

    getHeaders(isMultipart = false) {
        const headers = {};
        const token = this.getToken();
        if (token) headers['Authorization'] = `Bearer ${token}`;
        if (!isMultipart) headers['Content-Type'] = 'application/json';
        return headers;
    },

    async request(method, path, body = null, isMultipart = false) {
        const options = {
            method,
            headers: this.getHeaders(isMultipart)
        };
        if (body) {
            options.body = isMultipart ? body : JSON.stringify(body);
        }
        const res = await fetch(`${API_BASE}${path}`, options);
        const data = await res.json().catch(() => ({}));
        if (!res.ok) throw new Error(data.error || `Erreur ${res.status}`);
        return data;
    },

    get: (path) => api.request('GET', path),
    post: (path, body) => api.request('POST', path, body),
    put: (path, body) => api.request('PUT', path, body),
    delete: (path) => api.request('DELETE', path),
    upload: (path, formData) => api.request('POST', path, formData, true),

    // Auth
    auth: {
        login: (email, password) => api.post('/auth/login', { email, password }),
        register: (data) => api.post('/auth/register', data),
        me: () => api.get('/users/me')
    },

    // Theses
    theses: {
        getAll: (params = '') => api.get(`/theses${params}`),
        getById: (id) => api.get(`/theses/${id}`),
        getByStudent: (id) => api.get(`/theses/student/${id}`),
        getByDirector: (id) => api.get(`/theses/director/${id}`),
        getArchive: (q = '') => api.get(`/theses/archive${q ? '?q=' + encodeURIComponent(q) : ''}`),
        deposit: (formData) => api.upload('/theses', formData),
        updateStatus: (id, status, feedback) => api.put(`/theses/${id}/status`, { status, feedback }),
        assignDirector: (id, directorId) => api.put(`/theses/${id}/director`, { directorId }),
        checkPlagiarism: (id) => api.post(`/theses/${id}/plagiarism`),
        getPlagiarismReport: (id) => api.get(`/theses/${id}/plagiarism`),
        downloadUrl: (id) => `${API_BASE}/theses/${id}/download`
    },

    // Director
    director: {
        getAssignments: (directorId) => api.get(`/directors/${directorId}/assignments`),
        submitFeedback: (thesisId, status, feedback) => api.put(`/directors/theses/${thesisId}/feedback`, { status, feedback }),
        assign: (thesisId, directorId) => api.put(`/directors/theses/${thesisId}/assign`, { directorId })
    },

    // Defenses
    defenses: {
        getAll: () => api.get('/defenses'),
        getUpcoming: () => api.get('/defenses?upcoming=true'),
        getById: (id) => api.get(`/defenses/${id}`),
        schedule: (data) => api.post('/defenses', data),
        update: (id, data) => api.put(`/defenses/${id}`, data),
        delete: (id) => api.delete(`/defenses/${id}`)
    },

    // Archive
    archive: {
        browse: (q = '') => api.get(`/archive${q ? '?q=' + encodeURIComponent(q) : ''}`),
        downloadUrl: (id) => `${API_BASE}/archive/${id}/download`
    },

    // Plagiarism
    plagiarism: {
        check: (id) => api.post(`/plagiarism/theses/${id}/check`),
        report: (id) => api.get(`/plagiarism/theses/${id}/report`)
    },

    // Users
    users: {
        getAll: (role = '') => api.get(`/users${role ? '?role=' + role : ''}`),
        getById: (id) => api.get(`/users/${id}`),
        createStaff: (data) => api.post('/users/staff', data),
        delete: (id) => api.delete(`/users/${id}`),
        updateRole: (id, role) => api.put(`/users/${id}/role`, { role }),
        updateActivation: (id, active) => api.put(`/users/${id}/activation`, { active })
    },

    // Stats
    stats: {
        overview: () => api.get('/stats/overview')
    },

    // Notifications
    notifications: {
        getAll: () => api.get('/notifications'),
        getUnreadCount: () => api.get('/notifications/unread-count'),
        markAsRead: (id) => api.put(`/notifications/${id}/read`)
    }
};

// ===== TOAST NOTIFICATIONS =====
function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    const icons = { success: '✅', error: '❌', info: 'ℹ️' };
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `<span>${icons[type] || 'ℹ️'}</span><span>${message}</span>`;
    container.appendChild(toast);
    setTimeout(() => { toast.style.opacity = '0'; toast.style.transform = 'translateX(100%)'; toast.style.transition = 'all 0.3s'; setTimeout(() => toast.remove(), 300); }, 4000);
}

// ===== BADGE HELPER =====
function statusBadge(status) {
    const labels = {
        DRAFT: 'Brouillon', SUBMITTED: 'Soumis', UNDER_REVIEW: 'En révision',
        APPROVED: 'Approuvé', REJECTED: 'Rejeté', ARCHIVED: 'Archivé',
        PLANNED: 'Planifié', CONFIRMED: 'Confirmé', COMPLETED: 'Terminé', CANCELLED: 'Annulé'
    };
    return `<span class="badge badge-${status.toLowerCase()}">${labels[status] || status}</span>`;
}

// ===== SESSION HELPERS =====
function getUser() {
    try { return JSON.parse(localStorage.getItem('thesis_user') || '{}'); } catch { return {}; }
}

function requireAuth() {
    if (!api.getToken()) {
        window.location.href = '/thesis-management/index.html';
        return false;
    }
    return true;
}

function logout() {
    localStorage.removeItem('thesis_token');
    localStorage.removeItem('thesis_user');
    window.location.href = '/thesis-management/index.html';
}

// ===== SIDEBAR SETUP =====
function setupSidebar(activeItem) {
    const user = getUser();
    document.getElementById('sidebar-user-name').textContent = `${user.prenom} ${user.nom}`;
    document.getElementById('sidebar-user-role').textContent = roleLabel(user.role);
    document.getElementById('sidebar-avatar').textContent = (user.prenom || 'U')[0].toUpperCase();

    // Mark active nav item
    document.querySelectorAll('.nav-item').forEach(item => {
        if (item.dataset.page === activeItem) item.classList.add('active');
    });

    // Load unread count
    api.notifications.getUnreadCount().then(data => {
        const badge = document.getElementById('notif-badge');
        if (badge && data.count > 0) {
            badge.textContent = data.count;
            badge.classList.remove('hidden');
        }
    }).catch(() => { });
}

function roleLabel(role) {
    const labels = { STUDENT: 'Étudiant', DIRECTOR: 'Directeur', ADMIN: 'Administrateur', JURY: 'Jury' };
    return labels[role] || role;
}

// ===== MODAL HELPERS =====
function openModal(id) {
    document.getElementById(id).classList.add('open');
}
function closeModal(id) {
    document.getElementById(id).classList.remove('open');
}
