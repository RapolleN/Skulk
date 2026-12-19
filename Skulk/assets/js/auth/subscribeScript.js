import { renderMessage } from '../common/messageBoxScript.js';
import { urlApi, checkLoginToken } from '../common/commonScript.js';

window.addEventListener("DOMContentLoaded", async function () {
    await checkLoginToken();

    const userSection = document.getElementById("user_section");
    const accountTypeSection = document.getElementById("account_type_section");
    const specificSection = document.getElementById("specific_section");
    const returnButton = document.getElementById("return_button");
    const continueButton = document.getElementById("continue_button");

    const studentCard = document.getElementById("student");
    const instituteCard = document.getElementById("institute");
    const teacherCard = document.getElementById("teacher");
    const cards = document.getElementById("cards");

    const nameInput_s1 = document.getElementById("name");
    const emailInput_s1 = document.getElementById("email");
    const passwordInput_s1 = document.getElementById("password");
    const confirmPassword_s1 = document.getElementById("confirmPassword");

    // Campos do Aluno
    const raInput_s3 = document.getElementById("ra");
    const courseInput_s3 = document.getElementById("course");
    const studentInstituteInput = document.getElementById("student_institute_input");
    const studentInstituteIdHidden = document.getElementById("student_institute_id");
    const studentSuggestionsBox = document.getElementById("student_institute_suggestions");

    // Campos da Instituição
    const cnpjInput_s3 = document.getElementById("cnpj");
    const unitNameInput_s3 = document.getElementById("unit_name");
    const officialAddressInput_s3 = document.getElementById("official_address");

    // Campos do Professor
    const registrationInput_s3 = document.getElementById("registration");
    const areaInput_s3 = document.getElementById("area");
    const teacherInstituteInput = document.getElementById("teacher_institute_input");
    const teacherInstituteIdHidden = document.getElementById("teacher_institute_id");
    const teacherSuggestionsBox = document.getElementById("teacher_institute_suggestions");

    let card = "none";
    let page = 1;
    let period = "none";
    let searchTimeout = null;

    const userTypeMap = {
        "student": "STUDENT",
        "teacher": "TEACHER",
        "institute": "INSTITUTE"
    };

    function isValidEmail(email) {
        const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return regex.test(email);
    }

    function isValidRA(ra) {
        const regex = /^[a-zA-Z0-9.-]{5,20}$/;
        return regex.test(ra);
    }

    function formatCNPJ(value) {
        value = value.replace(/\D/g, "");
        value = value.substring(0, 14);

        value = value.replace(/^(\d{2})(\d)/, "$1.$2");
        value = value.replace(/^(\d{2})\.(\d{3})(\d)/, "$1.$2.$3");
        value = value.replace(/\.(\d{3})(\d)/, ".$1/$2");
        value = value.replace(/(\d{4})(\d)/, "$1-$2");

        return value;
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

    function setupInstituteAutocomplete(inputElem, hiddenElem, suggestionsElem) {
        if (!inputElem || !hiddenElem || !suggestionsElem) {
            console.warn("[Autocomplete DEBUG] Elementos DOM não encontrados:", { inputElem, hiddenElem, suggestionsElem });
            return;
        }

        inputElem.addEventListener("input", function () {
            const query = this.value.trim();
            hiddenElem.value = "";
            clearTimeout(searchTimeout);

            console.log(`[Autocomplete DEBUG] Digitando query: "${query}"`);

            if (query.length < 2) {
                suggestionsElem.style.display = "none";
                suggestionsElem.innerHTML = "";
                return;
            }

            searchTimeout = setTimeout(async () => {
                const endpoint = `${urlApi}/institutes/name=${encodeURIComponent(query)}`;
                console.log(`[Autocomplete DEBUG] Fazendo requisição para: ${endpoint}`);

                try {
                    const response = await fetch(endpoint);
                    console.log(`[Autocomplete DEBUG] Status da Resposta: ${response.status} ${response.statusText}`);

                    if (!response.ok) throw new Error(`HTTP Error ${response.status}`);

                    const institutes = await response.json();
                    console.log("[Autocomplete DEBUG] Dados recebidos da API:", institutes);

                    suggestionsElem.innerHTML = "";

                    if (!Array.isArray(institutes) || institutes.length === 0) {
                        console.log("[Autocomplete DEBUG] Nenhuma instituição retornada na lista.");
                        suggestionsElem.innerHTML = `<div class="suggestion-item">Nenhuma instituição encontrada</div>`;
                    } else {
                        institutes.forEach((inst, index) => {
                            console.log(`[Autocomplete DEBUG] Item ${index}:`, inst);

                            const div = document.createElement("div");
                            div.className = "suggestion-item";

                            const nameToDisplay = inst.unitName || inst.name || `Instituição #${inst.id}`;
                            div.textContent = nameToDisplay;

                            div.addEventListener("click", () => {
                                console.log("[Autocomplete DEBUG] Instituição selecionada:", inst);
                                inputElem.value = nameToDisplay;
                                hiddenElem.value = inst.id;
                                suggestionsElem.style.display = "none";
                            });

                            suggestionsElem.appendChild(div);
                        });
                    }

                    suggestionsElem.style.display = "block";
                    console.log("[Autocomplete DEBUG] Elemento de sugestões exibido.");

                } catch (err) {
                    console.error("[Autocomplete DEBUG] Erro durante a busca de instituições:", err);
                }
            }, 300);
        });

        inputElem.addEventListener("keydown", function (e) {
            if (e.key === "Enter") {
                e.preventDefault();
                const firstItem = suggestionsElem.querySelector(".suggestion-item");
                if (firstItem && suggestionsElem.style.display === "block") {
                    firstItem.click();
                }
            }
        });

        inputElem.addEventListener("blur", () => {
            setTimeout(() => {
                suggestionsElem.style.display = "none";
            }, 200);
        });

        document.addEventListener("click", (e) => {
            if (!inputElem.contains(e.target) && !suggestionsElem.contains(e.target)) {
                suggestionsElem.style.display = "none";
            }
        });
    }

    function switchPages() {
        if (page === 1) {
            accountTypeSection.style.display = "none";
            specificSection.style.display = "none";
            userSection.style.display = "flex";

            returnButton.classList.add("nav_button_disabled");
            continueButton.classList.remove("nav_button_disabled");
            continueButton.classList.remove("nav_button_finish");
            continueButton.textContent = "Continuar";
        } else if (page === 2) {
            userSection.style.display = "none";
            specificSection.style.display = "none";
            accountTypeSection.style.display = "flex";

            returnButton.classList.remove("nav_button_disabled");
            continueButton.classList.remove("nav_button_finish");
            continueButton.textContent = "Continuar";

            if (card === "none") {
                continueButton.classList.add("nav_button_disabled");
            } else {
                continueButton.classList.remove("nav_button_disabled");
            }
        } else if (page === 3) {
            userSection.style.display = "none";
            accountTypeSection.style.display = "none";
            specificSection.style.display = "flex";
            showCorrectArticle(card);

            returnButton.classList.remove("nav_button_disabled");
            continueButton.classList.remove("nav_button_disabled");
            continueButton.classList.add("nav_button_finish");
            continueButton.textContent = "Finalizar";
        }
    }

    function showCorrectArticle(selectedCard) {
        const articles = specificSection.querySelectorAll("article");

        articles.forEach(article => article.style.display = "none");

        if (selectedCard === "student") {
            articles[0].style.backgroundImage = 'url("../../images/register_ico/student_bg.svg")';
            articles[0].style.display = "flex";
        } else if (selectedCard === "institute") {
            articles[1].style.backgroundImage = 'url("../../images/register_ico/institute_bg.svg")';
            articles[1].style.display = "flex";
        } else if (selectedCard === "teacher") {
            articles[2].style.backgroundImage = 'url("../../images/register_ico/teacher_bg.svg")';
            articles[2].style.display = "flex";
        }
    }

    function verifyPageCriterion(inputsList) {
        if (page === 1) {
            const allFilled = inputsList.every(input => input.value.trim() !== "");
            if (!allFilled) {
                renderMessage('warning', 'Por favor, preencha todos os campos!', null, 3000, true, true);
                return false;
            }

            const email = emailInput_s1.value.trim();
            if (!isValidEmail(email)) {
                renderMessage('error', 'O e-mail informado não é válido!', null, 3000, true);
                return false;
            }

            if (passwordInput_s1.value.length < 8) {
                renderMessage('error', 'A senha deve conter no mínimo 8 caracteres!', null, 3000, true);
                return false;
            }

            if (passwordInput_s1.value !== confirmPassword_s1.value) {
                renderMessage('error', 'As senhas não coincidem! Verifique novamente.', null, 3000, true);
                return false;
            }

            return true;

        } else if (page === 2) {
            if (card === "none") {
                renderMessage('warning', 'Selecione um tipo de conta para continuar.', null, 3000, true);
                return false;
            }
            return true;

        } else if (page === 3) {
            const textInputsValid = inputsList.every(input => input.value.trim() !== "");
            if (!textInputsValid) {
                renderMessage('warning', 'Preencha os campos obrigatórios!', null, 3000, true);
                return false;
            }

            if (card === "student") {
                const raValue = raInput_s3.value.trim();
                if (!isValidRA(raValue)) {
                    renderMessage('error', 'O Registro de Aluno (RA) informado é inválido!', null, 3000, true);
                    return false;
                }

                // Se o campo foi preenchido, exige que uma instituição válida da API tenha sido clicada
                if (studentInstituteInput.value.trim() !== "" && !studentInstituteIdHidden.value) {
                    renderMessage('warning', 'Selecione uma instituição válida da lista ou deixe o campo em branco.', null, 3000, true);
                    return false;
                }

                if (period === "none") {
                    renderMessage('warning', 'Selecione um período (Manhã, Tarde...)!', null, 3000, true);
                    return false;
                }
            } else if (card === "institute") {
                const cnpjValue = cnpjInput_s3.value.trim();
                if (!isValidCNPJ(cnpjValue)) {
                    renderMessage('error', 'O CNPJ informado é inválido!', null, 3000, true);
                    return false;
                }
            } else if (card === "teacher") {
                const regValue = registrationInput_s3.value.trim();
                if (!isValidTeacherRegistration(regValue)) {
                    renderMessage('error', 'O Registro de Professor informado é inválido!', null, 3000, true);
                    return false;
                }

                if (teacherInstituteInput.value.trim() !== "" && !teacherInstituteIdHidden.value) {
                    renderMessage('warning', 'Selecione uma instituição válida da lista ou deixe o campo em branco.', null, 3000, true);
                    return false;
                }
            }

            return true;
        }
        return false;
    }

    async function continueFunction() {
        let currentInputs = [];

        if (page === 1) {
            currentInputs = [nameInput_s1, emailInput_s1, passwordInput_s1, confirmPassword_s1];
        } else if (page === 2) {
            currentInputs = [];
        } else if (page === 3) {
            if (card === "student") {
                currentInputs = [raInput_s3, courseInput_s3];
            } else if (card === "institute") {
                currentInputs = [cnpjInput_s3, unitNameInput_s3, officialAddressInput_s3];
            } else if (card === "teacher") {
                currentInputs = [registrationInput_s3, areaInput_s3];
            }
        }

        if (verifyPageCriterion(currentInputs)) {
            if (page < 3) {
                page += 1;
                switchPages();
            } else {
                await registerFullUser();
            }
        }
    }

    function returnFunction() {
        if (page <= 3 && page >= 2) {
            page -= 1;
            switchPages();
        }
    }

    async function registerFullUser() {
        try {
            const userRegisterDto = {
                name: nameInput_s1.value.trim(),
                email: emailInput_s1.value.trim(),
                password: passwordInput_s1.value,
                userType: userTypeMap[card]
            };

            const subscribePayload = {
                userRegisterDto: userRegisterDto,
                studentRegisterDto: null,
                teacherRegisterDto: null,
                instituteRegisterDto: null
            };

            if (card === "student") {
                subscribePayload.studentRegisterDto = {
                    user: userRegisterDto,
                    ra: raInput_s3.value.trim(),
                    course: courseInput_s3.value.trim(),
                    period: period.toUpperCase(),
                    instituteId: studentInstituteIdHidden.value ? Number(studentInstituteIdHidden.value) : null
                };
            } else if (card === "teacher") {
                subscribePayload.teacherRegisterDto = {
                    user: userRegisterDto,
                    registration: registrationInput_s3.value.trim(),
                    area: areaInput_s3.value.trim(),
                    instituteId: teacherInstituteIdHidden.value ? Number(teacherInstituteIdHidden.value) : null
                };
            } else if (card === "institute") {
                subscribePayload.instituteRegisterDto = {
                    user: userRegisterDto,
                    cnpj: cnpjInput_s3.value.replace(/\D/g, ""),
                    unitName: unitNameInput_s3.value.trim(),
                    officialAddress: officialAddressInput_s3.value.trim()
                };
            }

            const response = await fetch(`${urlApi}/auth/subscribe`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(subscribePayload)
            });

            if (!response.ok) {
                const errorText = await response.text();
                console.error(`[Erro HTTP ${response.status}]: `, errorText);
                throw new Error(errorText || 'Erro ao realizar o cadastro.');
            }

            renderMessage('success', 'Cadastro realizado com sucesso!');

            setTimeout(() => {
                window.location.href = "./login.html";
            }, 2000);

        } catch (error) {
            console.error(error);
            if (error.status === 500) {
                return renderMessage("error", "E-mail já em uso", "Entrada duplicada.")
            }
            renderMessage('error', error.message || 'Ocorreu um erro no servidor.');
        }
    }

    function selectACard(selectedCard) {
        card = selectedCard;

        teacherCard.classList.remove("card_select");
        instituteCard.classList.remove("card_select");
        studentCard.classList.remove("card_select");

        instituteCard.style.backgroundImage = 'url("/assets/images/register_ico/institute.svg")';
        teacherCard.style.backgroundImage = 'url("/assets/images/register_ico/teacher.svg")';
        studentCard.style.backgroundImage = 'url("/assets/images/register_ico/student.svg")';

        const labels = cards.getElementsByTagName('label');
        for (let i = 0; i < labels.length; i++) {
            labels[i].style.color = "var(--primary-gray)";
        }

        if (card === "student") {
            studentCard.classList.add("card_select");
            studentCard.style.backgroundImage = 'url("/assets/images/register_ico/student_select.svg")';
            labels[0].style.color = "var(--secondary-orange)";
        } else if (card === "institute") {
            instituteCard.classList.add("card_select");
            instituteCard.style.backgroundImage = 'url("/assets/images/register_ico/institute_select.svg")';
            labels[1].style.color = "var(--secondary-orange)";
        } else if (card === "teacher") {
            teacherCard.classList.add("card_select");
            teacherCard.style.backgroundImage = 'url("/assets/images/register_ico/teacher_select.svg")';
            labels[2].style.color = "var(--secondary-orange)";
        }

        continueButton.classList.remove("nav_button_disabled");
    }

    const periodCards = document.querySelectorAll("#student_article div button");

    function selectPeriod(selectedPeriod) {
        period = selectedPeriod;

        const defaultIcons = [
            'url("/assets/images/register_ico/sun_off.svg")',
            'url("/assets/images/register_ico/cloud_off.svg")',
            'url("/assets/images/register_ico/full_time_sun_off.svg")',
            'url("/assets/images/register_ico/moon_off.svg")'
        ];

        periodCards.forEach((btn, idx) => {
            btn.style.backgroundImage = defaultIcons[idx];
            btn.style.backgroundColor = "var(--bg-deep-navy-blue)";
        });

        if (period === "morning") {
            periodCards[0].style.backgroundImage = 'url("/assets/images/register_ico/morning_sun.svg")';
            periodCards[0].style.backgroundColor = "var(--morning-blue)";
        } else if (period === "afternoon") {
            periodCards[1].style.backgroundImage = 'url("/assets/images/register_ico/cloud.svg")';
            periodCards[1].style.backgroundColor = "var(--afternoon-orange)";
        } else if (period === "full_time") {
            periodCards[2].style.backgroundImage = 'url("/assets/images/register_ico/full_time_sun.svg")';
            periodCards[2].style.backgroundColor = "var(--afternoon-blue)";
        } else if (period === "night") {
            periodCards[3].style.backgroundImage = 'url("/assets/images/register_ico/moon.svg")';
            periodCards[3].style.backgroundColor = "var(--night-blue)";
        }
    }

    setupInstituteAutocomplete(studentInstituteInput, studentInstituteIdHidden, studentSuggestionsBox);
    setupInstituteAutocomplete(teacherInstituteInput, teacherInstituteIdHidden, teacherSuggestionsBox);

    switchPages();

    if (cnpjInput_s3) {
        cnpjInput_s3.addEventListener("input", (e) => {
            e.target.value = formatCNPJ(e.target.value);
        });
    }

    studentCard.addEventListener("click", () => selectACard("student"));
    instituteCard.addEventListener("click", () => selectACard("institute"));
    teacherCard.addEventListener("click", () => selectACard("teacher"));

    if (periodCards.length >= 4) {
        periodCards[0].addEventListener("click", () => selectPeriod("morning"));
        periodCards[1].addEventListener("click", () => selectPeriod("afternoon"));
        periodCards[2].addEventListener("click", () => selectPeriod("full_time"));
        periodCards[3].addEventListener("click", () => selectPeriod("night"));
    }

    continueButton.addEventListener("click", continueFunction);
    returnButton.addEventListener("click", returnFunction);
});