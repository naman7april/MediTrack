# MediTrack – Setup Instructions

This guide covers installing Java, configuring your environment, and building and running MediTrack, from the command line and from IntelliJ IDEA.

> **Screenshots:** every step marked 📸 has a matching image to capture from your own machine. Save each as the file name shown inside `docs/screenshots/`. The image links below will render once the files exist.

## 1. Requirements

| Tool | Version | Notes |
|------|---------|-------|
| JDK (Java Development Kit) | **17 or newer** | The code uses switch expressions (Java 14+), `LocalDate`/`LocalTime` (Java 8+), and streams. |
| IDE (optional) | IntelliJ IDEA (Community is fine) | Any IDE or plain terminal works. |
| Git | any recent version | For cloning and pushing the repository. |

### JDK vs JRE vs JVM

- **JVM** – the virtual machine that executes bytecode.
- **JRE** – the JVM plus the standard class libraries; enough to *run* programs.
- **JDK** – the JRE plus development tools (`javac`, `javadoc`, `jar`); needed to *build* programs. Install the JDK.

## 2. Install the JDK

Pick one distribution (Eclipse Temurin / OpenJDK is recommended) and follow your operating system.

### Screenshot 1 – Java Installation Verification

The following screenshot shows the installed Java version,
Java compiler version, and JAVA_HOME configuration.

![Java Installation Verification](screenshots/01-java-version.png)


### Windows
1. Download the JDK 17+ installer (`.msi`) from <https://adoptium.net>.
2. Run the installer. Enable **"Set JAVA_HOME variable"** and **"Add to PATH"** on the feature page.
3. Open a **new** Command Prompt and continue to section 3.

### Screenshot 2 – JDK Installation Directory

The following screenshot shows the installed JDK directory
and its contents.

![JDK Installation](screenshots/02-jdk-installation.png)
### macOS
```bash
brew install --cask temurin@17
```
Or download the `.pkg` installer from <https://adoptium.net>.

### Linux (Debian/Ubuntu)
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

📸 `docs/screenshots/01-jdk-installer.png` – the installer (or package manager) finishing successfully.

![JDK installation](screenshots/01-jdk-installer.png)

## 3. Verify the installation

```bash
java -version
javac -version
```

Both commands must print a version of 17 or higher. If `javac` is "not found", you installed a JRE only, or the JDK's `bin` folder isn't on your `PATH`.

📸 `docs/screenshots/02-java-version.png` – terminal showing both version outputs.

![java -version and javac -version](screenshots/02-java-version.png)

## 4. Configure environment variables (if the installer didn't)

### Windows
1. Search for **"Edit the system environment variables"** → **Environment Variables**.
2. Add a system variable `JAVA_HOME` pointing at the JDK folder, e.g. `C:\Program Files\Eclipse Adoptium\jdk-17.x.x`.
3. Edit `Path` and add `%JAVA_HOME%\bin`.
4. Open a new terminal and re-run the checks from section 3.

### macOS / Linux
Add to `~/.zshrc` or `~/.bashrc`:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)   # macOS
# export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64   # Linux
export PATH="$JAVA_HOME/bin:$PATH"
```
Then run `source ~/.zshrc` (or `~/.bashrc`) and check `echo $JAVA_HOME`.

📸 `docs/screenshots/03-java-home.png` – `JAVA_HOME` set (environment-variable dialog, or `echo $JAVA_HOME`).

![JAVA_HOME configured](screenshots/03-java-home.png)

### Screenshot 3 – IntelliJ Project SDK Configuration

The screenshot shows the JDK configured as the Project SDK
for the MediTrack application.

![Project SDK Configuration](screenshots/03-project-sdk.png)

## 5. Get the project

```bash
git clone <your-repository-url>
cd MediTrack
```

Project layout (relevant parts):

```
MediTrack/
├── src/com/airtribe/meditrack/   # source code
├── data/                         # CSV persistence files
├── docs/                         # documentation and screenshots
└── out/                          # compiled classes (generated, git-ignored)
```
### Screenshot 4 – MediTrack Project Structure

The screenshot displays the package organization and source
files of the MediTrack application in IntelliJ IDEA.

![MediTrack Project Structure](screenshots/04-project-structure.png)

## 6. Build and run from the command line

**Always run from the project root** – the program reads and writes `data/*.csv` using paths relative to the working directory.

### Compile

macOS / Linux:
```bash
mkdir -p out/production/MediTrack
javac -d out/production/MediTrack $(find src -name "*.java")
```

Windows (Command Prompt):
```bat
mkdir out\production\MediTrack
dir /s /b src\*.java > sources.txt
javac -d out\production\MediTrack @sources.txt
```

### Screenshot 5 – Successful Application Execution

The screenshot demonstrates the successful execution of
the MediTrack application and displays its main menu.

![MediTrack Application Running](screenshots/05-application-running.png)

![Compiling MediTrack](screenshots/04-compile.png)

### Run

Fresh, in-memory data:
```bash
java -cp out/production/MediTrack com.airtribe.meditrack.Main
```

Load previously saved data from `data/*.csv`:
```bash
java -cp out/production/MediTrack com.airtribe.meditrack.Main --loadData
```

You should see the main menu:

```
===== MEDITRACK =====
1. Patients
2. Doctors
3. Appointments
4. Billing
5. Save data
0. Exit
```

📸 `docs/screenshots/05-main-menu.png` – the main menu after launching with `--loadData`.

![MediTrack main menu](screenshots/05-main-menu.png)

📸 `docs/screenshots/06-book-appointment.png` – booking an appointment (shows the observer notification).

![Booking an appointment](screenshots/06-book-appointment.png)

📸 `docs/screenshots/07-billing.png` – generating a bill and viewing its summary.

![Billing](screenshots/07-billing.png)

### Run the manual billing test
```bash
java -cp out/production/MediTrack com.airtribe.meditrack.test.BillingFactoryTest
```

## 7. Build and run in IntelliJ IDEA

1. **File → Open…** and select the `MediTrack` folder.
2. **File → Project Structure → Project**: set the SDK to JDK 17+ and the language level to match.
3. Confirm `src` is marked as a **Sources Root** (blue folder) under **Modules**.
4. Open `src/com/airtribe/meditrack/Main.java`, click the green ▶ next to `main`, and choose **Run 'Main.main()'**.
5. To pass `--loadData`: **Run → Edit Configurations…** → select the `Main` configuration → **Program arguments:** `--loadData`.
6. Make sure **Working directory** is the project root (the folder containing `data/`).

📸 `docs/screenshots/08-intellij-project-structure.png` – Project Structure with the SDK selected.

![IntelliJ project structure](screenshots/08-intellij-project-structure.png)

📸 `docs/screenshots/09-intellij-run-config.png` – Run configuration with `--loadData` and the working directory.

![IntelliJ run configuration](screenshots/09-intellij-run-config.png)

## 8. Generate the JavaDocs

```bash
javadoc -d docs/javadoc -sourcepath src -subpackages com.airtribe.meditrack
```

Open `docs/javadoc/index.html` in a browser.

📸 `docs/screenshots/10-javadoc.png` – the generated JavaDoc home page.

![Generated JavaDoc](screenshots/10-javadoc.png)

## 9. Troubleshooting

| Problem | Fix |
|---------|-----|
| `'javac' is not recognized` / `command not found` | Install the JDK (not just a JRE) and add its `bin` folder to `PATH`; open a new terminal. |
| `Error: Could not find or load main class` | Use the full class name `com.airtribe.meditrack.Main`, and check `-cp` points at the compiled output folder. |
| `--loadData` loads nothing | Run from the project root so `data/patients.csv` etc. resolve; check the CSV headers are intact. |
| `invalid source release` / switch-expression errors | Your JDK is older than 17. Install JDK 17+ and set it in the IDE. |
| Old `Main.class` runs instead of the new one | Delete the `out/` folder and recompile. |
