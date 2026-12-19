# GitPix

GitPix is a native Android app for managing code projects, virtual GitPix domains, cloud files, and GitHub repositories.

## Implemented
- Kotlin + Jetpack Compose Android app
- Light/dark appearance follows Android system settings
- Local code editor with file creation and local save
- Internal virtual-domain browser restricted to `.git`, `.com`, `.fi`, and `.log`
- Supabase email/password account flow
- Cloud project creation and listing
- Cloud file browsing, creation, update, and deletion with row-level security
- GitHub repository listing and creation
- GitHub file read/write through a user-provided Personal Access Token (kept in memory only)

## Supabase
The app uses the GitPix Supabase project in the Asia-Pacific region. Its database schema is applied through a migration and uses row-level security. The app contains only the Supabase publishable key; no service-role key is included.

## GitHub connection
Create a GitHub Personal Access Token with the repository permissions you need, then paste it into the GitHub screen. The token is not written to app storage and is cleared when you disconnect or close the app. Do not share your token.

## Cloud storage
The Supabase database stores project metadata and text files. The planned 2 GB object-storage service requires enabling Cloudflare R2 on the account before its bucket and Worker integration can be deployed.

## Build the APK
Open the **Actions** tab, choose **Build GitPix APK**, and run the workflow. It also runs automatically when changes are pushed to `main`. Download the APK from the run's **Artifacts** section.

## Security
Never commit personal access tokens, passwords, service-role keys, or Cloudflare secrets. Keep private credentials in secure app memory or backend secrets.
