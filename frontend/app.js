const apiBase = window.TASKFLOW_API_BASE || "/api/tasks";
const statusEl = document.getElementById("api-status");
const form = document.getElementById("task-form");
const template = document.getElementById("task-card-template");

const lists = {
  "To Do": document.getElementById("list-todo"),
  "In Progress": document.getElementById("list-inprogress"),
  "Done": document.getElementById("list-done"),
};

const counters = {
  "To Do": document.getElementById("count-todo"),
  "In Progress": document.getElementById("count-inprogress"),
  "Done": document.getElementById("count-done"),
};

const nextStatus = {
  "To Do": "In Progress",
  "In Progress": "Done",
  "Done": null,
};

const prevStatus = {
  "To Do": null,
  "In Progress": "To Do",
  "Done": "In Progress",
};

async function refreshStatus() {
  try {
    const res = await fetch(apiBase.replace("/tasks", ""));
    statusEl.textContent = res.ok ? "Online" : "Offline";
  } catch (err) {
    statusEl.textContent = "Offline";
  }
}

async function loadTasks() {
  const res = await fetch(apiBase);
  if (!res.ok) {
    throw new Error("Failed to load tasks");
  }
  return res.json();
}

function clearLists() {
  Object.values(lists).forEach((list) => {
    list.innerHTML = "";
  });
}

function updateCounts() {
  Object.entries(lists).forEach(([status, list]) => {
    counters[status].textContent = list.children.length;
  });
}

function renderTask(task) {
  const card = template.content.cloneNode(true);
  const cardEl = card.querySelector(".task-card");
  card.querySelector(".task-title").textContent = task.title;
  card.querySelector(".task-desc").textContent = task.description || "No description provided.";
  card.querySelector(".priority-pill").textContent = task.priority || "Medium";

  const prevBtn = card.querySelector(".prev");
  const nextBtn = card.querySelector(".next");
  const deleteBtn = card.querySelector(".delete");

  const prev = prevStatus[task.status];
  const next = nextStatus[task.status];
  prevBtn.disabled = !prev;
  nextBtn.disabled = !next;

  prevBtn.addEventListener("click", () => moveTask(task, prev));
  nextBtn.addEventListener("click", () => moveTask(task, next));
  deleteBtn.addEventListener("click", () => deleteTask(task));

  lists[task.status].appendChild(cardEl);
}

async function moveTask(task, status) {
  if (!status) return;
  await fetch(`${apiBase}/${task.id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ status }),
  });
  await refreshBoard();
}

async function deleteTask(task) {
  await fetch(`${apiBase}/${task.id}`, { method: "DELETE" });
  await refreshBoard();
}

async function refreshBoard() {
  clearLists();
  const tasks = await loadTasks();
  tasks.forEach(renderTask);
  updateCounts();
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(form);
  const payload = {
    title: data.get("title"),
    description: data.get("description"),
    priority: data.get("priority"),
    status: "To Do",
  };
  await fetch(apiBase, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  form.reset();
  await refreshBoard();
});

refreshStatus();
refreshBoard();
