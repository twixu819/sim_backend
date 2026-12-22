const API_BASE = "/api/v1";

let allCards = [];
let selectedIds = new Set();

const tableBody = document.getElementById("cardsTableBody");
const searchInput = document.getElementById("searchInput");
const counter = document.getElementById("counter");
const phoneCheckClearBtn = document.getElementById("phoneCheckClearBtn");
const bulkCheckClearBtn = document.getElementById("bulkCheckClearBtn");
const excelInput = document.getElementById("excelFile");
const refreshBtn = document.getElementById("refreshBtn");
const importResult = document.getElementById("importResult");
const selectAllCheckbox = document.getElementById("selectAllCheckbox");
const deleteSelectedBtn = document.getElementById("deleteSelectedBtn");

const phoneCheckInput = document.getElementById("phoneCheckInput");
const phoneCheckBtn = document.getElementById("phoneCheckBtn");
const phoneCheckResult = document.getElementById("phoneCheckResult");

const bulkCheckFile = document.getElementById("bulkCheckFile");
const bulkCheckBtn = document.getElementById("bulkCheckBtn");
const bulkCheckResult = document.getElementById("bulkCheckResult");

const cardForm = document.getElementById("cardForm");
const formTitle = document.getElementById("formTitle");
const editCardId = document.getElementById("editCardId");
const cardNumberInput = document.getElementById("cardNumberInput");
const phoneNumberInput = document.getElementById("phoneNumberInput");
const ipAddressInput = document.getElementById("ipAddressInput");
const apnNameInput = document.getElementById("apnNameInput");
const clearFormBtn = document.getElementById("clearFormBtn");

let alertTimer = null;

function showAlert(message, type = "success", duration = 2500) {
    if (alertTimer) clearTimeout(alertTimer);
    importResult.className = `alert ${type}`;
    importResult.textContent = message;

    if (duration > 0) {
        alertTimer = setTimeout(() => {
            importResult.className = "alert hidden";
        }, duration);
    }
}

function updateSelectionUI() {
    const count = selectedIds.size;
    if (count > 0) {
        deleteSelectedBtn.classList.remove("hidden");
        deleteSelectedBtn.textContent = `Видалити вибрані (${count})`;
    } else {
        deleteSelectedBtn.classList.add("hidden");
    }

    const rowCheckboxes = tableBody.querySelectorAll(".row-checkbox");
    if (rowCheckboxes.length === 0) {
        selectAllCheckbox.checked = false;
        selectAllCheckbox.indeterminate = false;
        return;
    }

    const checkedCount = Array.from(rowCheckboxes).filter(cb => cb.checked).length;
    selectAllCheckbox.checked = checkedCount === rowCheckboxes.length;
    selectAllCheckbox.indeterminate = checkedCount > 0 && checkedCount < rowCheckboxes.length;
}

async function loadCards(showLoading = true) {
    const scrollY = window.scrollY;
    if (showLoading) {
        tableBody.innerHTML = '<tr><td colspan="10" class="empty">Завантаження даних...</td></tr>';
    }
    try {
        const res = await fetch(`${API_BASE}/cards`);
        if (res.status === 204) {
            allCards = [];
            selectedIds.clear();
            renderTable([]);
            return;
        }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        allCards = await res.json();

        const existingIds = new Set(allCards.map(c => c.id ?? c.cardId));
        selectedIds = new Set([...selectedIds].filter(id => existingIds.has(id)));

        renderTable(allCards);
        if (!showLoading) {
            window.scrollTo(0, scrollY);
        }
    } catch (err) {
        tableBody.innerHTML = `<tr><td colspan="10" class="empty">Помилка завантаження: ${err.message}</td></tr>`;
        counter.textContent = "Помилка";
    }
}

function renderTable(cards) {
    counter.textContent = `Всього карток: ${cards.length}`;

    if (cards.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="10" class="empty">Карток не знайдено</td></tr>';
        updateSelectionUI();
        return;
    }

    tableBody.innerHTML = cards.map((card, index) => {
        const id = card.id ?? card.cardId;
        const operatorName = card.operator?.operatorName ?? card.operator?.name ?? card.operatorId ?? "-";
        const statusName = card.status?.statusName ?? card.status?.name ?? card.statusId ?? "-";
        const tariffName = card.tariff?.tariffName ?? card.tariff?.name ?? card.tariffId ?? "-";
        const checked = selectedIds.has(id) ? "checked" : "";

        return `
            <tr>
                <td>${index + 1}</td>
                <td>${card.phoneNumber ?? "-"}</td>
                <td>${card.cardNumber ?? "-"}</td>
                <td>${card.apnName ?? "-"}</td>
                <td>${card.ipAddress ?? "-"}</td>
                <td>${operatorName}</td>
                <td>${statusName}</td>
                <td>${tariffName}</td>
                <td class="actions-cell">
                    <button class="btn btn-danger btn-sm" onclick="deleteCard(${id})">Видалити</button>
                    <button class="btn btn-primary btn-sm" onclick="editCard(${id})">Змінити</button>
                </td>
                <td class="checkbox-cell">
                    <input type="checkbox" class="row-checkbox" data-id="${id}" ${checked}>
                </td>
            </tr>
        `;
    }).join("");

    tableBody.querySelectorAll(".row-checkbox").forEach(cb => {
        cb.addEventListener("change", () => {
            const id = Number(cb.dataset.id);
            if (cb.checked) {
                selectedIds.add(id);
            } else {
                selectedIds.delete(id);
            }
            updateSelectionUI();
        });
    });

    updateSelectionUI();
}

selectAllCheckbox.addEventListener("change", () => {
    const rowCheckboxes = tableBody.querySelectorAll(".row-checkbox");
    rowCheckboxes.forEach(cb => {
        cb.checked = selectAllCheckbox.checked;
        const id = Number(cb.dataset.id);
        if (selectAllCheckbox.checked) {
            selectedIds.add(id);
        } else {
            selectedIds.delete(id);
        }
    });
    updateSelectionUI();
});

deleteSelectedBtn.addEventListener("click", async () => {
    const ids = [...selectedIds];
    if (ids.length === 0) return;

    try {
        const results = await Promise.all(
            ids.map(id => fetch(`${API_BASE}/cards/${id}`, { method: "DELETE" }))
        );
        const failed = results.filter(r => !r.ok).length;
        selectedIds.clear();

        if (failed > 0) {
            showAlert(`Видалено з помилками (${failed} не вдалося).`, "error");
        } else {
            showAlert(ids.length === 1 ? "Картку видалено." : `Видалено карток: ${ids.length}.`, "success");
        }
        await loadCards(false);
    } catch (err) {
        showAlert(`Помилка видалення: ${err.message}`, "error");
    }
});

window.editCard = function (cardId) {
    const card = allCards.find(c => (c.id ?? c.cardId) === cardId);
    if (!card) return;

    const id = card.id ?? card.cardId;
    editCardId.value = id;
    cardNumberInput.value = card.cardNumber ?? "";
    phoneNumberInput.value = card.phoneNumber ?? "";
    ipAddressInput.value = card.ipAddress ?? "";
    apnNameInput.value = card.apnName ?? "";
    formTitle.textContent = `Редагувати SIM-карту (ID: ${id})`;
    cardForm.scrollIntoView({ behavior: "smooth", block: "center" });
};

function clearForm() {
    cardForm.reset();
    editCardId.value = "";
    formTitle.textContent = "Додати / Редагувати SIM-карту";
}

clearFormBtn.addEventListener("click", clearForm);

cardForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const isEdit = Boolean(editCardId.value);
    const payload = {
        cardId: isEdit ? Number(editCardId.value) : null,
        cardNumber: cardNumberInput.value.trim(),
        phoneNumber: phoneNumberInput.value.trim(),
        ipAddress: ipAddressInput.value.trim() || null,
        apnName: apnNameInput.value.trim() || null
    };

    try {
        const res = await fetch(`${API_BASE}/cards`, {
            method: isEdit ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const text = await res.text();
            throw new Error(`HTTP ${res.status}: ${text}`);
        }
        showAlert(isEdit ? "Картку успішно оновлено." : "Картку успішно додано.", "success");
        clearForm();
        await loadCards(false);
    } catch (err) {
        showAlert(`Помилка збереження: ${err.message}`, "error");
    }
});

phoneCheckBtn.addEventListener("click", async () => {
    const phone = phoneCheckInput.value.trim();
    if (!phone) {
        phoneCheckResult.textContent = "Введіть номер телефону.";
        return;
    }
    phoneCheckResult.textContent = "Перевірка...";
    try {
        const res = await fetch(`${API_BASE}/phone-info?phone=${encodeURIComponent(phone)}`);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();
        phoneCheckResult.innerHTML = Object.entries(data)
            .map(([key, val]) => `<div><strong>${key}:</strong> ${val ?? "-"}</div>`)
            .join("");
    } catch (err) {
        phoneCheckResult.textContent = `Помилка перевірки: ${err.message}`;
    }
});

bulkCheckBtn.addEventListener("click", async () => {
    const file = bulkCheckFile.files[0];
    if (!file) {
        bulkCheckResult.textContent = "Спочатку оберіть файл.";
        return;
    }
    const formData = new FormData();
    formData.append("file", file);
    bulkCheckResult.textContent = "Перевірка файлу...";

    try {
        const res = await fetch(`${API_BASE}/phone-info/file`, {
            method: "POST",
            body: formData
        });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const list = await res.json();
        const validCount = list.filter(i => i.valid === true).length;
        const invalidCount = list.length - validCount;

        const sorted = [...list].sort((a, b) => Number(a.valid) - Number(b.valid));

        const rows = sorted.map(item => {
            const num = item.internationalFormat ?? item.e164Format ?? item.rawNumber ?? "-";
            const status = item.valid
                ? '<span class="ok-text" style="font-weight:600;font-size:12px;">Валідний</span>'
                : '<span class="bulk-badge err">Помилка</span>';
            const meta = item.valid
                ? `${item.carrier ?? "-"} · ${item.countryName ?? item.regionCode ?? "-"}`
                : 'Невалідний номер';

            return `
                <div class="bulk-row">
                    <div class="bulk-main">${status} <strong>${num}</strong></div>
                    <div class="bulk-meta">${meta}</div>
                </div>
            `;
        }).join("");

        bulkCheckResult.innerHTML =
            `<div class="bulk-summary">
                <span>Всього: <strong>${list.length}</strong></span>
                <span class="ok-text">Валідних: <strong>${validCount}</strong></span>
                <span class="err-text">Помилок: <strong>${invalidCount}</strong></span>
            </div>` +
            `<div class="bulk-list">${rows}</div>`;
    } catch (err) {
        bulkCheckResult.textContent = `Помилка перевірки файлу: ${err.message}`;
    }
});

phoneCheckClearBtn.addEventListener("click", () => {
    phoneCheckInput.value = "";
    phoneCheckResult.textContent = "Введіть номер телефону.";
});

bulkCheckClearBtn.addEventListener("click", () => {
    bulkCheckFile.value = "";
    bulkCheckResult.textContent = "Оберіть файл (.xlsx, .xls) для перевірки номерів.";
});

searchInput.addEventListener("input", () => {
    const q = searchInput.value.trim().toLowerCase();
    if (!q) {
        renderTable(allCards);
        return;
    }
    const filtered = allCards.filter(card =>
        (card.phoneNumber && card.phoneNumber.toLowerCase().includes(q)) ||
        (card.cardNumber && card.cardNumber.toLowerCase().includes(q))
    );
    renderTable(filtered);
});

excelInput.addEventListener("change", async () => {
    const file = excelInput.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append("file", file);

    showAlert("Імпорт файлу...", "success");

    try {
        const res = await fetch(`${API_BASE}/cards/import/`, {
            method: "PATCH",
            body: formData
        });
        const data = await res.json();

        if (res.ok) {
            showAlert(
                `Імпорт завершено: всього ${data.totalRows}, успішно ${data.successCount}, помилок ${data.errorCount}.`,
                data.errorCount > 0 ? "error" : "success"
            );
            await loadCards(false);
        } else {
            showAlert(`Помилка імпорту: HTTP ${res.status}`, "error");
        }
    } catch (err) {
        showAlert(`Помилка імпорту: ${err.message}`, "error");
    } finally {
        excelInput.value = "";
    }
});

window.deleteCard = async function (cardId) {
    try {
        const res = await fetch(`${API_BASE}/cards/${cardId}`, {
            method: "DELETE"
        });
        if (!res.ok) {
            const text = await res.text();
            throw new Error(`HTTP ${res.status}: ${text}`);
        }
        selectedIds.delete(cardId);
        showAlert("Картку видалено.", "success");
        await loadCards(false);
    } catch (err) {
        showAlert(`Помилка видалення: ${err.message}`, "error");
    }
};

refreshBtn.addEventListener("click", () => loadCards(true));

loadCards();