
// YORA MOBILE NAVIGATION
const API_BASE_URL = "https://yora-placement-platform.onrender.com";
const menuToggle = document.getElementById("menuToggle");
const navLinks = document.getElementById("navLinks");

if (menuToggle && navLinks) {
    menuToggle.addEventListener("click", function () {
        navLinks.classList.toggle("active");

        menuToggle.textContent =
            navLinks.classList.contains("active") ? "✕" : "☰";
    });
}

document.querySelectorAll(".nav-links a").forEach(function (link) {
    link.addEventListener("click", function () {
        if (navLinks && menuToggle) {
            navLinks.classList.remove("active");
            menuToggle.textContent = "☰";
        }
    });
});


// YORA STUDENT REGISTRATION - BACKEND CONNECTION

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const fullName = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword =
            document.getElementById("confirmPassword").value;

        if (password.length < 8) {
            alert("Password must contain at least 8 characters.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match.");
            return;
        }

        try {
            const response = await fetch(
                `${API_BASE_URL}/api/auth/register`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        fullName: fullName,
                        email: email,
                        password: password
                    })
                }
            );

            const result = await response.json();

            if (response.ok) {
                alert("Registration successful! Welcome to YORA.");
                registerForm.reset();
                window.location.href = "login.html";
            } else {
                alert(result.message || "Registration failed.");
            }

        } catch (error) {
            alert("Cannot connect to YORA server. Please try again.");
            console.error(error);
        }
    });
}

// YORA STUDENT LOGIN - BACKEND CONNECTION

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("loginEmail").value.trim();
        const password = document.getElementById("loginPassword").value;

        try {
            const response = await fetch(
                `${API_BASE_URL}/api/auth/login`,
                {
                    method: "POST",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        email: email,
                        password: password
                    })
                }
            );

            const result = await response.json();

            if (response.ok) {
                alert("Welcome back, " + result.fullName + "!");

                window.location.href = "dashboard.html";
            } else {
                alert(result.message || "Invalid email or password.");
            }

        } catch (error) {
            alert("Cannot connect to YORA server. Please try again.");
            console.error(error);
        }
    });
}


// ===== YORA CODING PRACTICE =====

// Download coding question
const downloadButton = document.getElementById("downloadQuestion");

if (downloadButton) {
    downloadButton.addEventListener("click", function () {
        const question = `
YORA - JAVA CODING CHALLENGE

Question: Find the Largest Number

Problem:
Write a Java program to find the largest number
in an integer array.

Example Input:
5
10 25 8 40 15

Expected Output:
40

Instructions:
1. Read the array size.
2. Read the array elements.
3. Find the largest element.
4. Print the answer.
`;

        const blob = new Blob([question], {
            type: "text/plain"
        });

        const link = document.createElement("a");
        link.href = URL.createObjectURL(blob);
        link.download = "YORA_Java_Question.txt";
        link.click();

        URL.revokeObjectURL(link.href);
    });
}

// Select Java solution file

// Select and read Java solution file
const javaFile = document.getElementById("javaFile");
const fileStatus = document.getElementById("fileStatus");

if (javaFile && fileStatus) {
    javaFile.addEventListener("change", function () {
        const file = javaFile.files[0];

        if (!file) {
            fileStatus.textContent = "No file selected.";
            return;
        }

        if (!file.name.endsWith(".java")) {
            fileStatus.textContent = "Please select a Java file.";
            javaFile.value = "";
            return;
        }

        const reader = new FileReader();

        reader.onload = function (event) {
            fileStatus.textContent =
                "Selected: " + file.name;

            console.log("Java code:", event.target.result);

            alert("Java file loaded successfully!");
        };

        reader.readAsText(file);
    });
}

// ========================================
// YORA CODING QUESTION DATABASE CONNECTION
// ========================================

const questionList = document.getElementById("questionList");
const questionCount = document.getElementById("questionCount");

const questionTitle = document.getElementById("questionTitle");
const questionNumber = document.getElementById("questionNumber");
const questionDifficulty = document.getElementById("questionDifficulty");
const questionDescription = document.getElementById("questionDescription");
const exampleInput = document.getElementById("exampleInput");
const expectedOutput = document.getElementById("expectedOutput");
const questionInstructions = document.getElementById("questionInstructions");

const customInput = document.getElementById("customInput");
const javaCode = document.getElementById("javaCode");
const output = document.getElementById("output");

let codingQuestions = [];
let selectedQuestion = null;
let selectedDifficulty = "all";

// Load questions from Spring Boot
async function loadCodingQuestions() {

    if (!questionList) return;

    questionList.textContent = "Loading questions...";

    try {

        const response = await fetch(
            `${API_BASE_URL}/api/coding/questions`,
            {
                method: "GET",
                credentials: "include"
            }
        );

        if (!response.ok) {
            throw new Error("Unable to load questions.");
        }

        codingQuestions = await response.json();

        displayCodingQuestions();

        if (codingQuestions.length > 0) {
            selectCodingQuestion(codingQuestions[0]);
        } else {
            questionList.textContent = "No questions available.";
            questionCount.textContent = "0 questions";
        }

    } catch (error) {

        console.error(error);

        questionList.textContent =
            "Cannot connect to YORA. Check whether the backend is running.";

        questionCount.textContent = "Questions unavailable";
    }
}


// Display questions
function displayCodingQuestions() {

    if (!questionList) return;

    questionList.innerHTML = "";

    const filteredQuestions = codingQuestions.filter(question => {

        if (selectedDifficulty === "all") {
            return true;
        }

        return question.difficulty.toLowerCase() ===
            selectedDifficulty.toLowerCase();
    });

    questionCount.textContent =
        filteredQuestions.length + " questions available";

    if (filteredQuestions.length === 0) {
        questionList.textContent = "No questions in this category.";
        return;
    }

    filteredQuestions.forEach((question, index) => {

        const button = document.createElement("button");

        button.className = "question-item";

        if (selectedQuestion && selectedQuestion.id === question.id) {
            button.classList.add("active");
        }

        const title = document.createElement("strong");
        title.textContent = question.title;

        const difficulty = document.createElement("span");
        difficulty.textContent = question.difficulty;

        button.appendChild(title);
        button.appendChild(difficulty);

        button.addEventListener("click", function () {
            selectCodingQuestion(question);
        });

        questionList.appendChild(button);
    });
}


// Select a question
function selectCodingQuestion(question) {

    selectedQuestion = question;

    questionTitle.textContent = question.title;
    questionNumber.textContent =
        "QUESTION " + String(question.id).padStart(2, "0");

    questionDifficulty.textContent = question.difficulty;
    questionDescription.textContent = question.description;

    exampleInput.textContent = question.exampleInput;
    expectedOutput.textContent = question.expectedOutput;

    questionInstructions.innerHTML = "";

    question.instructions.split("\n").forEach(instruction => {

        const li = document.createElement("li");
        li.textContent = instruction;

        questionInstructions.appendChild(li);
    });

    if (customInput) {
        customInput.value = question.exampleInput;
    }

    if (output) {
        output.textContent = "Your output will appear here.";
    }

    displayCodingQuestions();
}


// Difficulty filters
document.querySelectorAll(".filter-button").forEach(button => {

    button.addEventListener("click", function () {

        selectedDifficulty = this.dataset.level;

        document.querySelectorAll(".filter-button").forEach(filter => {
            filter.classList.remove("active");
        });

        this.classList.add("active");

        displayCodingQuestions();

        const firstQuestion = codingQuestions.find(question => {

            return selectedDifficulty === "all" ||
                question.difficulty.toLowerCase() ===
                selectedDifficulty.toLowerCase();

        });

        if (firstQuestion) {
            selectCodingQuestion(firstQuestion);
        } else {
            selectedQuestion = null;
            questionTitle.textContent = "No question available";
            questionDescription.textContent = "";
            exampleInput.textContent = "";
            expectedOutput.textContent = "";
            questionInstructions.innerHTML = "";
        }
    });
});


// Update downloaded question using selected question
if (downloadButton) {

    downloadButton.addEventListener("click", function () {

        if (!selectedQuestion) {
            alert("Please select a question first.");
            return;
        }

        const questionText = `
YORA JAVA CODING CHALLENGE

Title: ${selectedQuestion.title}

Difficulty: ${selectedQuestion.difficulty}

Problem:
${selectedQuestion.description}

Example Input:
${selectedQuestion.exampleInput}

Expected Output:
${selectedQuestion.expectedOutput}

Instructions:
${selectedQuestion.instructions}
`;

        const blob = new Blob([questionText], {
            type: "text/plain"
        });

        const url = URL.createObjectURL(blob);

        const link = document.createElement("a");
        link.href = url;
        link.download = "YORA_Question_" + selectedQuestion.id + ".txt";

        link.click();

        URL.revokeObjectURL(url);
    });
}


// Start loading questions
if (questionList) {
    loadCodingQuestions();
}

