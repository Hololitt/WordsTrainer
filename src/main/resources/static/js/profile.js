const profileBtn = document.getElementById('profileBtn');
const sidebar = document.getElementById('profileSidebar');
const overlay = document.getElementById('overlay');
const closeBtn = document.getElementById('closeProfileSidebar');

profileBtn.onclick = () => {
  sidebar.classList.toggle('show');
  overlay.classList.toggle('show');
};
overlay.onclick = closeProfileSidebar;
closeBtn.onclick = closeProfileSidebar;

function closeProfileSidebar() {
  sidebar.classList.remove('show');
  overlay.classList.remove('show');
}

let cards = [];
let editingId = null;

async function loadCards() {
  const res = await fetch('/api/words-trainer/language-cards/by-user', {credentials:'include'});
  cards = await res.json();
  render(cards);
}

function render(list) {
  const tbody = document.getElementById('cardsTable');
  tbody.innerHTML = '';

  list.forEach(c => {
    tbody.insertAdjacentHTML('beforeend', `
      <tr>
        <td>${c.word}</td>
        <td>${c.translation}</td>
        <td>${c.repeatCount}</td>
        <td>${c.mistakesCount}</td>
        <td class="actions">
          <button onclick="editCard(${c.id}, '${c.word}', '${c.translation}')">✏️</button>
          <button onclick="deleteCard(${c.id})">🗑</button>
        </td>
      </tr>
    `);
  });
}

document.getElementById('searchInput').oninput = e => {
  const q = e.target.value.toLowerCase();
  render(cards.filter(c =>
    c.word.toLowerCase().includes(q) ||
    c.translation.toLowerCase().includes(q)
  ));
};

async function deleteCard(id) {
  if (!confirm('delete this card?')) return;

  await fetch(`/api/words-trainer/language-cards/delete/${id}`, {
    method: 'DELETE',
    credentials: 'include'
  });

  loadCards();
}

function editCard(id, word, translation) {
  editingId = id;
  editWord.value = word;
  editTranslation.value = translation;
  editModal.classList.add('show');
}

function closeModal() {
  editModal.classList.remove('show');
}

async function saveEdit() {
  await fetch(`/api/words-trainer/language-cards/update/${editingId}`, {
    method: 'PUT',
    credentials: 'include',
    headers: {'Content-Type':'application/json'},
    body: JSON.stringify({
    id: editingId,
      word: editWord.value,
      translation: editTranslation.value
    })
  });

  closeModal();
  loadCards();
}


async function loadStats() {
  const res = await fetch(
    '/api/words-trainer/language-cards/stats/learned',
    {credentials:'include'}
  );

  const data = await res.json();
  const labels = Object.keys(data).sort();
  const values = labels.map(d => data[d]);

  document.getElementById('learnedTotal').textContent =
    values.reduce((a,b)=>a+b,0);

  const max = Math.max(...values, 0);
  const bestIndex = values.indexOf(max);
  bestDay.textContent = max
    ? `${labels[bestIndex]} (${max})`
    : '—';

  new Chart(document.getElementById('learnedChart'), {
    type: 'line',
    data: {
      labels,
      datasets: [{
        data: values,
        borderColor: '#58a6ff',
        backgroundColor: 'rgba(88,166,255,.15)',
        fill: true,
        tension: .3
      }]
    },
    options: {
      plugins: { legend: { display: false } },
      scales: { y: { ticks: { stepSize: 1 } } }
    }
  });
}

loadCards();
loadStats();
