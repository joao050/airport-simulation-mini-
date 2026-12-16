(() => {
  "use strict";

  const STATUS_META = {
    SCHEDULED: { label: "Programado", color: "var(--neutral-fg)" },
    WAITING_TO_LAND: { label: "Em Órbita", color: "var(--orbit-fg)" },
    LANDING: { label: "Pousando", color: "var(--landing-fg)" },
    DEBOARDING: { label: "Desembarque", color: "var(--deboarding-fg)" },
    BOARDING: { label: "Embarque", color: "var(--boarding-fg)" },
    WAITING_TO_TAKEOFF: { label: "Pronto p/ Decolar", color: "var(--ready-fg)" },
    TAKING_OFF: { label: "Decolando", color: "var(--takeoff-fg)" },
    COMPLETED: { label: "Concluído", color: "var(--neutral-fg)" },
  };

  const state = {
    report: null,
    currentMinute: 1,
    isPlaying: false,
    speedMs: 1100,
    timerId: null,
    logMode: "cumulative",
    eventsByMinute: new Map(),
    plansById: new Map(),
  };

  const els = {
    airportMeta: document.getElementById("airportMeta"),
    jsonFileInput: document.getElementById("jsonFileInput"),
    btnReset: document.getElementById("btnReset"),
    btnPrev: document.getElementById("btnPrev"),
    btnPlayPause: document.getElementById("btnPlayPause"),
    playIcon: document.getElementById("playIcon"),
    playLabel: document.getElementById("playLabel"),
    btnNext: document.getElementById("btnNext"),
    tickBadge: document.getElementById("tickBadge"),
    tickTotal: document.getElementById("tickTotal"),
    tickSlider: document.getElementById("tickSlider"),
    orbitCount: document.getElementById("orbitCount"),
    orbitList: document.getElementById("orbitList"),
    completedCount: document.getElementById("completedCount"),
    completedList: document.getElementById("completedList"),
    runwayLabel: document.getElementById("runwayLabel"),
    runwayStatusPill: document.getElementById("runwayStatusPill"),
    runwaySlot: document.getElementById("runwaySlot"),
    takeoffQueueInfo: document.getElementById("takeoffQueueInfo"),
    gatesGrid: document.getElementById("gatesGrid"),
    terminalBody: document.getElementById("terminalBody"),
    flightsTableBody: document.getElementById("flightsTableBody"),
    metricsGrid: document.getElementById("metricsGrid"),
  };

  function padMinute(minute) {
    return `T+${String(minute).padStart(2, "0")}`;
  }

  function planeSvg(rotationDeg = 0, size = 18) {
    return `
      <svg viewBox="0 0 24 24" width="${size}" height="${size}" fill="currentColor"
           style="transform: rotate(${rotationDeg}deg); flex-shrink: 0;" aria-hidden="true">
        <path d="M21 16v-2l-8-5V3.5a1.5 1.5 0 0 0-3 0V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z"/>
      </svg>
    `;
  }

  function indexReport(report) {
    state.report = report;
    state.eventsByMinute = new Map();
    state.plansById = new Map();

    for (const plan of report.flights || []) {
      state.plansById.set(plan.flightId, plan);
    }
    for (const ev of report.events || []) {
      if (!state.eventsByMinute.has(ev.minute)) {
        state.eventsByMinute.set(ev.minute, []);
      }
      state.eventsByMinute.get(ev.minute).push(ev);
    }

    const total = Math.max(1, (report.ticks || []).length);
    state.currentMinute = 1;
    els.tickSlider.min = "1";
    els.tickSlider.max = String(total);
    els.tickSlider.value = "1";
    els.tickTotal.textContent = `de ${padMinute(total)}`;
    els.runwayLabel.textContent = report.config.runwayName;
    els.airportMeta.textContent =
      `${report.config.runwayName} · ${report.config.gateCount} Portões (${report.config.gateNames.join(", ")}) · ` +
      `${report.flights.length} Voos · Relógio Discreto`;

    stopAutoPlay();
    renderAll();
  }

  function currentTickSnapshot() {
    if (!state.report || !state.report.ticks.length) {
      return null;
    }
    return state.report.ticks[state.currentMinute - 1] || state.report.ticks[0];
  }

  function renderAll() {
    const tick = currentTickSnapshot();
    const total = state.report ? state.report.ticks.length : 0;

    els.tickBadge.textContent = padMinute(state.currentMinute);
    els.tickSlider.value = String(state.currentMinute);
    els.btnReset.disabled = state.currentMinute <= 1;
    els.btnPrev.disabled = state.currentMinute <= 1;
    els.btnNext.disabled = state.currentMinute >= total;

    if (!tick) {
      els.runwaySlot.innerHTML = `<span class="runway-idle-msg">Nenhum tick disponível neste relatório.</span>`;
      return;
    }

    const snapshotsById = new Map(tick.flights.map((f) => [f.flightId, f]));
    renderAirspace(tick);
    renderRunway(tick, snapshotsById);
    renderGates(tick, snapshotsById);
    renderTerminalLog();
    renderOnDemandPanels(tick, snapshotsById);
  }

  function renderAirspace(tick) {
    const orbitIds = tick.waitingToLand || [];
    els.orbitCount.textContent = String(orbitIds.length);
    if (orbitIds.length === 0) {
      els.orbitList.innerHTML = `<span class="empty-hint">Céu livre — sem fila de aproximação</span>`;
    } else {
      els.orbitList.innerHTML = orbitIds
        .map(
          (id, idx) => `
          <span class="flight-chip chip-orbit" title="Posição #${idx + 1} na fila de pouso">
            ${planeSvg(90, 14)}
            <span>${escapeHtml(id)}</span>
            <span class="queue-pos">#${idx + 1}</span>
          </span>`
        )
        .join("");
    }

    const completedFlights = tick.flights.filter((f) => f.status === "COMPLETED");
    const totalFlights = state.report.flights.length;
    els.completedCount.textContent = `${completedFlights.length}/${totalFlights}`;
    if (completedFlights.length === 0) {
      els.completedList.innerHTML = `<span class="empty-hint">Nenhuma partida concluída ainda</span>`;
    } else {
      els.completedList.innerHTML = completedFlights
        .map(
          (f) => `
          <span class="flight-chip chip-done">
            ${planeSvg(45, 13)}
            <span>${escapeHtml(f.flightId)}</span>
          </span>`
        )
        .join("");
    }
  }

  function renderRunway(tick, snapshotsById) {
    const occupantId = (tick.runwayOccupants || [])[0];
    if (!occupantId) {
      els.runwayStatusPill.className = "status-pill status-free";
      els.runwayStatusPill.textContent = "LIVRE";
      els.runwaySlot.innerHTML = `<span class="runway-idle-msg">Pista livre neste minuto</span>`;
      return;
    }

    const snap = snapshotsById.get(occupantId);
    const isLanding = snap && snap.status === "LANDING";
    els.runwayStatusPill.className = `status-pill ${isLanding ? "status-landing" : "status-takeoff"}`;
    els.runwayStatusPill.textContent = isLanding ? "EM USO · POUSO" : "EM USO · DECOLAGEM";

    const actionText = isLanding
      ? `Pousando → Portão ${snap.assignedGate || ""}`
      : "Decolando e liberando pátio";
    const rotation = isLanding ? 115 : 65;

    els.runwaySlot.innerHTML = `
      <div class="runway-aircraft-token ${isLanding ? "is-landing" : "is-takeoff"}">
        ${planeSvg(rotation, 22)}
        <div class="token-meta">
          <span class="token-flight-id">${escapeHtml(occupantId)}</span>
          <span class="token-action-label">${escapeHtml(actionText)}</span>
        </div>
      </div>
    `;
  }

  function renderGates(tick, snapshotsById) {
    const takeoffQueue = tick.waitingToTakeoff || [];
    els.takeoffQueueInfo.textContent =
      takeoffQueue.length === 0
        ? "Fila de decolagem: vazia"
        : `Fila de decolagem: ${takeoffQueue.join(" → ")}`;

    const gateNames = state.report.config.gateNames || [];
    els.gatesGrid.innerHTML = gateNames
      .map((gateName) => {
        const flightId = tick.gateAssignments ? tick.gateAssignments[gateName] : null;
        if (!flightId) {
          return `
            <div class="gate-bay is-free">
              <div class="gate-top">
                <span class="gate-code">${escapeHtml(gateName)}</span>
                <span class="gate-stage-tag" style="color: var(--text-muted)">Disponível</span>
              </div>
              <div class="gate-free-label">Vaga livre</div>
            </div>
          `;
        }

        const snap = snapshotsById.get(flightId);
        const plan = state.plansById.get(flightId);
        const meta = STATUS_META[snap.status] || { label: snap.status, color: "var(--text-primary)" };

        let footerText = "";
        let progressPct = 100;

        if (snap.status === "LANDING") {
          footerText = "Reservado · aeronave em toque na pista";
          progressPct = 25;
        } else if (snap.status === "DEBOARDING" && plan) {
          footerText = `Restam ${snap.remainingStageMinutes} de ${plan.deboardingMinutes} min`;
          progressPct = Math.round(
            ((plan.deboardingMinutes - snap.remainingStageMinutes + 1) / plan.deboardingMinutes) * 100
          );
        } else if (snap.status === "BOARDING" && plan) {
          footerText = `Restam ${snap.remainingStageMinutes} de ${plan.boardingMinutes} min`;
          progressPct = Math.round(
            ((plan.boardingMinutes - snap.remainingStageMinutes + 1) / plan.boardingMinutes) * 100
          );
        } else if (snap.status === "WAITING_TO_TAKEOFF") {
          const pos = takeoffQueue.indexOf(flightId) + 1;
          footerText = pos > 0 ? `Aguardando pista (Fila #${pos})` : "Pronto para taxiamento";
          progressPct = 100;
        }

        return `
          <div class="gate-bay state-${escapeHtml(snap.status)}">
            <div class="gate-top">
              <span class="gate-code">${escapeHtml(gateName)}</span>
              <span class="gate-stage-tag" style="color: ${meta.color}">${escapeHtml(meta.label)}</span>
            </div>
            <div class="gate-aircraft-row" style="color: ${meta.color}">
              ${planeSvg(0, 19)}
              <span class="gate-flight-id">${escapeHtml(flightId)}</span>
            </div>
            <div class="gate-footer">
              <span class="gate-timer-text">${escapeHtml(footerText)}</span>
              <div class="progress-track">
                <div class="progress-fill" style="width: ${Math.min(100, Math.max(12, progressPct))}%; background: ${meta.color}"></div>
              </div>
            </div>
          </div>
        `;
      })
      .join("");
  }

  function renderTerminalLog() {
    const ticks = state.report.ticks || [];
    const slice =
      state.logMode === "current"
        ? ticks.filter((t) => t.minute === state.currentMinute)
        : ticks.filter((t) => t.minute <= state.currentMinute);

    const runwayName = state.report.config.runwayName;
    const gateNames = state.report.config.gateNames;

    els.terminalBody.innerHTML = slice
      .map((tick) => {
        const isCurrent = tick.minute === state.currentMinute;
        const snaps = new Map(tick.flights.map((f) => [f.flightId, f]));
        const occ = tick.runwayOccupants[0];
        const runwayText = occ
          ? `${runwayName}: ${occ} (${snaps.get(occ)?.status || ""})`
          : `${runwayName}: LIVRE`;

        const gatesText = gateNames
          .map((g) => {
            const fid = tick.gateAssignments[g];
            if (!fid) return `${g}: LIVRE`;
            const s = snaps.get(fid);
            return s && s.remainingStageMinutes > 0
              ? `${g}: ${fid} (${s.status}, ${s.remainingStageMinutes}m)`
              : `${g}: ${fid} (${s ? s.status : ""})`;
          })
          .join(" | ");

        const events = state.eventsByMinute.get(tick.minute) || [];
        const eventsHtml = events
          .map((ev) => {
            const extras = [];
            if (ev.runwayName) extras.push(`pista=${ev.runwayName}`);
            if (ev.gateName) extras.push(`portao=${ev.gateName}`);
            const suffix = extras.length ? ` (${extras.join(", ")})` : "";
            return `<div class="log-event-line ${eventColorClass(ev.type)}">* ${escapeHtml(ev.type)}: ${escapeHtml(ev.flightId)}${escapeHtml(suffix)}</div>`;
          })
          .join("");

        return `
          <div class="log-tick-block ${isCurrent ? "is-current" : ""}" data-log-minute="${tick.minute}">
            <div class="log-tick-head">[${padMinute(tick.minute)}] ${escapeHtml(runwayText)}</div>
            <div class="log-subline">Portões → ${escapeHtml(gatesText)}</div>
            <div class="log-subline">Filas   → Órbita: [${escapeHtml(tick.waitingToLand.join(", "))}] | Decolagem: [${escapeHtml(tick.waitingToTakeoff.join(", "))}]</div>
            ${eventsHtml}
          </div>
        `;
      })
      .join("");

    const activeBlock = els.terminalBody.querySelector(".log-tick-block.is-current");
    if (activeBlock) {
      activeBlock.scrollIntoView({ block: "nearest", behavior: "smooth" });
    }
  }

  function eventColorClass(type) {
    if (type === "LANDING_STARTED") return "ev-landing";
    if (type === "TAKEOFF_STARTED") return "ev-takeoff";
    if (type === "ARRIVED_IN_ORBIT") return "ev-orbit";
    if (type === "FLIGHT_COMPLETED") return "ev-done";
    return "ev-ground";
  }

  function renderOnDemandPanels(tick, snapshotsById) {
    els.flightsTableBody.innerHTML = (state.report.flights || [])
      .map((plan) => {
        const snap = snapshotsById.get(plan.flightId);
        const meta = snap ? STATUS_META[snap.status] || { label: snap.status, color: "inherit" } : { label: "-", color: "inherit" };
        const remaining = snap && snap.remainingStageMinutes > 0 ? `${snap.remainingStageMinutes} min` : "—";
        return `
          <tr>
            <td class="mono">${escapeHtml(plan.flightId)}</td>
            <td>${padMinute(plan.arrivalMinute)}</td>
            <td>${plan.deboardingMinutes} min</td>
            <td>${plan.boardingMinutes} min</td>
            <td class="mono">${escapeHtml(snap?.assignedGate || "—")}</td>
            <td><strong style="color: ${meta.color}">${escapeHtml(meta.label)}</strong></td>
            <td>${remaining}</td>
          </tr>
        `;
      })
      .join("");

    const ticksUpToNow = state.report.ticks.slice(0, state.currentMinute);
    const runwayBusyTicks = ticksUpToNow.filter((t) => t.runwayOccupants.length > 0).length;
    const runwayUtilization = Math.round((runwayBusyTicks / ticksUpToNow.length) * 100);
    const collisionsSoFar = ticksUpToNow.filter((t) => t.runwayOccupants.length > 1).length;
    const completedNow = tick.flights.filter((f) => f.status === "COMPLETED").length;
    const eventsSoFar = (state.report.events || []).filter((e) => e.minute <= state.currentMinute).length;

    els.metricsGrid.innerHTML = `
      <div class="metric-tile">
        <div class="metric-label">Colisões na Pista (R1)</div>
        <div class="metric-value" style="color: var(--takeoff-fg)">${collisionsSoFar}</div>
      </div>
      <div class="metric-tile">
        <div class="metric-label">Taxa de Uso da Pista (até ${padMinute(state.currentMinute)})</div>
        <div class="metric-value">${runwayUtilization}% (${runwayBusyTicks}/${ticksUpToNow.length} min)</div>
      </div>
      <div class="metric-tile">
        <div class="metric-label">Voos Concluídos</div>
        <div class="metric-value">${completedNow} / ${state.report.flights.length}</div>
      </div>
      <div class="metric-tile">
        <div class="metric-label">Eventos Registrados</div>
        <div class="metric-value">${eventsSoFar}</div>
      </div>
    `;
  }

  function stepTo(minute) {
    if (!state.report) return;
    const total = state.report.ticks.length;
    state.currentMinute = Math.max(1, Math.min(total, minute));
    renderAll();
  }

  function startAutoPlay() {
    if (!state.report) return;
    if (state.currentMinute >= state.report.ticks.length) {
      state.currentMinute = 1;
      renderAll();
    }
    state.isPlaying = true;
    syncPlayButton();
    clearInterval(state.timerId);
    state.timerId = setInterval(() => {
      if (state.currentMinute < state.report.ticks.length) {
        stepTo(state.currentMinute + 1);
      } else {
        stopAutoPlay();
      }
    }, state.speedMs);
  }

  function stopAutoPlay() {
    state.isPlaying = false;
    clearInterval(state.timerId);
    state.timerId = null;
    syncPlayButton();
  }

  function syncPlayButton() {
    els.btnPlayPause.classList.toggle("is-playing", state.isPlaying);
    els.playIcon.textContent = state.isPlaying ? "⏸" : "▶";
    els.playLabel.textContent = state.isPlaying ? "Pausar" : "Auto Play";
  }

  function escapeHtml(value) {
    return String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function wireEvents() {
    els.btnReset.addEventListener("click", () => {
      stopAutoPlay();
      stepTo(1);
    });

    els.btnPrev.addEventListener("click", () => {
      stopAutoPlay();
      stepTo(state.currentMinute - 1);
    });

    els.btnNext.addEventListener("click", () => {
      stopAutoPlay();
      stepTo(state.currentMinute + 1);
    });

    els.btnPlayPause.addEventListener("click", () => {
      if (state.isPlaying) {
        stopAutoPlay();
      } else {
        startAutoPlay();
      }
    });

    els.tickSlider.addEventListener("input", (e) => {
      stopAutoPlay();
      stepTo(Number(e.target.value));
    });

    document.querySelectorAll(".speed-pill").forEach((btn) => {
      btn.addEventListener("click", () => {
        document.querySelectorAll(".speed-pill").forEach((b) => b.classList.remove("is-active"));
        btn.classList.add("is-active");
        state.speedMs = Number(btn.dataset.speed);
        if (state.isPlaying) {
          startAutoPlay();
        }
      });
    });

    document.querySelectorAll(".log-mode-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        document.querySelectorAll(".log-mode-btn").forEach((b) => b.classList.remove("is-active"));
        btn.classList.add("is-active");
        state.logMode = btn.dataset.logMode;
        renderTerminalLog();
      });
    });

    document.querySelectorAll(".expand-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const panel = document.getElementById(btn.dataset.target);
        if (!panel) return;
        const willOpen = panel.hasAttribute("hidden");
        if (willOpen) {
          panel.removeAttribute("hidden");
          btn.setAttribute("aria-expanded", "true");
          btn.textContent = "− Recolher";
        } else {
          panel.setAttribute("hidden", "");
          btn.setAttribute("aria-expanded", "false");
          btn.textContent = "+ Expandir";
        }
      });
    });

    els.jsonFileInput.addEventListener("change", (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const parsed = JSON.parse(String(reader.result));
          indexReport(parsed);
        } catch (err) {
          alert("Arquivo JSON inválido: " + err.message);
        }
      };
      reader.readAsText(file, "UTF-8");
    });

    document.addEventListener("keydown", (e) => {
      if (e.target && ["INPUT", "TEXTAREA", "SELECT"].includes(e.target.tagName)) {
        return;
      }
      if (e.code === "Space") {
        e.preventDefault();
        if (state.isPlaying) stopAutoPlay();
        else startAutoPlay();
      } else if (e.code === "ArrowRight") {
        e.preventDefault();
        stopAutoPlay();
        stepTo(state.currentMinute + 1);
      } else if (e.code === "ArrowLeft") {
        e.preventDefault();
        stopAutoPlay();
        stepTo(state.currentMinute - 1);
      } else if (e.code === "Home") {
        e.preventDefault();
        stopAutoPlay();
        stepTo(1);
      }
    });
  }

  async function boot() {
    wireEvents();

    if (window.location.protocol.startsWith("http")) {
      try {
        const resp = await fetch("data/simulation-report.json", { cache: "no-store" });
        if (resp.ok) {
          const data = await resp.json();
          indexReport(data);
          return;
        }
      } catch (_ignored) {
        // Fallback para bundle local abaixo
      }
    }

    if (window.AIRPORT_SIMULATION_REPORT) {
      indexReport(window.AIRPORT_SIMULATION_REPORT);
      return;
    }

    els.airportMeta.textContent =
      "Relatório não encontrado. Execute './gradlew run' ou clique em 'Carregar JSON'.";
  }

  boot();
})();
