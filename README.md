# Pakupaku
A data structures project

## Requirements

- **JDK 22 or newer.** Check with:

```
javac -version
java -version
```

Both should print version 22 or higher. If `javac` isn't recognized, follow the install steps below.

## Installing a JDK

1. Download the **Temurin JDK** (version 25 LTS or any version 22+) from [adoptium.net](https://adoptium.net) as the Windows `.msi` installer. It's roughly 200 MB to download.
2. In the installer, enable **Add to PATH** and **Set JAVA_HOME**.
3. Close and reopen your terminal, then run `javac -version` to confirm.

On Windows 10/11 you can also install it with one command:

```
winget install EclipseAdoptium.Temurin.25.JDK
```

On macOS or Linux, use your package manager (for example `brew install --cask temurin` or `sudo apt install openjdk-25-jdk`), or the installer from adoptium.net.

## How to run

1. Clone or download this repository.
2. Open a terminal in the repository's root folder
3. Compile and run:

```
javac *.java
java Pakupaku
```

## Controls

| Key | Action |
|-----|--------|
| `W` / `↑` | Move up |
| `S` / `↓` | Move down |
| `A` / `←` | Move left |
| `D` / `→` | Move right |

Pac-Man keeps moving until he hits a wall. Press a direction early and he will turn at the next opening.

## Troubleshooting

- **`'javac' is not recognized`**: you only have a JRE, or the JDK isn't on your PATH. Install a JDK (see above) and reopen your terminal.
- **`invalid source release` or errors about `_`**: your Java is older than 22. Install a newer JDK.
- **Sound files not found**: you are not running from the repository root.
