
import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { renderMessage } from '../js/common/messageBoxScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

document.addEventListener('DOMContentLoaded', async function () {
    setInterval(async () => { await protectRoute(); }, 900000);
    await protectRoute();
    await loadMenu();
    initMenu();

    const data = await getGroupsAndUsers();
    allGroupsAndUsers = data?.content || [];
    await renderGroupsAndUsers({ content: allGroupsAndUsers });

    initUploadHandlers();
});

const groupsAndUsersField = document.getElementById("groupsAndUsersField");
const resultField = document.getElementById("filesResultField");
const viewer = document.getElementById("viewer");
const fileAside = document.getElementById("fileAside");
const filterMenu = document.getElementById('filterMenu');
const infoAside = document.getElementById("infoAside");
const filterSelect = document.getElementById("filterSelect");
const userSearchInpt = document.getElementById("userSearchInpt");
const fileSearchInp = document.getElementById("fileSearchInp");

let allGroupsAndUsers = [];
let allFilesCurrentTarget = [];

let currentUser = null;

let isAsideActive = false;
let isHistoryActive = false;
let selectedTargetUrl = null;
let selectedTargetType = null;
let selectedFileCode = "";
let selectedVersion;

//* ------------------------------- *//
//* -- Formats and Verifications -- *//
//* ------------------------------- *//

function switchAside() {
    if (isAsideActive) {
        fileAside.style.display = 'flex';
        infoAside.style.display = 'flex';
        filterMenu.style.display = 'none';
    } else {
        filterMenu.style.display = 'flex';
        infoAside.style.display = 'none';
        fileAside.style.display = 'none';
        viewer.innerHTML = "";
        isHistoryActive = false;
    }
    isAsideActive = !isAsideActive;
}

document.getElementById("returnToSearch").addEventListener('click', switchAside);

function translateType(type) {
    switch (type) {
        case 'GROUP': return 'Grupo';
        case 'STUDENT': return 'Estudante';
        case 'TEACHER': return 'Professor';
        case 'INSTITUTE': return 'Instituição';
        case 'ADMIN': return 'Administrador';
        default: return 'NO TYPE';
    }
}

function selectDefault(type) {
    switch (type) {
        case 'GROUP': return `${window.location.origin}/assets/images/file/groupDefault.svg`;
        case 'STUDENT': return `${window.location.origin}/assets/images/file/student.svg`;
        case 'TEACHER': return `${window.location.origin}/assets/images/file/teacher.svg`;
        case 'INSTITUTE': return `${window.location.origin}/assets/images/file/institute.svg`;
        case 'ADMIN': return `${window.location.origin}/assets/images/file/adm.svg`;
        default: return `${window.location.origin}/assets/images/file/allPictureDefault.svg`;
    }
}

function formatDate(instant, timeZone = 'UTC') {
    const date = new Date(instant);
    const options = {
        timeZone: timeZone,
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
    };

    const formatter = new Intl.DateTimeFormat('pt-BR', options);
    return formatter.format(date).replace(',', ' - ');
}

function normalizeFileObject(rawFile) {
    const data = rawFile?.value || rawFile || {};
    return {
        name: data.fileName || data.name || 'Arquivo sem nome',
        urlOrContent: data.path || data.filePath || data.url || data.urlOrContent || '',
        type: data.contentType || data.mimeType || data.type || '',
        version: data.version || '',
        code: data.code || ''
    };
}

//* ------------ *//
//* -- Render -- *//
//* ------------ *//

async function renderGroupsAndUsers(groupsAndUsers) {
    groupsAndUsersField.innerHTML = '';
    const response = groupsAndUsers?.content || [];

    response.forEach((result) => {
        const article = document.createElement("article");
        article.className = 'responseField';

        let imgPath = "";
        const rawPath = result.imagePath;
        const serverBaseUrl = new URL(urlApi).origin;

        if (!rawPath) {
            imgPath = selectDefault(result.type);
        } else if (rawPath.startsWith('http')) {
            imgPath = `${rawPath}?t=${new Date().getTime()}`;
        } else if (rawPath.startsWith('/uploads')) {
            imgPath = `${serverBaseUrl}${rawPath}?t=${new Date().getTime()}`;
        } else {
            imgPath = `${rawPath}?t=${new Date().getTime()}`;
        }

        article.innerHTML = `
        <div class="responseImage">
            <img src="${imgPath}" alt="Response Picture">
        </div>
        <div class="responseInfo">
            <h2 class="secondary_title">${result.name}</h2>
            <p class="paragraph">${translateType(result.type)}</p>
        </div>`;

        article.addEventListener('click', async () => {
            selectedTargetUrl = result.url;
            selectedTargetType = result.type;
            switchAside();
            const filesData = await getFilesByUrl();

            const fileList = Array.isArray(filesData) ? filesData : (filesData?.content || []);
            allFilesCurrentTarget = fileList;

            if (filesData) {
                await renderFilesList(fileList);
            }
        });

        groupsAndUsersField.appendChild(article);
    });
}

async function renderFilesList(files) {
    const fileList = Array.isArray(files) ? files : (files?.content || []);
    resultField.innerHTML = '';

    if (fileList.length === 0) {
        resultField.innerHTML = `<p class="paragraph">Nenhum arquivo encontrado</p>`;
        return;
    }

    fileList.forEach((rawFile) => {
        const file = normalizeFileObject(rawFile);

        const article = document.createElement('article');
        article.className = 'fileField';
        article.dataset.code = file.code;
        article.dataset.filename = file.name.trim().toLowerCase();

        article.innerHTML = `<h2 class="paragraph">${file.name}</h2>`;

        article.addEventListener('click', async () => {
            selectedFileCode = file.code;
            await renderFile(file);
            await renderFileInfo(file.name, file.urlOrContent);
        });

        resultField.appendChild(article);
    });
}

async function renderFileInfo(name, url) {
    isHistoryActive = false;

    infoAside.innerHTML = `
        <div>
            <button id="downloadBtn">Download</button>
            <button id="versionsBtn" title="Histórico de versões"></button>
        </div>
 
        <hr>
        <h1 class="secondary_title">Informações</h1>
 
        <div id="info">
 
        </div>`;

    infoAside.querySelector("button#downloadBtn").addEventListener("click", async function () {
        const serverBaseUrl = typeof urlApi !== 'undefined' ? new URL(urlApi).origin : '';
        const fullFileUrl = url && url.startsWith('http') ? url : `${serverBaseUrl}${url}`;

        try {
            const response = await fetch(fullFileUrl, { credentials: 'include' });

            if (!response.ok) throw new Error('Falha ao baixar o arquivo.');

            const blob = await response.blob();
            const forcedBlob = new Blob([blob], { type: 'application/octet-stream' });
            const blobUrl = window.URL.createObjectURL(forcedBlob);

            const link = document.createElement('a');
            link.href = blobUrl;
            link.download = name || 'arquivo.txt';
            document.body.appendChild(link);
            link.click();

            document.body.removeChild(link);
            window.URL.revokeObjectURL(blobUrl);
        } catch (error) {
            renderMessage("error", "Erro ao iniciar o download.");
            console.error('Erro ao iniciar download: ', error);
        }
    });

    infoAside.querySelector("button#versionsBtn").addEventListener("click", async function () {
        if (isHistoryActive) {
            return;
        }

        const fileCodeParam = selectedFileCode ? selectedFileCode : "";
        const versions = await getVersions(fileCodeParam);

        if (!Array.isArray(versions) || versions.length === 0) {
            console.warn("Nenhuma versão encontrada ou formato inválido.");
            return;
        }

        isHistoryActive = true;

        const section = document.createElement('section');
        section.className = 'versionsField';
        section.innerHTML = `
        <div id="supDiv">
            <h3 class="secondary_title">Versões</h3>
            <button id="closeVersions"></button>
        </div>
        <div id="versionsResponse"></div>
    `;

        infoAside.appendChild(section);

        const responseV = section.querySelector("div#versionsResponse");

        versions.forEach((version) => {
            const article = document.createElement("article");
            article.className = 'versionResponse';
            article.innerHTML = `<button>${version}</button>`;

            responseV.appendChild(article);

            article.addEventListener("click", async function () {
                selectedVersion = version;

                const rawVersionFile = await getFileByVersionAndGroupCode(selectedVersion, fileCodeParam);
                if (rawVersionFile) {
                    const normalizedFile = normalizeFileObject(rawVersionFile);
                    await renderFile(normalizedFile);
                    await renderFileInfo(normalizedFile.name, normalizedFile.urlOrContent);
                }
            });
        });

        section.querySelector("button#closeVersions").addEventListener("click", function () {
            section.remove();
            isHistoryActive = false;
        });
    });

    const file = await getInfo(url);
    if (file) {
        selectedFileCode = file.code || selectedFileCode;

        infoAside.querySelector("div#info").innerHTML = `
            <h3 class="documentInfoTitle">Nome: <p class="documentInfoParagraph">${file.name}</p></h3>
            <h3 class="documentInfoTitle">Versão: <p class="documentInfoParagraph">${file.version}</p></h3>
            <h3 class="documentInfoTitle">Destinatário: <p class="documentInfoParagraph">${file.receiverOrGroupName}</p></h3>
            <h3 class="documentInfoTitle">Criador: <p class="documentInfoParagraph">${file.creator}</p></h3>
            <h3 class="documentInfoTitle">Data de envio: <p class="documentInfoParagraph">${formatDate(file.uploadDate, Intl.DateTimeFormat().resolvedOptions().timeZone)}</p></h3>
        `;
    }
}

async function renderFile(file) {
    viewer.innerHTML = `<p class="subtitle">Carregando...</p>`;

    const fileName = file.name ? file.name.toLowerCase() : '';
    let fileUrl = file.urlOrContent;

    if ((!fileUrl || fileUrl === "1" || !isNaN(fileUrl)) && file.type && file.type.startsWith('/')) {
        fileUrl = file.type;
    }

    const serverBaseUrl = typeof urlApi !== 'undefined' ? new URL(urlApi).origin : '';
    const fullFileUrl = fileUrl && fileUrl.startsWith('http') ? fileUrl : `${serverBaseUrl}${fileUrl}`;

    try {
        if (fileName.endsWith('.mp4') || fileName.endsWith('.webm') || fileName.endsWith('.ogg')) {
            viewer.innerHTML = `
            <video controls autoplay>
                <source src="${fullFileUrl}">
                Seu navegador não suporta vídeos.
            </video>`;
        }
        else if (fileName.endsWith('.png') || fileName.endsWith('.jpg') || fileName.endsWith('.jpeg') || fileName.endsWith('.gif') || fileName.endsWith('.webp')) {
            viewer.innerHTML = `<img src="${fullFileUrl}" alt="${file.name}">`;
        }
        else if (fileName.endsWith('.txt')) {
            const response = await fetch(fullFileUrl, { method: 'GET', credentials: 'include' });
            const textContent = await response.text();
            const pre = document.createElement('pre');
            pre.textContent = textContent;
            viewer.innerHTML = '';
            viewer.appendChild(pre);
        }
        else if (fileName.endsWith('.pdf')) {
            try {
                const response = await fetch(fullFileUrl, { method: 'GET', credentials: 'include' });
                const blob = await response.blob();

                const blobUrl = URL.createObjectURL(blob);

                viewer.innerHTML = `
                    <iframe src="${blobUrl}" style="width:100%; height:100%; border:none;"></iframe>
                `;
            } catch (err) {
                console.error("Erro ao converter PDF para Blob:", err);
                viewer.innerHTML = `<iframe src="${fullFileUrl}" style="width:100%; height:100%; border:none;"></iframe>`;
            }
        }
        else if (fileName.endsWith('.xlsx') || fileName.endsWith('.xls') || fileName.endsWith('.csv') || fileName.endsWith(".ods")) {
            const response = await fetch(fullFileUrl, { method: 'GET', credentials: 'include' });
            const arrayBuffer = await response.arrayBuffer();

            const workbook = XLSX.read(arrayBuffer, { type: 'array' });
            const firstSheetName = workbook.SheetNames[0];
            const worksheet = workbook.Sheets[firstSheetName];

            viewer.innerHTML = XLSX.utils.sheet_to_html(worksheet);
        }
        else if (fileName.endsWith('.docx')) {
            const response = await fetch(fullFileUrl, { method: 'GET', credentials: 'include' });
            const arrayBuffer = await response.arrayBuffer();

            const options = {
                styleMap: [
                    "p[style-name='Heading 1'] => h1.documentTitle",
                    "p[style-name='Heading 2'] => h2.documentTitle2",
                    "p[style-name='Heading 3'] => h3.documentTitle3",
                    "p[style-name='Heading 4'] => h4.documentTitle4",
                    "p[style-name='Heading 5'] => h5.documentTitle5",
                    "p[style-name='Heading 6'] => h6.documentTitle6",
                    "p[style-name='Normal'] => p.documentParagraph",
                ]
            };

            const result = await mammoth.convertToHtml({ arrayBuffer: arrayBuffer }, options);
            viewer.innerHTML = `<div>${result.value}</div>`;
        }
        else if (fileName.endsWith('.odt')) {
            const response = await fetch(fullFileUrl, { method: 'GET', credentials: 'include' });
            const arrayBuffer = await response.arrayBuffer();

            const zip = new JSZip();
            const zipContent = await zip.loadAsync(arrayBuffer);

            if (zipContent.files['content.xml']) {
                const xmlString = await zipContent.files['content.xml'].async('string');

                const parser = new DOMParser();
                const xmlDoc = parser.parseFromString(xmlString, 'text/xml');

                const paragraphs = xmlDoc.getElementsByTagName('text:p');
                let htmlContent = '<div style="font-family: sans-serif; padding: 20px; line-height: 1.6;">';

                for (let p of paragraphs) {
                    htmlContent += `<p>${p.textContent}</p>`;
                }
                htmlContent += '</div>';

                viewer.innerHTML = htmlContent;
            }
        }
        else {
            viewer.innerHTML = `<iframe src="${fullFileUrl}"></iframe>`;
        }
    } catch (error) {
        console.error("Erro no visualizador:", error);
        viewer.innerHTML = `<p style="color: red;">Não foi possível carregar o arquivo.</p>`;
    }
}

//* ------------------- *//
//* -- App functions -- *//
//* ------------------- *//

function applyUserAndGroupFilters() {
    const selectedFilter = filterSelect.value;
    const searchTerm = userSearchInpt.value.trim().toLowerCase();

    const filteredList = allGroupsAndUsers.filter((item) => {
        const matchesType =
            selectedFilter === 'ALL' ||
            (selectedFilter === 'GROUP' && item.type === 'GROUP') ||
            (selectedFilter === 'USER' && item.type !== 'GROUP');

        const matchesSearch = item.name.toLowerCase().includes(searchTerm);

        return matchesType && matchesSearch;
    });

    renderGroupsAndUsers({ content: filteredList });
}

filterSelect.addEventListener('change', applyUserAndGroupFilters);
userSearchInpt.addEventListener('input', applyUserAndGroupFilters);

function applyFileSearchFilter() {
    const searchTerm = fileSearchInp.value.trim().toLowerCase();

    const filteredFiles = allFilesCurrentTarget.filter((rawFile) => {
        const file = normalizeFileObject(rawFile);
        return file.name.toLowerCase().includes(searchTerm);
    });

    renderFilesList(filteredFiles);
}

fileSearchInp.addEventListener('input', applyFileSearchFilter);

function initUploadHandlers() {
    const fileUploadInput = document.getElementById('fileUploadInp');
    const fileNameDisplay = document.getElementById('fileNameDisplay');
    const fileUploadBtnLabel = document.getElementById('fileUploadBtnLabel');
    const confirmUploadBtn = document.getElementById('confirmUploadBtn');

    if (!fileUploadInput) return;

    fileUploadInput.addEventListener('change', () => {
        const file = fileUploadInput.files[0];
        if (file) {
            fileUploadBtnLabel.textContent = "Trocar arquivo";
            fileNameDisplay.textContent = file.name;
            fileNameDisplay.style.display = 'block';
            confirmUploadBtn.style.display = 'inline-block';

            selectedFileCode = "";
            const incomingFileName = file.name.trim().toLowerCase();
            const existingArticles = resultField.querySelectorAll('.fileField');

            for (let article of existingArticles) {
                const datasetName = article.dataset.filename || "";
                if (datasetName === incomingFileName) {
                    selectedFileCode = article.dataset.code || "";
                    break;
                }
            }
        } else {
            resetUploadState();
        }
    });

    confirmUploadBtn.addEventListener('click', async () => {
        const file = fileUploadInput.files[0];
        if (file) {
            await uploadFile(file);
            resetUploadState();
        }
    });
}

function resetUploadState() {
    const fileUploadInput = document.getElementById('fileUploadInp');
    const fileNameDisplay = document.getElementById('fileNameDisplay');
    const fileUploadBtnLabel = document.getElementById('fileUploadBtnLabel');
    const confirmUploadBtn = document.getElementById('confirmUploadBtn');

    fileUploadInput.value = '';
    fileUploadBtnLabel.textContent = "Enviar arquivo";
    fileNameDisplay.textContent = '';
    fileNameDisplay.style.display = 'none';
    confirmUploadBtn.style.display = 'none';
    selectedFileCode = "";
}

async function uploadFile(file) {
    if (!selectedTargetUrl) {
        renderMessage('error', 'Selecione um grupo ou usuário destinatário primeiro!');
        return;
    }

    if (!selectedTargetType) {
        renderMessage('error', 'Tipo de destinatário não enviado.');
        return;
    }

    const user = await getUserData();
    if (!user || !user.url) {
        renderMessage('error', 'Não foi possível identificar o usuário remetente.');
        return;
    }

    const formData = new FormData();
    formData.append('file', file);

    const codeParam = selectedFileCode ? selectedFileCode : "";
    try {
        const response = await fetch(`${urlApi}/files/upload?userUrl=${user.url}&targetUrl=${selectedTargetUrl}&targetType=${selectedTargetType}&code=${codeParam}`, {
            method: 'POST',
            body: formData,
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            console.error("Erro detalhado do servidor:", errorText);
            throw new Error('Falha ao enviar o arquivo.');
        }

        renderMessage('success', 'Arquivo enviado com sucesso!');

        const filesData = await getFilesByUrl();
        const fileList = Array.isArray(filesData) ? filesData : (filesData?.content || []);
        allFilesCurrentTarget = fileList;

        if (filesData) {
            await renderFilesList(fileList);
        }
    } catch (error) {
        console.error("Erro no upload:", error);
        renderMessage('error', 'Erro ao enviar o arquivo.');
    }
}

//* --------- *//
//* -- Get -- *//
//* --------- *//

async function getUserData() {
    if (currentUser) return currentUser;

    try {
        const response = await fetch(`${urlApi}/users/me`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) throw new Error('Falha ao encontrar o usuário.');
        currentUser = await response.json();
        return currentUser;
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar os dados do usuário.');
        console.error("Error on getUserData: " + error);
        return null;
    }
}

async function getInfo(url) {
    try {
        const response = await fetch(`${urlApi}/files/getInfo?url=${encodeURIComponent(url)}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) throw new Error('Falha ao carregar informações.');
        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar as informações do arquivo.');
        console.error("Error on getInfo: " + error);
        return null;
    }
}

async function getVersions(code) {
    try {
        if (!code || code.trim() === "") {
            console.warn('No code');
            return null;
        }
        const response = await fetch(`${urlApi}/files/getVersions?code=${encodeURIComponent(code)}`, {
            method: 'GET',
            headers: { 'Content-Type': "application/json" },
            credentials: "include"
        });

        if (!response.ok) {
            if (response.status === 400) {
                renderMessage('error', 'Código de arquivo não enviado (BAD REQUEST - 400)');
            }

            const errorText = await response.text();
            const error = new Error(errorText || 'Não foi possível encontrar as versões do arquivo.');
            error.status = response.status;
            throw error;
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível encontrar as versões do arquivo.');
        console.error("Error on getVersions: " + error);
        return null;
    }
}

async function getFileByVersionAndGroupCode(version, code) {
    try {
        if (!code || code.trim() === "") {
            console.warn('No code');
            return null;
        }
        const response = await fetch(`${urlApi}/files/searchByCodeAndVersion?code=${encodeURIComponent(code)}&version=${version}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) {
            if (response.status === 400) {
                renderMessage('error', 'Código de arquivo não enviado (BAD REQUEST - 400)');
            }

            const errorText = await response.text();
            const error = new Error(errorText || 'Não foi possível encontrar as versões do arquivo.');
            error.status = response.status;
            throw error;
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível encontrar as versões do arquivo.');
        console.error("Error on getFileByVersionAndGroupCode: " + error);
        return null;
    }
}

async function getGroupsAndUsers() {
    try {
        const user = await getUserData();
        const response = await fetch(`${urlApi}/files/groupsAndUsers?userUrl=${encodeURIComponent(user.url)}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            const error = new Error(errorText || 'Não foi possível encontrar os grupos e usuários.');
            error.status = response.status;
            throw error;
        }

        return await response.json();
    } catch (error) {
        renderMessage('error', 'Não foi possível carregar os grupos e usuários.');
        console.error("Error on getGroupsAndUsers: " + error);
        return null;
    }
}

async function getFilesByUrl(page = 0, size = 10) {
    try {
        const user = await getUserData();
        if (!user?.url) throw new Error('Usuário logado não identificado.');

        const params = new URLSearchParams({ userUrl: user.url, page, size });
        if (selectedTargetType === 'GROUP') {
            params.append('groupUrl', selectedTargetUrl);
        } else {
            params.append('receiveUrl', selectedTargetUrl);
        }

        const response = await fetch(`${urlApi}/files/filesByUrl?${params.toString()}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            const error = new Error(errorText || 'Selected files could not be found.');
            error.status = response.status;
            throw error;
        }

        return await response.json();
    } catch (error) {
        resultField.innerHTML = `<p class="paragraph">Nenhum arquivo encontrado</p>`;
        renderMessage('error', 'Não foi possível carregar os arquivos.');
        console.error("Error on getFilesByUrl: " + error);
        return null;
    }
}
