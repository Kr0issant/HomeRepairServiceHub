package edu.sst.homerepairservicehub.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public class RepairRequestPageResponse {

    private List<RepairRequestResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public RepairRequestPageResponse() {}

    public RepairRequestPageResponse(
            List<RepairRequestResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
    }

    public static RepairRequestPageResponse of(Page<RepairRequestResponse> pageData) {
        long totalElements = pageData.getTotalElements();
        int totalPages = pageData.getTotalPages();
        boolean first = totalElements == 0 || pageData.isFirst();
        boolean last = totalElements == 0 || pageData.isLast();
        return new RepairRequestPageResponse(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                totalElements,
                totalPages,
                first,
                last
        );
    }

    public List<RepairRequestResponse> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }
}
