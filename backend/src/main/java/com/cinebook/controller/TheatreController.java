package com.cinebook.controller;

import com.cinebook.entity.Theatre;
import com.cinebook.service.TheatreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
public class TheatreController {

    private final TheatreService theatreService;

    @GetMapping
    public List<Theatre> list(@RequestParam(required = false) String city) {
        return theatreService.list(city);
    }

    @GetMapping("/cities")
    public List<String> cities() {
        return theatreService.cities();
    }
}
