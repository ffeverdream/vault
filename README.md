# Vault Client (Fabric mod for Minecraft 26.2)

Client-side only. Needs Fabric Loader 0.20.1+, Fabric API 0.161+26.2 and Java 25.

Keys: M opens the menu. C toggles auto clutch (ignored while any screen, including chat, is open).

## Build

1. Put everything in this folder in a GitHub repository.
2. Add the workflow (a visible copy is in `workflow-copy/build.yml`): in GitHub choose Add file > Create new file,
   name it `.github/workflows/build.yml`, paste the contents, commit.
3. Open the Actions tab, run "build", and download the `vaultclient-jar` artifact.
4. Put `vaultclient-1.0.0.jar` (not the `-sources` one) in your instance's mods folder, next to Fabric API.

No Gradle wrapper is included: the workflow installs Gradle 9.8.2 itself.

## Status

Written against Fabric's own compiled 26.2 reference code and test mods. Not yet compiled or run.
