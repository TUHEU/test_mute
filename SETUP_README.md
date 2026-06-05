# MedCare Pro — Setup Guide

## Prerequisites
- Java 17+ with JavaFX SDK
- MySQL 8.0+
- IntelliJ IDEA (recommended)

## Database Setup
1. Open MySQL Workbench
2. Run `database_schema.sql`
3. Edit `src/util/DatabaseConnection.java` — change the password to your MySQL password

## IntelliJ Setup
1. Open the `test/` folder as a project
2. Mark `src/` as **Sources Root**
3. Mark `src/resources/` as **Resources Root**
4. Add libraries: `lib/` contains JavaFX JARs, `out/mysql-connector-j-9.6.0.jar` contains the MySQL driver
5. Set VM Options: `--module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml,javafx.media`

## Demo Credentials
| Role    | Username   | Password    |
|---------|-----------|-------------|
| Admin   | admin      | admin123    |
| Doctor  | dr.smith   | doctor123   |
| Patient | patient1   | patient123  |

## Voice Feature
The app announces appointment reminders using your OS text-to-speech engine.
- Windows: PowerShell SpeechSynthesizer (built-in, no install needed)
- macOS: `say` command (built-in)
- Linux: `espeak` (install with `sudo apt install espeak`)

## Full Screen
The app launches in maximized full-screen mode automatically.
