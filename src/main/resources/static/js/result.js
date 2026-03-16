async function loadResult() {
    const response = await fetch("/api/words-trainer/finish", { method: "POST" });
    const result = await response.json();

    const list = document.getElementById("learned");
    const totalCardsElem = document.getElementById("totalCards");
    const totalMistakesElem = document.getElementById("totalMistakes");

    let totalMistakes = 0;

    result.languageCardList.forEach(card => {
        const li = document.createElement("li");

        // Word + translation block
        const wordBlock = document.createElement("div");
        wordBlock.className = "word-block";

        const wordSpan = document.createElement("span");
        wordSpan.className = "learned-word";
        wordSpan.innerText = card.word;

        const translationSpan = document.createElement("span");
        translationSpan.className = "learned-translation";
        translationSpan.innerText = card.translation;

        wordBlock.appendChild(wordSpan);
        wordBlock.appendChild(translationSpan);

        // Mistakes badge
        const mistakesSpan = document.createElement("span");
        mistakesSpan.className = "mistakes";

        const key = `${card.word}-${card.translation}`;
        const mistakes = result.mistakesDuringTraining[key] || 0;

        if (mistakes === 0) {
            mistakesSpan.classList.add("zero");
            mistakesSpan.innerText = "perfect";
        } else {
            mistakesSpan.innerText = `mistakes: ${mistakes}`;
        }

        totalMistakes += mistakes;

        li.appendChild(wordBlock);
        li.appendChild(mistakesSpan);

        list.appendChild(li);
    });

    totalCardsElem.innerText = result.languageCardList.length;
    totalMistakesElem.innerText = totalMistakes;
}

function backToDashboard() {
    window.location.href = "/";
}

loadResult();