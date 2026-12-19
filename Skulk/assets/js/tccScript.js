import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { renderMessage } from '../js/common/messageBoxScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

const urlParams = new URLSearchParams(window.location.search);
const groupUrl = urlParams.get('url');

let currentActiveNoteId = null;

function toggleColorPanel(event, noteId) {
    if (event) event.stopPropagation();

    const colorSec = document.getElementById("colorSec");
    if (!colorSec) return;

    const isVisible = colorSec.style.visibility === "visible";
    if (isVisible && currentActiveNoteId === noteId) {
        hideColorPanel();
        return;
    }

    currentActiveNoteId = noteId;
    colorSec.style.visibility = "visible";

    document.addEventListener("click", handleClickOutsideColorPanel);
    document.addEventListener("keydown", handleKeyDownColorPanel);
}

function hideColorPanel() {
    const colorSec = document.getElementById("colorSec");
    if (colorSec) {
        colorSec.style.visibility = "hidden";
    }
    currentActiveNoteId = null;

    document.removeEventListener("click", handleClickOutsideColorPanel);
    document.removeEventListener("keydown", handleKeyDownColorPanel);
}

function handleClickOutsideColorPanel(event) {
    const colorSec = document.getElementById("colorSec");
    if (!colorSec) return;

    const isClickInsidePanel = colorSec.contains(event.target);
    const isClickOnColorBtn = event.target.closest('.changeColorMessageBoardBtn');

    if (!isClickInsidePanel && !isClickOnColorBtn) {
        hideColorPanel();
    }
}

function handleKeyDownColorPanel(event) {
    if (event.key === "Escape" || event.key === "Esc") {
        hideColorPanel();
    }
}

async function changeNoteColor(color) {
    if (!currentActiveNoteId) return;

    try {
        const user = await getUserData();
        const group = await verifyIfGroupExists();

        if (!user || !user.url || !group || !group.code) {
            throw new Error("Invalid authentication or group data.");
        }

        const response = await fetch(`${urlApi}/groups/note/${currentActiveNoteId}?color=${color}&userUrl=${encodeURIComponent(user.url)}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Error updating note color!");
        }

        hideColorPanel();
        renderMessage('success', 'Color updated successfully!');
        await loadGroupInfo();
    } catch (error) {
        console.error("Error updating note color:", error);
        renderMessage('error', error.message || 'Failed to update note color.');
    }
}

document.addEventListener('DOMContentLoaded', async function () {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    await loadGroupInfo();
    initMenu();

    const addTaskBtn = document.getElementById("addTask");
    const addNoteBtn = document.getElementById("addNote");
    const createTaskInp = document.getElementById("taskInp");
    const createNoteInp = document.getElementById("noteInp");

    addTaskBtn.addEventListener("click", createTask);
    addNoteBtn.addEventListener('click', createNote);

    createTaskInp.addEventListener('keydown', async function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            await createTask();
        }
    });

    createNoteInp.addEventListener('keydown', async function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            await createNote();
        }
    });

    const colorElements = document.querySelectorAll("#colorSec .colors");
    colorElements.forEach(colorEl => {
        colorEl.addEventListener("click", async () => {
            const colorName = colorEl.id;
            await changeNoteColor(colorName);
        });
    });

    // Configura o input de arquivo globalmente uma única vez ao carregar a página
    setupGlobalGroupImageInput();

    await linkButtons();
});

//* ------------------------------- *//
//* -- Formats and Verifications -- *//
//* ------------------------------- *//

async function linkButtons() {
    const group = await verifyIfGroupExists();
    if (!group || !group.code) return;

    function redirect(destiny) {
        switch (destiny) {
            case "file":
                window.location.href = `${window.origin}/pages/files.html?group=${encodeURIComponent(group.code)}`;
                break;

            case "chat":
                window.location.href = `${window.origin}/pages/chat/chat.html?group=${encodeURIComponent(group.code)}`;
                break;

            case "calendar":
                window.location.href = `${window.origin}/pages/calendar.html?group=${encodeURIComponent(group.code)}`;
                break;

            default:
                break;
        }
    }

    const filesBtn = document.getElementById("filesBtn");
    const chatBtn = document.getElementById("chatBtn");
    const calendarBtn = document.getElementById("calendarBtn");

    if (filesBtn) filesBtn.addEventListener("click", () => redirect('file'));
    if (chatBtn) chatBtn.addEventListener("click", () => redirect('chat'));
    if (calendarBtn) calendarBtn.addEventListener("click", () => redirect('calendar'));
}

async function verifyIfUserCanEditTheTask(id) {
    try {
        const user = await getUserData();
        if (!user || !user.url) return false;

        const response = await fetch(`${urlApi}/groups/task/${id}/canEdit?editor=${encodeURIComponent(user.url)}`, {
            method: 'GET',
            headers: {
                "Content-Type": "application/json"
            },
            credentials: 'include'
        });

        if (!response.ok) {
            return false;
        }

        return await response.json();
    } catch (error) {
        console.error("Error on verifyIfUserCanEditTheTask: " + error);
        return false;
    }
}

async function verifyIfUserCanDeleteTheNote(id) {
    try {
        const user = await getUserData();
        if (!user || !user.url) return false;

        const response = await fetch(`${urlApi}/groups/note/${id}/canDelete?editor=${encodeURIComponent(user.url)}`, {
            method: 'GET',
            headers: {
                "Content-Type": "application/json"
            },
            credentials: 'include'
        });

        if (!response.ok) {
            return false;
        }

        return await response.json();
    } catch (error) {
        console.error("Error on verifyIfUserCanDeleteTheNote: " + error);
        return false;
    }
}

function takeColor(color) {
    switch (color) {
        case "YELLOW":
            return "#dcc335";

        case "BLUE":
            return '#35addc';

        case "RED":
            return '#d14646';

        case "GREEN":
            return '#48c04e';

        case "PINK":
            return "#eb89de";

        case "WHITE":
            return "#f1f1f1";

        case "ORANGE":
            return "#f7ac58";

        default:
            return null;
    }
}

function formatDate(date) {
    if (!date) return '';
    const [year, month, day] = date.split('-');
    return `${day}/${month}/${year}`;
}

//* ------------------- *//
//* -- Visual Render -- *//
//* ------------------- *//

function renderNotFound() {
    const main = document.querySelector('main');
    if (!main) return;
    main.innerHTML = `
    <section class="groupNotFound">
        <div>
            <h1 class="title">Grupo não encontrado!</h1>
            <p class="paragraph">Tente procurar novamente.</p>
        </div>
        <a href="../pages/group.html"><button>Voltar aos grupos</button></a>
    </section>`;
}

async function loadGroupInfo() {
    const group = await verifyIfGroupExists();
    if (!group) {
        renderNotFound();
        return;
    }

    const currentUser = await getUserData();

    document.getElementById("jsGroupName").innerText = group.tccName || '';
    document.getElementById("jsDescription").innerText = group.summary || '';
    document.getElementById("jsMemberNum").innerText = group.membersNum || '';
    document.getElementById("jsLeader").innerText = group.leader?.name || '';
    document.getElementById("jsDate").innerText = formatDate(group.formationDate);
    document.getElementById("jsCode").innerHTML = `${group.code}<button title="Copiar código" id="copyBtn"></button>`;

    renderTasks(await getTasks(group.code) ?? []);
    renderNotes(await getNotes(group.code) ?? []);
    renderMembers(await getMembers(group.code) ?? [], group.leader?.url, currentUser?.url, group.code);


    const rawGroupImg = group.imagePath;
    const defaultGroupImage = `${window.location.origin}/assets/images/tcc/groupDefault.svg`;
    const serverBaseUrl = new URL(urlApi).origin;

    let groupImagePath = defaultGroupImage;
    if (rawGroupImg) {
        if (rawGroupImg.startsWith('http')) {
            groupImagePath = `${rawGroupImg}?t=${new Date().getTime()}`;
        } else if (rawGroupImg.startsWith("/uploads")) {
            groupImagePath = `${serverBaseUrl}${rawGroupImg}?t=${new Date().getTime()}`;
        } else {
            groupImagePath = `${rawGroupImg}?t=${new Date().getTime()}`;
        }
    }

    const groupImageElement = document.getElementById("picture");
    if (groupImageElement) {
        groupImageElement.src = groupImagePath;
        groupImageElement.style.cursor = 'pointer';
    }

    document.getElementById("copyBtn").addEventListener("click", async () => {
        try {
            if (navigator.clipboard && navigator.clipboard.writeText) {
                await navigator.clipboard.writeText(group.code);
            } else {
                return renderMessage('error', 'Por favor, copie manualmente.', 'Erro ao usar Clipboard API');
            }
            renderMessage('success', 'Copiado para a área de cópia!', 'Copiado!');
            return;
        } catch (error) {
            console.error("Falha ao copiar: ", error);
            return renderMessage('error', 'Por favor, copie manualmente.', 'Erro ao usar Clipboard API');
        }
    });
}

function setupGlobalGroupImageInput() {
    let groupImageInput = document.getElementById("groupImageInput");
    if (!groupImageInput) {
        groupImageInput = document.createElement('input');
        groupImageInput.type = 'file';
        groupImageInput.id = 'groupImageInput';
        groupImageInput.accept = 'image/*';
        groupImageInput.style.display = 'none';
        document.body.appendChild(groupImageInput);
    }

    const groupImageElement = document.getElementById("picture");
    if (groupImageElement) {
        groupImageElement.addEventListener("click", () => {
            groupImageInput.click();
        });
    }

    groupImageInput.addEventListener("change", async () => {
        const group = await verifyIfGroupExists();
        if (group && group.code) {
            await updateGroupPicture(group.code, groupImageInput);
        }
    });
}

function renderTasks(taskList) {
    const taskField = document.getElementById("taskField");
    if (!taskField) return;

    if (!taskList || taskList.length === 0) {
        taskField.innerHTML = `<p class="paragraph">Não há tarefas</p>`;
        return;
    }
    taskField.innerHTML = "";

    taskList.forEach(task => {
        const taskDiv = document.createElement("div");
        taskDiv.classList.add("task");

        taskDiv.innerHTML = `
            <span>
                <input type="checkbox" class="taskInp">
                <label class="taskLabel">${task.task}</label>
            </span>
            <button title="Modificar tarefa" class="modifyTaskBtn"></button>
            <button title="Deletar tarefa" class="deleteTaskBtn"></button>
        `;

        const deleteBtn = taskDiv.querySelector(".deleteTaskBtn");
        const updateBtn = taskDiv.querySelector(".modifyTaskBtn");
        const taskInp = taskDiv.querySelector(".taskInp");
        const taskLabel = taskDiv.querySelector(".taskLabel");

        async function editVerify() {
            const canEdit = await verifyIfUserCanEditTheTask(task.id);

            if (canEdit) {
                deleteBtn.addEventListener("click", () => deleteTask(task.id, taskDiv));
                updateBtn.addEventListener("click", () => updateTask(task.id, taskLabel));
            } else {
                deleteBtn.style.visibility = "hidden";
                updateBtn.style.visibility = "hidden";
            }
        }

        editVerify();

        if (task.status === "MARKED") {
            taskInp.checked = true;
        } else if (task.status === "UNMARKED") {
            taskInp.checked = false;
        }

        taskInp.addEventListener("change", () => switchStatus(task.id, taskInp));
        taskField.appendChild(taskDiv);
    });
}

function renderNotes(notesList) {
    const noteField = document.getElementById("messages");
    if (!noteField) throw new Error("Campo de notas não encontrado! Recarregue a página.");

    if (!notesList || notesList.length === 0) {
        noteField.innerHTML = `<p class="paragraph">Não há notas</p>`;
        return;
    }
    noteField.innerHTML = "";

    notesList.forEach(note => {
        const noteDiv = document.createElement("div");
        noteDiv.classList.add("messageBoard");
        noteDiv.style.backgroundColor = takeColor(note.color);

        noteDiv.innerHTML = `
            <p><strong>${note.message}</strong></p>
            <span>
                <p>${note.user.name} ${formatDate(note.createDate)}, ${note.createTime}</p>
                <button title="Trocar de cor" class="changeColorMessageBoardBtn"></button>
                <button title="Deletar mensagem" class="deleteMessageBoardBtn"></button>
            </span>
        `;

        const deleteBtn = noteDiv.querySelector(".deleteMessageBoardBtn");
        const colorBtn = noteDiv.querySelector('.changeColorMessageBoardBtn');

        async function editVerify() {
            const canEdit = await verifyIfUserCanDeleteTheNote(note.id);

            if (canEdit) {
                deleteBtn.addEventListener("click", () => deleteNote(note.id, noteDiv));
                colorBtn.addEventListener("click", (e) => toggleColorPanel(e, note.id));
            } else {
                deleteBtn.style.visibility = 'hidden';
                colorBtn.style.visibility = 'hidden';
            }
        }

        editVerify();

        noteField.appendChild(noteDiv);
    });
}

function renderMembers(memberList, leaderUrl, currentUserUrl, groupCode) {
    const membersField = document.getElementById("members");
    if (!membersField) throw new Error("Campo de membros não encontrado! Recarregue a página.");
    membersField.innerHTML = '';

    const iAmLeader = currentUserUrl === leaderUrl;

    memberList.forEach(member => {
        const usrDiv = document.createElement("div");
        usrDiv.classList.add("usr");

        const isThisMemberLeader = leaderUrl === member.url;
        const isMe = currentUserUrl === member.url;

        let imgPath = "";
        const rawPath = member.imagePath;
        const defaultProfileImg = `${window.location.origin}/assets/images/profile/default_profile.svg`;
        const serverBaseUrl = new URL(urlApi).origin;

        if (!rawPath) {
            imgPath = defaultProfileImg;
        } else if (rawPath.startsWith('http')) {
            imgPath = `${rawPath}?t=${new Date().getTime()}`;
        } else if (rawPath.startsWith('/uploads')) {
            imgPath = `${serverBaseUrl}${rawPath}?t=${new Date().getTime()}`;
        } else {
            imgPath = `${rawPath}?t=${new Date().getTime()}`;
        }

        const youTag = currentUserUrl === member.url;

        usrDiv.innerHTML = `
            <div class="usrProfile">
                <img src="${imgPath}" alt="User Picture">
                <p class="paragraph">${member.name}${youTag ? ' (você)' : ''}</p>
            </div>

            <div class="usrAction">
                ${isThisMemberLeader ? '<span class="leaderTag" title="Líder do grupo"></span>' : '<span></span>'}
                <button title="Conversa privada" class="chatBtn"></button>
                <button title="Remover membro" class="removeBtn"></button>
            </div>
        `;

        const removeBtn = usrDiv.querySelector(".removeBtn");
        const chatBtn = usrDiv.querySelector(".chatBtn");

        if (iAmLeader && !isMe) {
            removeBtn.style.display = 'inline-block';
            removeBtn.addEventListener("click", () => deleteMember(groupCode, member.url, currentUserUrl, usrDiv));
        } else {
            removeBtn.style.display = 'none';
        }

        if (isMe) {
            chatBtn.style.display = 'none';
        } else {
            chatBtn.style.display = 'inline-block';
            chatBtn.addEventListener("click", function () {
                window.location.href = `${window.origin}/pages/chat.html?to=${encodeURIComponent(member.url)}`;
            });
        }

        membersField.appendChild(usrDiv);
    });
}

//* -------------- *//
//* -- Get Info -- *//
//* -------------- *//

async function getUserData() {
    try {
        const response = await fetch(`${urlApi}/users/me`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            throw new Error('Falha ao encontrar o usuário.');
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar os dados do usuário.');
        console.error("Error on getUserData: " + error);
        return null;
    }
}

async function getTasks(code) {
    try {
        const user = await getUserData();
        if (!user) throw new Error("User was not found to get tasks.");
        if (!code) throw new Error("Group code param was not found or null.");

        const response = await fetch(`${urlApi}/groups/tasks?code=${code}&userUrl=${user.url}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            throw new Error('Falha ao buscar as tarefas.');
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar as tarefas.');
        console.error("Error on getTasks: " + error);
        return null;
    }
}

async function getNotes(code) {
    try {
        const user = await getUserData();
        if (!user) throw new Error("User was not found to get notes.");

        const response = await fetch(`${urlApi}/groups/notes?code=${code}&userUrl=${user.url}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            throw new Error('Falha ao buscar as notas.');
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar as notas.');
        console.error("Error on getNotes: " + error);
        return null;
    }
}

async function getMembers(code) {
    try {
        const response = await fetch(`${urlApi}/groups/${code}/members`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            throw new Error('Falha ao buscar os membros.');
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar os membros.');
        return null;
    }
}

async function verifyIfGroupExists() {
    try {
        const user = await getUserData();

        if (!user || (!user.url)) {
            throw new Error('Usuário não autenticado ou sessão inválida.');
        }

        if (!groupUrl) {
            throw new Error('Parâmetro "url" não foi fornecido na URL.');
        }

        const response = await fetch(`${urlApi}/groups/tcc?url=${encodeURIComponent(groupUrl)}&userUrl=${user.url}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            const error = new Error(errorText || 'Não foi possível encontrar o grupo.');
            error.status = response.status;
            throw error;
        }

        return await response.json();
    } catch (error) {
        if (error.status === 401 || error.status === 403) {
            console.warn('[Acesso Negado]: Usuário não é membro deste grupo.');
            renderMessage('error', 'Você não tem permissão ou não faz parte deste grupo!');
            renderNotFound();
            return null;
        }

        console.error(`[Erro ao buscar grupo]:`, error.message);
        renderNotFound();
        return null;
    }
}

//* ------------ *//
//* -- Create -- *//
//* ------------ *//

async function createTask() {
    try {
        const taskInput = document.getElementById("taskInp");
        if (!taskInput) return;
        const task = taskInput.value;

        const user = await getUserData();
        const group = await verifyIfGroupExists();

        if (!user || !user.url) {
            throw new Error("User or user url was not found!");
        }

        if (!group || !group.code) {
            throw new Error("Group or group code was not found!");
        }

        const taskRegisterDto = {
            task: task,
            userUrl: user.url,
            groupCode: group.code
        };

        const response = await fetch(`${urlApi}/groups/task`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(taskRegisterDto),
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Erro ao criar a tarefa!");
        }

        taskInput.value = "";
        await loadGroupInfo();
    } catch (error) {
        console.error(error);
        renderMessage('error', error.message || 'Erro ao criar tarefa');
    }
}

async function createNote() {
    try {
        const noteInput = document.getElementById("noteInp");
        if (!noteInput) return;
        const message = noteInput.value;

        const user = await getUserData();
        const group = await verifyIfGroupExists();

        if (!user || !user.url) {
            throw new Error("User or user url was not found!");
        }

        if (!group || !group.code) {
            throw new Error("Group or group code was not found!");
        }

        const noteRegisterDto = {
            message: message,
            color: "YELLOW",
            userUrl: user.url,
            groupCode: group.code
        };

        const response = await fetch(`${urlApi}/groups/note`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(noteRegisterDto),
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Erro ao criar a nota!");
        }

        noteInput.value = "";
        await loadGroupInfo();
    } catch (error) {
        console.error(error);
        renderMessage('error', error.message || 'Erro ao criar nota');
    }
}

//* ------------ *//
//* -- Delete -- *//
//* ------------ *//

async function deleteTask(id, task) {
    try {
        const user = await getUserData();
        const group = await verifyIfGroupExists();

        if (!user || !user.url || !group || !group.code) {
            throw new Error("Dados de autenticação ou grupo inválidos.")
        }

        const response = await fetch(`${urlApi}/groups/task/${id}?code=${encodeURIComponent(group.code)}&userUrl=${encodeURIComponent(user.url)}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Erro ao deletar a tarefa!");
        }

        task.remove();

        const taskField = document.getElementById("taskField");
        if (taskField && taskField.children.length === 0) {
            taskField.innerHTML = `<p class="paragraph">Não há tarefas</p>`;
        }

        renderMessage('success', 'Tarefa deletada com sucesso!');
    } catch (error) {
        console.error("Erro ao deletar tarefa:", error);
        renderMessage('error', error.message || 'Falha ao deletar a tarefa.');
    }
}

async function deleteNote(id, note) {
    try {
        const user = await getUserData();
        const group = await verifyIfGroupExists();

        if (!user || !user.url || !group || !group.code) {
            throw new Error("Dados de autenticação ou grupo inválidos.")
        }

        const response = await fetch(`${urlApi}/groups/note/${id}?code=${encodeURIComponent(group.code)}&userUrl=${encodeURIComponent(user.url)}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Erro ao deletar a tarefa!");
        }

        note.remove();

        const noteField = document.getElementById("messages");
        if (noteField && noteField.children.length === 0) {
            noteField.innerHTML = `<p class="paragraph">Não há notas</p>`;
        }

        renderMessage('success', 'Tarefa deletada com sucesso!');
    } catch (error) {
        console.error("Erro ao deletar tarefa:", error);
        renderMessage('error', error.message || 'Falha ao deletar a tarefa.');
    }
}

async function deleteMember(code, userUrl, currentUser, memberDiv) {
    try {
        const removeMemberDto = {
            code: code,
            useUrl: currentUser,
            removeUserUrl: userUrl
        }

        const response = await fetch(`${urlApi}/groups/removeMember?code=${code}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(removeMemberDto),
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Erro ao remover usuário!");
        }

        memberDiv.remove();

        renderMessage('success', 'Usuário removido do grupo.')
    } catch (error) {
        console.error("Erro ao deletar tarefa:", error);
        renderMessage('error', error.message || 'Falha ao deletar a tarefa.');
    }
}

//* ------------ *//
//* -- Update -- *//
//* ------------ *//

async function switchStatus(id, taskInp) {
    try {
        const isChecked = taskInp.checked;

        const newStatus = isChecked ? "MARKED" : "UNMARKED";

        const statusDto = {
            id: id,
            newStatus: newStatus
        };

        const response = await fetch(`${urlApi}/groups/task/${id}/modifyStatus`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(statusDto),
            credentials: 'include'
        });

        if (!response.ok) {
            taskInp.checked = !isChecked;
            const errorText = await response.text();
            throw new Error(errorText || "Erro ao modificar status da tarefa!");
        }
    } catch (error) {
        console.error("Erro ao modificar status da tarefa:", error);
        renderMessage('error', error.message || 'Falha ao modificar status da tarefa.');
    }
}

async function updateTask(id, taskLabel) {
    if (taskLabel.tagName === 'INPUT') return;

    const content = taskLabel.textContent;

    const inputEdit = document.createElement('input');
    inputEdit.type = "text";
    inputEdit.value = content;
    inputEdit.className = "taskTextEditInp";

    taskLabel.replaceWith(inputEdit);
    inputEdit.focus();

    let jaSalvou = false;

    async function update() {
        if (jaSalvou) return;

        const newText = inputEdit.value.trim();

        if (!newText) {
            renderMessage("error", 'O texto da tarefa não pode estar vazio.');
            inputEdit.value = content;
            return;
        }

        if (newText === content) {
            jaSalvou = true;
            inputEdit.replaceWith(taskLabel);
            return;
        }

        jaSalvou = true;

        try {
            const user = await getUserData();
            const group = await verifyIfGroupExists();

            if (!user || !user.url || !group || !group.code) {
                throw new Error("Dados de autenticação ou grupo inválidos.");
            }

            const updateDto = {
                id: id,
                task: newText
            };

            const response = await fetch(`${urlApi}/groups/task/${id}?userUrl=${encodeURIComponent(user.url)}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(updateDto),
                credentials: 'include'
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Erro ao atualizar a tarefa!");
            }

            taskLabel.innerText = newText;
            inputEdit.replaceWith(taskLabel);
            renderMessage('success', 'Tarefa atualizada com sucesso!');
        } catch (error) {
            console.error("Erro ao atualizar tarefa:", error);
            renderMessage('error', error.message || 'Falha ao atualizar a tarefa.');
            inputEdit.replaceWith(taskLabel);
        }
    }

    inputEdit.addEventListener("keydown", async function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            await update();
        } else if (event.key === 'Escape') {
            jaSalvou = true;
            inputEdit.replaceWith(taskLabel);
        }
    });

    inputEdit.addEventListener("blur", async function () {
        setTimeout(async () => {
            if (!jaSalvou) {
                await update();
            }
        }, 150);
    });
}

async function updateGroupPicture(groupCode, fileInput) {
    try {
        const file = fileInput.files[0];
        if (!file) return renderMessage('error', 'Nenhum arquivo enviado.');

        const user = await getUserData();
        if (!user || !user.url) {
            throw new Error('Usuário não encontrado!');
        }

        const formData = new FormData();
        formData.append('file', file);

        const response = await fetch(`${urlApi}/groups/${groupCode}/picture?userUrl=${encodeURIComponent(user.url)}`, {
            method: 'PUT',
            body: formData,
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || 'Erro ao atualizar a foto do grupo!');
        }

        renderMessage('success', 'Foto atualizada com sucesso!');
        await loadGroupInfo();
    } catch (error) {
        console.error("Erro ao enviar foto do grupo: ", error);
        renderMessage('error', error.message || 'Falha ao atualizar a foto do grupo.');
    }
}