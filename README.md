# GitPix

GitPix is a native Android app for code editing, GitHub repository management, virtual GitPix domains, and cloud projects.

## Implemented in the Android app
- Kotlin + Jetpack Compose native interface
- Light/dark appearance follows Android system settings
- Local code editor for Python, Kotlin, Java, HTML, JavaScript, CSS, XML, C#, C++, Gradle, and JSON
- Firefox XPI packaging from editor files, with manifest validation and Android save-location picker
- Internal virtual-domain browser for `.git`, `.com`, `.fi`, and `.log` names; all external network navigation and requests are blocked
- Supabase email/password sign-up and sign-in
- Cloud project creation/listing and text-file create, read, update, and delete with row-level security
- GitHub repository listing/creation and file read/write
- GitHub Actions dispatch and build-status display for repositories that contain `android.yml` or `package-xpi.yml`
- Authenticated AI coding chat backed by Cloudflare Workers AI (Kimi K2.7 Code)

## Supabase
Project URL: `https://xlhtmoegjbeomtodwmei.supabase.co`

The database contains `gitpix_profiles`, `gitpix_projects`, `gitpix_project_members`, and `gitpix_files`. Row-level security restricts access by project ownership and membership. The Android app includes only the publishable key.

## AI assistant
The `gitpix-ai` Worker is deployed on Cloudflare Workers and uses a Workers AI binding. It validates the Supabase access token against Supabase Auth before running inference and applies a basic per-user rate limit. Endpoint: `https://gitpix-ai.fatemehbehoftadeh344.workers.dev`.

## GitHub builds
The GitHub screen can dispatch workflows in a selected repository:
- `android.yml` for APK builds
- `package-xpi.yml` for Firefox extension packaging

The token needs repository access and Actions write permission to dispatch workflows. It is held in app memory only. XPI packaging requires a valid root `manifest.json`.

## Storage status
Text project files currently sync through the Supabase database. The requested 2 GB object-storage service still needs Cloudflare R2 enabled on the Cloudflare account. No paid storage subscription was enabled automatically.

## Build the GitPix APK
The `Build GitPix APK` GitHub Actions workflow builds the native Android project and uploads the debug APK as an artifact when the build succeeds.
