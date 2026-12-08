package com.library.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Abstract base domain entity providing common persistence metadata and polymorphic summaries.
 */
public abstract class BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    protected Timestamp createdAt;

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Polymorphic textual summary implemented by subclasses.
     */
    public abstract String getEntitySummary();
}
