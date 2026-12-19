package kg.alatoo.navigator.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.alatoo.navigator.domain.LifeSituation;
import kg.alatoo.navigator.domain.ServiceStep;
import kg.alatoo.navigator.repository.LifeSituationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

/** Loads catalogue.json into the database on the first start (when the table is empty). */
@Component
public class CatalogueSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogueSeeder.class);

    private final LifeSituationRepository repository;
    private final ObjectMapper mapper;

    public CatalogueSeeder(LifeSituationRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public record StepJson(String nameRu, String nameKy, String agency, String whereToApply, String documents,
                    String url, String sourceUrl, LocalDate checkedOn, boolean verified) {
    }

    public record SituationJson(String code, String titleRu, String titleKy, String titleEn, List<StepJson> steps) {
    }

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource("catalogue.json").getInputStream()) {
            SituationJson[] items = mapper.readValue(in, SituationJson[].class);
            for (SituationJson item : items) {
                LifeSituation s = new LifeSituation(item.code(), item.titleRu(), item.titleKy(), item.titleEn());
                int order = 1;
                for (StepJson st : item.steps()) {
                    s.addStep(new ServiceStep(order++, st.nameRu(), st.nameKy(), st.agency(), st.whereToApply(),
                            st.documents(), st.url(), st.sourceUrl(), st.checkedOn(), st.verified()));
                }
                repository.save(s);
            }
            log.info("Catalogue loaded: {} life situations", items.length);
        }
    }
}
