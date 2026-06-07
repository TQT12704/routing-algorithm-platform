# 🔷 Routing Algorithm Learning Platform

An interactive full-stack web application for **visualizing and learning graph routing algorithms**. Built with Spring Boot on the backend and a custom single-page frontend featuring real-time animation, step-by-step playback, algorithm comparison, and an AI Tutor powered by LLM APIs.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen?style=flat-square&logo=springboot)
![JavaScript](https://img.shields.io/badge/JavaScript-ES2022-yellow?style=flat-square&logo=javascript)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3-blue?style=flat-square&logo=tailwindcss)

---

## ✨ Features

- **3 Algorithms** — Dijkstra, Bellman-Ford, Floyd-Warshall implemented from scratch in Java
- **Interactive Graph Canvas** — drag-and-drop node/edge editor with real-time visual feedback
- **Step-by-Step Animation** — Play / Pause / Step Forward / Step Back / Seek controls, fully data-driven from the API response
- **Algorithm Comparison** — runs all 3 algorithms in parallel, renders side-by-side metrics and Big-O complexity table
- **AI Tutor Chatbot** — explains algorithm results in Vietnamese using LLM APIs (Gemini, Groq, Cerebras, Claude)
- **Preset Graph Library** — 4 built-in graphs loadable in one click

---

## 🛠️ Tech Stack

| Layer | Technologies |
|-------|-------------|
| Backend | Java 17, Spring Boot 3.2, Spring Web, Lombok, Maven |
| Frontend | Vanilla JavaScript (ES2022), HTML5 Canvas, Tailwind CSS |
| AI / LLM | Google Gemini 2.0 Flash · Groq (Llama 3.3-70B) · Cerebras · Claude |
| Testing | JUnit 5, Spring Boot Test, MockMvc |

---

## 📁 Project Structure

```
routing-algorithm-platform/
├── src/main/java/com/routing/
│   ├── controller/
│   │   ├── AlgorithmController.java     # Algorithm execution endpoints
│   │   ├── AiTutorController.java       # AI explanation endpoint
│   │   └── GraphManagementController.java
│   ├── service/
│   │   ├── DijkstraService.java
│   │   ├── BellmanFordService.java
│   │   └── FloydWarshallService.java
│   ├── dto/
│   │   ├── AlgorithmResult.java         # API response with full step data
│   │   ├── AlgorithmStep.java           # Per-step algorithm state snapshot
│   │   └── GraphRequest.java
│   └── model/
│       ├── Graph.java
│       ├── Node.java
│       └── Edge.java
├── src/main/resources/
│   ├── application.properties.example  # Config template
│   └── application.properties          # Your local config (git-ignored)
├── frontend.html                        # Single-page frontend
└── pom.xml
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+

### 1. Clone the repository

```bash
git clone https://github.com/TQT12704/routing-algorithm-platform.git
cd routing-algorithm-platform
```

### 2. Configure API key

Copy the example config and fill in your API key:

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Edit `application.properties`:

```properties
ai.provider=groq
groq.api.key=YOUR_GROQ_API_KEY_HERE
```

> Get a free Groq API key at [console.groq.com](https://console.groq.com) — no credit card required.

### 3. Run the application

**Windows:**
```bash
run.bat
```

**Mac / Linux:**
```bash
chmod +x run.sh && ./run.sh
```

**Or with Maven directly:**
```bash
mvn spring-boot:run
```

### 4. Open the frontend

Open `frontend.html` in your browser. Make sure Spring Boot is running on port `8080`.

---

## 🤖 AI Provider Setup

The AI Tutor supports 4 providers — switch between them with a single config change:

| Provider | Free Tier | Speed | Get API Key |
|----------|-----------|-------|-------------|
| **Groq** ⭐ | ✅ Free, no credit card | Very fast | [console.groq.com](https://console.groq.com) |
| **Google Gemini** | ✅ Free, 15 RPM | Fast | [aistudio.google.com](https://aistudio.google.com/apikey) |
| **Cerebras** | ✅ Free, 1M tokens/day | Fastest | [cloud.cerebras.ai](https://cloud.cerebras.ai) |
| **Claude** | Trial credits | Fast | [console.anthropic.com](https://console.anthropic.com) |

To switch provider, edit `application.properties`:

```properties
# Change this to: groq | gemini | cerebras | claude
ai.provider=groq
groq.api.key=YOUR_KEY
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/algorithm/health` | Health check |
| `POST` | `/api/algorithm/execute` | Run algorithm on graph |
| `POST` | `/api/ai/explain` | AI explanation of result |
| `GET` | `/api/ai/provider` | Get current AI provider |
| `GET` | `/api/graph/presets` | List preset graphs |
| `POST` | `/api/graph/validate` | Validate graph structure |

Full API documentation: [`API_DOCUMENTATION.md`](./API_DOCUMENTATION.md)

### Quick Example

```bash
curl -X POST http://localhost:8080/api/algorithm/execute \
  -H "Content-Type: application/json" \
  -d '{
    "nodes": [{"id":"A","x":0,"y":0}, {"id":"B","x":1,"y":1}, {"id":"C","x":2,"y":0}],
    "edges": [{"from":"A","to":"B","weight":4}, {"from":"A","to":"C","weight":2}, {"from":"B","to":"C","weight":1}],
    "startNode": "A",
    "endNode": "C",
    "algorithm": "dijkstra"
  }'
```

---

## 📊 Algorithm Complexity

| Algorithm | Time | Space | Negative Edges | All Pairs |
|-----------|------|-------|----------------|-----------|
| Dijkstra | O((V+E) log V) | O(V) | ✗ | ✗ |
| Bellman-Ford | O(V·E) | O(V) | ✓ | ✗ |
| Floyd-Warshall | O(V³) | O(V²) | ✓ | ✓ |

---

## 📄 License

MIT License — feel free to use this project for learning and portfolio purposes.
