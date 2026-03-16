document.addEventListener("DOMContentLoaded", () => {

    const data = JSON.parse(sessionStorage.getItem("matchingResult"));

    if (!data) {
        window.location.href = "/";
        return;
    }

    const percent = Math.round(((data.total - data.mistakes) / data.total) * 100);

    document.getElementById("resultStats").innerHTML = `
        <p>Ошибок: <strong>${data.mistakes}</strong></p>
        <p>Процент правильных: <strong>${percent}%</strong></p>
    `;

    const wordsContainer = document.getElementById("resultWords");

    data.cards.forEach(card => {
        const div = document.createElement("div");
        div.style.marginBottom = "6px";
        div.textContent = `${card.word} — ${card.translation}`;
        wordsContainer.appendChild(div);
    });

    sessionStorage.removeItem("matchingResult");
});

function goHome() {
    window.location.href = "/";
}
