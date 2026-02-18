// ===== AUTH PAGE LOGIC =====

function switchTab(tab) {
    document.getElementById('login-form').classList.toggle('hidden', tab !== 'login');
    document.getElementById('register-form').classList.toggle('hidden', tab !== 'register');
    document.getElementById('tab-login').classList.toggle('active', tab === 'login');
    document.getElementById('tab-register').classList.toggle('active', tab === 'register');
}

function togglePassword(inputId) {
    const input = document.getElementById(inputId);
    input.type = input.type === 'password' ? 'text' : 'password';
}

async function handleLogin(event) {
    event.preventDefault();
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    const errorEl = document.getElementById('login-error');
    const btn = document.getElementById('login-btn');

    errorEl.classList.add('hidden');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Connexion...';

    try {
        const data = await api.auth.login(email, password);
        localStorage.setItem('thesis_token', data.token);
        localStorage.setItem('thesis_user', JSON.stringify({
            id: data.userId,
            nom: data.nom,
            prenom: data.prenom,
            email: data.email,
            role: data.role
        }));

        // Redirect based on role
        const redirects = {
            STUDENT: 'pages/student-dashboard.html',
            DIRECTOR: 'pages/director-dashboard.html',
            ADMIN: 'pages/admin-dashboard.html',
            JURY: 'pages/defense-planning.html'
        };
        window.location.href = '/thesis-management/' + (redirects[data.role] || 'pages/student-dashboard.html');
    } catch (err) {
        errorEl.textContent = err.message;
        errorEl.classList.remove('hidden');
        btn.disabled = false;
        btn.innerHTML = '<span class="btn-text">Se connecter</span>';
    }
}

async function handleRegister(event) {
    event.preventDefault();
    const errorEl = document.getElementById('reg-error');
    const successEl = document.getElementById('reg-success');

    errorEl.classList.add('hidden');
    successEl.classList.add('hidden');

    const data = {
        nom: document.getElementById('reg-nom').value,
        prenom: document.getElementById('reg-prenom').value,
        email: document.getElementById('reg-email').value,
        password: document.getElementById('reg-password').value,
        role: 'STUDENT'
    };

    try {
        await api.auth.register(data);
        successEl.textContent = '✅ Compte créé avec succès ! Vous pouvez maintenant vous connecter.';
        successEl.classList.remove('hidden');
        document.getElementById('register-form').reset();
        setTimeout(() => switchTab('login'), 2000);
    } catch (err) {
        errorEl.textContent = err.message;
        errorEl.classList.remove('hidden');
    }
}

// Check if already logged in
window.addEventListener('DOMContentLoaded', () => {
    if (api.getToken()) {
        const user = getUser();
        const redirects = {
            STUDENT: 'pages/student-dashboard.html',
            DIRECTOR: 'pages/director-dashboard.html',
            ADMIN: 'pages/admin-dashboard.html',
            JURY: 'pages/defense-planning.html'
        };
        window.location.href = '/thesis-management/' + (redirects[user.role] || 'pages/student-dashboard.html');
    }
});
