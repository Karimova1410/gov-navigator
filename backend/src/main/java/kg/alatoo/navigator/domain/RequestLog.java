package kg.alatoo.navigator.domain;

import jakarta.persistence.*;

import java.time.Instant;

/** Anonymised log of a request (NFR3): personal data is masked before saving. */
@Entity
@Table(name = "request_log")
public class RequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant createdAt;

    @Column(length = 1000)
    private String maskedText;

    private String language;
    private String predictedLabel;
    private double confidence;
    private boolean outOfScope;
    private long latencyMs;

    protected RequestLog() {
    }

    public RequestLog(String maskedText, String language, String predictedLabel,
                      double confidence, boolean outOfScope, long latencyMs) {
        this.createdAt = Instant.now();
        this.maskedText = maskedText;
        this.language = language;
        this.predictedLabel = predictedLabel;
        this.confidence = confidence;
        this.outOfScope = outOfScope;
        this.latencyMs = latencyMs;
    }

    public Long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getMaskedText() { return maskedText; }
    public String getLanguage() { return language; }
    public String getPredictedLabel() { return predictedLabel; }
    public double getConfidence() { return confidence; }
    public boolean isOutOfScope() { return outOfScope; }
    public long getLatencyMs() { return latencyMs; }
}
