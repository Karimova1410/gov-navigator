package kg.alatoo.navigator.service;

import kg.alatoo.navigator.domain.LifeSituation;
import kg.alatoo.navigator.domain.RequestLog;
import kg.alatoo.navigator.nlp.NlpClient;
import kg.alatoo.navigator.nlp.NlpResult;
import kg.alatoo.navigator.repository.LifeSituationRepository;
import kg.alatoo.navigator.repository.RequestLogRepository;
import kg.alatoo.navigator.util.PersonalDataMasker;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Request flow: text -> NLP service -> life situation -> services from the catalogue -> answer. */
@Service
public class NavigatorService {

    static final String OUT_OF_SCOPE = "out_of_scope";
    static final double MIN_ALTERNATIVE_CONFIDENCE = 0.10;

    private final NlpClient nlpClient;
    private final LifeSituationRepository situations;
    private final RequestLogRepository logs;

    public NavigatorService(NlpClient nlpClient, LifeSituationRepository situations, RequestLogRepository logs) {
        this.nlpClient = nlpClient;
        this.situations = situations;
        this.logs = logs;
    }

    public AskResponse ask(String text) {
        long start = System.currentTimeMillis();
        NlpResult nlp = nlpClient.classify(text);

        List<AskResponse.Alternative> alternatives = nlp.top() == null ? List.of() : nlp.top().stream()
                .filter(c -> !OUT_OF_SCOPE.equals(c.label()) && c.confidence() >= MIN_ALTERNATIVE_CONFIDENCE)
                .map(c -> situations.findByCode(c.label())
                        .map(s -> new AskResponse.Alternative(s.getCode(), s.getTitleRu(), s.getTitleKy(), c.confidence())))
                .flatMap(Optional::stream)
                .toList();

        Optional<LifeSituation> found = nlp.outOfScope() ? Optional.empty() : situations.findByCode(nlp.label());
        long latency = System.currentTimeMillis() - start;

        logs.save(new RequestLog(PersonalDataMasker.mask(text), nlp.language(), nlp.label(),
                nlp.confidence(), found.isEmpty(), latency));

        if (found.isEmpty()) {
            String message = "ky".equals(nlp.language())
                    ? "Кечиресиз, сурооңузду түшүнө алган жокмун. Башкача жазып көрүңүз же ЦОНго кайрылыңыз."
                    : "Не удалось определить вашу ситуацию. Попробуйте переформулировать вопрос или обратитесь в ЦОН.";
            return new AskResponse(nlp.language(), true, message, null, nlp.confidence(),
                    alternatives, List.of(), nlp.model(), latency);
        }

        LifeSituation s = found.get();
        List<AskResponse.StepDto> steps = s.getSteps().stream()
                .map(st -> new AskResponse.StepDto(st.getStepOrder(), st.getNameRu(), st.getNameKy(), st.getAgency(),
                        st.getWhereToApply(), st.getDocuments(), st.getUrl(), st.getSourceUrl(),
                        st.getCheckedOn(), st.isVerified()))
                .toList();

        return new AskResponse(nlp.language(), false, null,
                new AskResponse.SituationDto(s.getCode(), s.getTitleRu(), s.getTitleKy(), s.getTitleEn()),
                nlp.confidence(),
                alternatives.stream().filter(a -> !a.code().equals(s.getCode())).toList(),
                steps, nlp.model(), latency);
    }

    public List<AskResponse.SituationDto> listSituations() {
        return situations.findAll().stream()
                .map(s -> new AskResponse.SituationDto(s.getCode(), s.getTitleRu(), s.getTitleKy(), s.getTitleEn()))
                .toList();
    }
}
