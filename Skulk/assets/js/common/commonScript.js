import { renderMessage } from "./messageBoxScript.js";

//! Default API URL
export const urlApi = "http://127.0.0.1:8080/api/v1";

// ==========================================
// PUBLIC PAGES FUNCTIONS (Login / Subscribe)
// ==========================================

/**
 * Checks for login on public pages and redirects standard users.
 * If the user is an ADMIN, it bypasses the standard flow so that the admin check handles the destination.
 */
export async function checkLoginToken() {
    try {
        const response = await fetch(urlApi + "/users/me", {
            method: "GET",
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: "include"
        });

        if (response.ok) {
            window.location.href = window.location.origin + "/pages/dashboard.html";
        }
    } catch (error) {
        console.log("Usuário não autenticado");
    }
}

/**
 * Checks for login on public pages restricted to admin access.
 */
export async function checkAdminLoginToken() {
    try {
        const response = await fetch(urlApi + "/users/me", {
            method: "GET",
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: "include"
        });

        if (response.ok) {
            const user = await response.json();

            if (user.userType === 'ADMIN') {
                window.location.href = window.location.origin + "/admin/adm.html";
                return;
            }
            window.location.href = window.location.origin + "/pages/dashboard.html";
        }
    } catch (error) {
        console.log("Usuário não autenticado");
    }
}

// ==========================================
// FUNCTIONS FOR PRIVATE PAGES (Route Protection)
// ==========================================

/**
 * Protects general private routes (STUDENT, TEACHER, INSTITUTE, ADMIN).
 */
export async function protectRoute() {
    try {
        const response = await fetch(urlApi + "/users/me", {
            method: "GET",
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: "include"
        });

        if (!response.ok) {
            window.location.href = window.location.origin + "/pages/auth/login.html";
        }
    } catch (error) {
        console.error(error);
        window.location.href = window.location.origin + "/pages/auth/login.html";
    }
}

/**
 * Protects routes strictly restricted to administrators.
 */
export async function protectAdminRoute() {
    try {
        const response = await fetch(urlApi + "/users/me", {
            method: "GET",
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: "include"
        });

        if (!response.ok) {
            window.location.href = window.location.origin + "/admin/login/admLogin.html";
            return;
        }

        const user = await response.json();

        if (user.userType !== 'ADMIN') {
            window.location.href = window.location.origin + "/pages/dashboard.html";
        }
    } catch (error) {
        console.error(error);
        window.location.href = window.location.origin + "/admin/login/admLogin.html";
    }
}

// ==========================================
//                COMPONENTS
// ==========================================

export async function loadMenu() {
    try {
        const response = await fetch("/pages/common/menu.html");

        if (!response.ok) {
            renderMessage('error', "Erro ao carregar menu.");
            throw new Error(`Erro ao carregar o menu: ${response.status}`);
        }

        const htmlText = await response.text();

        const parser = new DOMParser();
        const doc = parser.parseFromString(htmlText, "text/html");

        const menuElement = doc.querySelector("menu#menu");
        const nav = document.querySelector("nav");

        if (menuElement && nav) {
            nav.innerHTML = "";
            nav.appendChild(menuElement);

            const menuScript = menuElement.querySelector("script");
            if (menuScript) {
                const newScript = document.createElement("script");
                newScript.src = menuScript.src;
                document.body.appendChild(newScript);
            }
        } else {
            renderMessage('error', "Erro ao carregar menu.");
            console.error("Tag <nav> de destino ou <menu> não foram encontrados.");
        }

    } catch (error) {
        renderMessage('error', "Erro ao carregar menu.");
        console.error("Falha ao carregar o componente de menu:", error);
    }
}