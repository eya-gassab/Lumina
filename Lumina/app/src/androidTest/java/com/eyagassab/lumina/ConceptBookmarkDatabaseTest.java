package com.eyagassab.lumina;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.eyagassab.lumina.data.Concept;
import com.eyagassab.lumina.data.ConceptDao;
import com.eyagassab.lumina.data.LuminaDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ConceptBookmarkDatabaseTest {

    private LuminaDatabase db;
    private ConceptDao dao;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, LuminaDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.conceptDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void setBookmarked_updatesBookmarkedIdsAndState() {
        dao.insertAll(Arrays.asList(
                new Concept(1, "Rasoir d'Ockham", "TLDR 1", "Practice 1"),
                new Concept(2, "Loi de Parkinson", "TLDR 2", "Practice 2")
        ));

        dao.setBookmarked(2, true);
        assertEquals(Collections.singletonList(2), dao.getBookmarkedIdsSync());

        dao.setBookmarked(2, false);
        assertTrue(dao.getBookmarkedIdsSync().isEmpty());
    }

    @Test
    public void syncConceptsPreservingBookmarks_keepsBookmarksWhenDailyContentRefreshes() {
        dao.insertAll(Arrays.asList(
                new Concept(1, "Ancien 1", "TLDR 1", "Practice 1"),
                new Concept(2, "Coût irrécupérable", "TLDR 2", "Practice 2"),
                new Concept(3, "Temporaire", "TLDR 3", "Practice 3")
        ));
        dao.setBookmarked(2, true);

        // Simule une nouvelle synchronisation API contenant #1, #2 mis à jour, #4 nouveau, sans #3
        dao.syncConceptsPreservingBookmarks(Arrays.asList(
                new Concept(1, "Rasoir d'Ockham", "New TLDR 1", "New Practice 1"),
                new Concept(2, "Coût irrécupérable (MAJ)", "New TLDR 2", "New Practice 2"),
                new Concept(4, "Loi de Conway", "New TLDR 4", "New Practice 4")
        ));

        List<Concept> all = dao.getAllConceptsSync();
        assertEquals(3, all.size());
        assertFalse(all.get(0).isBookmarked());
        assertEquals(2, all.get(1).getId());
        assertEquals("Coût irrécupérable (MAJ)", all.get(1).getTitle());
        assertTrue(all.get(1).isBookmarked());
        assertEquals(4, all.get(2).getId());
        assertFalse(all.get(2).isBookmarked());
    }

    @Test
    public void syncConceptsPreservingBookmarks_retainsOlderBookmarkedConceptAbsentFromNewBatch() {
        dao.insertAll(Arrays.asList(
                new Concept(10, "Effet Lindy", "TLDR 10", "Practice 10"),
                new Concept(11, "Non sauvegardé", "TLDR 11", "Practice 11")
        ));
        dao.setBookmarked(10, true);

        // Nouvelle journée avec d'autres IDs uniquement
        dao.syncConceptsPreservingBookmarks(Collections.singletonList(
                new Concept(20, "Inversion", "TLDR 20", "Practice 20")
        ));

        List<Concept> all = dao.getAllConceptsSync();
        assertEquals(2, all.size());
        assertEquals(10, all.get(0).getId());
        assertTrue(all.get(0).isBookmarked());
        assertEquals(20, all.get(1).getId());
        assertFalse(all.get(1).isBookmarked());
    }
}
