const API_URL = "/api/students";

let students = [];

const form = document.getElementById("studentForm");
const studentTable = document.getElementById("studentTable");
const searchInput = document.getElementById("searchInput");
const submitButton = document.getElementById("submitButton");
const cancelButton = document.getElementById("cancelButton");

// Display messages
function showMessage(text, type = "success") {
  const message = document.getElementById("message");
  message.textContent = text;
  message.className = type;
}

// Handle unexpected promise errors
function reportUnexpectedError(error) {
  console.error("Unexpected application error:", error);
  showMessage("An unexpected error occurred.", "error");
}

// Check database health
async function checkHealth() {
  const status = document.getElementById("dbStatus");

  try {
    const response = await fetch("/actuator/health");
    const data = await response.json();

    if (response.ok && data.components?.db?.status === "UP") {
      status.textContent = "Connected";
      status.className = "success";
    } else {
      status.textContent = "Unavailable";
      status.className = "error";
    }
  } catch (error) {
    status.textContent = "Disconnected";
    status.className = "error";
  }
}

// READ all students
async function loadStudents() {
  try {
    const response = await fetch(API_URL);

    if (!response.ok) {
      throw new Error("Unable to load students");
    }

    students = await response.json();

    document.getElementById("studentCount").textContent = students.length;

    document.getElementById("courseCount").textContent = new Set(
      students.map((s) => s.course).filter(Boolean),
    ).size;

    filterStudents();
  } catch (error) {
    showMessage(error.message, "error");
  }
}

// Render student table
function renderStudents(data) {
  studentTable.replaceChildren();

  if (data.length === 0) {
    const row = studentTable.insertRow();
    const cell = row.insertCell();

    cell.colSpan = 5;
    cell.textContent = "No students found.";
    cell.style.textAlign = "center";

    return;
  }

  data.forEach((student) => {
    const row = studentTable.insertRow();

    [student.id, student.name, student.email, student.course].forEach(
      (value) => {
        const cell = row.insertCell();
        cell.textContent = value ?? "";
      },
    );

    const actions = row.insertCell();

    // Edit button
    const editButton = document.createElement("button");
    editButton.textContent = "Edit";
    editButton.className = "edit-btn";

    editButton.addEventListener("click", () => {
      editStudent(student.id).catch(reportUnexpectedError);
    });

    // Delete button
    const deleteButton = document.createElement("button");
    deleteButton.textContent = "Delete";
    deleteButton.className = "delete-btn";

    deleteButton.addEventListener("click", () => {
      deleteStudent(student.id).catch(reportUnexpectedError);
    });

    actions.append(editButton, deleteButton);
  });
}

// CREATE and UPDATE
form.addEventListener("submit", async (event) => {
  event.preventDefault();

  const id = document.getElementById("studentId").value;

  const student = {
    name: document.getElementById("name").value.trim(),
    email: document.getElementById("email").value.trim(),
    course: document.getElementById("course").value.trim(),
  };

  if (!student.name || !student.email || !student.course) {
    showMessage("Please complete all fields.", "error");
    return;
  }

  const method = id ? "PUT" : "POST";
  const url = id ? `${API_URL}/${id}` : API_URL;

  submitButton.disabled = true;

  try {
    const response = await fetch(url, {
      method: method,
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(student),
    });

    if (!response.ok) {
      throw new Error("Unable to save student. Check the details.");
    }

    resetForm();

    showMessage(
      id ? "Student updated successfully." : "Student added successfully.",
    );

    await loadStudents();
    await checkHealth();
  } catch (error) {
    showMessage(error.message, "error");
  } finally {
    submitButton.disabled = false;
  }
});

// READ student by ID
async function editStudent(id) {
  try {
    const response = await fetch(`${API_URL}/${id}`);

    if (!response.ok) {
      throw new Error("Student not found.");
    }

    const student = await response.json();

    document.getElementById("studentId").value = student.id;
    document.getElementById("name").value = student.name;
    document.getElementById("email").value = student.email;
    document.getElementById("course").value = student.course ?? "";

    document.getElementById("formTitle").textContent = "Update Student";

    submitButton.textContent = "Update Student";
    cancelButton.hidden = false;

    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  } catch (error) {
    showMessage(error.message, "error");
  }
}

// DELETE student
async function deleteStudent(id) {
  if (!confirm("Are you sure you want to delete this student?")) {
    return;
  }

  try {
    const response = await fetch(`${API_URL}/${id}`, {
      method: "DELETE",
    });

    if (!response.ok) {
      throw new Error("Unable to delete student.");
    }

    if (document.getElementById("studentId").value === String(id)) {
      resetForm();
    }

    showMessage("Student deleted successfully.");

    await loadStudents();
    await checkHealth();
  } catch (error) {
    showMessage(error.message, "error");
  }
}

// Reset form
function resetForm() {
  form.reset();

  document.getElementById("studentId").value = "";

  document.getElementById("formTitle").textContent = "Register New Student";

  submitButton.textContent = "Add Student";
  cancelButton.hidden = true;
}

cancelButton.addEventListener("click", resetForm);

// Search students
function filterStudents() {
  const query = searchInput.value.toLowerCase().trim();

  const filtered = students.filter((student) =>
    [student.id, student.name, student.email, student.course].some((value) =>
      String(value ?? "")
        .toLowerCase()
        .includes(query),
    ),
  );

  renderStudents(filtered);
}

searchInput.addEventListener("input", filterStudents);

// Initialize application
loadStudents().catch(reportUnexpectedError);
checkHealth().catch(reportUnexpectedError);
