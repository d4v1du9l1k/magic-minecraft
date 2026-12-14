# Magic Mod – Fabric 1.21.1

This is the supplied Magic Mod source project with a Gradle build configuration added. The original Java source, mod metadata, language files, model and texture are kept unchanged.

## Build online with GitHub Actions

1. Create a GitHub repository and upload the contents of this folder (not the enclosing folder).
2. Open the repository's **Actions** tab.
3. Select **Build Fabric mod** and click **Run workflow** (or push to the `main` branch).
4. When the run finishes, open it and download the artifact named `magicmod-fabric-1.21.1`.
5. Put the downloaded `.jar` in your Minecraft `mods` folder. Use Minecraft 1.21.1, Fabric Loader and Fabric API.

## Build locally (optional)

Requires JDK 21 and Gradle 8.10.2. From this folder run:

```bash
gradle build
```

The resulting JAR is in `build/libs/`.
