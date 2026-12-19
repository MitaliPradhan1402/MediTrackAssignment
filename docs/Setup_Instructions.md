# Setup Instructions

## 1. Install the JDK
1. Download JDK 17 (LTS) from https://adoptium.net or https://www.oracle.com/java/technologies/downloads/.
2. Run the installer (Windows: `.msi`, macOS: `.pkg`, Linux: package manager, e.g. `sudo apt install openjdk-17-jdk`).

> The JDK contains the JRE (runtime libraries + JVM) plus development tools (`javac`, `javadoc`, `jar`).

## 2. Configure environment variables
- **Windows**: System Properties → Environment Variables
  - New system variable `JAVA_HOME` = `C:\Program Files\Java\jdk-17`
  - Add `%JAVA_HOME%\bin` to `Path`
- **macOS/Linux**: add to `~/.bashrc` / `~/.zshrc`:
  ```bash
  export JAVA_HOME=/path/to/jdk-17
  export PATH=$JAVA_HOME/bin:$PATH
  ```

## 3. Verify
```bash
java -version
javac -version
```
Expected output (similar):
```
java version "17.0.12" 2024-07-16 LTS
javac 17.0.12
```

## 4. Screenshots
Add your screenshots to `docs/images/` and reference them here:

- `![java -version](images/java-version.png)`
- `![JAVA_HOME env variable](images/java-home.png)`

## 5. Build & run MediTrack
```bash
javac -d out $(find src -name "*.java")          # macOS/Linux/Git Bash
java -cp out com.airtribe.meditrack.Main
java -cp out com.airtribe.meditrack.Main --loadData
java -cp out com.airtribe.meditrack.test.TestRunner
```
PowerShell compile:
```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```
