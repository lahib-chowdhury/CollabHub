# CollabHub 🎓

**A Student Innovation and Project Collaboration Platform — pure Java desktop application.**

CollabHub connects students who have innovative ideas, research proposals or project
concepts with other students who want to contribute. Publish a project, describe the
skills you need, discover other students' projects, apply to join teams, and chat with
your teammates — all from one desktop app.

Built **entirely in Java** (Swing UI, Java2D-drawn icons, hand-written JSON storage).
**Zero external libraries, zero internet required.**

![Dashboard](screenshots/02-dashboard.png)

---

## Requirements

| What | Version |
|------|---------|
| Java (JRE to run, JDK to build) | **11 or newer** |
| Operating system | Windows, macOS or Linux (anywhere Swing runs) |
| Dependencies | **None** — only the Java standard library |

Check your version: `java -version`

## Run it

**Easiest:** double-click `CollabHub.jar`, or from a terminal:

```bash
java -jar CollabHub.jar
```

**Scripts** (build automatically if needed):

- Linux / macOS: `./run.sh`
- Windows: `run.bat`

**Build from source:**

- Linux / macOS: `./build.sh` (uses `javac` + `jar`)
- Windows: `build.bat`

## Demo account

The app seeds itself with realistic demo data on first launch (6 students, 7 projects,
applications and conversations).

| | |
|---|---|
| **Email** | `ayesha@collabhub.dev` |
| **Password** | `demo123` |

Or click **“Use the demo account”** on the sign-in screen. Every other seeded student
also uses `demo123` (e.g. `tanvir@collabhub.dev`, `sadia@collabhub.dev`) — sign in as
different students to see both sides of applications and chats. You can also create
your own account from the **Create account** tab.

## Features (mapped to the project specification)

| Spec area | What the app does |
|-----------|-------------------|
| **A. Student profiles** | Register/login with salted SHA-256 password hashing; academic background (university, department, year), bio, skills, interests, achievements & past projects; editable profile + password change |
| **B. Project publishing** | Publish ideas with description, objectives, category, required skills, open roles, team size and collaboration requirements; edit, set status (open / in progress / completed), delete |
| **C. Project discovery** | Browse all projects; live search by title, skill, technology, category or student name; filters for open roles and skill matches; **% skill-match ranking** and a “Recommended for you” feed |
| **D. Collaboration & recruitment** | Apply with a role + pitch; owners review applications with applicant profiles and skill-match scores; accept/decline; accepted students join the team automatically; applicants track status and can withdraw |
| **E. Communication** | Direct messages between any students; automatic **project team chats**; unread badges; applying and accept/decline decisions automatically notify via DM |

Extras: dashboard with live stats and activity feed, demo data, human-readable local
database, atomic saves, corrupt-file recovery.

## Where is my data?

Everything is stored locally in a single JSON file:

```
~/.collabhub/data.json        (Windows: C:\Users\<you>\.collabhub\data.json)
```

- Override the location: `java -Dcollabhub.home=/some/folder -jar CollabHub.jar`
- Reset the app: delete that folder (demo data is re-seeded on next launch).
- Note: this is a local, single-machine app — accounts and messages live in your local
  database, which makes it perfect for demos, coursework and offline use.

## Project structure

```
CollabHub/
├── src/collabhub/
│   ├── Main.java                 # entry point
│   ├── AppContext.java           # wires store + services
│   ├── model/                    # User, Project, Application, Conversation, Message
│   ├── data/                     # Json (parser/writer), DataStore (persistence), SeedData
│   ├── service/                  # AuthService, ProjectService, ApplicationService, ChatService
│   ├── util/                     # Passwords (salted SHA-256), Times
│   └── ui/                       # Theme, Ui widgets, VectorIcon, windows & dialogs
│       └── pages/                # Dashboard, Discover, MyProjects, Applications, Messages, Profile
├── tools/
│   ├── SmokeTest.java            # 27 headless checks of the business logic
│   └── GuiShots.java             # automated UI screenshot harness (Xvfb)
├── screenshots/                  # UI screenshots
├── build.sh / build.bat          # compile + package
├── run.sh / run.bat              # run (auto-build)
└── CollabHub.jar                 # ready-to-run application
```

## Tests

```bash
./build.sh                                   # or: javac -encoding UTF-8 -d out @sources.txt
javac -cp out -d out tools/SmokeTest.java
java -cp out SmokeTest                       # 27 checks: auth, search, matching,
                                             # applications, chat, persistence
```

The GUI was additionally verified screen-by-screen with automated screenshots
(`tools/GuiShots.java` under Xvfb) — see `screenshots/`.

## Tech notes

- **UI:** Swing with a custom flat theme; all icons and the app logo are drawn with
  Java2D (`VectorIcon`, `AppIcon`) — no image assets.
- **Storage:** a small hand-written JSON parser/serializer (`data/Json.java`), atomic
  file writes (temp file + move), automatic backup of corrupt files.
- **Security:** per-user random salt + iterated SHA-256, constant-time hash comparison.
- **Architecture:** model → data → service → UI layers; services contain all business
  rules and are fully testable headlessly.
