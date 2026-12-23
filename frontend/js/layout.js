// =============================================
// HMMS - Layout Injector for User Pages
// =============================================

// Inject Google Inter font + HMMS theme CSS once
(function injectTheme() {
    if (!document.getElementById('hmms-inter-font')) {
        const link = document.createElement('link');
        link.id = 'hmms-inter-font';
        link.rel = 'stylesheet';
        link.href = 'https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap';
        document.head.appendChild(link);
    }
    if (!document.getElementById('hmms-theme-css')) {
        const link = document.createElement('link');
        link.id = 'hmms-theme-css';
        link.rel = 'stylesheet';
        // works from both user/ and admin/ subdirectories
        link.href = '../css/hmms-theme.css';
        document.head.appendChild(link);
    }
})();

const _logoSVG = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>`;

function injectUserLayout() {
    requireUserLogin();
    const fullName = getFullName() || 'User';

    const headerHTML = `
    <div class="header">
      <div class="header-left">
        <a href="dashboard.html" class="logo">
          <div class="brand-mark">${_logoSVG}</div>
          <span>H<b>M</b>MS</span>
        </a>
      </div>
      <a id="toggle_btn" href="javascript:void(0);"><i class="fa fa-bars"></i></a>
      <a id="mobile_btn" class="mobile_btn float-left" href="#sidebar"><i class="fa fa-bars"></i></a>
      <ul class="nav user-menu float-right">
        <li class="nav-item dropdown has-arrow">
          <a href="#" class="dropdown-toggle nav-link user-link" data-toggle="dropdown">
            <span class="user-img">
              <img class="rounded-circle" src="assets/img/user.jpg" width="28" alt="User" style="border:2px solid rgba(255,255,255,0.3)">
              <span class="status online"></span>
            </span>
            &nbsp;<span class="user-name" id="header-username">${esc(fullName)}</span>
          </a>
          <div class="dropdown-menu">
            <a class="dropdown-item" href="profile.html"><i class="fa fa-user-o" style="width:16px;margin-right:8px;color:#0d9488"></i>My Profile</a>
            <a class="dropdown-item" href="settings.html"><i class="fa fa-cog" style="width:16px;margin-right:8px;color:#0d9488"></i>Settings</a>
            <div class="dropdown-divider"></div>
            <a class="dropdown-item" href="#" onclick="doLogout()"><i class="fa fa-sign-out" style="width:16px;margin-right:8px;color:#e11d48"></i>Logout</a>
          </div>
        </li>
      </ul>
      <div class="dropdown mobile-user-menu float-right">
        <a href="#" class="dropdown-toggle" data-toggle="dropdown" aria-expanded="false">
          <i class="fa fa-ellipsis-v"></i>
        </a>
        <div class="dropdown-menu dropdown-menu-right">
          <a class="dropdown-item" href="profile.html">My Profile</a>
          <a class="dropdown-item" href="settings.html">Settings</a>
          <a class="dropdown-item" href="#" onclick="doLogout()">Logout</a>
        </div>
      </div>
    </div>`;

    const sidebarHTML = `
    <div class="sidebar" id="sidebar">
      <div class="sidebar-inner slimscroll">
        <div id="sidebar-menu" class="sidebar-menu">
          <ul>
            <li class="menu-title">Main</li>
            <li><a href="dashboard.html"><i class="fa fa-th-large"></i> <span>Dashboard</span></a></li>
            <li class="menu-title">Health Tracking</li>
            <li class="submenu">
              <a href="#"><i class="fa fa-users"></i> <span>Members</span> <span class="menu-arrow"></span></a>
              <ul style="display:none;">
                <li><a href="add-member.html">Add Member</a></li>
                <li><a href="manage-member.html">Manage Members</a></li>
              </ul>
            </li>
            <li class="submenu">
              <a href="#"><i class="fa fa-heartbeat"></i> <span>B.P Monitoring</span> <span class="menu-arrow"></span></a>
              <ul style="display:none;">
                <li><a href="add-bp.html">Add BP</a></li>
                <li><a href="history-bp.html">History</a></li>
              </ul>
            </li>
            <li class="submenu">
              <a href="#"><i class="fa fa-tint"></i> <span>Sugar Monitoring</span> <span class="menu-arrow"></span></a>
              <ul style="display:none;">
                <li><a href="add-sugar.html">Add Sugar</a></li>
                <li><a href="history-sugar.html">History</a></li>
              </ul>
            </li>
            <li class="submenu">
              <a href="#"><i class="fa fa-thermometer-half"></i> <span>Temperature</span> <span class="menu-arrow"></span></a>
              <ul style="display:none;">
                <li><a href="add-temparture.html">Add Temperature</a></li>
                <li><a href="history-temparture.html">History</a></li>
              </ul>
            </li>
            <li class="menu-title">Reports</li>
            <li><a href="betdates-bpreports.html"><i class="fa fa-file-text-o"></i> <span>BP Report</span></a></li>
            <li><a href="betdates-sugarreports.html"><i class="fa fa-file-text-o"></i> <span>Sugar Report</span></a></li>
            <li><a href="betdates-tempreports.html"><i class="fa fa-file-text-o"></i> <span>Temperature Report</span></a></li>
          </ul>
        </div>
      </div>
    </div>`;

    const wrapper = document.querySelector('.main-wrapper');
    if (wrapper) {
        wrapper.insertAdjacentHTML('afterbegin', sidebarHTML);
        wrapper.insertAdjacentHTML('afterbegin', headerHTML);
    }
}

function injectAdminLayout() {
    requireAdminLogin();
    const adminName = getAdminName() || 'Admin';

    const headerHTML = `
    <div class="header">
      <div class="header-left">
        <a href="dashboard.html" class="logo">
          <div class="brand-mark">${_logoSVG}</div>
          <span>H<b>M</b>MS</span>
        </a>
      </div>
      <a id="toggle_btn" href="javascript:void(0);"><i class="fa fa-bars"></i></a>
      <a id="mobile_btn" class="mobile_btn float-left" href="#sidebar"><i class="fa fa-bars"></i></a>
      <ul class="nav user-menu float-right">
        <li class="nav-item dropdown has-arrow">
          <a href="#" class="dropdown-toggle nav-link user-link" data-toggle="dropdown">
            <span class="user-img">
              <img class="rounded-circle" src="assets/img/user.jpg" width="28" alt="Admin" style="border:2px solid rgba(255,255,255,0.3)">
              <span class="status online"></span>
            </span>
            &nbsp;<span class="user-name">${esc(adminName)}</span>
          </a>
          <div class="dropdown-menu">
            <a class="dropdown-item" href="profile.html"><i class="fa fa-user-o" style="width:16px;margin-right:8px;color:#0d9488"></i>My Profile</a>
            <a class="dropdown-item" href="settings.html"><i class="fa fa-cog" style="width:16px;margin-right:8px;color:#0d9488"></i>Settings</a>
            <div class="dropdown-divider"></div>
            <a class="dropdown-item" href="#" onclick="doAdminLogout()"><i class="fa fa-sign-out" style="width:16px;margin-right:8px;color:#e11d48"></i>Logout</a>
          </div>
        </li>
      </ul>
      <div class="dropdown mobile-user-menu float-right">
        <a href="#" class="dropdown-toggle" data-toggle="dropdown" aria-expanded="false">
          <i class="fa fa-ellipsis-v"></i>
        </a>
        <div class="dropdown-menu dropdown-menu-right">
          <a class="dropdown-item" href="profile.html">My Profile</a>
          <a class="dropdown-item" href="settings.html">Settings</a>
          <a class="dropdown-item" href="#" onclick="doAdminLogout()">Logout</a>
        </div>
      </div>
    </div>`;

    const sidebarHTML = `
    <div class="sidebar" id="sidebar">
      <div class="sidebar-inner slimscroll">
        <div id="sidebar-menu" class="sidebar-menu">
          <ul>
            <li class="menu-title">Main</li>
            <li><a href="dashboard.html"><i class="fa fa-th-large"></i> <span>Dashboard</span></a></li>
            <li class="menu-title">Management</li>
            <li><a href="manage-range.html"><i class="fa fa-sliders"></i> <span>Manage Testing Range</span></a></li>
            <li><a href="view-reg-users.html"><i class="fa fa-users"></i> <span>Registered Users</span></a></li>
            <li class="menu-title">Reports</li>
            <li><a href="betdates-bpreports.html"><i class="fa fa-heartbeat"></i> <span>BP Report</span></a></li>
            <li><a href="betdates-sugarreports.html"><i class="fa fa-tint"></i> <span>Blood Sugar Report</span></a></li>
            <li><a href="betdates-tempreports.html"><i class="fa fa-thermometer-half"></i> <span>Temperature Report</span></a></li>
          </ul>
        </div>
      </div>
    </div>`;

    const wrapper = document.querySelector('.main-wrapper');
    if (wrapper) {
        wrapper.insertAdjacentHTML('afterbegin', sidebarHTML);
        wrapper.insertAdjacentHTML('afterbegin', headerHTML);
    }
}

function doLogout() {
    localStorage.removeItem('hmms_token');
    localStorage.removeItem('hmms_userId');
    localStorage.removeItem('hmms_fullName');
    window.location.href = 'login.html';
}

function doAdminLogout() {
    localStorage.removeItem('hmms_admin_token');
    localStorage.removeItem('hmms_admin_id');
    localStorage.removeItem('hmms_admin_name');
    window.location.href = 'login.html';
}
