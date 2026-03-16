class MatchingTrainer {

    constructor(options = {}) {
        this.isAdditionalTraining = options.isAdditionalTraining || false;
        this.externalCards = options.cards || null;

        this.cards = [];
        this.total = 0;
        this.matched = 0;
        this.mistakes = 0;

        this.batchSize = 5;
        this.currentBatchIndex = 0;
        this.batches = [];

        this.selectedWord = null;
        this.selectedTranslation = null;

        this.wordsColumn = document.getElementById("wordsColumn");
        this.translationsColumn = document.getElementById("translationsColumn");
        this.progressFill = document.getElementById("progressFill");
        this.progressText = document.getElementById("progressText");
    }

    async init() {
        if (this.isAdditionalTraining && this.externalCards) {
            this.cards = this.externalCards;
        } else {
            await this.loadCards();
        }

        if (!this.cards || this.cards.length === 0) {
            window.location.href = "/";
            return;
        }

        this.total = this.cards.length;
        this.createBatches();
        this.renderBatch();
        this.bindCancel();
    }

    async loadCards() {
        const response = await fetch("/api/words-trainer/cards?type=random");
        const data = await response.json();
        this.cards = data.languageCardList || [];
    }

    createBatches() {
        for (let i = 0; i < this.cards.length; i += this.batchSize) {
            this.batches.push(
                this.cards.slice(i, i + this.batchSize)
            );
        }
    }

    renderBatch() {
        this.resetSelection();

        const batch = this.batches[this.currentBatchIndex];

        this.words = [...batch].sort(() => Math.random() - 0.5);
        this.translations = [...batch].sort(() => Math.random() - 0.5);

        this.wordsColumn.innerHTML = "";
        this.translationsColumn.innerHTML = "";

        this.words.forEach(card => {
            const div = document.createElement("div");
            div.className = "match-item";
            div.textContent = card.word;
            div.dataset.id = card.id;
            div.addEventListener("click", () => this.selectWord(div, card));
            this.wordsColumn.appendChild(div);
        });

        this.translations.forEach(card => {
            const div = document.createElement("div");
            div.className = "match-item";
            div.textContent = card.translation;
            div.dataset.id = card.id;
            div.addEventListener("click", () => this.selectTranslation(div, card));
            this.translationsColumn.appendChild(div);
        });
    }

    selectWord(element, card) {
        if (this.selectedWord) {
            this.selectedWord.element.classList.remove("selected");
        }
        this.selectedWord = { element, card };
        element.classList.add("selected");
        this.tryMatch();
    }

    selectTranslation(element, card) {
        if (this.selectedTranslation) {
            this.selectedTranslation.element.classList.remove("selected");
        }
        this.selectedTranslation = { element, card };
        element.classList.add("selected");
        this.tryMatch();
    }

    tryMatch() {
        if (!this.selectedWord || !this.selectedTranslation) return;

        if (this.selectedWord.card.id === this.selectedTranslation.card.id) {
            this.correctMatch();
        } else {
            this.incorrectMatch();
        }
    }

    correctMatch() {
        const wordEl = this.selectedWord.element;
        const transEl = this.selectedTranslation.element;

        wordEl.classList.remove("selected");
        transEl.classList.remove("selected");

        wordEl.classList.add("correct");
        transEl.classList.add("correct");

        setTimeout(() => {
            wordEl.remove();
            transEl.remove();

            this.matched++;
            this.updateProgress();
            this.resetSelection();

            if (this.wordsColumn.children.length === 0) {
                this.nextBatch();
            }

        }, 600);
    }

    incorrectMatch() {
        const wordEl = this.selectedWord.element;
        const transEl = this.selectedTranslation.element;

        wordEl.classList.remove("selected");
        transEl.classList.remove("selected");

        wordEl.classList.add("incorrect");
        transEl.classList.add("incorrect");

        this.mistakes++;

        setTimeout(() => {
            wordEl.classList.remove("incorrect");
            transEl.classList.remove("incorrect");
            this.resetSelection();
        }, 600);
    }

    nextBatch() {
        this.currentBatchIndex++;

        if (this.currentBatchIndex >= this.batches.length) {
            this.finish();
        } else {
            this.renderBatch();
        }
    }

    resetSelection() {
        this.selectedWord = null;
        this.selectedTranslation = null;
    }

    updateProgress() {
        const percent = Math.round((this.matched / this.total) * 100);
        this.progressFill.style.width = percent + "%";
        this.progressText.textContent = percent + "%";
    }

    finish() {
        if (this.isAdditionalTraining) {
            window.location.href = "/training";
        } else {
            sessionStorage.setItem("matchingResult", JSON.stringify({
                cards: this.cards,
                mistakes: this.mistakes,
                total: this.total
            }));
            window.location.href = "/components/training-result.html";
        }
    }

    bindCancel() {
        document.getElementById("cancelBtn")
            .addEventListener("click", () => {
                window.location.href = "/";
            });
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const pendingCards = sessionStorage.getItem("pendingTrainingCards");
    const isAdditional = sessionStorage.getItem("isAdditionalMatching") === "true";

    const options = {
        isAdditionalTraining: isAdditional
    };

    if (pendingCards) {
        options.cards = JSON.parse(pendingCards);
        sessionStorage.removeItem("pendingTrainingCards");
        sessionStorage.removeItem("isAdditionalMatching");
    }

    const trainer = new MatchingTrainer(options);
    trainer.init();
});
