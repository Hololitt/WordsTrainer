(() => {

    function showOverlay() {
        const overlay = document.getElementById("overlay");
        if (overlay) overlay.classList.add("show");
    }

    function hideOverlay() {
        const overlay = document.getElementById("overlay");
        if (overlay) overlay.classList.remove("show");
    }


    const API = {

        async getCards(type) {
            const response = await fetch(`/api/words-trainer/cards?type=${type}`);
            if (!response.ok) {
                throw new Error("Failed to fetch cards");
            }
            return response.json();
        },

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






  async function startDynamicTraining(type) {
      try {
          showOverlay();

          const cardsData = await API.getCards(type);
          const cards = cardsData.languageCardList;

          if (!cards || cards.length === 0) {
              alert("No cards found");
              hideOverlay();
              return;
          }

          const writingModeResponse = await fetch("/api/words-trainer/settings/writing-mode");
          const isWritingMode = await writingModeResponse.json();

          const settings = await API.getSettings();
          const trainingVariety = settings.flashCardsTrainingVariety;

          if (trainingVariety === "MATCH_WORDS_WITH_TRANSLATIONS") {

              if (isWritingMode) {
                  const validation = await API.validateCards(cards);
                  if (!validation.isValid) {
                      alert(validation.errorDTO?.error || "Validation failed");
                      hideOverlay();
                      return;
                  }
              }

              sessionStorage.setItem("pendingTrainingCards", JSON.stringify(cards));
              sessionStorage.setItem("isAdditionalMatching", "true");

              window.location.href = "/components/training-matching.html";
              return;
          }

 if (isWritingMode) {
                  const validation = await API.validateCards(cards);
                  if (!validation.isValid) {
                      alert(validation.errorDTO?.error || "Validation failed");
                      hideOverlay();
                      return;
                  }
              }
          window.location.href = "/training";

      } catch (error) {
          console.error(error);
          alert("Something went wrong");
          hideOverlay();
      }
  }


    document.addEventListener("DOMContentLoaded", () => {

        document.querySelectorAll(".card").forEach(card => {

            card.addEventListener("click", () => {

                const staticUrl = card.dataset.staticUrl;
                const trainingType = card.dataset.trainingType;

                if (staticUrl) {
                    window.location.href = staticUrl;
                    return;
                }
                if (trainingType) {
                    startDynamicTraining(trainingType);
                }

            });

        });

    });

})();
