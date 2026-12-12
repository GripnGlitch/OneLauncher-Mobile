package org.polyfrost.oneclient.mobile;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class MainActivity extends Activity {
    private static final String PREFERENCES = "mobile_preferences";
    private static final String KEY_DARK_THEME = "dark_theme";
    private static final String KEY_TAP_TARGET_DP = "tap_target_dp";
    private static final String KEY_SCREEN = "screen";
    private static final String KEY_QUERY = "query";
    private static final String MODRINTH_SEARCH_URL = "https://api.modrinth.com/v2/search";
    private static final int DEFAULT_TAP_TARGET_DP = 52;
    private static final int MIN_TAP_TARGET_DP = 48;
    private static final int MAX_TAP_TARGET_DP = 72;
    private static final int SCREEN_HOME = 0;
    private static final int SCREEN_EXPLORE = 1;
    private static final int SCREEN_FEATURES = 2;
    private static final int SCREEN_SETTINGS = 3;

    private final List<MigrationFeature> features = Arrays.asList(
            new MigrationFeature("Accounts and authentication",
                    "Microsoft sign-in and Minecraft account management use the desktop client's OAuth and secure account store.",
                    "Not ported"),
            new MigrationFeature("Instances and profiles",
                    "Create, import, edit, copy, export, reset and remove desktop game instances.",
                    "Not ported"),
            new MigrationFeature("Content browser and downloads",
                    "Android can search public Modrinth listings and open project pages. Installing packages and importing modpacks are not implemented.",
                    "Partial: read-only Modrinth search"),
            new MigrationFeature("Java runtimes and game launch",
                    "Install desktop Java runtimes, prepare native game libraries and start or monitor Minecraft.",
                    "Not ported"),
            new MigrationFeature("Instance tools",
                    "Manage mods, shaders, textures, worlds, datapacks, screenshots and game logs.",
                    "Not ported"),
            new MigrationFeature("Settings",
                    "The mobile app provides its own local theme and touch-target preferences. Desktop launcher settings are not synchronized.",
                    "Partial: mobile-only preferences"),
            new MigrationFeature("Wardrobe and player rendering",
                    "Desktop cosmetic previews use the plusrenderer and Skia rendering stack.",
                    "Not ported"),
            new MigrationFeature("Chat, sync and sharing",
                    "Desktop chat, invites, cloud sync and sharing depend on desktop launcher state and integrations.",
                    "Not ported"),
            new MigrationFeature("Analytics, updates and diagnostics",
                    "Desktop statistics, updater, process diagnostics, crash reporting and debug screens.",
                    "Not ported"),
            new MigrationFeature("Desktop input and file workflows",
                    "Keyboard shortcuts, file dialogs, clipboard actions, drag/drop, process controls and OS integrations.",
                    "Replaced only for companion navigation"));

    private SharedPreferences preferences;
    private LinearLayout content;
    private int currentScreen = SCREEN_HOME;
    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Future<?> activeSearch;
    private volatile HttpURLConnection activeConnection;
    private int searchRequestId;
    private String lastQuery = "";
    private LinearLayout searchResults;
    private ProgressBar searchProgress;
    private TextView searchMessage;
    private Button searchButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferences = getSharedPreferences(PREFERENCES, MODE_PRIVATE);
        setTheme(preferences.getBoolean(KEY_DARK_THEME, false)
                ? R.style.AppTheme_Dark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        content = findViewById(R.id.screen_content);
        if (getResources().getConfiguration().screenWidthDp >= 720) {
            FrameLayout.LayoutParams contentParams =
                    (FrameLayout.LayoutParams) content.getLayoutParams();
            contentParams.width = dp(680);
            contentParams.gravity = Gravity.CENTER_HORIZONTAL;
            content.setLayoutParams(contentParams);
        }
        if (savedInstanceState != null) {
            currentScreen = savedInstanceState.getInt(KEY_SCREEN, SCREEN_HOME);
            lastQuery = savedInstanceState.getString(KEY_QUERY, "");
        }
        findViewById(R.id.nav_home).setOnClickListener(view -> showScreen(SCREEN_HOME));
        findViewById(R.id.nav_explore).setOnClickListener(view -> showScreen(SCREEN_EXPLORE));
        findViewById(R.id.nav_features).setOnClickListener(view -> showScreen(SCREEN_FEATURES));
        findViewById(R.id.nav_settings).setOnClickListener(view -> showScreen(SCREEN_SETTINGS));
        applyTapTargetSize(findViewById(R.id.navigation));
        showScreen(currentScreen);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(KEY_SCREEN, currentScreen);
        outState.putString(KEY_QUERY, lastQuery);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        searchRequestId++;
        if (activeSearch != null) {
            activeSearch.cancel(true);
        }
        HttpURLConnection connection = activeConnection;
        if (connection != null) {
            connection.disconnect();
        }
        networkExecutor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (currentScreen != SCREEN_HOME) {
            showScreen(SCREEN_HOME);
        } else {
            super.onBackPressed();
        }
    }

    private void showScreen(int screen) {
        currentScreen = screen;
        content.removeAllViews();
        if (screen == SCREEN_FEATURES) {
            renderFeatures();
        } else if (screen == SCREEN_SETTINGS) {
            renderSettings();
        } else if (screen == SCREEN_EXPLORE) {
            renderExplore();
        } else {
            renderHome();
        }
    }

    private void renderHome() {
        addHeading("OneClient for Android", "A native companion, built for touch.");
        addCard("Important: desktop launcher not available",
                "This app does not install or launch Minecraft Java Edition. The existing OneClient is a desktop Rust launcher built around desktop Java, native game libraries and operating-system process APIs. Android support for that stack is not provided by this repository.");
        addCard("What works here",
                "Browse the audited feature inventory, adjust this app's appearance and tap-target size, and open official OneClient project pages.");
        addActionButton("OneClient project", "https://polyfrost.org/projects/oneclient");
        addActionButton("Desktop releases", "https://github.com/Polyfrost/OneLauncher/releases/latest");
        addText("Feature status", 18, true, marginTop(8));
        addCard("Desktop feature parity",
                "The Android app is a companion prototype. Desktop authentication, game management and integrations remain unported. Open Features for the full inventory and migration status.");
        Button featuresButton = actionButton("Review feature inventory",
                view -> showScreen(SCREEN_FEATURES));
        content.addView(featuresButton, cardLayoutParams());
    }

    private void renderFeatures() {
        addHeading("Feature inventory", "Status of the original desktop launcher features.");
        addCard("Status key",
                "Not ported means the Android companion does not provide that feature. A mobile-only preference does not change or synchronize desktop settings.");
        for (MigrationFeature feature : features) {
            addCard(feature.title + " · " + feature.status, feature.summary);
        }
        addText("The detailed source mapping and platform limitations are documented in ANDROID_MIGRATION.md in the repository.",
                14, false, marginTop(8));
    }

    private void renderExplore() {
        addHeading("Explore Modrinth", "Search public Minecraft projects from a native Android screen.");
        addCard("Read-only browsing",
                "Search uses Modrinth's public API. This companion does not download, install, or modify game files.");

        EditText queryInput = new EditText(this);
        queryInput.setSingleLine(true);
        queryInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        queryInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        queryInput.setHint("Search mods and modpacks");
        queryInput.setContentDescription("Search public Modrinth projects");
        queryInput.setText(lastQuery);
        content.addView(queryInput, marginTop(8));
        searchButton = actionButton("Search", view -> submitSearch(queryInput));
        content.addView(searchButton, cardLayoutParams());
        queryInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                submitSearch(queryInput);
                return true;
            }
            return false;
        });

        searchProgress = new ProgressBar(this);
        searchProgress.setIndeterminate(true);
        searchProgress.setVisibility(View.GONE);
        content.addView(searchProgress, marginTop(12));
        searchMessage = text("", 14, false);
        content.addView(searchMessage, marginTop(8));
        searchResults = new LinearLayout(this);
        searchResults.setOrientation(LinearLayout.VERTICAL);
        content.addView(searchResults);
        if (!lastQuery.isEmpty()) {
            submitSearch(queryInput);
        }
    }

    private void submitSearch(EditText queryInput) {
        String query = queryInput.getText().toString().trim();
        if (query.isEmpty()) {
            queryInput.setError("Enter a search term.");
            queryInput.requestFocus();
            return;
        }
        lastQuery = query;
        InputMethodManager inputManager =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (inputManager != null) {
            inputManager.hideSoftInputFromWindow(queryInput.getWindowToken(), 0);
        }
        beginSearch(query);
    }

    private void beginSearch(String query) {
        int requestId = ++searchRequestId;
        if (activeSearch != null) {
            activeSearch.cancel(true);
        }
        HttpURLConnection previousConnection = activeConnection;
        if (previousConnection != null) {
            previousConnection.disconnect();
        }
        searchResults.removeAllViews();
        searchMessage.setText("Searching Modrinth…");
        searchProgress.setVisibility(View.VISIBLE);
        searchButton.setEnabled(false);

        activeSearch = networkExecutor.submit(() -> {
            List<SearchResult> results = null;
            String failure = null;
            try {
                results = searchModrinth(query);
            } catch (IOException | JSONException exception) {
                failure = "Search failed. Check your connection and try again.";
            }
            List<SearchResult> completedResults = results;
            String completedFailure = failure;
            mainHandler.post(() -> {
                if (requestId != searchRequestId || isFinishing() || isDestroyed()
                        || currentScreen != SCREEN_EXPLORE) {
                    return;
                }
                searchProgress.setVisibility(View.GONE);
                searchButton.setEnabled(true);
                if (completedFailure != null) {
                    searchMessage.setText(completedFailure);
                    return;
                }
                if (completedResults.isEmpty()) {
                    searchMessage.setText("No matching projects found.");
                    return;
                }
                searchMessage.setText("Found " + completedResults.size() + " projects.");
                for (SearchResult result : completedResults) {
                    addSearchResult(result);
                }
            });
        });
    }

    private List<SearchResult> searchModrinth(String query) throws IOException, JSONException {
        Uri requestUri = Uri.parse(MODRINTH_SEARCH_URL).buildUpon()
                .appendQueryParameter("limit", "20")
                .appendQueryParameter("query", query)
                .build();
        HttpURLConnection connection = (HttpURLConnection) new URL(requestUri.toString())
                .openConnection();
        activeConnection = connection;
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        connection.setUseCaches(true);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent",
                "OneClient-Mobile/0.1.0 (https://github.com/Polyfrost/OneLauncher)");
        try {
            int statusCode = connection.getResponseCode();
            if (statusCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("Modrinth returned HTTP " + statusCode);
            }
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                    if (body.length() > 1_000_000) {
                        throw new IOException("Modrinth response exceeded the size limit");
                    }
                }
            }

            JSONArray hits = new JSONObject(body.toString()).getJSONArray("hits");
            List<SearchResult> results = new ArrayList<>();
            for (int i = 0; i < hits.length(); i++) {
                JSONObject hit = hits.getJSONObject(i);
                String slug = hit.optString("slug", "");
                String type = hit.optString("project_type", "");
                String projectUrl = ModrinthProject.projectUrl(type, slug);
                if (projectUrl == null) {
                    continue;
                }
                results.add(new SearchResult(
                        hit.optString("title", "Untitled project"),
                        hit.optString("description", ""),
                        hit.optString("author", "Unknown author"),
                        hit.optLong("downloads", 0),
                        projectUrl));
            }
            return results;
        } finally {
            connection.disconnect();
            if (activeConnection == connection) {
                activeConnection = null;
            }
        }
    }

    private void addSearchResult(SearchResult result) {
        addCardTo(searchResults, result.title,
                result.summary + "\nBy " + result.author + " · "
                        + NumberFormat.getInstance().format(result.downloads) + " downloads");
        Button openButton = actionButton("Open project on Modrinth",
                view -> openExternal(result.url));
        searchResults.addView(openButton, cardLayoutParams());
    }

    private void renderSettings() {
        addHeading("Settings", "Preferences are stored on this device only.");

        LinearLayout themeRow = new LinearLayout(this);
        themeRow.setGravity(Gravity.CENTER_VERTICAL);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView themeLabel = text("Dark appearance", 16, true);
        themeRow.addView(themeLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Switch darkSwitch = new Switch(this);
        darkSwitch.setContentDescription("Toggle dark appearance");
        darkSwitch.setChecked(preferences.getBoolean(KEY_DARK_THEME, false));
        themeRow.addView(darkSwitch);
        addCustomCard(themeRow);
        darkSwitch.setOnCheckedChangeListener((CompoundButton button, boolean checked) -> {
            preferences.edit().putBoolean(KEY_DARK_THEME, checked).apply();
            recreate();
        });

        addText("Tap target size", 18, true, marginTop(12));
        addText("Adjust the minimum height of buttons in this companion. This does not configure in-game controls.",
                14, false, marginTop(4));
        TextView sizeValue = text("", 15, true);
        int initialSize = clampTapTarget(preferences.getInt(
                KEY_TAP_TARGET_DP, DEFAULT_TAP_TARGET_DP));
        sizeValue.setText(initialSize + " dp");
        content.addView(sizeValue, marginTop(12));

        SeekBar sizeSlider = new SeekBar(this);
        sizeSlider.setMax(MAX_TAP_TARGET_DP - MIN_TAP_TARGET_DP);
        sizeSlider.setProgress(initialSize - MIN_TAP_TARGET_DP);
        sizeSlider.setContentDescription("Minimum button height in dp");
        content.addView(sizeSlider, marginTop(4));
        sizeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int size = MIN_TAP_TARGET_DP + progress;
                sizeValue.setText(size + " dp");
                if (fromUser) {
                    preferences.edit().putInt(KEY_TAP_TARGET_DP, size).apply();
                    applyTapTargetSize(findViewById(R.id.navigation));
                    applyTapTargetSize(content);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        addCard("Privacy",
                "This prototype stores only its appearance and tap-target preferences locally. It does not request account credentials or Android storage permissions.");
    }

    private void addHeading(String title, String subtitle) {
        TextView heading = text(title, 24, true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            heading.setAccessibilityHeading(true);
        }
        content.addView(heading, marginTop(8));
        TextView description = text(subtitle, 15, false);
        content.addView(description, marginTop(4));
    }

    private void addText(String value, int sizeSp, boolean bold, LinearLayout.LayoutParams params) {
        content.addView(text(value, sizeSp, bold), params);
    }

    private TextView text(String value, int sizeSp, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(resolveThemeColor(android.R.attr.textColorPrimary));
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        view.setLineSpacing(dp(2), 1.0f);
        return view;
    }

    private void addCard(String title, String body) {
        addCardTo(content, title, body);
    }

    private void addCardTo(LinearLayout parent, String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.addView(text(title, 17, true));
        TextView description = text(body, 14, false);
        LinearLayout.LayoutParams bodyParams = marginTop(8);
        card.addView(description, bodyParams);
        addCustomCard(parent, card);
    }

    private void addCustomCard(View child) {
        addCustomCard(content, child);
    }

    private void addCustomCard(LinearLayout parent, View child) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(resolveThemeColor(android.R.attr.colorBackground) ^ 0x00101010);
        background.setCornerRadius(dp(14));
        card.setBackground(background);
        card.addView(child, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(card, cardLayoutParams());
    }

    private void addActionButton(String label, String url) {
        Button button = actionButton(label, view -> openExternal(url));
        content.addView(button, cardLayoutParams());
    }

    private Button actionButton(String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(listener);
        button.setMinimumHeight(dp(currentTapTarget()));
        return button;
    }

    private void openExternal(String rawUrl) {
        Uri uri = Uri.parse(rawUrl);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            Toast.makeText(this, "Only secure project links can be opened.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "No browser is available to open this link.", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyTapTargetSize(View view) {
        int minimumHeight = dp(currentTapTarget());
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyTapTargetSize(group.getChildAt(i));
            }
        } else if (view instanceof Button) {
            view.setMinimumHeight(minimumHeight);
        }
    }

    private int currentTapTarget() {
        return clampTapTarget(preferences.getInt(KEY_TAP_TARGET_DP, DEFAULT_TAP_TARGET_DP));
    }

    static int clampTapTarget(int value) {
        return Math.max(MIN_TAP_TARGET_DP, Math.min(MAX_TAP_TARGET_DP, value));
    }

    private int resolveThemeColor(int attribute) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(attribute, value, true);
        if (value.resourceId != 0) {
            ColorStateList colors = getResources().getColorStateList(value.resourceId, getTheme());
            return colors.getDefaultColor();
        }
        return value.data;
    }

    private LinearLayout.LayoutParams cardLayoutParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(12);
        return params;
    }

    private LinearLayout.LayoutParams marginTop(int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topDp);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class SearchResult {
        final String title;
        final String summary;
        final String author;
        final long downloads;
        final String url;

        SearchResult(String title, String summary, String author, long downloads, String url) {
            this.title = title;
            this.summary = summary;
            this.author = author;
            this.downloads = downloads;
            this.url = url;
        }
    }
}
