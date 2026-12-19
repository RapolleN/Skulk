import { renderMessage } from '../../assets/js/common/messageBoxScript.js';
import { urlApi, checkAdminLoginToken } from '../../assets/js/common/commonScript.js';

window.addEventListener("DOMContentLoaded", async function () {
    await checkAdminLoginToken();

    const emailInput = document.getElementById("email");
    const passwordInput = document.getElementById("password");
    const form = document.getElementById("login_form");

    async function loginUser(event) {
        event.preventDefault();
        let email = emailInput.value;
        let password = passwordInput.value;

        if (!email || email.trim() === "") {
            renderMessage('warning', 'Por favor, insira o seu e-mail!', '', 3000);
            return;
        } else if (!password || password.trim() === "") {
            renderMessage('warning', 'Por favor, insira a sua senha!', '', 3000);
            return;
        }

        try {
            renderMessage('info', 'Autenticando...', null, 1000);

            let response = await fetch(urlApi + "/auth/loginadm", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                credentials: 'include',
                body: JSON.stringify({ email: email, password: password })
            });

            if (!response.ok) {
                let errorText = await response.text();
                let errorMessage = 'Falha na autenticação';
                try {
                    let errorJson = JSON.parse(errorText);
                    errorMessage = errorJson.message || errorJson.error || errorText;
                } catch {
                    if (errorText) errorMessage = errorText;
                }
                throw new Error(errorMessage);
            } else {
                renderMessage('success', 'Login realizado com sucesso! Redirecionando...');

                setTimeout(() => {
                    window.location.href = window.location.origin + '/admin/adm.html';
                }, 2000);
            }


        } catch (error) {
            renderMessage('error', error.message || 'Não foi possível efetuar o login.');
        }
    }

    if (form) {
        form.addEventListener("submit", loginUser);
    }

    const js = document.getElementById("js");

    async function registerAdm() {
        try {
            const userRegisterDto = {
                name: 'adm',
                email: 'adm@gmail.com',
                password: 'teste123',
                userType: 'ADMIN'
            };

            const subscribePayload = {
                userRegisterDto: userRegisterDto,
                studentRegisterDto: null,
                teacherRegisterDto: null,
                instituteRegisterDto: null
            };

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

        } catch (error) {
            console.error(error);
            renderMessage('error', error.message || 'Ocorreu um erro no servidor.');
        }
    }

    if (js) {
        js.addEventListener('click', registerAdm);
    }
})