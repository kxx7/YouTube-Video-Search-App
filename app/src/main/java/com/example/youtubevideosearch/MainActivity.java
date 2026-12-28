package com.example.youtubevideosearch;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";
    private static final int MAX_RESULTS = 10;

    private EditText searchEditText;
    private ProgressBar progressBar;
    private TextView statusText;
    private VideoAdapter videoAdapter;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchEditText = findViewById(R.id.searchEditText);
        Button searchButton = findViewById(R.id.searchButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        RecyclerView resultsRecyclerView = findViewById(R.id.resultsRecyclerView);

        videoAdapter = new VideoAdapter();
        resultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        resultsRecyclerView.setAdapter(videoAdapter);

        searchButton.setOnClickListener(view -> performSearch());
        searchEditText.setOnEditorActionListener((textView, actionId, event) -> {
            boolean isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH;
            boolean isEnterKey = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (isSearchAction || isEnterKey) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = searchEditText.getText().toString().trim();
        if (query.isEmpty()) {
            videoAdapter.submitList(new ArrayList<>());
            searchEditText.setError("Enter search text");
            searchEditText.requestFocus();
            showStatus("Type a video topic to start searching.");
            return;
        }

        searchEditText.setError(null);
        showLoading();
        executorService.execute(() -> {
            try {
                List<VideoItem> videos = fetchVideos(query);
                runOnUiThread(() -> {
                    hideLoading();
                    videoAdapter.submitList(videos);
                    if (videos.isEmpty()) {
                        showStatus("No Results Found");
                    } else {
                        statusText.setVisibility(View.GONE);
                    }
                });
            } catch (ApiKeyException exception) {
                runOnUiThread(() -> {
                    hideLoading();
                    videoAdapter.submitList(new ArrayList<>());
                    showStatus("API Key Error");
                    Toast.makeText(this, "API Key Error", Toast.LENGTH_SHORT).show();
                });
            } catch (IOException exception) {
                runOnUiThread(() -> {
                    hideLoading();
                    videoAdapter.submitList(new ArrayList<>());
                    showStatus("Check your internet connection and try again.");
                    Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    hideLoading();
                    videoAdapter.submitList(new ArrayList<>());
                    showStatus("Something went wrong. Please try again.");
                    Toast.makeText(this, "Search Error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private List<VideoItem> fetchVideos(String query) throws Exception {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
        String apiUrl = "https://www.googleapis.com/youtube/v3/search"
                + "?part=snippet"
                + "&type=video"
                + "&q=" + encodedQuery
                + "&maxResults=" + MAX_RESULTS
                + "&key=" + API_KEY;

        HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(15000);

        int responseCode = connection.getResponseCode();
        InputStream stream = responseCode >= 200 && responseCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
        String response = readStream(stream);
        connection.disconnect();

        if (responseCode == 400 || responseCode == 403) {
            throw new ApiKeyException(response);
        }
        if (responseCode < 200 || responseCode >= 300) {
            throw new IOException(response);
        }

        JSONObject root = new JSONObject(response);
        JSONArray items = root.optJSONArray("items");
        List<VideoItem> videos = new ArrayList<>();
        if (items == null) {
            return videos;
        }

        for (int i = 0; i < items.length(); i++) {
            JSONObject snippet = items.getJSONObject(i).getJSONObject("snippet");
            JSONObject thumbnails = snippet.getJSONObject("thumbnails");
            String thumbnailUrl = thumbnails.has("medium")
                    ? thumbnails.getJSONObject("medium").getString("url")
                    : thumbnails.getJSONObject("default").getString("url");

            videos.add(new VideoItem(
                    snippet.optString("title", "Untitled video"),
                    snippet.optString("description", "No description available."),
                    snippet.optString("publishedAt", ""),
                    snippet.optString("channelTitle", "Unknown channel"),
                    thumbnailUrl
            ));
        }
        return videos;
    }

    private String readStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        String line;
        while ((line = reader.readLine()) != null) {
            builder.append(line);
        }
        reader.close();
        return builder.toString();
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setVisibility(View.GONE);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    private void showStatus(String message) {
        statusText.setText(message);
        statusText.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }

    private static class ApiKeyException extends Exception {
        ApiKeyException(String message) {
            super(message);
        }
    }
}