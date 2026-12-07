package com.eyagassab.lumina.ui.feed;

import android.annotation.SuppressLint;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.eyagassab.lumina.R;
import com.eyagassab.lumina.data.Concept;
import com.eyagassab.lumina.databinding.ItemCardBinding;
import com.eyagassab.lumina.ui.haptics.HapticFeedbackHelper;

import java.util.ArrayList;
import java.util.List;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {

    public interface OnBookmarkToggleListener {
        void onToggleBookmark(@NonNull Concept concept, boolean newBookmarkedState);
    }

    private final List<Concept> concepts = new ArrayList<>();
    @Nullable
    private final OnBookmarkToggleListener bookmarkToggleListener;
    private final HapticFeedbackHelper hapticHelper;

    public CardAdapter(List<Concept> initialConcepts) {
        this(initialConcepts, null, new HapticFeedbackHelper());
    }

    public CardAdapter(
            List<Concept> initialConcepts,
            @Nullable OnBookmarkToggleListener bookmarkToggleListener,
            @NonNull HapticFeedbackHelper hapticHelper
    ) {
        if (initialConcepts != null) {
            this.concepts.addAll(initialConcepts);
        }
        this.bookmarkToggleListener = bookmarkToggleListener;
        this.hapticHelper = hapticHelper;
    }

    public void setConcepts(List<Concept> newConcepts) {
        this.concepts.clear();
        if (newConcepts != null) {
            this.concepts.addAll(newConcepts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCardBinding binding = ItemCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CardViewHolder(binding);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        Concept concept = concepts.get(position);
        holder.binding.tvConcept.setText(concept.getTitle());
        holder.binding.tvTldr.setText(concept.getTldr());
        holder.binding.tvPractice.setText(concept.getPractice());

        bindBookmarkVisualState(holder.binding, concept.isBookmarked());

        View.OnClickListener toggleAction = view -> triggerBookmarkToggle(holder.binding, concept, view);
        holder.binding.btnBookmark.setOnClickListener(toggleAction);

        GestureDetector gestureDetector = new GestureDetector(
                holder.itemView.getContext(),
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDoubleTap(@NonNull MotionEvent e) {
                        triggerBookmarkToggle(holder.binding, concept, holder.itemView);
                        return true;
                    }
                }
        );

        holder.binding.cardRoot.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void triggerBookmarkToggle(
            @NonNull ItemCardBinding binding,
            @NonNull Concept concept,
            @NonNull View feedbackSource
    ) {
        hapticHelper.performDoubleTapFeedback(feedbackSource);
        binding.btnBookmark.animate()
                .scaleX(1.25f)
                .scaleY(1.25f)
                .setDuration(110)
                .withEndAction(() -> binding.btnBookmark.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(110)
                        .start())
                .start();

        if (bookmarkToggleListener != null) {
            bookmarkToggleListener.onToggleBookmark(concept, !concept.isBookmarked());
        }
    }

    private static void bindBookmarkVisualState(@NonNull ItemCardBinding binding, boolean bookmarked) {
        binding.btnBookmark.setImageResource(
                bookmarked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
        );
        binding.tvBookmarkHint.setText(
                bookmarked ? R.string.bookmark_saved_label : R.string.hint_double_tap
        );
    }

    @Override
    public int getItemCount() {
        return concepts.size();
    }

    static class CardViewHolder extends RecyclerView.ViewHolder {
        final ItemCardBinding binding;

        CardViewHolder(@NonNull ItemCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}