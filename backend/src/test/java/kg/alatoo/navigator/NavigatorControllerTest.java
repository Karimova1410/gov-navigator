package kg.alatoo.navigator;

import kg.alatoo.navigator.nlp.NlpClient;
import kg.alatoo.navigator.nlp.NlpResult;
import kg.alatoo.navigator.repository.RequestLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NavigatorControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    RequestLogRepository logs;

    @MockitoBean
    NlpClient nlpClient;

    @Test
    void knownSituationReturnsStepsFromCatalogue() throws Exception {
        when(nlpClient.classify(anyString())).thenReturn(new NlpResult("birth_of_child", 0.91, false,
                List.of(new NlpResult.Candidate("birth_of_child", 0.91), new NlpResult.Candidate("passport", 0.05)),
                "ky", "test"));

        mvc.perform(post("/api/ask").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Балам төрөлдү, тел 0555123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outOfScope").value(false))
                .andExpect(jsonPath("$.situation.code").value("birth_of_child"))
                .andExpect(jsonPath("$.steps[0].order").value(1));

        // NFR3: the phone number must not be stored in the log
        assertFalse(logs.findAll().stream().anyMatch(l -> l.getMaskedText().contains("0555123456")));
    }

    @Test
    void lowConfidenceIsOutOfScope() throws Exception {
        when(nlpClient.classify(anyString())).thenReturn(new NlpResult("out_of_scope", 0.2, true,
                List.of(new NlpResult.Candidate("out_of_scope", 0.2)), "ru", "test"));

        mvc.perform(post("/api/ask").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Какая погода завтра?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outOfScope").value(true))
                .andExpect(jsonPath("$.steps").isEmpty());
    }

    @Test
    void emptyTextIsRejected() throws Exception {
        mvc.perform(post("/api/ask").contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
