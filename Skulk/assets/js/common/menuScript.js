import { urlApi } from '../common/commonScript.js';

export function initMenu() {
    const nav = document.getElementById('menu');
    let retractBtn = document.getElementById('retractMenuBtn');
    let retractBtnImg = retractBtn ? retractBtn.querySelector('img') : null;

    if (!retractBtn) {
        if (retractBtnImg) retractBtn = retractBtnImg.closest('button');
    }

    if (!retractBtn) {
        const buttons = Array.from(document.querySelectorAll('button.navbar_link'));
        retractBtn = buttons.find(b => b.textContent && b.textContent.toLowerCase().includes('retra')) || null;
    }

    if (!nav || !retractBtn) return;

    retractBtn.replaceWith(retractBtn.cloneNode(true));
    const newRetractBtn = document.getElementById('retractMenuBtn') || retractBtn;

    newRetractBtn.addEventListener('click', function (e) {
        e.preventDefault();
        e.stopPropagation();

        const imgElement = newRetractBtn.querySelector('img');
        const isCollapsed = nav.classList.contains('collapsed');
        const isMobile = window.matchMedia('(max-width: 768px)').matches;

        if (isCollapsed) {
            nav.style.animation = '';
            nav.classList.remove('collapsed');
            nav.classList.add('opened');

            if (isMobile) {
                nav.style.animation = 'slideIn 0.3s ease forwards';
            }

            if (imgElement) {
                imgElement.alt = 'Retrair menu';
                imgElement.src = '/assets/images/common/menu/retract_menu_close.svg';
            }
        } else {
            if (isMobile) {
                nav.style.animation = 'slideOut 0.3s ease forwards';
                const onAnimationEnd = function () {
                    nav.classList.remove('opened');
                    nav.classList.add('collapsed');
                    nav.style.animation = '';
                    nav.removeEventListener('animationend', onAnimationEnd);
                };
                nav.addEventListener('animationend', onAnimationEnd);
            } else {
                nav.classList.remove('opened');
                nav.classList.add('collapsed');
                nav.style.animation = '';
            }

            if (imgElement) {
                imgElement.alt = 'Expandir menu';
                imgElement.src = '/assets/images/common/menu/retract_menu_open.svg';
            }
        }
    });

    // Logout
    const exitButton = document.getElementById('exit_button');

    if (exitButton) {
        exitButton.addEventListener('click', async function (e) {
            e.preventDefault();
            try {
                const response = await fetch(`${urlApi}/auth/logout`, {
                    method: 'POST',
                    credentials: 'include'
                });

                if (response.ok) {
                    window.location.href = '/pages/auth/login.html';
                } else {
                    console.error("Falha ao realizar saida no servidor.");
                }
            } catch (error) {
                console.error("Erro na requisição de saida:", error);
                window.location.href = "/pages/auth/login.html";
            }
        })
    }
}