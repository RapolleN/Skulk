import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { renderMessage } from '../js/common/messageBoxScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

const WEEK_DAYS = [
    { short: 'SEG', name: 'Segunda' },
    { short: 'TER', name: 'Terça' },
    { short: 'QUA', name: 'Quarta' },
    { short: 'QUI', name: 'Quinta' },
    { short: 'SEX', name: 'Sexta' },
    { short: 'SÁB', name: 'Sábado' },
    { short: 'DOM', name: 'Domingo' }
];
const MONTHS = ['jan.', 'fev.', 'mar.', 'abr.', 'mai.', 'jun.', 'jul.', 'ago.', 'set.', 'out.', 'nov.', 'dez.'];
const MS_PER_DAY = 24 * 60 * 60 * 1000;
const WINDOW_DAYS = 7;
const ISSUES_BACK_DAYS = 30;
const ISSUES_AHEAD_DAYS = 90;

const CHECK_ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 6 9 17l-5-5"/></svg>';

const els = {};

window.addEventListener('DOMContentLoaded', async function () {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    initMenu();

    els.statDeliveries = document.getElementById('statDeliveries');
    els.statDeliveriesLabel = document.getElementById('statDeliveriesLabel');
    els.statGroups = document.getElementById('statGroups');
    els.statGroupsLabel = document.getElementById('statGroupsLabel');
    els.statMessages = document.getElementById('statMessages');
    els.statMessagesLabel = document.getElementById('statMessagesLabel');
    els.weekGrid = document.getElementById('weekGrid');
    els.deliveriesGrid = document.getElementById('deliveriesGrid');

    renderWeek();

    try {
        const data = await loadDashboardData();
        renderStats(data.stats);
        renderWeek(data.tasks);
        renderDeliveries(data.deliveries);
    } catch (error) {
        console.error('Erro ao carregar o painel:', error);
        renderMessage('error', 'Não foi possível carregar o painel.');
        renderDeliveries([]);
    }
});

//* ------------------- *//
//* -- Utilidades    -- *//
//* ------------------- *//

async function getJson(url) {
    const response = await fetch(url, { credentials: 'include' });
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    return response.json();
}

function plural(count, singular, pluralForm) {
    return count === 1 ? singular : pluralForm;
}

function startOfDay(date) {
    return new Date(date.getFullYear(), date.getMonth(), date.getDate());
}

function daysBetween(from, to) {
    return Math.round((startOfDay(to) - startOfDay(from)) / MS_PER_DAY);
}

function parseDate(value) {
    if (!value) return null;

    if (Array.isArray(value)) {
        const [year, month, day, hour = 0, minute = 0] = value;
        return new Date(year, month - 1, day, hour, minute);
    }

    if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
        const [year, month, day] = value.split('-').map(Number);
        return new Date(year, month - 1, day);
    }

    const parsed = new Date(value);
    return Number.isNaN(parsed.getTime()) ? null : parsed;
}

function toDateParam(date) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
}

function formatShortDate(date) {
    return `${String(date.getDate()).padStart(2, '0')} de ${MONTHS[date.getMonth()]}`;
}

function relativeLabel(diff) {
    if (diff === 0) return 'Hoje';
    if (diff === 1) return 'amanhã';
    if (diff === -1) return 'ontem';
    if (diff < 0) return `há ${-diff} dias`;
    return `em ${diff} dias`;
}

//* ------------------- *//
//* -- Dados         -- *//
//* ------------------- *//
function normalizeIssue(issue, groupsByCode) {
    const due = parseDate(issue.limitDate);
    const kind = ['personal', 'group', 'guidance'].includes(issue.type) ? issue.type : 'personal';
    const groupName = groupsByCode.get(issue.groupCode);

    let context = 'Pessoal';
    if (kind === 'guidance') context = groupName ? `Orientação — ${groupName}` : 'Orientação';
    else if (kind === 'group') context = groupName ? `Grupo — ${groupName}` : 'Grupo';

    return {
        title: issue.title || 'Sem título',
        due,
        hasDeadline: !!due,
        done: false,
        kind,
        context
    };
}

async function loadIssues(userUrl) {
    try {
        const today = startOfDay(new Date());
        const from = new Date(today.getFullYear(), today.getMonth(), today.getDate() - ISSUES_BACK_DAYS);
        const to = new Date(today.getFullYear(), today.getMonth(), today.getDate() + ISSUES_AHEAD_DAYS);

        const params = new URLSearchParams({ userUrl, from: from.toISOString(), to: to.toISOString() });
        const raw = await getJson(`${urlApi}/issues/events?${params}`);
        console.info(`[Dashboard] Issues recebidos: ${raw.length}`);
        return raw;
    } catch (error) {
        console.error('[Dashboard] Falha ao buscar os issues do calendário:', error);
        renderMessage('error', 'Não foi possível carregar as datas do calendário.');
        return [];
    }
}

async function loadGroups(userUrl) {
    try {
        return await getJson(`${urlApi}/groups/user?${new URLSearchParams({ url: userUrl })}`);
    } catch (error) {
        console.warn('Nenhum grupo carregado:', error);
        return [];
    }
}

async function loadConversations() {
    try {
        return await getJson(`${urlApi}/chat/conversations`);
    } catch (error) {
        console.warn('Conversas não carregadas:', error);
        return [];
    }
}

async function loadDashboardData() {
    const me = await getJson(`${urlApi}/users/me`);

    const [groups, conversations, rawIssues] = await Promise.all([
        loadGroups(me.url),
        loadConversations(),
        loadIssues(me.url)
    ]);

    const today = startOfDay(new Date());

    const groupsByCode = new Map(groups.map(group => [group.code, group.tccName || group.name || group.code]));

    const tasks = rawIssues
        .map(issue => normalizeIssue(issue, groupsByCode))
        .filter(issue => issue.due);

    const deliveries = [...tasks].sort((a, b) => a.due - b.due);

    return {
        tasks,
        deliveries,
        stats: {
            deliveries: deliveries.filter(task => {
                const diff = daysBetween(today, task.due);
                return task.hasDeadline && diff >= 0 && diff <= WINDOW_DAYS;
            }).length,
            groups: groups.length,
            pending: conversations.filter(conv => conv.lastMessage && conv.lastSenderUrl && conv.lastSenderUrl !== me.url).length
        }
    };
}

//* ------------------- *//
//* -- Render        -- *//
//* ------------------- *//

function renderStats({ deliveries, groups, pending }) {
    els.statDeliveries.textContent = deliveries;
    els.statDeliveriesLabel.textContent = `${plural(deliveries, 'entrega', 'entregas')} nos próximos ${WINDOW_DAYS} dias`;

    els.statGroups.textContent = groups;
    els.statGroupsLabel.textContent = plural(groups, 'grupo ativo', 'grupos ativos');

    els.statMessages.textContent = pending;
    els.statMessagesLabel.textContent = plural(pending, 'conversa aguardando resposta', 'conversas aguardando resposta');
}

function renderWeek(tasks = []) {
    const today = startOfDay(new Date());
    const mondayOffset = (today.getDay() + 6) % 7;

    els.weekGrid.replaceChildren();

    WEEK_DAYS.forEach((day, index) => {
        const date = new Date(today.getFullYear(), today.getMonth(), today.getDate() - mondayOffset + index);
        const isToday = daysBetween(today, date) === 0;
        const dayTasks = tasks.filter(task => task.hasDeadline && daysBetween(date, task.due) === 0);

        const card = document.createElement('article');
        card.classList.add('day-card');
        if (isToday) {
            card.classList.add('is-today');
            card.setAttribute('aria-current', 'date');
        }

        const short = document.createElement('span');
        short.classList.add('day-short');
        short.textContent = day.short;

        const name = document.createElement('span');
        name.classList.add('day-name');
        name.textContent = day.name;

        card.append(short, name);

        if (isToday) {
            const badge = document.createElement('div');
            badge.classList.add('day-today');
            badge.innerHTML = `${CHECK_ICON}<span>Hoje</span>`;
            card.appendChild(badge);
        }

        if (dayTasks.length > 0) {
            const dots = document.createElement('div');
            dots.classList.add('day-dots');
            dots.title = `${dayTasks.length} ${plural(dayTasks.length, 'entrega', 'entregas')}`;

            dayTasks.slice(0, 3).forEach(task => {
                const dot = document.createElement('span');
                dot.classList.add('day-dot', `kind-${task.kind}`);
                dots.appendChild(dot);
            });
            card.appendChild(dots);
        }

        els.weekGrid.appendChild(card);
    });
}

function renderDeliveries(deliveries) {
    els.deliveriesGrid.replaceChildren();

    if (deliveries.length === 0) {
        const empty = document.createElement('p');
        empty.classList.add('deliveries-empty');
        empty.textContent = 'Nenhuma entrega pendente.';
        els.deliveriesGrid.appendChild(empty);
        return;
    }

    const today = startOfDay(new Date());

    deliveries.forEach(task => {
        const diff = daysBetween(today, task.due);
        const isOverdue = task.hasDeadline && diff < 0;

        const item = document.createElement('article');
        const calendarUrl = `calendar.html?date=${toDateParam(task.due)}`;
        item.setAttribute('role', 'link');
        item.tabIndex = 0;
        item.style.cursor = 'pointer';
        item.addEventListener('click', () => { window.location.href = calendarUrl; });
        item.addEventListener('keydown', event => {
            if (event.key === 'Enter' || event.key === ' ') {
                event.preventDefault();
                window.location.href = calendarUrl;
            }
        });
        item.classList.add('delivery-item');
        if (isOverdue) item.classList.add('is-overdue');

        const dot = document.createElement('span');
        dot.classList.add('delivery-dot', `kind-${task.kind}`);

        const body = document.createElement('div');
        body.classList.add('delivery-body');

        const heading = document.createElement('div');
        heading.classList.add('delivery-heading');

        const title = document.createElement('h3');
        title.classList.add('delivery-title');
        title.textContent = task.title;
        title.title = task.title;
        heading.appendChild(title);

        if (isOverdue) {
            const badge = document.createElement('span');
            badge.classList.add('delivery-badge');
            badge.textContent = 'Vencida';
            heading.appendChild(badge);
        }

        const context = document.createElement('p');
        context.classList.add('delivery-context');
        context.textContent = task.context;

        body.append(heading, context);

        const when = document.createElement('div');
        when.classList.add('delivery-when');

        const date = document.createElement('span');
        date.classList.add('delivery-date');
        date.textContent = formatShortDate(task.due);

        const relative = document.createElement('span');
        relative.classList.add('delivery-relative');
        if (task.hasDeadline && diff === 0) relative.classList.add('is-today');
        if (isOverdue) relative.classList.add('is-overdue');
        relative.textContent = relativeLabel(diff);

        when.append(date, relative);

        item.append(dot, body, when);
        els.deliveriesGrid.appendChild(item);
    });
}