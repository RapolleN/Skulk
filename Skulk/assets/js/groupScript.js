import { protectRoute, loadMenu, urlApi } from '../js/common/commonScript.js';
import { renderMessage } from '../js/common/messageBoxScript.js';
import { initMenu } from '../../assets/js/common/menuScript.js';

document.addEventListener('DOMContentLoaded', async function () {
	setInterval(async () => { await protectRoute(); }, 900000);
	await protectRoute();
	await loadMenu();
	initMenu();

	const enterBtn = document.getElementById("enterButtonOption");
	const createBtn = document.getElementById("createButtonOption");
	const enterDialog = document.getElementById("enterDialog");
	const createDialog = document.getElementById("createDialog");
	const exitBtn = document.getElementById('exitBtn');
	const groupPanel = document.getElementById('groupPanel');
	const optionsBtn = document.getElementById('optionsBtn');
	const createGroupBtn = document.getElementById("createGroupBtn");
	const searchInp = document.getElementById('searchInp');
	const joinBtn = document.getElementById('joinBtn');

	optionsBtn.addEventListener('click', function () {
		groupPanel.style.display = 'flex';
	});

	exitBtn.addEventListener('click', function () {
		groupPanel.style.display = 'none';
	});

	enterBtn.addEventListener("click", function () {
		createDialog.style.display = 'none';
		if (createBtn.classList.contains('selected')) {
			createBtn.classList.remove('selected');
		}
		enterBtn.classList.add('selected');
		enterDialog.style.display = 'flex';
	});

	createBtn.addEventListener("click", function () {
		enterDialog.style.display = 'none';
		if (enterBtn.classList.contains('selected')) {
			enterBtn.classList.remove('selected');
		}
		createBtn.classList.add('selected');
		createDialog.style.display = 'flex';
	});

	await loadUserGroups();

	if (searchInp) {
		searchInp.addEventListener('keydown', async function (event) {
			if (event.key === 'Enter') {
				event.preventDefault();
				await handleSearch();
			}
		});
	}

	createGroupBtn.addEventListener("click", async function () {
		await createGroup();
		await loadUserGroups();
	});

	joinBtn.addEventListener('click', async function () {
		const code = getCodeValue();
		const isValid = validateCode(code);

		if (isValid) {
			const result = await joinGroup(code);

			if (result) {
				await loadUserGroups();
				groupPanel.style.display = 'none';
			}
		}
	})

	setupCodeInputs();
});

function setupCodeInputs() {
	const codeInputs = Array.from(document.querySelectorAll('input[id^="codeInp"]'))
		.sort((a, b) => {
			const numA = parseInt(a.id.replace('codeInp', ''), 10) || 0;
			const numB = parseInt(b.id.replace('codeInp', ''), 10) || 0;
			return numA - numB;
		});

	codeInputs.forEach((input) => {
		input.addEventListener('keydown', async (event) => {
			if (event.key === 'Enter') {
				event.preventDefault();

				const code = getCodeValue();
				const isValid = validateCode(code);

				if (isValid) {
					const result = await joinGroup(code);

					if (result) {
						await loadUserGroups();
						groupPanel.style.display = 'none';
					}
				}
			}
		})
	});

	codeInputs.forEach((input, index) => {
		input.addEventListener('input', (event) => {
			const currentInput = event.target;
			currentInput.value = currentInput.value.toUpperCase();

			const maxLength = parseInt(currentInput.getAttribute('maxlength'), 10) || 1;

			if (currentInput.value.length >= maxLength) {
				const nextInput = codeInputs[index + 1];
				if (nextInput) {
					nextInput.focus();
					nextInput.select();
				}
			}
		});

		input.addEventListener('keydown', (event) => {
			const currentInput = event.target;

			if (event.key === 'Backspace') {
				if (currentInput.value.length === 0) {
					const previousInput = codeInputs[index - 1];
					if (previousInput) {
						previousInput.focus();
						previousInput.select();
					}
				}
			} else if (event.key === 'ArrowLeft') {
				const previousInput = codeInputs[index - 1];
				if (previousInput) {
					previousInput.focus();
					previousInput.select();
				}
			} else if (event.key === 'ArrowRight') {
				const nextInput = codeInputs[index + 1];
				if (nextInput) {
					nextInput.focus();
					nextInput.select();
				}
			}
		});

		input.addEventListener('paste', (event) => {
			event.preventDefault();
			const pastedData = (event.clipboardData || window.clipboardData)
				.getData('text')
				.toUpperCase()
				.replace(/[^A-Z0-9]/g, '');

			if (!pastedData) return;

			pastedData.split('').forEach((char, charIndex) => {
				const targetInput = codeInputs[index + charIndex];
				if (targetInput) {
					targetInput.value = char;
				}
			});

			const lastFilledIndex = Math.min(index + pastedData.length, codeInputs.length - 1);
			if (codeInputs[lastFilledIndex]) {
				codeInputs[lastFilledIndex].focus();
				codeInputs[lastFilledIndex].select();
			}
		});
	});
}

function getCodeValue() {
	const codeInputs = Array.from(document.querySelectorAll('input[id^="codeInp"]'))
		.sort((a, b) => {
			const numA = parseInt(a.id.replace('codeInp', ''), 10) || 0;
			const numB = parseInt(b.id.replace('codeInp', ''), 10) || 0;
			return numA - numB;
		});

	const fullCode = codeInputs.map(input => input.value).join('');
	return fullCode.toLocaleUpperCase();
}

function validateCode(code) {
	if (code.length != 6 && code.length != 8) {
		renderMessage('error', 'O código de grupo deve ter 6 ou 8 dígitos!');
		return;
	}

	const pattern = /^[A-Z0-9]*$/;
	const validPatern = pattern.test(code);

	if (!validPatern) {
		renderMessage('error', 'O código de grupo deve conter letras de A à Z (maiúsculas) ou números de 0 à 9!');
		return false;
	}

	return true;
}

async function joinGroup(code) {
	try {
		const user = await getCurrentUser();
		if (!user || !user.url) {
			renderMessage('error', 'Sessão inválida ou usuário não encontrado.');
			return null;
		}

		const groupJoinDto = {
			code: code,
			userUrl: user.url
		};

		const response = await fetch(`${urlApi}/groups/join?code=${encodeURIComponent(code)}`, {
			method: 'PUT',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify(groupJoinDto),
			credentials: 'include'
		});

		if (!response.ok) {
			const errorText = await response.text();
			console.error(`[Erro HTTP ${response.status}]: ${errorText}`);
			throw new Error(errorText || 'Não foi possível entrar no grupo.');
		}

		renderMessage('success', 'Você entrou no grupo com sucesso!');
		return await response.json();
	} catch (error) {
		console.error(error);
		renderMessage('error', error.message || 'Falha ao entrar no grupo.');
		return null;
	}
}

async function getCurrentUser() {
	try {
		const response = await fetch(`${urlApi}/users/me`, {
			method: 'GET',
			headers: { 'Content-Type': 'application/json' },
			credentials: 'include'
		});

		if (!response.ok) {
			throw new Error('Não foi possível obter os dados do usuário.');
		}

		return await response.json();
	} catch (error) {
		console.error(error);
		renderMessage('error', 'Falha ao identificar o usuário atual.');
		return null;
	}
}

async function getGroupsByUser(userUrl) {
	const groupResult = document.getElementById("groupResult");
	try {
		const response = await fetch(`${urlApi}/groups/user?url=${encodeURIComponent(userUrl)}`, {
			method: 'GET',
			headers: {
				'Content-Type': 'application/json'
			},
			credentials: 'include'
		});

		if (!response.ok) {
			const errorData = await response.json().catch(() => null);
			const errorMessage = errorData?.Error || `Erro ${response.status}: ${response.statusText}`;

			const error = new Error(errorMessage);
			error.status = response.status;
			throw error;
		}

		return await response.json();
	} catch (error) {
		if (error.status === 404) {
			groupResult.style.justifyContent = "space-evenly";
			return [];
		}

		console.error(error);
		renderMessage('error', 'Falha ao buscar os grupos pertencentes.');
		return [];
	}
}

function renderGroupsList(groups) {
	const container = document.getElementById('groupResult');
	if (!container) return;

	container.innerHTML = '';

	if (!groups || groups.length === 0) {
		container.style.justifyContent = "space-evenly";
		container.innerHTML = '<p class="subtitle">Nenhum grupo encontrado.</p>';
		return;
	}

	container.style.justifyContent = "";

	groups.forEach(group => {
		const defaultIco = '/assets/images/group/default.svg';
		const serverBaseUrl = new URL(urlApi).origin;

		if (group.tccUrl === null || group.tccUrl === undefined || group.tccUrl === "") {
			return renderMessage("error", "Redirecionamento não encontrado!", "Erro ao criar grupo.")
		}

		let groupImgPath = defaultIco;
		const rawPath = group.imagePath;

		if (rawPath) {
			if (rawPath.startsWith('http')) {
				groupImgPath = `${rawPath}?t=${new Date().getTime()}`;
			} else if (rawPath.startsWith('/uploads')) {
				groupImgPath = `${serverBaseUrl}${rawPath}?t=${new Date().getTime()}`;
			} else {
				groupImgPath = `${rawPath}?t=${new Date().getTime()}`;
			}
		}

		const groupElement = `
            <article class="group">
                <a href="/pages/tcc.html?url=${group.tccUrl}" class="groupLink">
                <img src="${groupImgPath}" alt="Logo" class="groupImage" style="border-radius: 50%;">
                <div>
                    <h1 class="subtitle">${group.tccName || group.name || 'Sem nome'}</h1>
                    <p class="paragraph">${group.themeTCC || group.theme || 'Sem tema'}</p>
                    <p class="paragraph">${group.membersNum || group.num || 'Sem membro'} membro(s)</p>
                </div>
                </a>
            </article>
        `;
		container.insertAdjacentHTML('beforeend', groupElement);
	});
}

async function loadUserGroups() {
	const user = await getCurrentUser();
	if (!user || !user.url) return renderMessage('error', 'Usuário não encontrado!');

	const groups = await getGroupsByUser(user.url);
	renderGroupsList(groups);
}

async function createGroup() {
	const tccNameInp = document.getElementById('nameTccInp');
	const themeTccInp = document.getElementById('themeInp');
	const summaryInp = document.getElementById('summaryInp');
	const formationInp = document.getElementById('formationInp');

	try {
		const user = await getCurrentUser();

		if (!user || !user.url) {
			renderMessage('error', 'Sessão inválida ou usuário não encontrado.');
			return;
		}

		const userUrl = user.url;

		const groupRegisterDto = {
			tccName: tccNameInp.value.trim(),
			themeTcc: themeTccInp.value.trim(),
			summary: summaryInp.value.trim(),
			formationDate: formationInp.value
		};

		const response = await fetch(`${urlApi}/groups?userUrl=${encodeURIComponent(userUrl)}`, {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json'
			},
			body: JSON.stringify(groupRegisterDto),
			credentials: 'include'
		});

		if (!response.ok) {
			const errorText = await response.text();
			console.error(`[Erro HTTP ${response.status}]: ${errorText}`);
			throw new Error(errorText || 'Erro ao realizar cadastro.');
		}

		renderMessage('success', 'Grupo criado.');
		groupPanel.style.display = 'none';
	} catch (error) {
		console.error(error);
		renderMessage('error', error.message || 'Ocorreu um erro.');
	}
}

async function searchGroupsWithFilter(userUrl, searchText = '') {
	const params = new URLSearchParams({
		userUrl: userUrl,
		search: searchText.trim()
	});

	try {
		const response = await fetch(`${urlApi}/groups/search?${params.toString()}`, {
			method: 'GET',
			headers: {
				'Content-Type': 'application/json'
			},
			credentials: 'include'
		});

		if (!response.ok) {
			const errorData = await response.json().catch(() => null);
			const errorMessage = errorData?.Error || `Erro ${response.status}: ${response.statusText}`;

			const error = new Error(errorMessage);
			error.status = response.status;
			throw error;
		}

		const data = await response.json();
		return Array.isArray(data) ? data : [];
	} catch (error) {
		console.error('Erro na consulta de grupos: ', error);
		throw error;
	}
}

async function handleSearch() {
	const searchInp = document.getElementById('searchInp');
	const searchText = searchInp ? searchInp.value.trim() : '';

	try {
		const user = await getCurrentUser();
		if (!user || !user.url) return;

		if (!searchText) {
			await loadUserGroups();
			return;
		}

		const groups = await searchGroupsWithFilter(user.url, searchText);
		renderGroupsList(groups);
	} catch (error) {
		console.error(error);
		renderGroupsList([]);
	}
}