package kg.alatoo.navigator.web;

import jakarta.validation.Valid;
import kg.alatoo.navigator.service.AskResponse;
import kg.alatoo.navigator.service.NavigatorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NavigatorController {

    private final NavigatorService service;

    public NavigatorController(NavigatorService service) {
        this.service = service;
    }

    /** FR1-FR4: free-text request in Kyrgyz, Russian or mixed -> life situation and ordered services. */
    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest request) {
        return service.ask(request.text().trim());
    }

    @GetMapping("/situations")
    public List<AskResponse.SituationDto> situations() {
        return service.listSituations();
    }
}
