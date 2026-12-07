package com.eyagassab.lumina;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.eyagassab.lumina.data.Concept;

import org.junit.Test;

public class ConceptAndUrlRegressionTest {

    @Test
    public void concept_defaultsToUnbookmarkedAndPreservesExplicitBookmarkState() {
        Concept defaultConcept = new Concept(1, "Rasoir d'Ockham", "TLDR", "Pratique");
        assertFalse(defaultConcept.isBookmarked());

        Concept bookmarkedConcept = new Concept(2, "Loi de Conway", "TLDR", "Pratique", true);
        assertTrue(bookmarkedConcept.isBookmarked());
    }

    @Test
    public void isLocalNetworkHost_identifiesLocalHostsAndExcludesPublicDemoLinks() {
        assertTrue(MainActivity.isLocalNetworkHost("http://10.0.2.2:8000/"));
        assertTrue(MainActivity.isLocalNetworkHost("http://192.168.1.25:8000/"));
        assertTrue(MainActivity.isLocalNetworkHost("http://10.12.0.4:8000/"));
        assertTrue(MainActivity.isLocalNetworkHost("http://172.16.0.10:8000/"));
        assertTrue(MainActivity.isLocalNetworkHost("http://lumina.local:8000/"));

        assertFalse(MainActivity.isLocalNetworkHost("https://api.lumina.app/"));
        assertFalse(MainActivity.isLocalNetworkHost("https://lumina-demo.ngrok-free.app/"));
        assertFalse(MainActivity.isLocalNetworkHost("http://127.0.0.1:8000/"));
        assertFalse(MainActivity.isLocalNetworkHost(null));
    }
}
