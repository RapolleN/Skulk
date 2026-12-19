import { protectRoute, loadMenu, urlApi } from './common/commonScript.js';
import { renderMessage } from './common/messageBoxScript.js';
import { initMenu } from './common/menuScript.js';
import { Client } from 'https://cdn.jsdelivr.net/npm/@stomp/stompjs@7.0.0/+esm';

const CHAT_API = `${urlApi}/chat`;
const CONTACTS_API = `${urlApi}/groups/contacts`;
const GROUPS_API = `${urlApi}/groups/user`;
const WS_URL = new URL(urlApi).origin.replace(/^http/, 'ws') + '/livechat';

let me = null;
// Cada item é uma conversa privada (type 'private', key = url do usuário)
// ou um grupo (type 'group', key = "group:CODIGO")
let conversations = [];
let activeKey = null;
let stompClient = null;
let renderedIds = new Set();
let loadToken = 0;

const els = {};

async function getJson(url) {
    const response = await fetch(url, { credentials: 'include' });
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    return response.json();
}

function initials(name) {
    const parts = (name || '?').trim().split(/\s+/);
    const first = parts[0]?.[0] || '?';
    const last = parts.length > 1 ? parts[parts.length - 1][0] : '';
    return (first + last).toUpperCase();
}

function formatTime(isoString) {
    return new Date(isoString).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
}

function createAvatar(name) {
    const avatar = document.createElement('div');
    avatar.classList.add('avatar');
    avatar.textContent = initials(name);
    return avatar;
}

// Em telas pequenas a lista e a conversa são telas separadas; esta classe mostra a conversa
function showChatPanel() {
    els.chat.classList.add('chat--open');
}

function groupKey(code) {
    return `group:${code}`;
}

function findConversation(key) {
    return conversations.find(conv => conv.key === key);
}

function normalizeConversation(dto) {
    return {
        key: dto.userUrl,
        type: 'private',
        userUrl: dto.userUrl,
        groupCode: null,
        name: dto.name || dto.userUrl,
        lastMessage: dto.lastMessage || '',
        lastMessageAt: dto.lastMessageAt || null,
        lastSenderUrl: dto.lastSenderUrl || null,
        lastSenderName: null,
        unread: 0
    };
}

function normalizeGroup(group) {
    return {
        key: groupKey(group.code),
        type: 'group',
        userUrl: null,
        groupCode: group.code,
        name: group.tccName || group.name || group.code,
        lastMessage: '',
        lastMessageAt: null,
        lastSenderUrl: null,
        lastSenderName: null,
        unread: 0
    };
}

function sortConversations() {
    conversations.sort((a, b) => {
        if (a.lastMessageAt && b.lastMessageAt) return b.lastMessageAt.localeCompare(a.lastMessageAt);
        if (a.lastMessageAt) return -1;
        if (b.lastMessageAt) return 1;
        return a.name.localeCompare(b.name, 'pt-BR');
    });
}

async function loadContacts() {
    try {
        const params = new URLSearchParams({ userUrl: me.url });
        const response = await fetch(`${CONTACTS_API}?${params}`, { credentials: 'include' });

        // 404 = sem contatos (usuário fora de grupos) ou rota ainda não existe no backend:
        // a lista de conversas continua funcionando, então não mostramos erro ao usuário
        if (response.status === 404) {
            console.warn(`Contatos dos grupos indisponíveis (HTTP 404): ${CONTACTS_API}`);
            return [];
        }
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return await response.json();
    } catch (error) {
        console.error('Erro ao buscar os contatos dos grupos:', error);
        renderMessage('error', 'Não foi possível carregar seus contatos.');
        return [];
    }
}

async function loadGroups() {
    try {
        const params = new URLSearchParams({ url: me.url });
        const response = await fetch(`${GROUPS_API}?${params}`, { credentials: 'include' });

        // o backend responde 404 quando o usuário ainda não participa de nenhum grupo
        if (response.status === 404) return [];
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return await response.json();
    } catch (error) {
        console.error('Erro ao buscar os grupos:', error);
        renderMessage('error', 'Não foi possível carregar seus grupos.');
        return [];
    }
}

function mergeContacts(contacts) {
    const known = new Set(conversations.filter(conv => conv.type === 'private').map(conv => conv.userUrl));

    contacts.forEach(contact => {
        if (!contact.url || contact.url === me.url || known.has(contact.url)) return;
        known.add(contact.url);
        conversations.push(normalizeConversation({ userUrl: contact.url, name: contact.name }));
    });
}

function mergeGroups(groups) {
    const known = new Set(conversations.filter(conv => conv.type === 'group').map(conv => conv.key));

    groups.forEach(group => {
        if (!group.code || known.has(groupKey(group.code))) return;
        known.add(groupKey(group.code));
        conversations.push(normalizeGroup(group));
    });
}

function previewText(conv) {
    if (!conv.lastMessage) return conv.type === 'group' ? 'Conversa do grupo' : 'Iniciar conversa';

    let prefix = '';
    if (conv.lastSenderUrl && conv.lastSenderUrl === me.url) prefix = 'Você: ';
    else if (conv.type === 'group' && conv.lastSenderName) prefix = `${conv.lastSenderName}: `;

    return prefix + conv.lastMessage;
}

function renderConversations() {
    const term = els.search.value.trim().toLowerCase();
    els.list.innerHTML = '';

    const visible = conversations.filter(conv => conv.name.toLowerCase().includes(term));

    if (visible.length === 0) {
        const p = document.createElement('p');
        p.classList.add('list-empty');
        p.textContent = conversations.length === 0
            ? 'Você ainda não tem contatos. Entre em um grupo para conversar com seus colegas.'
            : 'Nenhuma conversa encontrada.';
        els.list.appendChild(p);
        return;
    }

    visible.forEach(conv => {
        const item = document.createElement('button');
        item.type = 'button';
        item.classList.add('conversation-item');
        if (conv.key === activeKey) item.classList.add('active');

        const info = document.createElement('div');
        info.classList.add('conversation-info');

        const name = document.createElement('div');
        name.classList.add('conversation-name');

        const nameText = document.createElement('span');
        nameText.classList.add('name-text');
        nameText.textContent = conv.name;
        name.appendChild(nameText);

        if (conv.type === 'group') {
            const tag = document.createElement('span');
            tag.classList.add('group-tag');
            tag.textContent = 'Grupo';
            name.appendChild(tag);
        }

        const preview = document.createElement('div');
        preview.classList.add('conversation-preview');
        preview.textContent = previewText(conv);

        info.append(name, preview);
        item.append(createAvatar(conv.name), info);

        if (conv.unread > 0) {
            const badge = document.createElement('span');
            badge.classList.add('unread-badge');
            badge.textContent = conv.unread > 99 ? '99+' : conv.unread;
            item.appendChild(badge);
        }

        item.addEventListener('click', () => {
            showChatPanel();
            openConversation(conv.key);
        });
        els.list.appendChild(item);
    });
}

async function ensureConversation(userUrl) {
    let conv = findConversation(userUrl);
    if (conv) return conv;

    try {
        const contact = await getJson(`${CHAT_API}/contacts/${encodeURIComponent(userUrl)}`);
        conv = normalizeConversation({ userUrl: contact.userUrl, name: contact.name });
        conversations.push(conv);
        return conv;
    } catch (error) {
        console.error('Erro ao buscar o contato:', error);
        renderMessage('error', 'Usuário não encontrado.');
        return null;
    }
}

function appendMessage(dto) {
    if (renderedIds.has(dto.id)) return;
    renderedIds.add(dto.id);

    els.messages.querySelector('.chat-placeholder')?.remove();

    const isMine = dto.senderUrl === me.url;
    const bubble = document.createElement('div');
    bubble.classList.add('message', isMine ? 'sent' : 'received');

    // Em grupo, mostra quem enviou a mensagem recebida
    if (dto.groupCode && !isMine) {
        const sender = document.createElement('span');
        sender.classList.add('message-sender');
        sender.textContent = dto.senderName || dto.senderUrl;
        bubble.appendChild(sender);
    }

    const text = document.createElement('span');
    text.textContent = dto.content;

    const time = document.createElement('span');
    time.classList.add('message-time');
    time.textContent = formatTime(dto.sentAt);

    bubble.append(text, time);
    els.messages.appendChild(bubble);
    els.messages.scrollTop = els.messages.scrollHeight;
}

function showPlaceholder(text) {
    els.messages.innerHTML = '';
    const p = document.createElement('p');
    p.classList.add('chat-placeholder');
    p.textContent = text;
    els.messages.appendChild(p);
}

function messagesUrl(conv) {
    if (conv.type === 'group') {
        return `${CHAT_API}/groups/${encodeURIComponent(conv.groupCode)}/messages`;
    }
    return `${CHAT_API}/messages?${new URLSearchParams({ with: conv.userUrl })}`;
}

async function openConversation(key) {
    const conv = findConversation(key);
    if (!conv) return;

    activeKey = key;
    conv.unread = 0;
    renderedIds = new Set();
    const token = ++loadToken;

    els.chatName.textContent = conv.name;
    els.chatSubtitle.textContent = conv.type === 'group' ? 'Conversa do grupo' : `@${conv.userUrl}`;
    els.chatAvatar.textContent = initials(conv.name);
    els.header.hidden = false;
    els.composer.hidden = false;

    renderConversations();
    updateComposerState();
    showPlaceholder('Carregando mensagens...');

    try {
        const messages = await getJson(messagesUrl(conv));
        if (token !== loadToken || activeKey !== key) return;

        els.messages.innerHTML = '';
        renderedIds = new Set();
        if (messages.length === 0) {
            showPlaceholder(conv.type === 'group'
                ? 'Nenhuma mensagem no grupo ainda. Diga olá!'
                : 'Nenhuma mensagem ainda. Diga olá!');
        } else {
            messages.forEach(appendMessage);
        }
    } catch (error) {
        console.error('Erro ao buscar as mensagens:', error);
        if (token === loadToken) showPlaceholder('Não foi possível carregar as mensagens.');
    }

    els.input.focus();
}

async function handleIncoming(dto) {
    let conv;

    if (dto.groupCode) {
        conv = findConversation(groupKey(dto.groupCode));
        if (!conv) return; // grupo que não está na lista deste usuário
    } else {
        const otherUrl = dto.senderUrl === me.url ? dto.recipientUrl : dto.senderUrl;
        conv = await ensureConversation(otherUrl);
        if (!conv) return;
    }

    conv.lastMessage = dto.content;
    conv.lastMessageAt = dto.sentAt;
    conv.lastSenderUrl = dto.senderUrl;
    conv.lastSenderName = dto.senderName || null;

    if (conv.key === activeKey) {
        appendMessage(dto);
    } else if (dto.senderUrl !== me.url) {
        conv.unread += 1;
    }

    sortConversations();
    renderConversations();
}

function isConnected() {
    return !!stompClient && stompClient.connected;
}

function updateComposerState() {
    const enabled = isConnected() && !!activeKey;
    els.input.disabled = !enabled;
    els.sendBtn.disabled = !enabled;
    els.input.placeholder = isConnected() ? 'Escreva uma mensagem...' : 'Conectando ao chat...';
}

function connectSocket() {
    stompClient = new Client({
        brokerURL: WS_URL,
        reconnectDelay: 5000,
        onConnect: () => {
            stompClient.subscribe('/user/queue/messages', frame => handleIncoming(JSON.parse(frame.body)));
            stompClient.subscribe('/user/queue/errors', frame => renderMessage('error', frame.body));
            updateComposerState();
            if (activeKey) openConversation(activeKey);
        },
        onWebSocketClose: updateComposerState,
        onStompError: frame => console.error('Erro STOMP:', frame.headers['message'])
    });
    stompClient.activate();
}

function sendMessage(event) {
    event.preventDefault();

    const content = els.input.value.trim();
    const conv = findConversation(activeKey);
    if (!content || !conv || !isConnected()) return;

    if (conv.type === 'group') {
        stompClient.publish({
            destination: '/app/chat.group.send',
            body: JSON.stringify({ groupCode: conv.groupCode, content })
        });
    } else {
        stompClient.publish({
            destination: '/app/chat.send',
            body: JSON.stringify({ recipientUrl: conv.userUrl, content })
        });
    }
    els.input.value = '';
}

document.addEventListener('DOMContentLoaded', async function () {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    initMenu();

    els.list = document.getElementById('conversationList');
    els.search = document.getElementById('searchConversation');
    els.header = document.getElementById('chatHeader');
    els.chatAvatar = document.getElementById('chatAvatar');
    els.chatName = document.getElementById('chatName');
    els.chatSubtitle = document.getElementById('chatSubtitle');
    els.messages = document.getElementById('messages');
    els.composer = document.getElementById('composer');
    els.input = document.getElementById('messageInput');
    els.sendBtn = document.getElementById('sendBtn');
    els.chat = document.querySelector('.chat');
    els.backBtn = document.getElementById('backToList');

    els.search.addEventListener('input', renderConversations);
    els.composer.addEventListener('submit', sendMessage);
    els.backBtn.addEventListener('click', () => els.chat.classList.remove('chat--open'));

    try {
        me = await getJson(`${urlApi}/users/me`);
        const [list, contacts, groups] = await Promise.all([
            getJson(`${CHAT_API}/conversations`),
            loadContacts(),
            loadGroups()
        ]);
        conversations = list.map(normalizeConversation);
        mergeContacts(contacts);
        mergeGroups(groups);
        sortConversations();
    } catch (error) {
        console.error('Erro ao carregar o chat:', error);
        renderMessage('error', 'Não foi possível carregar as conversas.');
        return;
    }

    renderConversations();
    updateComposerState();
    connectSocket();

    const query = new URLSearchParams(window.location.search);
    const withUrl = (query.get('to') || query.get('with') || '').trim();
    if (withUrl && withUrl !== me.url) {
        const conv = await ensureConversation(withUrl);
        if (conv) {
            showChatPanel();
            openConversation(withUrl);
        }
    }
});