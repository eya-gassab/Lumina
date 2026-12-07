package com.eyagassab.lumina;

import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.eyagassab.lumina.data.ConceptRepository;
import com.eyagassab.lumina.sync.SyncScheduler;
import com.eyagassab.lumina.ui.feed.CardAdapter;
import com.eyagassab.lumina.ui.feed.ScalePageTransformer;

import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String PERMISSION_ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK";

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

        CardAdapter adapter = new CardAdapter(Collections.emptyList());
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(adapter);
        viewPager.setPageTransformer(new ScalePageTransformer());

        // Lecture 100 % locale depuis Room (Offline-First)
        ConceptRepository repository = new ConceptRepository(this);
        repository.observeConcepts().observe(this, adapter::setConcepts);

        // Pré-remplissage hors-ligne si la base est vide pour éviter tout écran blanc
        dbExecutor = Executors.newSingleThreadExecutor();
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

    private static boolean isLocalNetworkHost(String baseUrl) {
        String host = Uri.parse(baseUrl).getHost();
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