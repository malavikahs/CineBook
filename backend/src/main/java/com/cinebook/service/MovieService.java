package com.cinebook.service;

import com.cinebook.dto.Dtos.MovieRequest;
import com.cinebook.entity.Movie;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public List<Movie> list(String status) {
        if (status != null && !status.isBlank()) {
            return movieRepository.findByStatusOrderByRatingDesc(status.toUpperCase());
        }
        return movieRepository.findAll();
    }

    public Movie get(Long id) {
        return movieRepository.findById(id).orElseThrow(() -> ApiException.notFound("Movie not found"));
    }

    /** Normal search: all filters are optional and combined with AND. */
    public List<Movie> search(String q, String language, String genre) {
        String query = q == null ? "" : q.trim().toLowerCase();
        return movieRepository.findAll().stream()
                .filter(m -> query.isEmpty()
                        || m.getTitle().toLowerCase().contains(query)
                        || (m.getCastMembers() != null && m.getCastMembers().toLowerCase().contains(query))
                        || (m.getDirector() != null && m.getDirector().toLowerCase().contains(query)))
                .filter(m -> language == null || language.isBlank() || m.getLanguage().equalsIgnoreCase(language))
                .filter(m -> genre == null || genre.isBlank() || m.getGenre().toLowerCase().contains(genre.toLowerCase()))
                .toList();
    }

    @Transactional
    public Movie create(MovieRequest req) {
        Movie m = new Movie();
        m.setCreatedAt(LocalDateTime.now());
        apply(m, req);
        return movieRepository.save(m);
    }

    @Transactional
    public Movie update(Long id, MovieRequest req) {
        Movie m = get(id);
        apply(m, req);
        return movieRepository.save(m);
    }

    @Transactional
    public void delete(Long id) {
        get(id);
        try {
            movieRepository.deleteById(id);
            movieRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("This movie has shows, reviews or bookings. Remove them first.");
        }
    }

    private void apply(Movie m, MovieRequest r) {
        m.setTitle(r.title().trim());
        m.setDescription(r.description());
        m.setGenre(r.genre().trim());
        m.setLanguage(r.language().trim());
        m.setDurationMins(r.durationMins());
        m.setRating(r.rating() == null ? 0 : r.rating());
        m.setPosterUrl(blankToNull(r.posterUrl()));
        m.setBannerUrl(blankToNull(r.bannerUrl()));
        m.setTrailerUrl(blankToNull(r.trailerUrl()));
        m.setReleaseDate(r.releaseDate());
        m.setCastMembers(r.castMembers());
        m.setDirector(r.director());
        m.setStatus(r.status() == null || r.status().isBlank() ? "NOW_SHOWING" : r.status().toUpperCase());
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
