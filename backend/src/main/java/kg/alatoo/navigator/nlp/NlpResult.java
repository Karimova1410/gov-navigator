package kg.alatoo.navigator.nlp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Response of the Python NLP service (POST /classify). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NlpResult(
        String label,
        double confidence,
        @JsonProperty("out_of_scope") boolean outOfScope,
        List<Candidate> top,
        String language,
        String model) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Candidate(String label, double confidence) {
    }
}
