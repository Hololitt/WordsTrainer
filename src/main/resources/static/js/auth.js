console.log('проверка JS');
const api = '/api/auth';


async function register() {
    const res = await fetch(`${api}/register`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({
            name: document.getElementById('reg-name').value,
            email: document.getElementById('reg-email').value,
            password: document.getElementById('reg-password').value
        })
    });

    showMessage(res.status === 201 ? 'Регистрация успешна' : 'Ошибка регистрации');

    if(res.status === 201){
    window.location.href= "/login";
    }
}

function showMessage(text) {
    document.getElementById('message').innerText = text;
}

 async function login() {
console.log('метод логина работает');
    const res = await fetch(`/api/auth/login`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        credentials: 'include',
        body: JSON.stringify({
            username: document.getElementById('login-username').value,
            password: document.getElementById('login-password').value
        })
    });

    if (res.ok) {
    console.log('попытка редиректа');
        window.location.href = '/profile';
    } else {
    console.log('неверные данные в else');
        showMessage('Неверные данные');
    }
}


async function logout() {
    await fetch('/api/auth/logout', {
        method: 'POST',
        credentials: 'include'
    });

    window.location.href = '/login';
}
