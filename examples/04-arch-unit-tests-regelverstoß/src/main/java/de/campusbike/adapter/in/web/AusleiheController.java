package de.campusbike.adapter.in.web;

import de.campusbike.application.port.in.AusleiheUseCase;
import de.campusbike.application.port.in.AusleiheUseCase.AusleiheView;
import de.campusbike.application.port.in.AusleiheUseCase.ReturnAusleiheCommand;
import de.campusbike.application.port.in.AusleiheUseCase.StartAusleiheCommand;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ausleihen")
public class AusleiheController {
    private final AusleiheUseCase ausleiheUseCase;

    public AusleiheController(AusleiheUseCase ausleiheUseCase) {
        this.ausleiheUseCase = ausleiheUseCase;
    }

    @GetMapping
    public List<AusleiheView> alleAusleihen() {
        return ausleiheUseCase.alleAusleihen();
    }

    @GetMapping("/{id}")
    public AusleiheView ausleiheAnzeigen(@PathVariable long id) {
        return ausleiheUseCase.ausleiheAnzeigen(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AusleiheView ausleihen(@RequestBody StartAusleiheCommand command) {
        return ausleiheUseCase.ausleihen(command);
    }

    @PostMapping("/{id}/rueckgabe")
    public AusleiheView zurueckgeben(@PathVariable long id, @RequestBody ReturnAusleiheCommand command) {
        return ausleiheUseCase.zurueckgeben(id, command);
    }
}
