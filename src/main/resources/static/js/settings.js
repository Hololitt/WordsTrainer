
const API = '/api/WordsTrainer/settings';

const form = document.getElementById('settingsForm');
const messageEl = document.getElementById('message');

if (form) {
    form.addEventListener('submit', saveSettings);
    loadSettings();
}

async function saveSettings(e) {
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
            document.getElementById('correctAnswersDecrementIfMistakeEnabled').checked
    };

    try {
        const res = await fetch(`${API}/setSettings`, {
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
            const errorDetails = await res.text();

            console.error('Bad request:', {
                status: res.status,
                response: errorDetails,
                payload: payload
            });

            showMessage('Wrong request');
        } else if (res.status === 403) {
            showMessage('No rights');
        } else {
            console.error('Settings saving failed:', res.status);
            showMessage('Problem with saving');
        }

    } catch (error) {
        console.error('Connection error:', error);
        showMessage('Problem with connection with server');
    }
}

async function loadSettings() {
    try {
        const res = await fetch(`${API}/getSettings`, {
            credentials: 'include'
        });

        if (!res.ok) {
            console.error('Failed to load settings:', res.status);
            return;
        }

        const s = await res.json();

        // Number fields
        setValue(
            'countLanguageCardsToRepeat',
            s.countLanguageCardsToRepeat
        );

        setValue(
            'correctAnswersCountToFinish',
            s.correctAnswersCountToFinish
        );

        // Select fields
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

        // Checkbox fields
        setCheckbox(
            'languageCardsWritingEnabled',
            s.languageCardsWritingEnabled
        );

        setCheckbox(
            'correctAnswersDecrementIfMistakeEnabled',
            s.correctAnswersDecrementIfMistakeEnabled
        );

    } catch (error) {
        console.error('Failed to load settings:', error);
    }
}

function setValue(id, value, formatter) {
    const field = document.getElementById(id);
    const hint = document.getElementById(`hint-${id}`);

    if (!field) return;

    field.value = value ?? '';

    if (hint) {
        const displayValue = formatter
            ? formatter(value)
            : value;

        hint.innerText = `Current value: ${displayValue ?? value}`;
    }
}

function setCheckbox(id, value) {
    const checkbox = document.getElementById(id);
    const hint = document.getElementById(`hint-${id}`);

    if (!checkbox) return;

    checkbox.checked = Boolean(value);

    if (hint) {
        hint.innerText =
            `Current value: ${checkbox.checked ? 'Enabled' : 'Disabled'}`;
    }
}

function formatFlashTraining(v) {
    return {
        MIX: 'Mix training',
        CHOOSE_ANSWER: 'Choosing right answer',
        MATCH_WORDS_WITH_TRANSLATIONS: 'Matching words with translations',
        NO_TRAINING: 'Without additional training'
    }[v] ?? v;
}

function formatTranslationVariety(v) {
    return {
        WORD_TO_TRANSLATION: 'word → translation',
        TRANSLATION_TO_WORD: 'translation → word',
        MIX: 'both types'
    }[v] ?? v;
}

function showMessage(text) {
    if (messageEl) {
        messageEl.innerText = text;
    }
}
