package com.campusos.infra.counter;

import com.campusos.common.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
public class CounterController {
    private final CounterService service;
    private final AuthenticatedUserService users;

    public CounterController(CounterService service, AuthenticatedUserService users) { this.service = service; this.users = users; }

    @PostMapping("/counters/{name}/increment")
    public Map<String, Long> increment(@PathVariable @NotBlank @Size(max = 80) String name,
                                       @RequestParam(defaultValue = "1") long delta,
                                       Authentication authentication) {
        long value = service.increment(users.require(authentication).getId(), name, delta);
        return Map.of("value", value);
    }

    @PostMapping("/counters/batch")
    public Map<String, Integer> batch(@Valid @RequestBody BatchRequest request, Authentication authentication) {
        Long ownerId = users.require(authentication).getId();
        List<CounterService.CounterDelta> deltas = request.items().stream().map(item -> new CounterService.CounterDelta(item.name(), item.delta())).toList();
        return Map.of("written", service.recordBatch(ownerId, deltas));
    }

    public record BatchRequest(@Size(max = 100) List<Item> items) { }
    public record Item(@NotBlank @Size(max = 80) String name, long delta) { }
}
