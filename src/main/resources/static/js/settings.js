document.getElementById('settingsForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const body = {
        countLanguageCardsToRepeat: Number(document.getElementById('countLanguageCardsToRepeat').value),
        correctAnswersCountToFinish: Number(document.getElementById('correctAnswersCountToFinish').value),
        flashCardsTrainingVariety: document.getElementById('flashCardsTrainingVariety').value,
        languageCardsWritingEnabled: document.getElementById('languageCardsWritingEnabled').checked,
        translationRequestVariety: document.getElementById('translationRequestVariety').value,
        correctAnswersDecrementIfMistakeEnabled:
            document.getElementById('correctAnswersDecrementIfMistakeEnabled').checked
    };

    const res = await fetch('/api/WordsTrainer/settings/setSettings', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        credentials: 'include',
        body: JSON.stringify(body)
    });

    document.getElementById('message').innerText =
        res.ok ? 'Настройки сохранены' : 'Ошибка сохранения';
});

async function loadSettings() {
    const res = await fetch('/api/WordsTrainer/settings/getSettings', {
        credentials: 'include'
    });

    if (!res.ok) return;

    const s = await res.json();

    // number
    setValue(
        'countLanguageCardsToRepeat',
        s.countLanguageCardsToRepeat
    );

    setValue(
        'correctAnswersCountToFinish',
        s.correctAnswersCountToFinish
    );

    // select
    setValue(
        'flashCardsTrainingVariety',
        s.flashCardsTrainingVariety,
        formatFlashTraining
    );

    setValue(
        'translationRequestVariety',
        s.translationRequestVariety,
        formatTranslationVariety
    );

    // checkbox
    setCheckbox(
        'languageCardsWritingEnabled',
        s.languageCardsWritingEnabled
    );

    setCheckbox(
        'correctAnswersDecrementIfMistakeEnabled',
        s.correctAnswersDecrementIfMistakeEnabled
    );
}

function setValue(id, value, formatter) {
    const field = document.getElementById(id);
    const hint = document.getElementById(`hint-${id}`);

    if (!field) return;

    field.value = value;

    if (hint) {
        hint.innerText =
            `Current value: ${formatter ? formatter(value) : value}`;
    }
}


function setCheckbox(id, value) {
    const checkbox = document.getElementById(id);
    const hint = document.getElementById(`hint-${id}`);

    if (!checkbox) return;

    checkbox.checked = value;

    if (hint) {
        hint.innerText =
            `Current value: ${value ? 'Enabled' : 'Disabled'}`;
    }
}


/* Человеческие названия enum’ов */
function formatFlashTraining(v) {
    return {
        MIX: 'Mix training',
        CHOOSE_ANSWER: 'Choosing right answer',
        MATCH_WORDS_WITH_TRANSLATIONS: 'Matching words with translations',
        NO_TRAINING: 'Without additional training'
    }[v];
}

function formatTranslationVariety(v) {
    return {
        WORD: 'word → translation',
        TRANSLATION: 'translation → word',
        MIX: 'both types'
    }[v];
}

loadSettings();
const api = '/api/WordsTrainer/settings';

const form = document.getElementById('settingsForm');
const messageEl = document.getElementById('message');

form.addEventListener('submit', async (e) => {
    e.preventDefault();

    const payload = {
        countLanguageCardsToRepeat: Number(
            document.getElementById('countLanguageCardsToRepeat').value
        ),
        correctAnswersCountToFinish: Number(
            document.getElementById('correctAnswersCountToFinish').value
        ),
        flashCardsTrainingVariety:
            document.getElementById('flashCardsTrainingVariety').value,
        languageCardsWritingEnabled:
            document.getElementById('languageCardsWritingEnabled').checked,
        translationRequestVariety:
            document.getElementById('translationRequestVariety').value,
        correctAnswersDecrementIfMistakeEnabled:
            document.getElementById('correctAnswersDecrementIfMistakeEnabled').value
    };

    try {
        const res = await fetch(`${api}/setSettings`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify(payload)
        });

        if (res.ok) {
            showMessage('Settings are updated');
        } else if (res.status === 400) {
            showMessage('Wrong request');
        } else if (res.status === 403) {
            showMessage('No roots');
        } else {
            showMessage('Problem with saving');
        }
    } catch (e) {
        showMessage('Problem with connection with server');
    }
});

function showMessage(text) {
    messageEl.innerText = text;
}



    fetch('/templates/topbar.html')
      .then(response => response.text())
      .then(html => {
        document.getElementById('topbar-container').innerHTML = html;
        const profileBtn = document.getElementById('profileBtn');
        const sidebar = document.getElementById('profileSidebar');
        const overlay = document.getElementById('overlay');
        const closeBtn = document.getElementById('closeProfileSidebar');

        profileBtn.addEventListener('click', () => {
          sidebar.classList.add('show');
          overlay.classList.add('show');
        });

        closeBtn.addEventListener('click', () => {
          sidebar.classList.remove('show');
          overlay.classList.remove('show');
        });

        overlay.addEventListener('click', () => {
          sidebar.classList.remove('show');
          overlay.classList.remove('show');
        });
      });
