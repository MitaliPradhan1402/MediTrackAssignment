package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base for every domain object carrying an ID.
 * Provides common identity, equality and a template for describing itself.
 */
public abstract class MedicalEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Shared counter of all entities created in this JVM (static scope). */
    private static int instanceCount;

    protected final int id;
    protected final LocalDateTime createdAt;

    protected MedicalEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
        instanceCount++;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public static int getInstanceCount() {
        return instanceCount;
    }

    /** Short type label, e.g. "Doctor". Implemented by subclasses. */
    public abstract String getEntityType();

    /** Template method: common prefix + subclass specific details. */
    public final String describe() {
        return "[" + getEntityType() + " #" + id + "] " + details();
    }

    /** Hook used by {@link #describe()}. */
    protected abstract String details();

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((MedicalEntity) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass().getSimpleName(), id);
    }
}
