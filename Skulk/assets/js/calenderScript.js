

import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

const MONTH_NAMES = [
    'Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
    'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro'
];

const API_ISSUES = `${urlApi}/issues`;

const VISIBILITY = { personal: 'GROUP', group: 'GROUP' };

const MAX_EVENTS_PER_DAY = 3;

const TRASH_ICON = `
<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
     stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <path d="M3 6h18"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/>
    <path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/>
</svg>`;

let currentUserPromise = null;

function getCurrentUser() {
    if (!currentUserPromise) {
        currentUserPromise = fetch(`${urlApi}/users/me`, { credentials: 'include' })
            .then(response => (response.ok ? response.json() : null))
            .then(user => (user && user.url ? user : null))
            .catch(() => null)
            .then(user => {
                if (!user) currentUserPromise = null;
                return user;
            });
    }
    return currentUserPromise;
}

const today = new Date();
let viewYear = today.getFullYear();
let viewMonth = today.getMonth();

let selectedDate = formatDate(today.getFullYear(), today.getMonth(), today.getDate());

// Vindo do painel: calendar.html?date=AAAA-MM-DD abre o calendário já no mês e no dia da data
const requestedDate = new URLSearchParams(window.location.search).get('date');
if (/^\d{4}-\d{2}-\d{2}$/.test(requestedDate || '')) {
    const [year, month, day] = requestedDate.split('-').map(Number);
    const parsed = new Date(year, month - 1, day);
    // descarta datas impossíveis (ex.: 2026-02-31)
    if (parsed.getFullYear() === year && parsed.getMonth() === month - 1 && parsed.getDate() === day) {
        viewYear = year;
        viewMonth = month - 1;
        selectedDate = requestedDate;
    }
}

function formatDate(year, month, day) {
    return `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
}

function localDateFromInstant(isoString) {
    const date = new Date(isoString);
    return formatDate(date.getFullYear(), date.getMonth(), date.getDate());
}

function instantFromLocalDate(dateString) {
    const [year, month, day] = dateString.split('-').map(Number);
    return new Date(year, month - 1, day).toISOString();
}

function updateSelectedLabel() {
    const title = document.querySelector('aside h3');
    if (!title) return;
    const [year, month, day] = selectedDate.split('-').map(Number);
    title.textContent = new Date(year, month - 1, day).toLocaleDateString('pt-BR', {
        weekday: 'long',
        day: 'numeric',
        month: 'long'
    });
}

function dotClass(event) {
    return ['personal', 'group', 'guidance'].includes(event.type) ? event.type : 'personal';
}

// Data já passada (anterior a hoje): "AAAA-MM-DD" compara certo como texto
function isOverdue(event) {
    const now = new Date();
    return event.date < formatDate(now.getFullYear(), now.getMonth(), now.getDate());
}

function createAlertMark() {
    const mark = document.createElement('span');
    mark.classList.add('alert-mark');
    mark.textContent = '!';
    mark.setAttribute('aria-hidden', 'true');
    return mark;
}

function eventsForDate(date) {
    if (eventsStatus !== 'ready') return [];
    return events.filter(event => event.date === date && matchesActiveFilter(event));
}

function createDayEventChip(event) {
    const chip = document.createElement('div');
    chip.classList.add('day-event');
    chip.title = event.title;

    const dot = document.createElement('span');
    dot.classList.add('dot', dotClass(event));

    const title = document.createElement('span');
    title.classList.add('day-event-title');
    title.textContent = event.title;

    chip.append(dot, title);

    if (isOverdue(event)) {
        chip.classList.add('is-overdue');
        chip.title = `${event.title} — data vencida`;
        chip.appendChild(createAlertMark());
    }

    return chip;
}

function createDayCell(year, month, day, isOtherMonth) {
    const cell = document.createElement('div');
    cell.classList.add('day');
    cell.dataset.date = formatDate(year, month, day);

    const number = document.createElement('span');
    number.classList.add('day-number');
    number.textContent = day;
    cell.appendChild(number);

    if (isOtherMonth) {
        cell.classList.add('other-month');
    } else if (
        year === today.getFullYear() &&
        month === today.getMonth() &&
        day === today.getDate()
    ) {
        cell.classList.add('today');
    }

    if (cell.dataset.date === selectedDate) {
        cell.classList.add('selected');
    }

    const dayEvents = eventsForDate(cell.dataset.date);
    dayEvents.slice(0, MAX_EVENTS_PER_DAY).forEach(event => {
        cell.appendChild(createDayEventChip(event));
    });
    if (dayEvents.length > MAX_EVENTS_PER_DAY) {
        const more = document.createElement('div');
        more.classList.add('day-more');
        more.textContent = `+${dayEvents.length - MAX_EVENTS_PER_DAY} mais`;
        cell.appendChild(more);
    }

    cell.addEventListener('click', () => {
        const changedMonth = year !== viewYear || month !== viewMonth;
        selectedDate = cell.dataset.date;
        viewYear = year;
        viewMonth = month;
        renderCalendar();
        if (changedMonth) loadEvents();
    });

    return cell;
}

function renderCalendar() {
    const daysContainer = document.getElementById('daysContainer');
    const monthTitle = document.getElementById('monthTitle');

    monthTitle.textContent = `${MONTH_NAMES[viewMonth]} ${viewYear}`;
    daysContainer.innerHTML = '';
    updateSelectedLabel();
    renderEvents();

    const firstWeekday = new Date(viewYear, viewMonth, 1).getDay();
    const totalDays = new Date(viewYear, viewMonth + 1, 0).getDate();
    const prevMonthTotalDays = new Date(viewYear, viewMonth, 0).getDate();

    const prev = new Date(viewYear, viewMonth - 1, 1);
    const next = new Date(viewYear, viewMonth + 1, 1);

    for (let i = firstWeekday - 1; i >= 0; i--) {
        const day = prevMonthTotalDays - i;
        daysContainer.appendChild(createDayCell(prev.getFullYear(), prev.getMonth(), day, true));
    }

    for (let day = 1; day <= totalDays; day++) {
        daysContainer.appendChild(createDayCell(viewYear, viewMonth, day, false));
    }

    const remaining = 42 - (firstWeekday + totalDays);
    for (let day = 1; day <= remaining; day++) {
        daysContainer.appendChild(createDayCell(next.getFullYear(), next.getMonth(), day, true));
    }
}

function getVisibleRange() {
    const firstWeekday = new Date(viewYear, viewMonth, 1).getDay();
    const totalCells = 42;

    const from = new Date(viewYear, viewMonth, 1 - firstWeekday);
    const to = new Date(viewYear, viewMonth, 1 - firstWeekday + totalCells);
    return { from: from.toISOString(), to: to.toISOString() };
}

let events = [];
let eventsStatus = 'loading';
let eventsRequestId = 0;

async function loadEvents() {
    const requestId = ++eventsRequestId;
    eventsStatus = 'loading';
    renderCalendar();

    try {
        const user = await getCurrentUser();
        if (!user) throw new Error('Usuário logado não encontrado.');

        const { from, to } = getVisibleRange();
        const params = new URLSearchParams({ userUrl: user.url, from, to });

        const response = await fetch(`${API_ISSUES}/events?${params}`, { credentials: 'include' });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        const data = await response.json();
        if (requestId !== eventsRequestId) return;

        events = data.map(event => ({
            ...event,
            date: localDateFromInstant(event.limitDate)
        }));
        eventsStatus = 'ready';
    } catch (error) {
        if (requestId !== eventsRequestId) return;
        console.error('Erro ao buscar as datas:', error);
        events = [];
        eventsStatus = 'error';
    }

    renderCalendar();
}

function renderEvents() {
    const container = document.getElementById('eventsList');
    if (!container) return;
    container.innerHTML = '';

    const showMessage = text => {
        const p = document.createElement('p');
        p.classList.add('events-empty', 'paragraph');
        p.textContent = text;
        container.appendChild(p);
    };

    if (eventsStatus === 'loading') return showMessage('Carregando datas...');
    if (eventsStatus === 'error') return showMessage('Não foi possível carregar as datas.');

    const dayEvents = eventsForDate(selectedDate);

    if (dayEvents.length === 0) return showMessage('Nenhuma data para este dia.');

    dayEvents.forEach(event => {
        const article = document.createElement('article');

        const content = document.createElement('div');
        content.classList.add('event-content');

        const header = document.createElement('div');
        header.classList.add('event-header');

        const dot = document.createElement('span');
        dot.classList.add('dot', dotClass(event));

        const title = document.createElement('h4');
        title.textContent = event.title;

        header.append(dot, title);

        if (isOverdue(event)) {
            article.classList.add('is-overdue');
            const badge = document.createElement('span');
            badge.classList.add('event-badge');
            badge.textContent = 'Vencida';
            header.appendChild(badge);
        }

        content.appendChild(header);

        if (event.description) {
            const description = document.createElement('p');
            description.textContent = event.description;
            content.appendChild(description);
        }

        const deleteButton = document.createElement('button');
        deleteButton.type = 'button';
        deleteButton.classList.add('event-delete');
        deleteButton.title = 'Excluir';
        deleteButton.setAttribute('aria-label', 'Excluir data');
        deleteButton.innerHTML = TRASH_ICON;
        deleteButton.addEventListener('click', () => deleteEvent(event.id));

        article.append(content, deleteButton);
        container.appendChild(article);
    });
}

async function deleteEvent(id) {
    if (!confirm('Excluir esta data?')) return;

    try {
        const response = await fetch(`${API_ISSUES}/${id}`, {
            method: 'DELETE',
            credentials: 'include'
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        setAddStatus('');
        await loadEvents();
    } catch (error) {
        console.error('Erro ao excluir a data:', error);
        setAddStatus('Não foi possível excluir a data.');
    }
}

const baseFilters = [
    { id: 'all', label: 'Todos', dot: null },
    { id: 'personal', label: 'Pessoal', dot: 'personal' }
];
let activeFilter = 'all';

function getFilters() {
    const groupFilters = userGroups.map(group => ({
        id: `group:${group.code}`,
        label: groupName(group),
        dot: 'group'
    }));
    return [...baseFilters, ...groupFilters];
}

function matchesActiveFilter(event) {
    if (activeFilter === 'all') return true;
    if (activeFilter === 'personal') return event.type === 'personal';
    return event.type === 'group' && `group:${event.groupCode}` === activeFilter;
}

function renderFilters() {
    const container = document.getElementById('filtersContainer');
    container.innerHTML = '';

    getFilters().forEach(filter => {
        const button = document.createElement('button');
        button.classList.add('filter-btn');
        button.dataset.filter = filter.id;

        if (filter.id === activeFilter) {
            button.classList.add('active');
        }

        if (filter.dot) {
            const dot = document.createElement('span');
            dot.classList.add('dot', filter.dot);
            button.appendChild(dot);
        }

        button.appendChild(document.createTextNode(filter.label));

        button.addEventListener('click', () => {
            activeFilter = filter.id;
            renderFilters();
            renderCalendar();
        });

        container.appendChild(button);
    });
}

let userGroups = [];

function groupName(group) {
    return group.tccName || group.name || group.code;
}

async function loadGroups() {
    try {
        const user = await getCurrentUser();
        if (!user) throw new Error('Usuário logado não encontrado.');

        const params = new URLSearchParams({ url: user.url });
        const response = await fetch(`${urlApi}/groups/user?${params}`, { credentials: 'include' });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        userGroups = await response.json();
    } catch (error) {
        console.error('Erro ao buscar os grupos:', error);
        userGroups = [];
    }

    populateTagSelect();
    renderFilters();
}

function populateTagSelect() {
    const select = document.getElementById('newEventTag');
    select.innerHTML = '';

    const personal = document.createElement('option');
    personal.value = 'personal';
    personal.textContent = 'Pessoal';
    select.appendChild(personal);

    userGroups.forEach(group => {
        const option = document.createElement('option');
        option.value = String(group.id);
        option.textContent = groupName(group);
        select.appendChild(option);
    });
}

function setAddStatus(text) {
    const status = document.getElementById('addStatus');
    if (status) status.textContent = text;
}

async function addEvent() {
    const titleInput = document.getElementById('newEventTitle');
    const descriptionInput = document.getElementById('newEventDescription');
    const tagSelect = document.getElementById('newEventTag');
    const addButton = document.getElementById('addEventBtn');

    const title = titleInput.value.trim();
    if (!title) {
        setAddStatus('Informe um título.');
        return;
    }

    const user = await getCurrentUser();
    if (!user) {
        setAddStatus('Usuário logado não encontrado.');
        return;
    }

    const isPersonal = tagSelect.value === 'personal';

    const body = {
        title,
        description: descriptionInput ? (descriptionInput.value.trim() || null) : null,
        limitDate: instantFromLocalDate(selectedDate),
        group: isPersonal ? null : { id: Number(tagSelect.value) },
        author: { id: user.id },
        visibility: isPersonal ? VISIBILITY.personal : VISIBILITY.group
    };

    addButton.disabled = true;
    setAddStatus('Adicionando...');

    try {
        const response = await fetch(API_ISSUES, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include',
            body: JSON.stringify(body)
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        titleInput.value = '';
        if (descriptionInput) descriptionInput.value = '';
        setAddStatus('');
        await loadEvents();
    } catch (error) {
        console.error('Erro ao criar a data:', error);
        setAddStatus('Não foi possível adicionar a data.');
    } finally {
        addButton.disabled = false;
    }
}

function changeMonth(delta) {
    const date = new Date(viewYear, viewMonth + delta, 1);
    viewYear = date.getFullYear();
    viewMonth = date.getMonth();
    loadEvents();
}

document.addEventListener('DOMContentLoaded', async function () {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    initMenu();

    document.getElementById('prevMonth').addEventListener('click', () => changeMonth(-1));
    document.getElementById('nextMonth').addEventListener('click', () => changeMonth(1));
    document.getElementById('addEventBtn').addEventListener('click', addEvent);

    populateTagSelect();
    renderFilters();
    renderCalendar();
    await Promise.all([loadGroups(), loadEvents()]);
});
