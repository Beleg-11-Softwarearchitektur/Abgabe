package de.campusbike.adapter.in.web;

import de.campusbike.application.port.in.ReservierungUseCase;
import de.campusbike.application.port.in.ReservierungUseCase.ReservierungCommand;
import de.campusbike.application.port.in.ReservierungUseCase.ReservierungView;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservierungen")
public class ReservierungController {
    private final ReservierungUseCase reservierungUseCase;

    public ReservierungController(ReservierungUseCase reservierungUseCase) {
        this.reservierungUseCase = reservierungUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservierungView reservieren(@RequestBody ReservierungCommand command) {
        return reservierungUseCase.reservieren(command);
    }
}
