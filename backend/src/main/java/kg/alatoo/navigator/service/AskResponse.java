package kg.alatoo.navigator.service;

import java.time.LocalDate;
import java.util.List;

/** Answer returned to the client. All texts come from the verified catalogue, never from the model. */
public record AskResponse(
        String language,
        boolean outOfScope,
        String message,
        SituationDto situation,
        double confidence,
        List<Alternative> alternatives,
        List<StepDto> steps,
        String model,
        long latencyMs) {

    public record SituationDto(String code, String titleRu, String titleKy, String titleEn) {
    }

    public record Alternative(String code, String titleRu, String titleKy, double confidence) {
    }

    public record StepDto(int order, String nameRu, String nameKy, String agency, String whereToApply,
                          String documents, String url, String sourceUrl, LocalDate checkedOn, boolean verified) {
    }
}
