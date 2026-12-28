# Lumina

An Android micro-learning app that offers a small set of short cards about mental models and cognitive biases. The cards are produced by three AI agents, and **only the ones approved by the editor agent are published**.

<!-- Add 2 or 3 app screenshots here -->

## How it works

```mermaid
flowchart LR
    T[Topic] --> R[Researcher] --> W[Writer] --> E[Editor]
    E -->|rejected, with feedback| W
    E -->|approved| J[(JSON file)]
    J --> API[FastAPI] -->|daily sync| DB[(Room database)] --> UI[Android app]
```

- **Researcher** collects the key facts.
- **Writer** turns them into a card with a fixed structure, checked by Pydantic.
- **Editor** approves the card or sends it back with feedback. After 2 drafts without approval, the topic is dropped.

## Features

- Works offline: cards are stored on the phone with Room
- Syncs every 24 hours with WorkManager, when a network is available
- Bookmarks, swipe navigation and haptic feedback
- The API serves cards that are already approved, so opening the app never triggers an AI call

## Tech stack

| Part | Tools |
|---|---|
| Agents | Python, LangGraph, Groq |
| API | FastAPI, Pydantic |
| Android | Java, Room, Retrofit, WorkManager |
| Tests | pytest, JUnit, Android instrumented tests |

## Run it

**Backend**

```bash
git clone https://github.com/eya-gassab/Lumina.git
cd Lumina/Lumina-Backend
pip install -r requirements.txt
uvicorn main:app --reload
```

The repository includes 10 cards, so the API works without an API key. To generate new ones, create a `.env` file with `GROQ_API_KEY=your_key` and run `python run_pipeline.py`.

**Android**

Open the `Lumina` folder in Android Studio and run the app on an emulator. It reaches the backend on your computer through `10.0.2.2` by default.

**Backend tests:** `python -m pytest`

## Limits and next steps

- The researcher relies on the language model's own knowledge, so facts are not checked against outside sources. Adding search with citations is the next step.
- The editor is also an AI model. I want to compare its decisions with human reviews.
- Cards are currently in French only.
