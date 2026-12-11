markdown
## Firebase setup (required to build)

`app/google-services.json` is not included in this repository.
To run the app:

1. Go to https://console.firebase.google.com and create a new project.
2. Click **Add app → Android** and enter the package name:
   `com.example.quizspark`
3. Download `google-services.json` and place it in the `app/` folder.
4. In the Firebase console:
   - Firestore Database → Create database (production mode)
   - Rules tab → replace the contents with `firestore.rules` from this repo → **Publish**
   - Authentication → Sign-in method → enable **Anonymous**
5. In Android Studio, click **Sync Project with Gradle Files**, then run the app.