// =============================================
// HMMS - Shared API Utility
// All frontend pages use this file for API calls
// =============================================

// Live site: the backend serves these pages, so the API is on the same origin.
// Local dev (file:// or VS Code Live Server): use the backend on port 8080.
const API_BASE = (location.protocol === 'file:' || ['localhost', '127.0.0.1'].includes(location.hostname))
    ? 'http://localhost:8080/api'
    : '/api';

// Escape user-entered text before putting it into innerHTML
function esc(v) {
    return String(v ?? '').replace(/[&<>"']/g, c => '&#' + c.charCodeAt(0) + ';');
}

// ---- Auth helpers ----
function getToken() { return localStorage.getItem('hmms_token'); }
function getUserId() { return localStorage.getItem('hmms_userId'); }
function getFullName() { return localStorage.getItem('hmms_fullName'); }
function getAdminToken() { return localStorage.getItem('hmms_admin_token'); }
function getAdminName() { return localStorage.getItem('hmms_admin_name'); }

function authHeaders() {
    return { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + getToken() };
}
function adminAuthHeaders() {
    return { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + getAdminToken() };
}

// ---- Session guards ----
function requireUserLogin() {
    if (!getToken()) { window.location.href = 'login.html'; }
}
function requireAdminLogin() {
    if (!getAdminToken()) { window.location.href = 'login.html'; }
}

// ---- Fetch wrappers ----
// Reads the response safely: tries JSON first, falls back to plain text,
// and throws a real Error (with the server's message) on any non-OK response
// instead of letting res.json() blow up on HTML/empty error pages.
async function handleResponse(res) {
    let body = null;
    const text = await res.text();
    if (text) {
        try { body = JSON.parse(text); } catch (e) { body = null; }
    }

    if (res.status === 401) {
        // Token missing/expired/invalid - clear it and send the user back to login
        // instead of leaving them stuck on a broken page.
        const isAdminArea = window.location.pathname.includes('/admin/');
        if (isAdminArea) {
            localStorage.removeItem('hmms_admin_token');
            localStorage.removeItem('hmms_admin_id');
            localStorage.removeItem('hmms_admin_name');
        } else {
            localStorage.removeItem('hmms_token');
            localStorage.removeItem('hmms_userId');
            localStorage.removeItem('hmms_fullName');
        }
        const message = (body && body.message) || 'Your session has expired. Please log in again.';
        if (!window.location.pathname.endsWith('login.html')) {
            window.location.href = 'login.html?expired=1';
        }
        const err = new Error(message);
        err.status = res.status;
        throw err;
    }

    if (!res.ok) {
        const message = (body && body.message)
            ? body.message
            : (text ? text.substring(0, 200) : ('Request failed with status ' + res.status));
        const err = new Error(message);
        err.status = res.status;
        throw err;
    }

    return body || {};
}

async function apiGet(url, headers) {
    const res = await fetch(API_BASE + url, { method: 'GET', headers: headers || authHeaders() });
    return handleResponse(res);
}
async function apiPost(url, data, headers) {
    const res = await fetch(API_BASE + url, {
        method: 'POST', headers: headers || authHeaders(),
        body: JSON.stringify(data)
    });
    return handleResponse(res);
}
async function apiPut(url, data, headers) {
    const res = await fetch(API_BASE + url, {
        method: 'PUT', headers: headers || authHeaders(),
        body: JSON.stringify(data)
    });
    return handleResponse(res);
}
async function apiDelete(url, headers) {
    const res = await fetch(API_BASE + url, { method: 'DELETE', headers: headers || authHeaders() });
    return handleResponse(res);
}

// ---- Date formatter ----
function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN') + ' ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' });
}

// ---- Alert helper ----
function showAlert(msg) { alert(msg); }
