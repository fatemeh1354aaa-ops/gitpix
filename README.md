# GitPix

GitPix is a native Android starter app for managing code projects.

## Current version
- Kotlin + Jetpack Compose
- Light/dark appearance follows the Android system
- Initial dashboard for repositories and planned tools
- GitHub Actions workflow for building a debug APK

## Build the APK
Open the **Actions** tab, choose **Build GitPix APK**, and run the workflow. It also runs automatically when changes are pushed to `main`. Download the APK from the run's **Artifacts** section.

## Security
Never commit API keys, access tokens, passwords, or signing secrets. Store sensitive values in GitHub Actions Secrets or a secure backend. This repository is public.
