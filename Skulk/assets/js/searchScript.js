import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { renderMessage } from '../js/common/messageBoxScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

let currentPage = 0;
const pageSize = 10; 
let totalPages = 0;

const serverBaseUrl = new URL(urlApi).origin;

const userTypeTranslations = {
    'ADMIN': 'Administrador',
    'STUDENT': 'Estudante',
    'TEACHER': 'Professor',
    'INSTITUTE': 'Instituição'
};

document.addEventListener('DOMContentLoaded', async () => {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    initMenu();

    setupFilterEvents();
    setupSearchEvents();
    
    const urlParams = new URLSearchParams(window.location.search);
    const initialQuery = urlParams.get('url') || urlParams.get('q') || '';
    if (initialQuery) {
        document.getElementById('search').value = initialQuery;
    }

    await fetchUsers(0);
});

function setupFilterEvents() {
    const filterSelect = document.getElementById('userTypeFilter');
    if (filterSelect) {
        filterSelect.addEventListener('change', () => {
            fetchUsers(0);
        });
    }
}

function setupSearchEvents() {
    const searchBtn = document.getElementById('searchBtn');
    const searchInput = document.getElementById('search');

    searchBtn?.addEventListener('click', () => fetchUsers(0));
    searchInput?.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            fetchUsers(0);
        }
    });
}

async function fetchUsers(page = 0) {
    const searchInput = document.getElementById('search');
    const userTypeSelect = document.getElementById('userTypeFilter');

    const nameQuery = searchInput?.value.trim() || '';
    const selectedUserType = userTypeSelect?.value || '';

    const params = new URLSearchParams();
    params.append('page', page);
    params.append('size', pageSize);

    if (nameQuery) params.append('name', nameQuery);
    if (selectedUserType) params.append('userType', selectedUserType);

    try {
        const response = await fetch(`${urlApi}/users?${params.toString()}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) {
            throw new Error('Erro ao buscar usuários.');
        }

        const data = await response.json();
        
        currentPage = data.number;
        totalPages = data.totalPages;

        renderUsers(data.content || []);
        renderPagination();
    } catch (error) {
        console.error(error);
        renderMessage('error', 'Falha ao carregar resultados da pesquisa.');
    }
}

function renderUsers(users) {
    const resultsSection = document.getElementById('results');
    if (!resultsSection) return;

    resultsSection.innerHTML = '';

    if (users.length === 0) {
        resultsSection.innerHTML = `
            <div class="no-results">
                <h3>Nenhum usuário encontrado</h3>
            </div>
        `;
        return;
    }

    const defaultAvatar = `${window.location.origin}/assets/images/profile/default_profile.svg`;

    users.forEach(user => {
        const userArticle = document.createElement('article');
        userArticle.className = 'user';
        
        userArticle.addEventListener('click', () => {
            window.location.href = `profile.html?url=${encodeURIComponent(user.url)}`;
        });

        let avatarSrc = defaultAvatar;
        if (user.imagePath) {
            if (user.imagePath.startsWith('http')) {
                avatarSrc = user.imagePath;
            } else if (user.imagePath.startsWith('/uploads')) {
                avatarSrc = `${serverBaseUrl}${user.imagePath}`;
            } else {
                avatarSrc = user.imagePath;
            }
        }

        const translatedType = userTypeTranslations[user.userType] || user.userType || 'Usuário';

        userArticle.innerHTML = `
            <div class="user-avatar-container">
                <img src="${avatarSrc}" alt="${user.name}" class="user-avatar" onError="this.src='${defaultAvatar}'">
            </div>
            <div class="user-info">
                <h2>${user.name}</h2>
                <p>${translatedType}</p>
            </div>
        `;

        resultsSection.appendChild(userArticle);
    });
}

function renderPagination() {
    let paginationContainer = document.getElementById('pagination');
    
    if (!paginationContainer) {
        paginationContainer = document.createElement('div');
        paginationContainer.id = 'pagination';
        const main = document.getElementById('main');
        if (main) main.appendChild(paginationContainer);
    }

    paginationContainer.innerHTML = '';

    if (totalPages <= 1) return;

    const prevBtn = document.createElement('button');
    prevBtn.textContent = 'Anterior';
    prevBtn.className = 'page-btnNav';
    prevBtn.disabled = currentPage === 0;
    prevBtn.addEventListener('click', () => fetchUsers(currentPage - 1));
    paginationContainer.appendChild(prevBtn);

    let startPage = Math.max(0, currentPage - 2);
    let endPage = Math.min(totalPages - 1, startPage + 4);

    if (endPage - startPage < 4) {
        startPage = Math.max(0, endPage - 4);
    }

    for (let i = startPage; i <= endPage; i++) {
        const pageBtn = document.createElement('button');
        pageBtn.textContent = i + 1;
        pageBtn.className = `page-btn ${i === currentPage ? 'active' : ''}`;
        
        pageBtn.addEventListener('click', () => fetchUsers(i));
        paginationContainer.appendChild(pageBtn);
    }

    const nextBtn = document.createElement('button');
    nextBtn.textContent = 'Próximo';
    nextBtn.className = 'page-btnNav';
    nextBtn.disabled = currentPage >= totalPages - 1;
    nextBtn.addEventListener('click', () => fetchUsers(currentPage + 1));
    paginationContainer.appendChild(nextBtn);
}