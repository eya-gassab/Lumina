package com.eyagassab.lumina.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "concepts")
public class Concept {

    @PrimaryKey
    private final int id;
    private final String title;
    private final String tldr;
    private final String practice;
    private final boolean isBookmarked;

    @Ignore
    public Concept(int id, String title, String tldr, String practice) {
        this(id, title, tldr, practice, false);
    }

    public Concept(int id, String title, String tldr, String practice, boolean isBookmarked) {
        this.id = id;
        this.title = title;
        this.tldr = tldr;
        this.practice = practice;
        this.isBookmarked = isBookmarked;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getTldr() {
        return tldr;
    }

    public String getPractice() {
        return practice;
    }

    public boolean isBookmarked() {
        return isBookmarked;
    }
}