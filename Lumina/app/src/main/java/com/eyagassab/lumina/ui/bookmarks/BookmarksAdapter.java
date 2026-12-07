package com.eyagassab.lumina.ui.bookmarks;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eyagassab.lumina.data.Concept;
import com.eyagassab.lumina.databinding.ItemBookmarkBinding;
import com.eyagassab.lumina.ui.haptics.HapticFeedbackHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur affichant la liste des concepts sauvegardés en favoris.
 */
public class BookmarksAdapter extends RecyclerView.Adapter<BookmarksAdapter.BookmarkViewHolder> {

    public interface OnRemoveBookmarkListener {
        void onRemoveBookmark(@NonNull Concept concept);
    }

    private final List<Concept> bookmarks = new ArrayList<>();
    private final OnRemoveBookmarkListener removeListener;
    private final HapticFeedbackHelper hapticHelper;

    public BookmarksAdapter(
            @NonNull OnRemoveBookmarkListener removeListener,
            @NonNull HapticFeedbackHelper hapticHelper
    ) {
        this.removeListener = removeListener;
        this.hapticHelper = hapticHelper;
    }

    public void setBookmarks(List<Concept> newBookmarks) {
        this.bookmarks.clear();
        if (newBookmarks != null) {
            this.bookmarks.addAll(newBookmarks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookmarkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookmarkBinding binding = ItemBookmarkBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BookmarkViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookmarkViewHolder holder, int position) {
        Concept concept = bookmarks.get(position);
        holder.binding.tvBookmarkTitle.setText(concept.getTitle());
        holder.binding.tvBookmarkTldr.setText(concept.getTldr());
        holder.binding.tvBookmarkPractice.setText(concept.getPractice());
        holder.binding.btnRemoveBookmark.setOnClickListener(v -> {
            hapticHelper.performDoubleTapFeedback(v);
            removeListener.onRemoveBookmark(concept);
        });
    }

    @Override
    public int getItemCount() {
        return bookmarks.size();
    }

    static class BookmarkViewHolder extends RecyclerView.ViewHolder {
        final ItemBookmarkBinding binding;

        BookmarkViewHolder(@NonNull ItemBookmarkBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
