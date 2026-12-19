package kg.alatoo.navigator.nlp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/** HTTP client for the Python NLP microservice. */
@Component
public class NlpClient {

    private final RestClient restClient;

    public NlpClient(@Value("${nlp.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(5000);
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public NlpResult classify(String text) {
        try {
            return restClient.post()
                    .uri("/classify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("text", text))
                    .retrieve()
                    .body(NlpResult.class);
        } catch (RestClientException e) {
            throw new NlpUnavailableException("NLP service is not available", e);
        }
    }
}
