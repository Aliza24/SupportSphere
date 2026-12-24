package com.supportsphere.model;

public class Comment {
    private final User author;
    private final String text;

    public Comment(User author, String text)
    {
        this.author = author;
        this.text = text;
    }

    public User getAuthor()
    {
        return author;
    }
    public String getText()
    {
        return text;
    }

    @Override
    public String toString()
    {
        return author.getName() + ": " + text;
    }
}
