📱 YouTube Video Search App
An Android application that interacts with the YouTube Data API v3 to search and display video results efficiently.
✨ Features
· Search Functionality: Enter any query to search for videos on YouTube.
· Structured Results: Displays video title, channel title, description, publish time, and thumbnail.
· Image Loading: Uses Glide for smooth image loading and thumbnail caching.
· Loading Feedback: Displays a ProgressBar while fetching data from the API.
· Error Handling: Handles cases like empty input, network errors, and no results gracefully.
🛠️ Tech Stack & Libraries
· Language: Kotlin / Java
· UI Components: RecyclerView, EditText, ProgressBar
· Networking: Retrofit / OkHttp (YouTube API v3 integration)
· Image Loading: Glide
🚀 Setup & Installation
Clone the repository:
git clone <repository-url>
Open in Android Studio:
· Launch Android Studio, select Open, and choose the cloned project directory.
API Key Setup:
· Obtain a YouTube Data API v3 key from the Google Cloud Console.
· Add the API key to your project configuration before running network requests.
Build & Run:
· Sync the project with Gradle files.
· Run the application on an Emulator or a physical device.
📂 Project Structure
├── app/
│   ├── src/main/java/          # Application source code
│   ├── src/main/res/           # Layouts, resources, and assets
│   └── build.gradle            # Module-level Gradle configuration
├── build.gradle                # Project-level Gradle configuration
└── settings.gradle             # Gradle settings
🧪 How It Works
The user enters a search query in the EditText field.
A ProgressBar appears while the request is in progress.
The app sends a request to the YouTube Data API v3 using Retrofit/OkHttp.
The response is parsed and displayed in a RecyclerView, where each item shows the video's title, channel, description, publish date, and thumbnail.
Thumbnails are loaded asynchronously and cached using Glide.
Errors (empty input, no results, network failures) are handled with appropriate user feedback.
👤 Project Info
· Course: Mobile App Development 2
· Instructor: Ibrahim O. Kaware
📄 License
This project is developed for educational purposes as part of the Mobile App Development 2 course.
