package kg.alatoo.navigator.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/** A life situation (e.g. birth of a child) that groups several public services. */
@Entity
@Table(name = "life_situation")
public class LifeSituation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Must match the label used by the NLP classifier, e.g. "birth_of_child". */
    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false)
    private String titleRu;

    @Column(nullable = false)
    private String titleKy;

    private String titleEn;

    @OneToMany(mappedBy = "situation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("stepOrder ASC")
    private List<ServiceStep> steps = new ArrayList<>();

    protected LifeSituation() {
    }

    public LifeSituation(String code, String titleRu, String titleKy, String titleEn) {
        this.code = code;
        this.titleRu = titleRu;
        this.titleKy = titleKy;
        this.titleEn = titleEn;
    }

    public void addStep(ServiceStep step) {
        step.setSituation(this);
        steps.add(step);
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitleRu() { return titleRu; }
    public String getTitleKy() { return titleKy; }
    public String getTitleEn() { return titleEn; }
    public List<ServiceStep> getSteps() { return steps; }
}
