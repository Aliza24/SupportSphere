package com.supportsphere.model;

import com.supportsphere.exception.InvalidStatusChangeException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class SupportCase extends BaseEntity implements Comparable<SupportCase> {
    private final String title;
    private final String description;
    private final Customer customer;
    private final Priority priority;
    private final Instant createdAt;
    private CaseStatus status = CaseStatus.OPEN;
    private Agent assignee;
    private final List<Comment> comments = new ArrayList<>();
    private final Set<String> tags = new TreeSet<>();

    private SupportCase(Builder builder) {
        if (builder.title == null || builder.title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (builder.customer == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        this.title = builder.title.strip();
        this.description = builder.description == null ? "" : builder.description.strip();
        this.customer = builder.customer;
        this.priority = builder.priority;
        this.createdAt = builder.createdAt;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String title;
        private String description;
        private Customer customer;
        private Priority priority = Priority.MEDIUM;
        private Instant createdAt = Instant.now();

        private Builder() { }

        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder customer(Customer customer) { this.customer = customer; return this; }
        public Builder priority(Priority priority) { this.priority = priority; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public SupportCase build() { return new SupportCase(this); }
    }

    public void assignTo(Agent agent) {
        if (status == CaseStatus.CLOSED) {
            throw new InvalidStatusChangeException("Cannot assign a closed case");
        }
        this.assignee = agent;
        if (status == CaseStatus.OPEN) {
            status = CaseStatus.IN_PROGRESS;
        }
    }

    public void changeStatus(CaseStatus next) {
        if (!status.canMoveTo(next)) {
            throw new InvalidStatusChangeException(status, next);
        }
        this.status = next;
    }

    public Instant getDueBy() { return createdAt.plus(priority.responseTime()); }

    public boolean isOverdue(Instant now) {
        boolean done = status == CaseStatus.RESOLVED || status == CaseStatus.CLOSED;
        return !done && now.isAfter(getDueBy());
    }

    public void addComment(User author, String text) { comments.add(new Comment(author, text)); }
    public void addTag(String tag) { tags.add(tag.toLowerCase()); }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Customer getCustomer() { return customer; }
    public Priority getPriority() { return priority; }
    public Instant getCreatedAt() { return createdAt; }
    public CaseStatus getStatus() { return status; }
    public Agent getAssignee() { return assignee; }
    public List<Comment> getComments() { return Collections.unmodifiableList(comments); }
    public Set<String> getTags() { return Collections.unmodifiableSet(tags); }

    @Override
    public int compareTo(SupportCase other) { return Long.compare(getId(), other.getId()); }

    @Override
    public String toString() { return "#" + getId() + " [" + priority + ", " + status + "] " + title; }
}