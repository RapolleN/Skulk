const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

// Mesmo valor do @media (max-width: 900px) no CSS
const MOBILE_BREAKPOINT = 900;

function initMenu() {
    const span1 = document.getElementById("span_1");
    const span2 = document.getElementById("span_2");
    const span3 = document.getElementById("span_3");
    const button = document.getElementById("button");
    const menu = document.getElementById("menu_bar");
    const iconMobile = document.getElementById("mobile_icon_img");
    const button1 = document.getElementById("nav_button_1");
    const button2 = document.getElementById("nav_button_2");

    if (!button || !menu) return;

    let menuOpen = false;
    let animationInProgress = false;

    function setMenuState(open) {
        menuOpen = open;

        menu.classList.toggle("menu_open", open);
        menu.classList.toggle("menu_close", !open);
        menu.style.top = open ? "0" : "-200vh";

        span1.classList.toggle("span1_open", open);
        span1.classList.toggle("span1_close", !open);

        span2.classList.toggle("span2_open", open);
        span2.classList.toggle("span2_close", !open);

        span3.classList.toggle("span3_open", open);
        span3.classList.toggle("span3_close", !open);

        if (open) {
            iconMobile.style.visibility = "hidden";
        }
    }

    // Ao ampliar a janela até o layout desktop, limpa o estado do menu mobile.
    // Sem isso, o "top: -200vh" inline ficava preso e a barra sumia no desktop.
    function resetMenu() {
        menuOpen = false;
        animationInProgress = false;

        menu.classList.remove("menu_open", "menu_close");
        menu.style.top = "";

        [span1, span2, span3].forEach((span, i) => {
            span.classList.remove(`span${i + 1}_open`, `span${i + 1}_close`);
        });

        iconMobile.style.visibility = "";
    }

    async function toggleMenu() {
        if (animationInProgress) return;
        animationInProgress = true;

        if (!menuOpen) {
            setMenuState(true);
        } else {
            setMenuState(false);
            await wait(150);
            iconMobile.style.visibility = "visible";
        }

        await wait(300);
        animationInProgress = false;
    }

    async function closeMenuOnMobile() {
        if (window.innerWidth <= MOBILE_BREAKPOINT && menuOpen) {
            setMenuState(false);
            await wait(150);
            iconMobile.style.visibility = "visible";
        }
    }

    button.addEventListener("click", toggleMenu);

    if (button1) button1.addEventListener("click", closeMenuOnMobile);
    if (button2) button2.addEventListener("click", closeMenuOnMobile);

    window
        .matchMedia(`(min-width: ${MOBILE_BREAKPOINT + 1}px)`)
        .addEventListener("change", (event) => {
            if (event.matches) resetMenu();
        });
}

function imageController() {
    const image = document.getElementById("introImg");
    if (!image) return;

    const updateImage = () => {
        if (window.innerWidth <= 480) {
            image.src = "../assets/images/ladingPage/demo-mobi.png";
        } else {
            image.src = "../assets/images/ladingPage/demo-desk.png";
        }
    };

    updateImage();
    window.addEventListener("resize", updateImage);
}

document.addEventListener("DOMContentLoaded", () => {
    initMenu();
    imageController();
});