import { renderMessage } from '../assets/js/common/messageBoxScript.js';
import { urlApi, protectAdminRoute } from '../assets/js/common/commonScript.js';

const names = [
    "Ana", "Bruno", "Carla", "Daniel", "Eduarda", "Felipe", "Gabriela", "Henrique", "Isabela", "João",
    "Larissa", "Lucas", "Mariana", "Matheus", "Natalia", "Otávio", "Patricia", "Rafael", "Sofia", "Thiago",
    "Beatriz", "Caio", "Camila", "Diego", "Fernanda", "Gabriel", "Helena", "Igor", "Juliana", "Leonardo",
    "Manuela", "Marcelo", "Nicole", "Pedro", "Raquel", "Rodrigo", "Sabrina", "Samuel", "Tatiana", "Vinícius",
    "Alice", "Bernardo", "Clara", "Davi", "Enzo", "Giovanna", "Guilherme", "Luana", "Mirella", "Yuri",
    "Arthur", "Amanda", "André", "Aline", "Antônio", "Barbara", "Benoît", "Bianca", "Caetan", "Carolina",
    "Cecília", "César", "Danilo", "Débora", "Emanuel", "Evelyn", "Fabio", "Flávia", "Francisco", "Gisele",
    "Heitor", "Ingrid", "Jonas", "Júlia", "Luan", "Livia", "Lorena", "Luiz", "Marcio", "Marta",
    "Milena", "Murilo", "Nathalia", "Nicolas", "Olívia", "Paula", "Priscila", "Renan", "Renata", "Sarah",
    "Stefany", "Tainá", "Tomás", "Valentina", "Vitor", "Vitória", "Wagner", "Yasmin", "Zeca", "Zoe"
];

const surnames = [
    "Silva", "Santos", "Oliveira", "Souza", "Rodrigues", "Ferreira", "Alves", "Pereira", "Lima", "Gomes",
    "Costa", "Ribeiro", "Martins", "Carvalho", "Almeida", "Lopes", "Soares", "Fernandes", "Vieira", "Barbosa",
    "Rocha", "Dias", "Nascimento", "Andrade", "Moreira", "Nunes", "Marques", "Machado", "Mendes", "Freitas",
    "Cardoso", "Ramos", "Gonçalves", "Santana", "Teixeira", "Castro", "Menezes", "Moraes", "Araújo", "Cavalcanti",
    "Barros", "Correia", "Pinto", "Azevedo", "Fonseca", "Tavares", "Campos", "Borges", "Guedes", "Miranda",
    "Aguiar", "Amaral", "Assis", "Avila", "Baptista", "Barreto", "Bastos", "Bermudes", "Brandão", "Brito",
    "Bueno", "Cabral", "Camargo", "Chaves", "Coelho", "Cunha", "Dantas", "Duarte", "Farias", "Figueiredo",
    "Franco", "Galvão", "Godoy", "Guerra", "Guedes", "Lacerda", "Leal", "Leite", "Lins", "Macedo",
    "Maciel", "Magalhães", "Mello", "Meireles", "Monteiro", "Mota", "Neves", "Nogueira", "Paiva", "Peixoto",
    "Pinho", "Prado", "Resende", "Sampaio", "Siqueira", "Valente", "Vargas", "Vasconcelos", "Veloso", "Xavier"
];

const domains = [
    "gmail.com", "outlook.com", "yahoo.com", "hotmail.com", "proton.me", "protonmail.com"];

const courses = [
    "Administração", "Análise e Desenvolvimento de Sistemas", "Arquitetura e Urbanismo",
    "Biomedicina", "Ciência da Computação", "Ciências Contábeis", "Direito",
    "Educação Física", "Enfermagem", "Engenharia Civil", "Engenharia de Produção",
    "Engenharia Mecânica", "Engenharia de Software", "Farmácia", "Fisioterapia",
    "Medicina", "Medicina Veterinária", "Nutrição", "Psicologia", "Publicidade e Propaganda"
];

const periods = ['MORNING', 'AFTERNOON', 'FULL_TIME', 'NIGHT'];

const streetTypes = ['Rua', 'Avenida', 'Alameda', 'Praça', 'Travessa'];
const streetNames = ['Flores', 'Brasil', 'Santos', 'Independência', 'Amazonas', 'São Paulo', 'Ipiranga', 'Bela Vista'];
const neighborhoods = ['Centro', 'Jardim América', 'Vila Nova', 'Santo Amaro', 'Alto da Boa Vista', 'Bela Vista'];
const cities = ['São Paulo', 'Rio de Janeiro', 'Belo Horizonte', 'Curitiba', 'Porto Alegre', 'Salvador'];
const states = ['SP', 'RJ', 'MG', 'PR', 'RS', 'BA'];

const specializations = [
    'Linguagens e Suas Tecnologias',
    'Língua Portuguesa e Literatura',
    'Língua Estrangeira Moderna',
    'Matemática e Suas Tecnologias',
    'Ciências da Natureza',
    'Física',
    'Química',
    'Biologia',
    'Ciências Humanas e Sociais',
    'História',
    'Geografia',
    'Filosofia',
    'Sociologia',
    'Educação Especial e Inclusiva',
    'Psicopedagogia',
    'Gestão e Coordenação Pedagógica',
    'Educação Infantil e Alfabetização',
    'Tecnologias Educacionais e EAD'
];

const modeToInputMap = {
    'mode_name': 'nameInp',
    'modeEmail': 'emailInp',
    'modeRa': 'raInp',
    'modeCourse': 'courseInp',
    'modePeriod': 'periodInp',
    'modeRegister': 'registerInp',
    'modeArea': 'areaInp',
    'modeCnpj': 'cnpjInp',
    'modeUnitName': 'unitNameInp',
    'modeOfficialAddress': 'officialAddressInp'
};

function fixNum(fix, num) {
    return fix + (num + 1);
}

function randomName() {
    const name = names[Math.floor(Math.random() * names.length)];
    const surname = surnames[Math.floor(Math.random() * surnames.length)];
    return `${name} ${surname}`;
}

function randomEmail(name, surname) {
    const domain = domains[Math.floor(Math.random() * domains.length)];
    return `${name}.${surname}@${domain}`;
}

function randomRA() {
    let ra = "";
    for (let i = 0; i < 12; i++) {
        ra += Math.floor(Math.random() * 10);
    }
    return ra;
}

function randomCourse() {
    return courses[Math.floor(Math.random() * courses.length)];
}

function randomPeriod() {
    return periods[Math.floor(Math.random() * periods.length)];
}

function randomCNPJ() {
    const baseNumbers = Array.from({ length: 8 }, () => Math.floor(Math.random() * 10));
    const fullBase = [...baseNumbers, 0, 0, 0, 1];

    const calculateDigit = (numbers, weights) => {
        const sum = numbers.reduce((acc, num, idx) => acc + num * weights[idx], 0);
        const remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    };

    const weightsDigit1 = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
    const weightsDigit2 = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];

    const digit1 = calculateDigit(fullBase, weightsDigit1);
    const digit2 = calculateDigit([...fullBase, digit1], weightsDigit2);

    return [...fullBase, digit1, digit2].join('');
}

function randomUnitName(name) {
    return `Institute ${name}`;
}

function randomAddress() {
    const getRandomItem = (array) => array[Math.floor(Math.random() * array.length)];
    const getRandomNumber = (min, max) => Math.floor(Math.random() * (max - min + 1)) + min;

    const streetType = getRandomItem(streetTypes);
    const streetName = getRandomItem(streetNames);
    const number = getRandomNumber(10, 9999);
    const neighborhood = getRandomItem(neighborhoods);
    const cityIndex = Math.floor(Math.random() * cities.length);
    const city = cities[cityIndex];
    const state = states[cityIndex];
    const zipCode = String(getRandomNumber(10000000, 99999999));

    return `${streetType} ${streetName}, ${number} - ${neighborhood}, ${city} - ${state}, ${zipCode}`;
}

function randomRegistration() {
    let registration = "";
    for (let i = 0; i < 12; i++) {
        registration += Math.floor(Math.random() * 10);
    }
    return registration;
}

function randomArea() {
    return specializations[Math.floor(Math.random() * specializations.length)];
}

function isValidCNPJ(cnpj) {
    cnpj = cnpj.replace(/[^\d]+/g, '');

    if (cnpj.length !== 14) return false;
    if (/^(\d)\1+$/.test(cnpj)) return false;

    let lenght = cnpj.length - 2;
    let numbers = cnpj.substring(0, lenght);
    let dig = cnpj.substring(lenght);
    let plus = 0;
    let pos = lenght - 7;

    for (let i = lenght; i >= 1; i--) {
        plus += numbers.charAt(lenght - i) * pos--;
        if (pos < 2) pos = 9;
    }

    let resultado = plus % 11 < 2 ? 0 : 11 - (plus % 11);
    if (resultado !== parseInt(dig.charAt(0))) return false;

    lenght = lenght + 1;
    numbers = cnpj.substring(0, lenght);
    plus = 0;
    pos = lenght - 7;

    for (let i = lenght; i >= 1; i--) {
        plus += numbers.charAt(lenght - i) * pos--;
        if (pos < 2) pos = 9;
    }

    resultado = plus % 11 < 2 ? 0 : 11 - (plus % 11);
    if (resultado !== parseInt(dig.charAt(1))) return false;

    return true;
}

function isValidTeacherRegistration(reg) {
    const regex = /^[a-zA-Z0-9-]{4,20}$/;
    return regex.test(reg);
}

export function updateInputStates() {
    Object.keys(modeToInputMap).forEach(selectId => {
        const modeSelect = document.getElementById(selectId);
        const targetInput = document.getElementById(modeToInputMap[selectId]);

        if (modeSelect && targetInput) {
            if (modeSelect.value === 'random') {
                targetInput.classList.add('disable');
                targetInput.disabled = true;
            } else {
                targetInput.classList.remove('disable');
                targetInput.disabled = false;
            }
        }
    });
}

export function checkFormState() {
    const form = document.getElementById('form');
    const submitBtn = document.getElementById('submitBtn');
    if (!form || !submitBtn) return false;

    updateInputStates();

    const requiredInputs = Array.from(form.querySelectorAll('input[required], select[required]'));

    const isAllFilled = requiredInputs.every(input => {
        const modeSelectId = Object.keys(modeToInputMap).find(key => modeToInputMap[key] === input.id);
        const modeSelect = modeSelectId ? document.getElementById(modeSelectId) : null;

        if (modeSelect && modeSelect.value === 'random') {
            return true;
        }

        return input.value.trim() !== '';
    });

    if (isAllFilled) {
        submitBtn.classList.remove('disable');
        submitBtn.disabled = false;
    } else {
        submitBtn.classList.add('disable');
        submitBtn.disabled = true;
    }

    return isAllFilled;
}

export function validateFormInputs() {
    const form = document.getElementById('form');
    if (!form) {
        renderMessage('error', 'Formulário não encontrado!');
        return false;
    }

    const inputs = Array.from(form.querySelectorAll('input[required], select[required]'));

    for (const input of inputs) {
        const modeSelectId = Object.keys(modeToInputMap).find(key => modeToInputMap[key] === input.id);
        const modeSelect = modeSelectId ? document.getElementById(modeSelectId) : null;

        if (modeSelect && modeSelect.value === 'random') {
            continue;
        }

        const value = input.value.trim();

        if (!value) {
            renderMessage('error', `O campo com ID "${input.id}" precisa ser preenchido.`);
            input.focus();
            return false;
        }

        if (input.id === 'quantityInp') {
            const quantity = Number(value);
            if (isNaN(quantity)) {
                renderMessage('error', 'A quantidade de requisições deve ser um número.');
                input.focus();
                return false;
            }
        }

        if (input.id === 'emailInp') {
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(value)) {
                renderMessage('error', 'Insira um e-mail com formato válido.');
                input.focus();
                return false;
            }
        }

        if (input.id === 'cnpjInp') {
            if (!isValidCNPJ(value)) {
                renderMessage('error', 'O CNPJ informado é inválido.');
                input.focus();
                return false;
            }
        }

        if (input.id === 'registerInp') {
            if (!isValidTeacherRegistration(value)) {
                renderMessage('error', 'O registro do professor deve ter entre 4 e 20 caracteres.');
                input.focus();
                return false;
            }
        }
    }

    return true;
}

function appendResponseCard(index, status, statusCode, data) {
    const resultSection = document.getElementById('resultSection');
    if (!resultSection) return;

    const card = document.createElement('div');
    card.className = `responseCard ${status}`;

    const formattedData = typeof data === 'object' ? JSON.stringify(data, null, 2) : data;

    card.innerHTML = `
        <div class="responseCardHeader">
            <span class="responseCardTitle">Requisição #${index}</span>
            <span class="responseCardStatus">${statusCode ? `Status: ${statusCode}` : status.toUpperCase()}</span>
        </div>
        <pre class="responseCardBody">${formattedData}</pre>
    `;

    resultSection.appendChild(card);
}

async function getCurrentUser() {
    try {
        const response = await fetch(urlApi + '/users/me', {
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
        return null;
    }
}

async function sendFormDataToApi() {
    if (!validateFormInputs()) return renderMessage("info", "Preencha todos os campos!");

    const resultSection = document.getElementById('resultSection');
    if (resultSection) resultSection.innerHTML = '';

    const uri = document.getElementById('endpointInp').value.trim();
    const quantity = parseInt(document.getElementById('quantityInp').value, 10);
    const userType = document.getElementById('userTypeInp').value;

    const modeName = document.getElementById('mode_name').value;
    const baseName = document.getElementById('nameInp').value.trim();

    const modeEmail = document.getElementById('modeEmail').value;
    const baseEmail = document.getElementById('emailInp').value.trim();

    const password = document.getElementById('passwordInp').value.trim();

    const token = localStorage.getItem('token');

    const baseUrl = urlApi.endsWith('/') ? urlApi.slice(0, -1) : urlApi;
    const formattedUri = uri ? (uri.startsWith('/') ? uri : `/${uri}`) : '/auth/subscribe';
    const fullUrl = `${baseUrl}${formattedUri}`;

    let successCount = 0;
    let failureCount = 0;

    for (let i = 0; i < quantity; i++) {
        const nameVal = modeName === 'random' ? randomName() : fixNum(baseName, i);
        let emailVal = baseEmail;

        if (modeEmail === 'random') {
            const parts = nameVal.split(' ');
            emailVal = randomEmail(parts[0] || 'user', parts[1] || 'test');
        } else {
            const atIndex = baseEmail.indexOf('@');
            if (atIndex !== -1) {
                const userPart = baseEmail.substring(0, atIndex);
                const domainPart = baseEmail.substring(atIndex);
                emailVal = `${userPart}${i + 1}${domainPart}`;
            } else {
                emailVal = fixNum(baseEmail, i);
            }
        }

        const userData = {
            name: nameVal,
            email: emailVal,
            password: password,
            userType: userType
        };

        let subscribePayload = {
            userRegisterDto: userData,
            studentRegisterDto: null,
            teacherRegisterDto: null,
            instituteRegisterDto: null
        };

        if (userType === 'STUDENT') {
            const modeRa = document.getElementById('modeRa')?.value;
            const modeCourse = document.getElementById('modeCourse')?.value;
            const modePeriod = document.getElementById('modePeriod')?.value;

            subscribePayload.studentRegisterDto = {
                user: userData,
                ra: modeRa === 'random' ? randomRA() : fixNum(document.getElementById('raInp').value.trim(), i),
                course: modeCourse === 'random' ? randomCourse() : document.getElementById('courseInp').value.trim(),
                period: modePeriod === 'random' ? randomPeriod() : document.getElementById('periodInp').value,
                instituteId: null
            };
        } else if (userType === 'TEACHER') {
            const modeRegister = document.getElementById('modeRegister')?.value;
            const modeArea = document.getElementById('modeArea')?.value;

            subscribePayload.teacherRegisterDto = {
                user: userData,
                registration: modeRegister === 'random' ? randomRegistration() : fixNum(document.getElementById('registerInp').value.trim(), i),
                area: modeArea === 'random' ? randomArea() : document.getElementById('areaInp').value.trim(),
                instituteId: null
            };
        } else if (userType === 'INSTITUTE') {
            const modeCnpj = document.getElementById('modeCnpj')?.value;
            const modeUnitName = document.getElementById('modeUnitName')?.value;
            const modeOfficialAddress = document.getElementById('modeOfficialAddress')?.value;

            const rawCnpj = modeCnpj === 'random' ? randomCNPJ() : document.getElementById('cnpjInp').value.trim();

            subscribePayload.instituteRegisterDto = {
                user: userData,
                cnpj: rawCnpj.replace(/\D/g, ""),
                unitName: modeUnitName === 'random' ? randomUnitName(nameVal) : document.getElementById('unitNameInp').value.trim(),
                officialAddress: modeOfficialAddress === 'random' ? randomAddress() : document.getElementById('officialAddressInp').value.trim()
            };
        }

        const user = await getCurrentUser();
        if (user.userType === 'ADMIN') {
            console.log("entrou")
            try {
                const response = await fetch(fullUrl, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        ...(token && { 'Authorization': `Bearer ${token}` })
                    },
                    body: JSON.stringify(subscribePayload)
                });

                let responseData;
                const contentType = response.headers.get("content-type");
                if (contentType && contentType.includes("application/json")) {
                    responseData = await response.json();
                } else {
                    responseData = await response.text();
                }

                if (response.ok) {
                    successCount++;
                    appendResponseCard(i + 1, 'success', response.status, responseData);
                } else {
                    failureCount++;
                    appendResponseCard(i + 1, 'error', response.status, responseData);
                    renderMessage('internal-error', `Requisição ${i + 1} falhou!`, 'Falha na Requsição', 10000)
                }
            } catch (error) {
                console.error('Erro na requisição:', error);
                failureCount++;
                appendResponseCard(i + 1, 'error', 0, error.message || 'Erro de rede ou de conexão com o servidor');
            }
        } else return new renderMessage('error', "'The logged in user wasn't a ADMIN!");
    }
}

window.addEventListener("DOMContentLoaded", async function () {
    setTimeout(async () => {
        await protectAdminRoute();
    }, 900000);

    await protectAdminRoute();

    const form = document.getElementById('form');
    const create = document.getElementById("create_button");

    create.addEventListener("click", function () {
        form.innerHTML = `
            <section id="create" class="formSection">
                <h2 class="contentTitle">Configuração</h2>
                <div class="inputDiv">
                    <label for="endpointInp" class="inputLabel">Endpoint URI</label>
                    <div style="display: flex; align-items: center; gap: 5px;">
                        <input type="text" id="endpointInp" class="generalTextInput" placeholder="/auth/subscribe">
                    </div>
                </div>

                <div class="inputDiv">
                    <label for="quantityInp" class="inputLabel">Quantidade de Requisições</label>
                    <input type="number" id="quantityInp" class="generalTextInput" value="1" min="1" required>
                </div>

                <hr class="divisor">

                <h2 class="contentTitle">User</h2>
                <div class="inputDiv">
                    <label for="userTypeInp" class="inputLabel">Tipo de Usuário*</label>
                    <select id="userTypeInp" class="selectInput" required>
                        <option value="" disabled selected class="option">Selecione um tipo...</option>
                        <option value="STUDENT" class="option">Estudante</option>
                        <option value="TEACHER" class="option">Professor</option>
                        <option value="INSTITUTE" class="option">Instituição</option>
                        <option value="ADMIN" class="option">Administrador</option>
                    </select>
                </div>

                <div class="inputDiv">
                    <div class="toggleDiv">
                        <label for="nameInp" class="inputLabel">Nome*</label>
                        <select id="mode_name" class="selectInput">
                            <option value="fixed" class="option">Fixo+num</option>
                            <option value="random" class="option">Aleatório</option>
                        </select>
                    </div>
                    <input type="text" id="nameInp" class="generalTextInput" required>
                </div>

                <div class="inputDiv">
                    <div class="toggleDiv">
                        <label for="emailInp" class="inputLabel">E-mail*</label>
                        <select id="modeEmail" class="selectInput">
                            <option value="fixed" class="option">Fixo+num</option>
                            <option value="random" class="option">Aleatório</option>
                        </select>
                    </div>
                    <input type="text" id="emailInp" class="generalTextInput" required>
                </div>

                <div class="inputDiv">
                    <label for="passwordInp" class="inputLabel" style="margin:0;">Senha*</label>
                    <input type="text" id="passwordInp" class="generalTextInput" required>
                </div>

                <hr class="divisor">

                <h2 class="contentTitle">UserType</h2>
                <article id="userTypeArticle">
                    <p class="paragraph">Não selecionado</p>
                </article>

                <button type="submit" id="submitBtn" class="formBtn disable" disabled>Enviar</button>
            </section>
        `;

        form.addEventListener('input', checkFormState);
        form.addEventListener('change', checkFormState);

        form.onsubmit = async function (e) {
            e.preventDefault();
            if (!checkFormState()) return;
            await sendFormDataToApi();
        };

        const userTypeInp = document.getElementById('userTypeInp');
        const userTypeArticle = document.getElementById('userTypeArticle');

        userTypeInp.addEventListener('change', function (event) {
            const userType = event.target.value;

            if (userType !== '') {
                switch (userType) {
                    case 'STUDENT':
                        userTypeArticle.innerHTML = `
                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="raInp" class="inputLabel">Registro de Aluno*</label>
                            <select id="modeRa" class="selectInput">
                                <option value="fixed" class="option">Fixo+num</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="raInp" class="generalTextInput" required>
                    </div>

                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="courseInp" class="inputLabel">Curso*</label>
                            <select id="modeCourse" class="selectInput">
                                <option value="fixed" class="option">Fixo</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="courseInp" class="generalTextInput" required>
                    </div>

                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="periodInp" class="inputLabel">Período*</label>
                            <select id="modePeriod" class="selectInput">
                                <option value="fixed" class="option">Fixo</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <select id="periodInp" class="selectInput" required>
                            <option value="" disabled selected class="option">Selecione um período...</option>
                            <option value="MORNING" class="option">Manhã</option>
                            <option value="AFTERNOON" class="option">Tarde</option>
                            <option value="FULL_TIME" class="option">Integral</option>
                            <option value="NIGHT" class="option">Noite</option>
                        </select>
                    </div>
                    `;
                        break;

                    case 'TEACHER':
                        userTypeArticle.innerHTML = ` 
                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="registerInp" class="inputLabel">Registro*</label>
                            <select id="modeRegister" class="selectInput">
                                <option value="fixed" class="option">Fixo+num</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="registerInp" class="generalTextInput" required>
                    </div>
                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="areaInp" class="inputLabel">Área de Atuação*</label>
                            <select id="modeArea" class="selectInput">
                                <option value="fixed" class="option">Fixo</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="areaInp" class="generalTextInput" required>
                    </div>
                    `;
                        break;

                    case 'INSTITUTE':
                        userTypeArticle.innerHTML = `
                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="cnpjInp" class="inputLabel">CNPJ*</label>
                            <select id="modeCnpj" class="selectInput">
                                <option value="fixed" class="option">Fixo</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="cnpjInp" class="generalTextInput" required>
                    </div>
                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="unitNameInp" class="inputLabel">Nome da Unidade*</label>
                            <select id="modeUnitName" class="selectInput">
                                <option value="fixed" class="option">Fixo</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="unitNameInp" class="generalTextInput" required>
                    </div>
                    <div class="inputDiv">
                        <div class="toggleDiv">
                            <label for="officialAddressInp" class="inputLabel">Endereço Oficial*</label>
                            <select id="modeOfficialAddress" class="selectInput">
                                <option value="fixed" class="option">Fixo</option>
                                <option value="random" class="option">Aleatório</option>
                            </select>
                        </div>
                        <input type="text" id="officialAddressInp" class="generalTextInput" required>
                    </div>
                    `;
                        break;

                    case 'ADMIN':
                        userTypeArticle.innerHTML = `
                        <p class="paragraph">Administrador em execução!</p>
                    `;
                        break;

                    default:
                        userTypeArticle.innerHTML = `
                        <p class="paragraph">Tipo de usuário inválido!</p>
                    `;
                        renderMessage('error', 'Nenhum tipo de usuário selecionado!');
                        console.error('The UserType function was called without a selected or valid UserType.');
                        break;
                }
            }

            checkFormState();
        });

        checkFormState();
    });
});