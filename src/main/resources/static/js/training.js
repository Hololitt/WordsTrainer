let currentContext = null;

async function loadTrainingState() {
    const response = await fetch("/api/words-trainer/training-state", { method: "POST" });
    const data = await response.json();

    if (data.progress === 100) {
        finishTraining();
        return;
    }

    currentContext = data.context;

    document.getElementById("question").innerText = currentContext.randomValue;
    document.getElementById("progress").innerText = `progress: ${data.progress}%`;

    document.getElementById("answer").focus();
}


async function checkAnswer() {
    const answerInput = document.getElementById("answer");
    const answer = answerInput.value.trim();

    if (!answer) return;

    const response = await fetch("/api/words-trainer/check-answer", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            answerExists: true,
            answer: answer
        })
    });

    const result = await response.json();
    handleAnswerResult(result);

    answerInput.value = "";
}


function handleAnswerResult(result) {

    const feedback = document.getElementById("feedback");

    if (!result.answerExists) {
        feedback.innerText = `Correct answer was: ${result.correctAnswer}`;
    } else {
        feedback.innerText = result.isCorrect
            ? "✅ Correct!"
            : `❌ Incorrect. Correct answer was: ${result.correctAnswer}`;
    }

    if (result.repeatFlashCardsTraining) {
        startFlashCardRepeat(result.correctAnswer);
        return;
    }

    loadTrainingState();
}




async function startFlashCardRepeat(correctAnswer) {
    try {
        const response = await fetch("/api/words-trainer/flash-card-list", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                word: currentContext.word,
                translation: correctAnswer
            })
        });

        const data = await response.json();

        if (!data.isValid || !data.languageCardDTOList) {
            loadTrainingState();
            return;
        }

        window.location.href = "/components/training-matching.html";

    } catch (e) {
        console.error("Ошибка запуска flash cards", e);
        loadTrainingState();
    }
}





async function finishTraining() {
    window.location.href = "/result";
}



async function dontKnow() {
    const response = await fetch("/api/words-trainer/check-answer", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            answerExists: false
        })
    });

    const result = await response.json();
    handleAnswerResult(result);
}



function showCancelConfirm() {
    document.getElementById("cancelModal").classList.add("show");
}

function closeCancelModal() {
    document.getElementById("cancelModal").classList.remove("show");
}

async function confirmCancel() {
    try {
        await fetch("/api/words-trainer/cancel", { method: "POST" });
    } catch (e) {
        console.error("Ошибка отмены тренировки", e);
    }
    window.location.href = "/";
}

loadTrainingState();

document.addEventListener("DOMContentLoaded", () => {
    const input = document.getElementById("answer");
    input.focus();

    input.addEventListener("keydown", function (e) {
        if (e.key === "Enter") {
            checkAnswer();
        }
    });
});
