package org.nl.utwente.soa.insight.models;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

public class RestResponse<T> {
    private List<T> content;
    private Pageable pageable;
    private boolean last;
    private int totalPages;
    private long totalElements;
    private boolean first;
    private int size;
    private int number;
    private Sort sort;
    private int numberOfElements;
    private boolean empty;

    // Getters and setters
    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }
}
