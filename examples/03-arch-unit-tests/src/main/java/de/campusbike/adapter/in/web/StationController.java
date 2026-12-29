package de.campusbike.adapter.in.web;

import de.campusbike.application.port.in.StationUseCase;
import de.campusbike.application.port.in.StationUseCase.CreateStationCommand;
import de.campusbike.application.port.in.StationUseCase.StationView;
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
@RequestMapping("/api/stationen")
public class StationController {
    private final StationUseCase stationUseCase;

    public StationController(StationUseCase stationUseCase) {
        this.stationUseCase = stationUseCase;
    }

    @GetMapping
    public List<StationView> alleStationen() {
        return stationUseCase.alleStationen();
    }

    @GetMapping("/{id}")
    public StationView stationAnzeigen(@PathVariable long id) {
        return stationUseCase.stationAnzeigen(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StationView stationAnlegen(@RequestBody CreateStationCommand command) {
        return stationUseCase.stationAnlegen(command);
    }
}
