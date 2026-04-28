const refreshButton = document.getElementById("refresh-button");
const serviceGrid = document.getElementById("service-grid");
const totalCount = document.getElementById("total-count");
const healthyCount = document.getElementById("healthy-count");
const downCount = document.getElementById("down-count");
const generatedAt = document.getElementById("generated-at");
const refreshMs = Number.parseInt(document.body.dataset.refreshMs ?? "30000", 10);

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

function formatTime(isoTime) {
    return new Date(isoTime).toLocaleTimeString([], { hour12: false });
}

function renderServiceCard(service, index) {
    return `
        <article class="card ${service.up ? "up" : "down"}" style="animation-delay:${index * 70}ms">
            <div class="card-head">
                <div>
                    <h3>${escapeHtml(service.name)}</h3>
                    <p>${escapeHtml(service.url)}</p>
                </div>
                <span class="badge">${escapeHtml(service.status)}</span>
            </div>
            <dl class="details">
                <div>
                    <dt>HTTP</dt>
                    <dd>${service.httpStatus > 0 ? service.httpStatus : "n/a"}</dd>
                </div>
                <div>
                    <dt>Latency</dt>
                    <dd>${service.responseTimeMs} ms</dd>
                </div>
                <div>
                    <dt>Checked</dt>
                    <dd>${formatTime(service.checkedAt)}</dd>
                </div>
            </dl>
            <p class="message">${escapeHtml(service.details)}</p>
        </article>
    `;
}

function render(snapshot) {
    totalCount.textContent = snapshot.totalServices;
    healthyCount.textContent = snapshot.upServices;
    downCount.textContent = snapshot.downServices;
    generatedAt.textContent = formatTime(snapshot.generatedAt);

    serviceGrid.innerHTML = snapshot.projects.map((project) => `
        <section class="project-section">
            <div class="project-header">
                <h2>${escapeHtml(project.projectName)}</h2>
            </div>
            <div class="grid">
                ${project.services.map((service, index) => renderServiceCard(service, index)).join("")}
            </div>
        </section>
    `).join("");
}

async function refreshDashboard() {
    refreshButton.disabled = true;
    refreshButton.textContent = "Refreshing...";

    try {
        const response = await fetch("/api/health", { headers: { "Accept": "application/json" } });
        if (!response.ok) {
            throw new Error(`Request failed with ${response.status}`);
        }
        const snapshot = await response.json();
        render(snapshot);
    } catch (error) {
        console.error("Dashboard refresh failed", error);
    } finally {
        refreshButton.disabled = false;
        refreshButton.textContent = "Refresh now";
    }
}

refreshButton.addEventListener("click", refreshDashboard);
window.setInterval(refreshDashboard, refreshMs);
