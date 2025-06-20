package com.ahmdrv.project_akhir_rivaldi.models;

public class Buku {
    private int bookCode;
    private String author;
    private String title;
    private String publishDate;

    public Buku(int bookCode, String author, String title, String publishDate) {
        this.bookCode = bookCode;
        this.author = author;
        this.title = title;
        this.publishDate = publishDate;
    }

    public int getBookCode() {
        return bookCode;
    }

    public String getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getPublishDate() {
        return publishDate;
    }

    public void setBookCode(int bookCode) {
        this.bookCode = bookCode;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setPublishDate(String publishDate) {
        this.publishDate = publishDate;
    }
}
