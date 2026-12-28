# YouTube Video Search App

Android assignment project for searching YouTube videos using the YouTube Data API and showing the results in a RecyclerView.

## Features

- Search input with a Search button and keyboard search action.
- YouTube Data API request using the assignment API key.
- RecyclerView results list.
- Each result shows:
  - Video title
  - Description
  - Publish time
  - Channel title
  - Thumbnail image loaded with Glide
- ProgressBar while loading.
- Error handling for empty input, network/API failures, and no results.
- Optional sorting by relevance, date, view count, or rating.

## Setup

1. Open this folder in Android Studio.
2. Let Android Studio sync Gradle dependencies.
3. Run the app on an emulator or Android device with internet access.

The API key is stored in `MainActivity.java` as required by the assignment. For a real public app, restrict the API key in Google Cloud Console before publishing.

## Files To Check

- `app/src/main/java/com/example/youtubevideosearch/MainActivity.java`
- `app/src/main/java/com/example/youtubevideosearch/VideoAdapter.java`
- `app/src/main/java/com/example/youtubevideosearch/VideoItem.java`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/layout/item_video.xml`

## Walkthrough Video Checklist

For the required 3-5 minute video:

1. Launch the app.
2. Search for a topic, for example `android tutorial`.
3. Show the loading indicator.
4. Scroll through RecyclerView results.
5. Change the sorting option and search again.
6. Try an empty search to show validation.
7. Briefly explain the source files and API usage.
