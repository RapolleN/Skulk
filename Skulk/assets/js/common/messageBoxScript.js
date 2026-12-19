class Notification extends HTMLElement {
    constructor() {
        super();
        this.style.display = 'flex';
        this.style.width = '32em';
        this.style.maxWidth = '100%';
        this.style.height = 'auto';
        this.style.justifyContent = 'center';
        this.style.alignItems = 'center';
        this.style.flexDirection = 'column';
        this.style.padding = '0.5em';
        this.style.position = 'fixed';
        this.style.top = '0';
        this.style.left = '0';
        this.style.zIndex = '1000';
        this.style.maxHeight = '90vh';

        this.activeMessages = [];
        this.maxNotifications = 3;
    }

    addNotification(messageBox) {
        if (this.activeMessages.length >= this.maxNotifications) {
            const oldestMessage = this.activeMessages[0];
            this.removeNotification(oldestMessage);
        }

        this.activeMessages.push(messageBox);
        messageBox.classList.add('animation');
        this.appendChild(messageBox);
    }

    removeNotification(messageBox) {
        if (!this.activeMessages.includes(messageBox)) return;

        this.activeMessages = this.activeMessages.filter(msg => msg !== messageBox);

        messageBox.clearTimer();

        messageBox.classList.add('exit');
        messageBox.addEventListener('animationend', () => {
            messageBox.remove();
        }, { once: true });
    }
}

class Message extends HTMLElement {
    constructor() {
        super();
        this.style.display = 'flex';
        this.style.backgroundColor = 'var(--overshadowed-blue)';
        this.style.width = '30rem';
        this.style.maxWidth = '90%';
        this.style.minHeight = '7rem';
        this.style.height = '7rem';
        this.style.borderRadius = '22px';
        this.style.justifyContent = 'space-evenly';
        this.style.alignItems = 'center';
        this.style.flexDirection = 'row';
        this.style.position = 'relative';
        this.style.right = '0';
        this.style.marginBottom = '10px';

        this.timer = null;
        this.displayTime = 5000;

        this.addEventListener('click', (e) => {
            if (e.target.classList.contains('messageButton')) {
                const parentNotification = this.closest('notification-box');
                if (parentNotification) {
                    parentNotification.removeNotification(this);
                }
            }
        });

        this.addEventListener("waiting", () => {
            const parentNotification = this.closest('notification-box');
            if (parentNotification) {
                parentNotification.removeNotification(this);
            }
        });
    }

    startTimer(time) {
        this.clearTimer();

        if (time && !isNaN(time) && Number(time) > 0) {
            this.displayTime = Number(time);
        } else {
            this.displayTime = 5000;
        }

        this.timer = setTimeout(() => {
            this.dispatchEvent(new Event('waiting'));
        }, this.displayTime);
    }

    clearTimer() {
        if (this.timer) {
            clearTimeout(this.timer);
            this.timer = null;
        }
    }

    render(...tags) {
        this.innerHTML = tags.map(tag => tag.render()).join('');
    }
}

customElements.define('message-box', Message);
customElements.define('notification-box', Notification);

export class Tag {
    constructor(tagName, content = '', classes = '') {
        this.tagName = tagName;
        this.content = content;
        this.classes = classes;
    }

    render() {
        let contentHtml = '';

        if (Array.isArray(this.content)) {
            contentHtml = this.content.map(item => {
                return item instanceof Tag ? item.render() : item;
            }).join('');
        } else {
            contentHtml = this.content instanceof Tag ? this.content.render() : this.content;
        }

        const classAttr = this.classes ? ` class="${this.classes}"` : '';
        return `<${this.tagName}${classAttr}>${contentHtml}</${this.tagName}>`;
    }
}

export class Div extends Tag { constructor(content, classes) { super('div', content, classes); } }
export class Img extends Tag {
    constructor(src, classes) { super('img', src, classes); }
    render() {
        const classAttr = this.classes ? ` class="${this.classes}"` : '';
        return `<img src="${this.content}"${classAttr} />`;
    }
}
export class Button extends Tag { constructor(content, classes) { super('button', content, classes); } }
export class H1 extends Tag { constructor(content, classes) { super('h1', content, classes); } }
export class P extends Tag { constructor(content, classes) { super('p', content, classes); } }

function createMessageLayout(messageBox, iconSrc, title, pContent, titleClass, time) {
    messageBox.render(
        new Img(iconSrc, 'messageImg'),
        new Div([
            new H1(title, 'messageTitle ' + titleClass),
            new P(pContent, 'messageText')
        ], 'messageDiv'),
        new Button('&times;', 'messageButton')
    );

    messageBox.startTimer(time);
    return messageBox;
}

let lastRenderTime = 0;
const SPAM_COOLDOWN_MS = 1000;

/** 
 * Displays a custom message box inside the notification container. 
 *  
 * @param {'success'|'error'|'info'|'warning'|'internalError'} type - Message type. 
 * @param {string} pContent - Text content of the message. 
 * @param {string} [hContent] - Title of the message (optional). 
 * @param {number} [time=5000] - Time in milliseconds for auto-closing. 
 * @param {boolean} [isUserAction=false] - Define se a chamada foi disparada por uma ação do usuário (aplica cooldown).
 */
export function renderMessage(type, pContent, hContent, time = 5000, isUserAction = false) {
    const now = Date.now();

    if (isUserAction) {
        if (now - lastRenderTime < SPAM_COOLDOWN_MS) {
            return;
        }
        lastRenderTime = now;
    }

    const messageBox = new Message();

    const config = {
        success: { icon: '/assets/images/common/messageBox/success.svg', title: 'Sucesso!', class: 'success' },
        error: { icon: '/assets/images/common/messageBox/error.svg', title: 'Erro!', class: 'error' },
        info: { icon: '/assets/images/common/messageBox/info.svg', title: 'Ajuda', class: 'info' },
        warning: { icon: '/assets/images/common/messageBox/warning.svg', title: 'Aviso!', class: 'warning' },
        internalError: { icon: '/assets/images/common/messageBox/internal_error.svg', title: 'Erro Interno!', class: 'internal-error' }
    };

    const currentConfig = config[type] || config.internalError;
    const finalTitle = (hContent && hContent.trim()) ? hContent : currentConfig.title;

    createMessageLayout(
        messageBox,
        currentConfig.icon,
        finalTitle,
        pContent,
        currentConfig.class,
        time
    );

    const targetNotification = document.getElementById("notification-box") || document.querySelector("notification-box");

    if (targetNotification) {
        targetNotification.addNotification(messageBox);
    } else {
        console.error("Elemento <notification-box> ou #notification-box não foi encontrado na página.");
    }
}