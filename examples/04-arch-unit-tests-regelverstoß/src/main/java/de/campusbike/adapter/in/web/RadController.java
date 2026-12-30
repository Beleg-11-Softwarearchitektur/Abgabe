package de.campusbike.adapter.in.web;

import de.campusbike.application.port.in.RadUseCase;
import de.campusbike.application.port.in.RadUseCase.ChangeRadZustandCommand;
import de.campusbike.application.port.in.RadUseCase.CreateRadCommand;
import de.campusbike.application.port.in.RadUseCase.RadView;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/raeder")
public class RadController {
    private final RadUseCase radUseCase;

    public RadController(RadUseCase radUseCase) {
        this.radUseCase = radUseCase;
    }

    @GetMapping
    public List<RadView> alleRaeder(
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) String zustand) {
        return radUseCase.alleRaeder(stationId, zustand);
    }

    @GetMapping("/{id}")
    public RadView radAnzeigen(@PathVariable long id) {
        return radUseCase.radAnzeigen(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RadView radAnlegen(@RequestBody CreateRadCommand command) {
        return radUseCase.radAnlegen(command);
    }

    @PatchMapping("/{id}/zustand")
    public RadView zustandAendern(@PathVariable long id, @RequestBody ChangeRadZustandCommand command) {
        return radUseCase.zustandAendern(id, command);
    }
}
