package de.campusbike.adapter.in.web;

import de.campusbike.application.port.in.KundeUseCase;
import de.campusbike.application.port.in.KundeUseCase.CreateKundeCommand;
import de.campusbike.application.port.in.KundeUseCase.KundeView;
import de.campusbike.application.port.in.KundeUseCase.TopUpCommand;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kunden")
public class KundeController {
    private final KundeUseCase kundeUseCase;

    public KundeController(KundeUseCase kundeUseCase) {
        this.kundeUseCase = kundeUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KundeView kundeAnlegen(@RequestBody CreateKundeCommand command) {
        return kundeUseCase.kundeAnlegen(command);
    }

    @GetMapping("/{id}")
    public KundeView kundeAnzeigen(@PathVariable long id) {
        return kundeUseCase.kundeAnzeigen(id);
    }

    @PostMapping("/{id}/guthaben")
    public KundeView guthabenAufladen(@PathVariable long id, @RequestBody TopUpCommand command) {
        return kundeUseCase.guthabenAufladen(id, command);
    }
}
