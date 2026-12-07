package com.eyagassab.lumina;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.eyagassab.lumina.data.ConceptRepository;
import com.eyagassab.lumina.sync.SyncScheduler;
import com.eyagassab.lumina.ui.bookmarks.BookmarksFragment;
import com.eyagassab.lumina.ui.feed.CardAdapter;
import com.eyagassab.lumina.ui.feed.ScalePageTransformer;
import com.eyagassab.lumina.ui.haptics.HapticFeedbackHelper;

import java.net.URI;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String PERMISSION_ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final String BOOKMARKS_BACK_STACK = "bookmarks";

    private ExecutorService dbExecutor;
    private ActivityResultLauncher<String> localNetworkPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbExecutor = Executors.newSingleThreadExecutor();
        ConceptRepository repository = new ConceptRepository(this);
        HapticFeedbackHelper hapticHelper = new HapticFeedbackHelper();

        CardAdapter adapter = new CardAdapter(
                Collections.emptyList(),
                (concept, newState) -> dbExecutor.execute(() -> repository.setBookmarkedBlocking(concept.getId(), newState)),
                hapticHelper
        );

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(adapter);
        viewPager.setPageTransformer(new ScalePageTransformer());
        viewPager.registerOnPageChangeCallback(
                new HapticFeedbackHelper.SwipeHapticPageCallback(() -> hapticHelper.performSwipeFeedback(viewPager))
        );

        View btnBookmarks = findViewById(R.id.btnBookmarks);
        TextView tvBookmarksPill = findViewById(R.id.tvBookmarksPill);

        btnBookmarks.setOnClickListener(v -> openBookmarks());
        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            boolean showingBookmarks = getSupportFragmentManager().getBackStackEntryCount() > 0;
            btnBookmarks.setVisibility(showingBookmarks ? View.GONE : View.VISIBLE);
        });

        // Lecture 100 % locale depuis Room (Offline-First)
        repository.observeConcepts().observe(this, adapter::setConcepts);
        repository.observeBookmarks().observe(this, bookmarks -> {
            int count = bookmarks != null ? bookmarks.size() : 0;
            String baseLabel = getString(R.string.bookmarks_nav_label);
            tvBookmarksPill.setText(count > 0 ? baseLabel + " · " + count : baseLabel);
        });

        // Pré-remplissage hors-ligne si la base est vide pour éviter tout écran blanc
        dbExecutor.execute(repository::seedIfEmptyBlocking);

        localNetworkPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        SyncScheduler.syncNow(this);
                    }
                }
        );

        // Planification de la synchronisation périodique + lancement immédiat
        SyncScheduler.scheduleDailySync(this);
        triggerSyncWithPermissionCheck();
    }

    private void openBookmarks() {
        if (getSupportFragmentManager().findFragmentByTag(BOOKMARKS_BACK_STACK) != null) {
            return;
        }
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, new BookmarksFragment(), BOOKMARKS_BACK_STACK)
                .addToBackStack(BOOKMARKS_BACK_STACK)
                .commit();
    }

    private void triggerSyncWithPermissionCheck() {
        if (Build.VERSION.SDK_INT >= 37
                && isLocalNetworkHost(BuildConfig.API_BASE_URL)
                && ContextCompat.checkSelfPermission(this, PERMISSION_ACCESS_LOCAL_NETWORK)
                        != PackageManager.PERMISSION_GRANTED) {
            localNetworkPermissionLauncher.launch(PERMISSION_ACCESS_LOCAL_NETWORK);
            return;
        }
        SyncScheduler.syncNow(this);
    }

    @VisibleForTesting
    static boolean isLocalNetworkHost(String baseUrl) {
        if (baseUrl == null) {
            return false;
        }
        String host;
        try {
            host = URI.create(baseUrl).getHost();
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (host == null) {
            return false;
        }
        return "10.0.2.2".equals(host)
                || host.endsWith(".local")
                || host.startsWith("192.168.")
                || host.startsWith("10.")
                || host.matches("^172\\.(1[6-9]|2\\d|3[0-1])\\..*");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbExecutor != null) {
            dbExecutor.shutdown();
        }
    }
}