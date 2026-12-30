package org.example.utils;

import java.util.List;
import java.util.Objects;

/**
 * Generic pagination wrapper used to return a slice of records along with * pagination metadata without depending on Spring Data's {@code Pageable}. * * <p>Intended for MVC controllers, services, and manual JPA Criteria queries * where clients need both the current page of items and total count information. * * @param <T> the type of elements contained in the current page
 */
public class RecordEnvelope<T> {
    /**
     * Elements belonging to the requested page.
     */
    private List<T> items;
    /**
     * Zero-based index of the current page.
     */
    private int page;
    /**
     * Requested maximum number of elements per page.
     */
    private int size;
    /**
     * Total number of matching records across all pages.
     */
    private long totalElements;
    /**
     * Total number of pages derived from {@link #totalElements} and {@link #size}.
     */
    private int totalPages;

    /**
     * Creates an empty {@code RecordEnvelope} instance, primarily for     * serialization/deserialization frameworks (e.g., Jackson).
     */
    public RecordEnvelope() {
    }

    /**
     * Creates a populated {@code RecordEnvelope} with items and pagination metadata.     *     * @param items         list of records for the current page     * @param page          zero-based page index     * @param size          page size     * @param totalElements total number of records available     * @param totalPages    total number of pages
     */
    public RecordEnvelope(List<T> items, int page, int size, long totalElements, int totalPages) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;

        this.totalPages = totalPages;
    }

    /**
     * Returns the records for the current page.     *     * @return list of items
     */
    public List<T> getItems() {
        return items;
    }

    /**
     * Sets the records for the current page.     *     * @param items list of items
     */
    public void setItems(List<T> items) {
        this.items = items;
    }

    /**
     * Returns the zero-based index of the current page.     *     * @return current page index
     */
    public int getPage() {
        return page;
    }

    /**
     * Sets the zero-based index of the current page.     *     * @param page current page index
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * Returns the configured page size.     *     * @return page size
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the configured page size.     *     * @param size page size
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Returns the total number of records across all pages.     *     * @return total element count
     */
    public long getTotalElements() {
        return totalElements;
    }

    /**
     * Sets the total number of records across all pages.     *     * @param totalElements total element count
     */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    /**
     * Returns the total number of pages.     *     * @return total page count
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Sets the total number of pages.     *     * @param totalPages total page count
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    /**
     * Returns a human-readable string representation containing pagination     * metadata and the current items list.     *     * @return string representation of this envelope
     */
    @Override
    public String toString() {
        return "RecordEnvelope(page=" + page + ", size=" + size + ", totalElements=" + totalElements +


                ", totalPages=" + totalPages + ", items=" + (items != null ? items.toString() : "null") + ")";
    }

    /**
     * Compares this envelope with another object for structural equality across     * all pagination fields and items.     *     * @param o reference object to compare against     * @return {@code true} if both envelopes represent the same page state
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RecordEnvelope)) return false;
        RecordEnvelope<?> that = (RecordEnvelope<?>) o;
        return page == that.page && size == that.size && totalElements == that.totalElements && totalPages == that.totalPages && Objects.equals(items, that.items);
    }

    /**
     * Computes the hash code from all pagination fields and items.     *     * @return hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(items, page, size, totalElements, totalPages);
    }

}
