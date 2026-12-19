package kg.alatoo.navigator.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

/** One public service inside a life situation, shown to the user as a step. */
@Entity
@Table(name = "service_step")
public class ServiceStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "situation_id")
    private LifeSituation situation;

    private int stepOrder;

    @Column(nullable = false)
    private String nameRu;

    @Column(nullable = false)
    private String nameKy;

    /** Responsible agency, e.g. "ЦОН / Департамент регистрации населения". */
    private String agency;

    /** Where and how the service can be obtained (online / PSC). */
    @Column(length = 1000)
    private String whereToApply;

    /** Required documents. Empty until checked against an official source. */
    @Column(length = 2000)
    private String documents;

    /** Link to the official online service, if any. */
    private String url;

    /** Source of the information (FR4). */
    private String sourceUrl;

    /** Date when the information was last checked (FR4). */
    private LocalDate checkedOn;

    /** True only after the author checked the entry against an official source. */
    private boolean verified;

    protected ServiceStep() {
    }

    public ServiceStep(int stepOrder, String nameRu, String nameKy, String agency, String whereToApply,
                       String documents, String url, String sourceUrl, LocalDate checkedOn, boolean verified) {
        this.stepOrder = stepOrder;
        this.nameRu = nameRu;
        this.nameKy = nameKy;
        this.agency = agency;
        this.whereToApply = whereToApply;
        this.documents = documents;
        this.url = url;
        this.sourceUrl = sourceUrl;
        this.checkedOn = checkedOn;
        this.verified = verified;
    }

    void setSituation(LifeSituation situation) { this.situation = situation; }

    public Long getId() { return id; }
    public int getStepOrder() { return stepOrder; }
    public String getNameRu() { return nameRu; }
    public String getNameKy() { return nameKy; }
    public String getAgency() { return agency; }
    public String getWhereToApply() { return whereToApply; }
    public String getDocuments() { return documents; }
    public String getUrl() { return url; }
    public String getSourceUrl() { return sourceUrl; }
    public LocalDate getCheckedOn() { return checkedOn; }
    public boolean isVerified() { return verified; }
}
