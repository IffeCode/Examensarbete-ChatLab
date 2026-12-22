package org.example.chatlab.dto;

import java.util.List;

public class ComparisonResponse {

    //Anger om svaret kommer från jämförelseläget
    private boolean comparison;

    //Innehåller resultaten från båda AI-leverantörerna
    private List<ComparisonResponse> results;


    public ComparisonResponse(List<ComparisonResponse> results) {
        this.comparison = true;
        this.results = results;
    }

    public boolean isComparison() {
        return comparison;
    }

    public List<ComparisonResponse> getResults() {
        return results;
    }

}
