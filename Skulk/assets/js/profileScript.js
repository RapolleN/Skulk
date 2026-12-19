import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { renderMessage } from '../js/common/messageBoxScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

const serverBaseUrl = new URL(urlApi).origin;

const userTypeTranslations = {
    'ADMIN': 'Administrador',
    'STUDENT': 'Estudante',
    'TEACHER': 'Professor',
    'INSTITUTE': 'Instituição'
};

const periodTranslations = {
    'MORNING': 'Manhã',
    'AFTERNOON': 'Tarde',
    'FULL_TIME': 'Integral',
    'NIGHT': 'Noite'
};

let currentTypeDetails = null;

function formatCNPJ(value) {
    if (!value) return '';
    value = value.replace(/\D/g, "");
    value = value.substring(0, 14);

    value = value.replace(/^(\d{2})(\d)/, "$1.$2");
    value = value.replace(/^(\d{2})\.(\d{3})(\d)/, "$1.$2.$3");
    value = value.replace(/\.(\d{3})(\d)/, ".$1/$2");
    value = value.replace(/(\d{4})(\d)/, "$1-$2");

    return value;
}

function translateUserType(type) {
    return userTypeTranslations[type] || type || 'Usuário';
}

function translatePeriod(period) {
    return periodTranslations[period] || period || 'Não informado';
}

function getPeriodKeyFromLabel(label) {
    const entry = Object.entries(periodTranslations).find(([key, val]) => val === label);
    return entry ? entry[0] : label;
}

document.addEventListener('DOMContentLoaded', async function () {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    initMenu();
    setupSearchEvents();
    await initProfilePage();
});

async function getUserData(userUrl = null) {
    try {
        const endpoint = userUrl ? `/users/${encodeURIComponent(userUrl)}` : '/users/me';
        const requestUrl = `${urlApi}${endpoint}`;

        const response = await fetch(requestUrl, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            let errorMessage = 'Falha ao encontrar o usuário.';

            try {
                const errorJson = JSON.parse(errorText);
                errorMessage = errorJson.errorMessage || errorJson.error || errorText;
            } catch {
                if (errorText) errorMessage = errorText;
            }

            throw new Error(errorMessage);
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar os dados do usuário.');
        const main = document.getElementById("main");
        if (main) {
            main.innerHTML = `
            <div id="top">
                <div id="searchDiv">
                    <a href="./search.html"><button id="returnBtn"></button></a>
                    <input type="search" id="search" placeholder="Pesquisar...">
                    <button id="searchBtn"></button>
                </div>
                <span><h1 class="title">Perfil</h1></span>
                <span></span>
            </div>
            <div class="no_user">
                <h1>Não há um usuário com esta URL!</h1>
                <p>Pesquise por outro usuário.</p>
            </div>`;
        }
        return null;
    }
}

async function getUserTypeDetails(userType, userUrl) {
    let endpoint = '';

    switch (userType) {
        case 'STUDENT':
            endpoint = `/students/user/${encodeURIComponent(userUrl)}`;
            break;
        case 'TEACHER':
            endpoint = `/teachers/user/${encodeURIComponent(userUrl)}`;
            break;
        case 'INSTITUTE':
            endpoint = `/institutes/user/${encodeURIComponent(userUrl)}`;
            break;
        default:
            return null;
    }

    try {
        const response = await fetch(`${urlApi}${endpoint}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) return null;
        return await response.json();
    } catch (error) {
        console.error('Erro ao buscar detalhes do tipo de usuário:', error);
        return null;
    }
}

async function initProfilePage() {
    const loggedInUser = await getUserData();

    if (!loggedInUser) return;

    const urlParams = new URLSearchParams(window.location.search);
    const profileUrlFromQuery = urlParams.get('url');

    let profileToRender = loggedInUser;

    if (profileUrlFromQuery && profileUrlFromQuery.toLowerCase() !== loggedInUser.url?.toLowerCase()) {
        profileToRender = await getUserData(profileUrlFromQuery);
    }

    if (!profileToRender) return;

    checkProfileOwnership(loggedInUser, profileToRender.url);
    await renderUserProfile(profileToRender);
}

async function renderUserProfile(user) {
    const nameElement = document.getElementById("userName");
    const nameTitleElement = document.getElementById("userNameTitle");
    const emailElement = document.getElementById("userEmail");
    const userTypeElement = document.getElementById("userType");
    const userTypeTitleElement = document.getElementById("userTypeTitle");
    const avatarElement = document.getElementById("userAvatar");

    const translatedType = translateUserType(user.userType);

    if (nameElement) nameElement.textContent = user.name || "Nome não informado";
    if (nameTitleElement) nameTitleElement.textContent = user.name || "Nome não informado";
    if (emailElement) emailElement.textContent = user.email || "E-mail não informado";
    if (userTypeElement) userTypeElement.textContent = translatedType;
    if (userTypeTitleElement) userTypeTitleElement.textContent = translatedType;

    if (avatarElement) {
        const rawPath = user.imagePath;
        const defaultProfileImg = `${window.location.origin}/assets/images/profile/default_profile.svg`;

        if (!rawPath) {
            avatarElement.src = defaultProfileImg;
        } else if (rawPath.startsWith('http')) {
            avatarElement.src = `${rawPath}?t=${new Date().getTime()}`;
        } else if (rawPath.startsWith('/uploads')) {
            avatarElement.src = `${serverBaseUrl}${rawPath}?t=${new Date().getTime()}`;
        } else {
            avatarElement.src = `${rawPath}?t=${new Date().getTime()}`;
        }
    }

    const userTypeImg = document.getElementById("userTypeImg");
    if (userTypeImg) {
        switch (user.userType) {
            case "STUDENT":
                userTypeImg.src = `${window.location.origin}/assets/images/profile/student.svg`;
                break;
            case "TEACHER":
                userTypeImg.src = `${window.location.origin}/assets/images/profile/teacher.svg`;
                break;
            case "INSTITUTE":
                userTypeImg.src = `${window.location.origin}/assets/images/profile/institute.svg`;
                break;
            case "ADMIN":
                userTypeImg.src = `${window.location.origin}/assets/images/profile/adm.svg`;
        }
    }

    currentTypeDetails = await getUserTypeDetails(user.userType, user.url);
    initUserTypeField(user.userType, currentTypeDetails);
}

function initUserTypeField(userType, details) {
    const userTypeField = document.getElementById("userTypeField");

    if (!userTypeField) return;

    let fieldsConfig = [];

    switch (userType) {
        case "STUDENT":
            userTypeField.innerHTML = `
            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="raImage">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Registro de Aluno (RA)</h3>
                    <p class="paragraph" id="ra">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="courseImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Curso em Progresso</h3>
                    <p class="paragraph" id="course">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="periodImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Período</h3>
                    <p class="paragraph" id="period">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="instituteImg">
                </div>
                <div class="fieldText institute-autocomplete">
                    <h3 class="subtitle">Instituição (opcional)</h3>
                    <p class="paragraph" id="affiliatedInstitute">Carregando...</p>
                    <input type="hidden" id="affiliatedInstituteId">
                    <div id="institute_suggestions" class="suggestions-box"></div>
                </div>
            </article>`;

            fieldsConfig = [
                ['raImage', 'ra', `${window.location.origin}/assets/images/profile/ra.svg`, details?.ra || 'Não informado'],
                ['courseImg', 'course', `${window.location.origin}/assets/images/profile/course.svg`, details?.course || 'Não informado'],
                ['periodImg', 'period', `${window.location.origin}/assets/images/profile/period.svg`, translatePeriod(details?.period)],
                ['instituteImg', 'affiliatedInstitute', `${window.location.origin}/assets/images/profile/institute.svg`, getInstituteDisplayName(details)]
            ];
            break;

        case "TEACHER":
            userTypeField.innerHTML = `
            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="registerImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Registro de Professor</h3>
                    <p class="paragraph" id="register">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="areaImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Área em que exerce</h3>
                    <p class="paragraph" id="area">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="instituteImg">
                </div>
                <div class="fieldText institute-autocomplete">
                    <h3 class="subtitle">Instituição (opcional)</h3>
                    <p class="paragraph" id="affiliatedInstitute">Carregando...</p>
                    <input type="hidden" id="affiliatedInstituteId">
                    <div id="institute_suggestions" class="suggestions-box"></div>
                </div>
            </article>`;

            fieldsConfig = [
                ['registerImg', 'register', `${window.location.origin}/assets/images/profile/register.svg`, details?.registration || details?.register || 'Não informado'],
                ['areaImg', 'area', `${window.location.origin}/assets/images/profile/area.svg`, details?.area || 'Não informado'],
                ['instituteImg', 'affiliatedInstitute', `${window.location.origin}/assets/images/profile/institute.svg`, getInstituteDisplayName(details)]
            ];
            break;

        case "INSTITUTE":
            userTypeField.innerHTML = `
            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="cnpjImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">CNPJ</h3>
                    <p class="paragraph" id="cnpj">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="nameUnidImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Nome da unidade de ensino</h3>
                    <p class="paragraph" id="nameUnid">Carregando...</p>
                </div>
            </article>

            <article class="field">
                <div class="fieldImg">
                    <img src="" alt="ico" id="addressImg">
                </div>
                <div class="fieldText">
                    <h3 class="subtitle">Endereço oficial da unidade</h3>
                    <p class="paragraph" id="address">Carregando...</p>
                </div>
            </article>`;

            fieldsConfig = [
                ['cnpjImg', 'cnpj', `${window.location.origin}/assets/images/profile/cnpj.svg`, details?.cnpj ? formatCNPJ(details.cnpj) : 'Não informado'],
                ['nameUnidImg', 'nameUnid', `${window.location.origin}/assets/images/profile/unit.svg`, details?.unitName || 'Não informado'],
                ['addressImg', 'address', `${window.location.origin}/assets/images/profile/address.svg`, details?.officialAddress || details?.address || 'Não informado']
            ];
            break;
    }

    renderUserTypeField(fieldsConfig);
    syncAffiliatedInstituteId(details);
}

function getInstituteDisplayName(details) {
    const institute = details?.institute;
    return institute?.userId?.name || institute?.unitName || 'Não informado';
}

function syncAffiliatedInstituteId(details) {
    const hiddenId = document.getElementById("affiliatedInstituteId");
    if (hiddenId) {
        hiddenId.value = details?.institute?.id || "";
    }
}

function renderUserTypeField(fieldsConfig) {
    fieldsConfig.forEach(([imgId, textId, imgSrc, textValue]) => {
        const imgEl = document.getElementById(imgId);
        const textEl = document.getElementById(textId);

        if (imgEl && imgSrc) {
            imgEl.src = imgSrc;
        }

        if (textEl) {
            textEl.textContent = textValue;
        }
    });
}

function checkProfileOwnership(loggedInUser, profileUrlBeingViewed) {
    const isOwner = loggedInUser.url?.toLowerCase() === profileUrlBeingViewed?.toLowerCase();

    if (isOwner) {
        enableEditPermission(loggedInUser);
        setupAvatarUpload(loggedInUser.url);
        setupDeleteAvatarBtn(loggedInUser.url);
    } else {
        disableEditPermission();
    }

    return isOwner;
}

function setupAvatarUpload(userUrl) {
    const avatarElement = document.getElementById("userAvatar");
    if (!avatarElement) return;

    let fileInput = document.getElementById("avatarFileInput");
    if (!fileInput) {
        fileInput = document.createElement("input");
        fileInput.type = "file";
        fileInput.id = "avatarFileInput";
        fileInput.accept = "image/*";
        fileInput.style.display = "none";
        document.body.appendChild(fileInput);
    }

    avatarElement.style.cursor = "pointer";
    avatarElement.onclick = () => fileInput.click();

    fileInput.onchange = async (event) => {
        const file = event.target.files[0];
        if (!file) return;

        const MAX_SIZE_BYTES = 2 * 1024 * 1024;
        if (file.size > MAX_SIZE_BYTES) {
            renderMessage('error', 'A foto de perfil deve ter no máximo 2MB.');
            fileInput.value = '';
            return;
        }

        const formData = new FormData();
        formData.append("file", file);

        try {
            const response = await fetch(`${urlApi}/users/${encodeURIComponent(userUrl)}/picture`, {
                method: 'POST',
                credentials: 'include',
                body: formData
            });

            if (!response.ok) {
                const errorText = await response.text();
                let errorMessage = 'Falha ao atualizar a foto de perfil.';
                try {
                    const errorJson = JSON.parse(errorText);
                    errorMessage = errorJson.errorMessage || errorJson.message || errorText;
                } catch {
                    if (errorText) errorMessage = errorText;
                }
                throw new Error(errorMessage);
            }

            const data = await response.json();

            if (data.imagePath) {
                const imageSrc = data.imagePath.startsWith('http')
                    ? data.imagePath
                    : `${serverBaseUrl}${data.imagePath}`;

                avatarElement.src = `${imageSrc}?t=${new Date().getTime()}`;
            }

            renderMessage('success', 'Foto de perfil atualizada com sucesso!');
        } catch (error) {
            console.error('Erro ao enviar foto de perfil:', error);
            renderMessage('error', error.message || 'Erro ao enviar a imagem.');
        } finally {
            fileInput.value = '';
        }
    };
}

function setupDeleteAvatarBtn(userUrl) {
    const deleteBtn = document.getElementById("deleteProfilePictureBtn");
    if (!deleteBtn) return;

    deleteBtn.addEventListener("click", async (e) => {
        e.stopPropagation();

        try {
            const response = await fetch(`${urlApi}/users/${encodeURIComponent(userUrl)}/picture`, {
                method: 'DELETE',
                credentials: 'include'
            });

            if (!response.ok) {
                const errorText = await response.text();
                let errorMessage = 'Falha ao remover a foto de perfil.';
                try {
                    const errorJson = JSON.parse(errorText);
                    errorMessage = errorJson.errorMessage || errorJson.message || errorText;
                } catch {
                    if (errorText) errorMessage = errorText;
                }
                throw new Error(errorMessage);
            }

            const avatarElement = document.getElementById("userAvatar");
            if (avatarElement) {
                avatarElement.src = `${window.location.origin}/assets/images/profile/default_profile.svg`;
            }

            renderMessage('success', 'Foto de perfil removida com sucesso!');
        } catch (error) {
            console.error('Erro ao deletar imagem de perfil:', error);
            renderMessage('error', error.message || 'Erro ao remover a imagem de perfil.');
        }
    });
}

function toggleDeleteAvatarButton(show) {
    const deleteBtn = document.getElementById("deleteProfilePictureBtn");
    if (deleteBtn) {
        deleteBtn.style.display = show ? "block" : "none";
    }
}

let isEditing = false;
let originalValues = {};

function setupEditButton(loggedInUser) {
    const editContainer = document.getElementById('edit');
    if (!editContainer) return;

    const editBtn = editContainer.querySelector('button') || editContainer;

    const newBtn = editBtn.cloneNode(true);
    editBtn.parentNode.replaceChild(newBtn, editBtn);

    newBtn.addEventListener("click", async () => {
        if (!isEditing) {
            saveOriginalValues();
            enableEditMode();
            renderCancelButton(editContainer, newBtn);
            newBtn.textContent = "Salvar";
            toggleDeleteAvatarButton(true);
            isEditing = true;
        } else {
            const success = await saveProfileData(loggedInUser);
            if (success) {
                removeCancelButton();
                newBtn.textContent = "Editar";
                toggleDeleteAvatarButton(false);
                isEditing = false;
            }
        }
    });
}

function saveOriginalValues() {
    originalValues = {};
    const fieldIds = ['userName', 'ra', 'course', 'period', 'register', 'area', 'nameUnid', 'address', 'affiliatedInstitute'];

    fieldIds.forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            originalValues[id] = el.textContent;
        }
    });

    const hiddenInstituteId = document.getElementById("affiliatedInstituteId");
    if (hiddenInstituteId) {
        originalValues.affiliatedInstituteId = hiddenInstituteId.value;
    }
}

function renderCancelButton(container, saveBtn) {
    let cancelBtn = document.getElementById("cancelEditBtn");

    if (!cancelBtn) {
        cancelBtn = document.createElement("button");
        cancelBtn.id = "cancelEditBtn";
        cancelBtn.textContent = "Cancelar";
        cancelBtn.type = "button";
        cancelBtn.className = "cancelBtn";

        cancelBtn.addEventListener("click", () => {
            cancelEditMode(saveBtn);
        });

        container.appendChild(cancelBtn);
    }
}

function removeCancelButton() {
    const cancelBtn = document.getElementById("cancelEditBtn");
    if (cancelBtn) {
        cancelBtn.remove();
    }
}

function cancelEditMode(saveBtn) {
    Object.keys(originalValues).forEach(id => {
        if (id === 'affiliatedInstituteId') {
            const hiddenId = document.getElementById("affiliatedInstituteId");
            if (hiddenId) {
                hiddenId.value = originalValues[id];
            }
            return;
        }

        const inputEl = document.getElementById(id);
        if (inputEl) {
            toggleToParagraph(id, originalValues[id]);
        }
    });

    const suggestions = document.getElementById("institute_suggestions");
    if (suggestions) {
        suggestions.innerHTML = "";
    }

    removeCancelButton();
    toggleDeleteAvatarButton(false);
    saveBtn.textContent = "Editar";
    isEditing = false;
}

function enableEditMode() {
    toggleToInput("userName");

    toggleToInput("ra");
    toggleToInput("course");
    toggleToSelectPeriod("period");
    toggleToInput("register");
    toggleToInput("area");
    toggleToInput("nameUnid");
    toggleToInput("address");
    toggleToInput("affiliatedInstitute");
    setupProfileInstituteAutocomplete();
}

function toggleToInput(elementId) {
    const el = document.getElementById(elementId);
    if (!el) return;

    const currentValue = el.textContent !== "Carregando..." && el.textContent !== "Não informado" ? el.textContent : "";
    const input = document.createElement("input");
    input.type = "text";
    input.id = elementId;
    input.className = "editInput";
    input.value = currentValue;

    el.replaceWith(input);
}

function toggleToSelectPeriod(elementId) {
    const el = document.getElementById(elementId);
    if (!el) return;

    const currentText = el.textContent;
    const currentEnumKey = getPeriodKeyFromLabel(currentText);

    const select = document.createElement("select");
    select.id = elementId;
    select.className = "editInput";

    Object.entries(periodTranslations).forEach(([key, label]) => {
        const option = document.createElement("option");
        option.value = key;
        option.textContent = label;
        if (key === currentEnumKey) {
            option.selected = true;
        }
        select.appendChild(option);
    });

    el.replaceWith(select);
}

function toggleToParagraph(elementId, newValue) {
    const el = document.getElementById(elementId);
    if (!el) return;

    const p = document.createElement("p");
    p.id = elementId;
    p.className = "paragraph";
    p.textContent = newValue || "Não informado";

    el.replaceWith(p);
}

async function saveProfileData(user) {
    try {
        const nameInput = document.getElementById("userName");

        const updatedUser = {
            url: user.url,
            name: nameInput ? nameInput.value : user.name,
            email: user.email || null,
            password: null
        };

        const userResponse = await fetch(`${urlApi}/users/${encodeURIComponent(user.url)}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include',
            body: JSON.stringify(updatedUser)
        });

        if (!userResponse.ok) {
            const errorData = await userResponse.json().catch(() => null);
            const detail = errorData?.errorMessage || errorData?.message || `Status HTTP ${userResponse.status}`;
            throw new Error(`Falha ao atualizar dados do usuário: ${detail}`);
        }

        const typeSuccess = await saveTypeSpecificData(user.userType, currentTypeDetails);
        if (!typeSuccess) {
            throw new Error('Falha ao atualizar os dados específicos do tipo de usuário.');
        }

        toggleToParagraph("userName", updatedUser.name);

        const nameTitleElement = document.getElementById("userNameTitle");
        if (nameTitleElement) nameTitleElement.textContent = updatedUser.name;

        revertTypeFieldsToParagraph();

        renderMessage('success', 'Perfil atualizado com sucesso!');
        return true;
    } catch (error) {
        console.error('Erro na gravação do perfil:', error);
        renderMessage('error', error.message || 'Erro ao salvar as alterações do perfil.');
        return false;
    }
}

async function saveTypeSpecificData(userType, entityDetails) {
    if (!entityDetails || !entityDetails.id) {
        console.error('ID da entidade não encontrado para atualização.');
        return false;
    }

    let payload = {};
    let endpoint = '';

    switch (userType) {
        case 'STUDENT':
            endpoint = `/students/${entityDetails.id}`;
            payload = {
                id: entityDetails.id,
                ra: document.getElementById("ra")?.value || entityDetails.ra || null,
                course: document.getElementById("course")?.value || entityDetails.course || null,
                period: document.getElementById("period")?.value || entityDetails.period || null,
                instituteId: getSelectedInstituteId()
            };
            break;
        case 'TEACHER':
            endpoint = `/teachers/${entityDetails.id}`;
            payload = {
                id: entityDetails.id,
                registration: document.getElementById("register")?.value || entityDetails.registration || null,
                area: document.getElementById("area")?.value || entityDetails.area || null,
                instituteId: getSelectedInstituteId()
            };
            break;
        case 'INSTITUTE':
            const rawCnpj = document.getElementById("cnpj")?.textContent || "";
            const cleanCnpj = rawCnpj.replace(/\D/g, "");

            endpoint = `/institutes/${entityDetails.id}`;
            payload = {
                id: entityDetails.id,
                cnpj: cleanCnpj || entityDetails.cnpj || null,
                unitName: document.getElementById("nameUnid")?.value || entityDetails.unitName || null,
                officialAddress: document.getElementById("address")?.value || entityDetails.officialAddress || null
            };
            break;
    }

    if (!endpoint) return true;

    try {
        const response = await fetch(`${urlApi}${endpoint}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include',
            body: JSON.stringify(payload)
        });

        return response.ok;
    } catch (err) {
        console.error('Erro na requisição por tipo:', err);
        return false;
    }
}

function revertTypeFieldsToParagraph() {
    const fieldsToRevert = ['ra', 'course', 'register', 'area', 'nameUnid', 'address', 'affiliatedInstitute'];
    fieldsToRevert.forEach(id => {
        const inputEl = document.getElementById(id);
        if (inputEl && inputEl.tagName === 'INPUT') {
            toggleToParagraph(id, inputEl.value);
        }
    });

    const periodEl = document.getElementById('period');
    if (periodEl && periodEl.tagName === 'SELECT') {
        const selectedKey = periodEl.value;
        toggleToParagraph('period', translatePeriod(selectedKey));
    }
}

function enableEditPermission(loggedInUser) {
    const editBtnContainer = document.getElementById("edit");
    if (editBtnContainer) {
        editBtnContainer.style.display = 'flex';
        setupEditButton(loggedInUser);
    }
}

function disableEditPermission() {
    const editBtnContainer = document.getElementById("edit");
    if (editBtnContainer) {
        editBtnContainer.style.display = 'none';
    }
    toggleDeleteAvatarButton(false);
}

function handleSearch() {
    const searchInput = document.getElementById("search");
    const query = searchInput?.value.trim() || "";

    if (query.length >= 1) {
        window.location.href = `${window.location.origin}/pages/search.html?q=${encodeURIComponent(query)}`;
    }
}

function setupSearchEvents() {
    document.addEventListener("click", (e) => {
        if (e.target && e.target.id === "searchBtn") {
            handleSearch();
        }
    });

    document.addEventListener("keypress", (e) => {
        if (e.target && e.target.id === "search" && e.key === 'Enter') {
            handleSearch();
        }
    });
}

function getSelectedInstituteId() {
    const hiddenId = document.getElementById("affiliatedInstituteId");
    return hiddenId?.value ? Number(hiddenId.value) : null;
}

function setupProfileInstituteAutocomplete() {
    const inputElement = document.getElementById("affiliatedInstitute");
    const hiddenIdElement = document.getElementById("affiliatedInstituteId");
    const suggestionsContainer = document.getElementById("institute_suggestions");

    if (!inputElement || inputElement.tagName !== "INPUT" || !hiddenIdElement || !suggestionsContainer) {
        return;
    }

    let searchTimeout = null;

    inputElement.addEventListener("input", (e) => {
        const query = e.target.value.trim();
        hiddenIdElement.value = "";
        clearTimeout(searchTimeout);

        if (query.length < 2) {
            suggestionsContainer.innerHTML = "";
            return;
        }

        searchTimeout = setTimeout(async () => {
            try {
                const response = await fetch(`${urlApi}/auth/institutes?name=${encodeURIComponent(query)}`, {
                    credentials: "include"
                });
                if (!response.ok) return;

                const data = await response.json();
                const list = data.content || [];
                suggestionsContainer.innerHTML = "";

                list.forEach(item => {
                    const div = document.createElement("div");
                    div.className = "suggestion-item";
                    div.textContent = item.name;
                    div.addEventListener("click", () => {
                        inputElement.value = item.name;
                        hiddenIdElement.value = item.id;
                        suggestionsContainer.innerHTML = "";
                    });
                    suggestionsContainer.appendChild(div);
                });
            } catch (err) {
                console.error(err);
            }
        }, 300);
    });
}