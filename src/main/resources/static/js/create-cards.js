
  const API = {

        async validateCards(cards) {
            const response = await fetch("/api/words-trainer/cards/validate", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(cards)
            });

            if (!response.ok) {
                throw new Error("Validation request failed");
            }

            return response.json();
        },

        async getSettings() {
            const response = await fetch("/api/WordsTrainer/settings/getSettings");
            if (!response.ok) {
                throw new Error("Failed to fetch settings");
            }
            return response.json();
        }
    };


let cards = [];

function addCard() {
    const wordInput = document.getElementById("word");
    const translationInput = document.getElementById("translation");

    const word = wordInput.value.trim();
    const translation = translationInput.value.trim();

    if (!word || !translation) {
        alert("Заполните слово и перевод");
        return;
    }

    cards.push({ word, translation });
    wordInput.value = "";
    translationInput.value = "";

    renderCards();
}

function renderCards() {
    const list = document.getElementById("cardsList");
    list.innerHTML = "";

    cards.forEach((card, index) => {
        const li = document.createElement("li");

        li.innerHTML = `
            <input value="${card.word}" onchange="editWord(${index}, this.value)">
            -
            <input value="${card.translation}" onchange="editTranslation(${index}, this.value)">
         <button class="danger" onclick="removeCard(${index})">remove</button>
        `;

        list.appendChild(li);
    });
}

function editWord(index, value) {
    cards[index].word = value;
}

function editTranslation(index, value) {
    cards[index].translation = value;
}

function removeCard(index) {
    cards.splice(index, 1);
    renderCards();
}

async function validateAndStart() {

                  const validation = await API.validateCards(cards);

    if (!validation.isValid) {
        alert(validation.error?.message || "Ошибка валидации");
        return;
    }

   const writingModeResponse = await fetch("/api/words-trainer/settings/writing-mode");

          const isWritingMode = await writingModeResponse.json();

          const settings = await API.getSettings();
          const trainingVariety = settings.flashCardsTrainingVariety;

          if (trainingVariety === "MATCH_WORDS_WITH_TRANSLATIONS") {

              sessionStorage.setItem("pendingTrainingCards", JSON.stringify(cards));
              sessionStorage.setItem("isAdditionalMatching", "true");

              window.location.href = "/components/training-matching.html";
              return;
          }

          window.location.href = "/training";

      }


 function backToDashboard() {
    window.location.href = "/";
}