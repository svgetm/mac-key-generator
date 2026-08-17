const form = document.querySelector('#generator-form');
const input = document.querySelector('#mac-input');
const submitButton = document.querySelector('#submit-button');
const message = document.querySelector('#form-message');
const result = document.querySelector('#result');
const keyValue = document.querySelector('#key-value');
const copyButton = document.querySelector('#copy-button');
const count = document.querySelector('#char-count');
const validIndicator = document.querySelector('#valid-indicator');
const currentYear = document.querySelector('#current-year');

currentYear.textContent = new Date().getFullYear();

const rawMac = value => value.replace(/[^a-fA-F0-9]/g, '').slice(0, 12).toUpperCase();
const isValidMac = value => /^[A-F0-9]{12}$/.test(rawMac(value));

function formatMac(value) {
    return rawMac(value).match(/.{1,2}/g)?.join(':') ?? '';
}

function updateInputState() {
    const length = rawMac(input.value).length;
    count.textContent = `${length} / 12`;
    validIndicator.classList.toggle('visible', length === 12);
    input.classList.remove('invalid');
    message.textContent = '';
}

input.addEventListener('input', () => {
    input.value = formatMac(input.value);
    updateInputState();
});

form.addEventListener('submit', async event => {
    event.preventDefault();
    result.hidden = true;
    message.textContent = '';

    if (!isValidMac(input.value)) {
        input.classList.add('invalid');
        message.textContent = 'Введите корректный MAC-адрес из 12 символов.';
        input.focus();
        return;
    }

    submitButton.disabled = true;
    submitButton.classList.add('loading');
    submitButton.querySelector('.button-label').textContent = 'Рассчитываем MAC_KEY...';

    try {
        const response = await fetch(`/api/mac-key?mac=${encodeURIComponent(input.value)}`, {
            headers: { Accept: 'application/json' }
        });
        const body = await response.json();

        if (!response.ok) {
            throw new Error(body.message || 'Не удалось сгенерировать ключ.');
        }

        keyValue.textContent = body.macKey;
        result.hidden = false;
    } catch (error) {
        message.textContent = error instanceof TypeError
            ? 'Сервис недоступен. Проверьте подключение и попробуйте снова.'
            : error.message;
    } finally {
        submitButton.disabled = false;
        submitButton.classList.remove('loading');
        submitButton.querySelector('.button-label').textContent = 'Получить MAC_KEY';
    }
});

copyButton.addEventListener('click', async () => {
    try {
        await navigator.clipboard.writeText(keyValue.textContent);
        copyButton.querySelector('span').textContent = 'Скопировано';
        setTimeout(() => copyButton.querySelector('span').textContent = 'Копировать', 1600);
    } catch {
        message.textContent = 'Не удалось скопировать ключ автоматически.';
    }
});
