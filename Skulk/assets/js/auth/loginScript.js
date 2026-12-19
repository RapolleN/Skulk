import { urlApi, checkLoginToken } from "../common/commonScript.js";
import { renderMessage } from "../common/messageBoxScript.js";

window.addEventListener("DOMContentLoaded", async function () {
    await checkLoginToken();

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

            let response = await fetch(urlApi + "/auth/login", {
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
                    window.location.href = window.location.origin+'/pages/dashboard.html';
                }, 2000);
            }


        } catch (error) {
            renderMessage('error', error.message || 'Não foi possível efetuar o login.');
        }
    }

    if (form) {
        form.addEventListener("submit", loginUser);
    }
});