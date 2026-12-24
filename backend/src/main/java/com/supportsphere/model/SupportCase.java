package com.supportsphere.model;

import com.supportsphere.exception.InvalidStatusChangeException;

import java.util.*;

public class SupportCase extends BaseEntity implements Comparable<SupportCase> {
    private final String title;
    private final String description;
    private final Customer customer;
    private final Priority priority;
    private CaseStatus status = CaseStatus.OPEN;
    private Agent assignee;
    private final List<Comment> comments = new ArrayList<>();
    private final Set<String> tags = new TreeSet<>();

    public SupportCase(String title, String description, Customer customer, Priority priority)
    {
        if (title == null || title.isBlank())
        {
            throw new IllegalArgumentException("Title is required");
        }
        this.title = title;
        this.description = description;
        this.customer = customer;
        this.priority = priority;
    }

    public void assignTo(Agent agent)
    {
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

    public void addComment(User author, String text) {
        comments.add(new Comment(author, text));
    }
    public void addTag(String tag) {
        tags.add(tag.toLowerCase());
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Priority getPriority() {
        return priority;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public Agent getAssignee() {
        return assignee;
    }

    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    public Set<String> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    @Override
    public int compareTo(SupportCase other)
    {
        return Long.compare(getId(), other.getId());
    }

    @Override
    public String toString()
    {
        return "#" + getId() + " [" + priority + ", " + status + "] " + title;
    }
}
