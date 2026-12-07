package com.eyagassab.lumina.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Dao
public interface ConceptDao {

    @Query("SELECT * FROM concepts ORDER BY id ASC")
    LiveData<List<Concept>> observeAllConcepts();

    @Query("SELECT * FROM concepts WHERE isBookmarked = 1 ORDER BY id ASC")
    LiveData<List<Concept>> observeBookmarkedConcepts();

    @Query("SELECT * FROM concepts ORDER BY id ASC")
    List<Concept> getAllConceptsSync();

    @Query("SELECT id FROM concepts WHERE isBookmarked = 1")
    List<Integer> getBookmarkedIdsSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Concept> concepts);

    @Query("UPDATE concepts SET isBookmarked = :bookmarked WHERE id = :id")
    void setBookmarked(int id, boolean bookmarked);

    @Query("DELETE FROM concepts WHERE isBookmarked = 0")
    void deleteUnbookmarked();

    @Query("DELETE FROM concepts")
    void deleteAll();

    /**
     * Met à jour les concepts quotidiens tout en préservant les favoris sauvegardés par l'utilisateur.
     */
    @Transaction
    default void syncConceptsPreservingBookmarks(List<Concept> incomingConcepts) {
        Set<Integer> bookmarkedIds = new HashSet<>(getBookmarkedIdsSync());
        deleteUnbookmarked();

        List<Concept> merged = new ArrayList<>(incomingConcepts.size());
        for (Concept concept : incomingConcepts) {
            boolean keepBookmark = concept.isBookmarked() || bookmarkedIds.contains(concept.getId());
            merged.add(new Concept(
                    concept.getId(),
                    concept.getTitle(),
                    concept.getTldr(),
                    concept.getPractice(),
                    keepBookmark
            ));
        }
        insertAll(merged);
    }

    @Transaction
    default void replaceAll(List<Concept> concepts) {
        deleteAll();
        insertAll(concepts);
    }

    @Query("SELECT COUNT(*) FROM concepts")
    int getCount();
}