package com.eyagassab.lumina.ui.bookmarks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.eyagassab.lumina.R;
import com.eyagassab.lumina.data.Concept;
import com.eyagassab.lumina.data.ConceptRepository;
import com.eyagassab.lumina.databinding.FragmentBookmarksBinding;
import com.eyagassab.lumina.ui.haptics.HapticFeedbackHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Écran affichant la liste des concepts sauvegardés par l'utilisateur.
 */
public class BookmarksFragment extends Fragment {

    private FragmentBookmarksBinding binding;
    private ConceptRepository repository;
    private BookmarksAdapter adapter;
    private ExecutorService dbExecutor;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentBookmarksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new ConceptRepository(requireContext());
        dbExecutor = Executors.newSingleThreadExecutor();
        HapticFeedbackHelper hapticHelper = new HapticFeedbackHelper();

        adapter = new BookmarksAdapter(
                concept -> dbExecutor.execute(() -> repository.setBookmarkedBlocking(concept.getId(), false)),
                hapticHelper
        );

        binding.rvBookmarks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBookmarks.setAdapter(adapter);

        binding.btnBackFromBookmarks.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        repository.observeBookmarks().observe(getViewLifecycleOwner(), this::renderBookmarks);
    }

    private void renderBookmarks(List<Concept> bookmarks) {
        if (binding == null) {
            return;
        }
        int count = bookmarks != null ? bookmarks.size() : 0;
        adapter.setBookmarks(bookmarks);

        if (count == 0) {
            binding.tvBookmarksCount.setText(R.string.bookmarks_empty_title);
            binding.rvBookmarks.setVisibility(View.GONE);
            binding.emptyBookmarksView.setVisibility(View.VISIBLE);
        } else {
            String countText = count == 1
                    ? getString(R.string.bookmarks_count_one, count)
                    : getString(R.string.bookmarks_count_many, count);
            binding.tvBookmarksCount.setText(countText);
            binding.rvBookmarks.setVisibility(View.VISIBLE);
            binding.emptyBookmarksView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dbExecutor != null) {
            dbExecutor.shutdown();
            dbExecutor = null;
        }
        binding = null;
    }
}
