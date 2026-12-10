// =============================================
// HMMS - Shared API Utility
// All frontend pages use this file for API calls
// =============================================

// When the pages are served by the Spring Boot app itself (local :8080 or a live
// deployment) the API is on the same origin, so a relative path works anywhere.
// When opened as a file or from another local dev server (e.g. VS Code Live
// Server), fall back to the local backend on port 8080.
const API_BASE = (location.protocol === 'file:' ||
    ((location.hostname === 'localhost' || location.hostname === '127.0.0.1') && location.port !== '8080'))
    ? 'http://localhost:8080/api'
    : '/api';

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
