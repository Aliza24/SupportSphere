package com.supportsphere.model;

import com.supportsphere.exception.InvalidStatusChangeException;

public class Article extends BaseEntity {
    private final String title;
    private final String body;
    private final User author;
    private ArticleStatus status = ArticleStatus.DRAFT;
    private Admin approvedBy;

    public Article(String title, String body, User author) {
        this.title = title;
        this.body = body;
        this.author = author;
    }

    public void approve(Admin admin) {
        if (status != ArticleStatus.DRAFT) {
            throw new InvalidStatusChangeException("Only draft articles can be approved");
        }
        this.status = ArticleStatus.APPROVED;
        this.approvedBy = admin;
    }

    public void reject(Admin admin) {
        if (status != ArticleStatus.DRAFT) {
            throw new InvalidStatusChangeException("Only draft articles can be rejected");
        }
        this.status = ArticleStatus.REJECTED;
        this.approvedBy = admin;
    }

    public boolean isApproved()
    {
        return status == ArticleStatus.APPROVED;
    }
    public String getTitle() {
        return title;
    }
    public String getBody() {
        return body;
    }
    public User getAuthor() {
        return author;
    }
    public ArticleStatus getStatus() {
        return status;
    }
    public Admin getApprovedBy() {
        return approvedBy;
    }

    @Override
    public String toString()
    {
        return "Article #" + getId() + " [" + status + "] " + title;
    }
}