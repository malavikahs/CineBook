package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.*;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Theatres, screens and seat-layout generation. */
@Service
@RequiredArgsConstructor
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    public List<Theatre> list(String city) {
        List<Theatre> all = theatreRepository.findAll();
        if (city == null || city.isBlank()) return all;
        return all.stream().filter(t -> t.getCity().equalsIgnoreCase(city)).toList();
    }

    public List<String> cities() {
        return theatreRepository.findCities();
    }

    @Transactional
    public Theatre create(TheatreRequest r) {
        return theatreRepository.save(Theatre.builder()
                .name(r.name().trim()).city(r.city().trim()).address(r.address()).build());
    }

    @Transactional
    public Theatre update(Long id, TheatreRequest r) {
        Theatre t = theatreRepository.findById(id).orElseThrow(() -> ApiException.notFound("Theatre not found"));
        t.setName(r.name().trim());
        t.setCity(r.city().trim());
        t.setAddress(r.address());
        return theatreRepository.save(t);
    }

    @Transactional
    public void delete(Long id) {
        try {
            theatreRepository.deleteById(id);
            theatreRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("This theatre still has screens. Delete its screens first.");
        }
    }

    // ---------- screens ----------
    public List<ScreenDto> screens() {
        return screenRepository.findAll().stream().map(TheatreService::toDto).toList();
    }

    public static ScreenDto toDto(Screen s) {
        return new ScreenDto(s.getId(), s.getName(), s.getTheatre().getId(), s.getTheatre().getName(),
                s.getTheatre().getCity(), s.getTotalSeats(), s.getRowsCount(), s.getColsCount());
    }

    /** Creates a screen AND generates all its seats (rows A, B, C... x seat numbers 1..cols). */
    @Transactional
    public ScreenDto createScreen(ScreenRequest r) {
        Theatre theatre = theatreRepository.findById(r.theatreId())
                .orElseThrow(() -> ApiException.notFound("Theatre not found"));
        Screen screen = screenRepository.save(Screen.builder()
                .name(r.name().trim()).theatre(theatre)
                .rowsCount(r.rows()).colsCount(r.cols()).totalSeats(r.rows() * r.cols()).build());

        List<Seat> seats = new ArrayList<>();
        for (int row = 0; row < r.rows(); row++) {
            String label = String.valueOf((char) ('A' + row));
            // front rows REGULAR, back half PREMIUM, very last row VIP
            String type = (row == r.rows() - 1 && r.rows() >= 5) ? "VIP"
                    : (row >= r.rows() / 2 ? "PREMIUM" : "REGULAR");
            for (int col = 1; col <= r.cols(); col++) {
                seats.add(Seat.builder().screen(screen).rowLabel(label).seatNumber(col).type(type).build());
            }
        }
        seatRepository.saveAll(seats);
        return toDto(screen);
    }

    @Transactional
    public void deleteScreen(Long id) {
        try {
            seatRepository.deleteByScreenId(id);
            screenRepository.deleteById(id);
            screenRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("This screen has shows scheduled. Delete the shows first.");
        }
    }

    public List<Seat> seatsOfScreen(Long screenId) {
        return seatRepository.findByScreenIdOrderByRowLabelAscSeatNumberAsc(screenId);
    }
}
