package com.cinebook.service;

import com.cinebook.entity.*;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * "AI" features using plain Java scoring logic (no paid API):
 *  1. personalised recommendations  2. trending  3. smart (natural-language) search  4. similar movies
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final MovieRepository movieRepository;
    private final BookingRepository bookingRepository;
    private final WishlistRepository wishlistRepository;
    private final ReviewRepository reviewRepository;
    private final UserService userService;

    /** Words people type -> the genre we store. */
    private static final Map<String, String> SYNONYMS = Map.ofEntries(
            Map.entry("funny", "comedy"), Map.entry("laugh", "comedy"), Map.entry("hilarious", "comedy"),
            Map.entry("scary", "horror"), Map.entry("spooky", "horror"), Map.entry("ghost", "horror"),
            Map.entry("love", "romance"), Map.entry("romantic", "romance"), Map.entry("date", "romance"),
            Map.entry("kids", "animation"), Map.entry("cartoon", "animation"), Map.entry("children", "family"),
            Map.entry("thrill", "thriller"), Map.entry("suspense", "thriller"), Map.entry("edge", "thriller"),
            Map.entry("emotional", "drama"), Map.entry("sad", "drama"), Map.entry("serious", "drama"),
            Map.entry("space", "sci-fi"), Map.entry("scifi", "sci-fi"), Map.entry("future", "sci-fi"),
            Map.entry("fight", "action"), Map.entry("explosive", "action"), Map.entry("detective", "mystery"),
            Map.entry("police", "crime"), Map.entry("gangster", "crime"));

    private static List<String> genresOf(Movie m) {
        return Arrays.stream(m.getGenre().split(",")).map(g -> g.trim().toLowerCase()).filter(g -> !g.isEmpty()).toList();
    }

    // ------------------------------------------------------------- trending
    public List<Movie> trending(int limit) {
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Object[] row : bookingRepository.trendingMovieIds(since)) ids.add((Long) row[0]);

        Map<Long, Movie> byId = movieRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Movie::getId, m -> m));
        List<Movie> result = new ArrayList<>();
        for (Long id : ids) if (byId.containsKey(id)) result.add(byId.get(id));

        // not enough bookings yet -> fill with the best rated movies that are now showing
        for (Movie m : movieRepository.findByStatusOrderByRatingDesc("NOW_SHOWING")) {
            if (result.size() >= limit) break;
            if (!ids.contains(m.getId())) result.add(m);
        }
        return result.stream().limit(limit).toList();
    }

    // ------------------------------------------------------ recommendations
    public List<Movie> recommend(String email, int limit) {
        User user = userService.getByEmail(email);
        Map<String, Double> genreW = new HashMap<>();
        Map<String, Double> langW = new HashMap<>();
        Set<Long> watched = new HashSet<>();

        if (user.getPreferredGenres() != null) {
            for (String g : user.getPreferredGenres().split(",")) {
                if (!g.isBlank()) genreW.merge(g.trim().toLowerCase(), 3.0, Double::sum);
            }
        }
        for (Booking b : bookingRepository.findByUserIdOrderByCreatedAtDesc(user.getId())) {
            if (!"CONFIRMED".equals(b.getStatus())) continue;
            Movie m = b.getShow().getMovie();
            watched.add(m.getId());
            genresOf(m).forEach(g -> genreW.merge(g, 3.0, Double::sum));
            langW.merge(m.getLanguage().toLowerCase(), 2.0, Double::sum);
        }
        for (Wishlist w : wishlistRepository.findByUserId(user.getId())) {
            genresOf(w.getMovie()).forEach(g -> genreW.merge(g, 2.0, Double::sum));
            langW.merge(w.getMovie().getLanguage().toLowerCase(), 1.0, Double::sum);
        }
        for (Review r : reviewRepository.findByUserId(user.getId())) {
            double delta = r.getRating() >= 4 ? 2.0 : (r.getRating() <= 2 ? -2.0 : 0);
            genresOf(r.getMovie()).forEach(g -> genreW.merge(g, delta, Double::sum));
        }

        if (genreW.isEmpty() && langW.isEmpty()) return trending(limit);   // new user -> trending

        record Scored(Movie movie, double score) {}
        return movieRepository.findAll().stream()
                .map(m -> {
                    double score = genresOf(m).stream().mapToDouble(g -> genreW.getOrDefault(g, 0.0)).sum() * 2
                            + langW.getOrDefault(m.getLanguage().toLowerCase(), 0.0)
                            + m.getRating() / 2.0;
                    if (watched.contains(m.getId())) score -= 8;        // prefer things not seen yet
                    if ("UPCOMING".equals(m.getStatus())) score -= 1;
                    return new Scored(m, score);
                })
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(limit)
                .map(Scored::movie).toList();
    }

    // ---------------------------------------------------------- smart search
    public List<Movie> smartSearch(String q) {
        if (q == null || q.isBlank()) return List.of();
        Set<String> tokens = new LinkedHashSet<>();
        for (String t : q.toLowerCase().split("[^a-z0-9\\-]+")) {
            if (t.length() < 2) continue;
            tokens.add(t);
            if (SYNONYMS.containsKey(t)) tokens.add(SYNONYMS.get(t));   // "funny" also searches "comedy"
        }
        record Scored(Movie movie, double score) {}
        return movieRepository.findAll().stream().map(m -> {
            double s = 0;
            String title = m.getTitle().toLowerCase();
            String genre = m.getGenre().toLowerCase();
            String lang = m.getLanguage().toLowerCase();
            String cast = ((m.getCastMembers() == null ? "" : m.getCastMembers()) + " "
                    + (m.getDirector() == null ? "" : m.getDirector())).toLowerCase();
            String desc = m.getDescription() == null ? "" : m.getDescription().toLowerCase();
            for (String t : tokens) {
                if (title.contains(t)) s += 5;
                if (genre.contains(t)) s += 3;
                if (lang.equals(t)) s += 3;
                if (cast.contains(t)) s += 2;
                if (desc.contains(t)) s += 1;
            }
            return new Scored(m, s > 0 ? s + m.getRating() / 10.0 : 0);
        }).filter(x -> x.score() > 0)
          .sorted(Comparator.comparingDouble(Scored::score).reversed())
          .limit(12).map(Scored::movie).toList();
    }

    // -------------------------------------------------------------- similar
    public List<Movie> similar(Long movieId, int limit) {
        Movie base = movieRepository.findById(movieId).orElseThrow(() -> ApiException.notFound("Movie not found"));
        Set<String> baseGenres = new HashSet<>(genresOf(base));
        record Scored(Movie movie, double score) {}
        return movieRepository.findAll().stream()
                .filter(m -> !m.getId().equals(movieId))
                .map(m -> {
                    long overlap = genresOf(m).stream().filter(baseGenres::contains).count();
                    double score = overlap * 2 + (m.getLanguage().equalsIgnoreCase(base.getLanguage()) ? 1 : 0) + m.getRating() / 10;
                    return new Scored(m, overlap == 0 ? 0 : score);
                })
                .filter(x -> x.score() > 0)
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(limit).map(Scored::movie).toList();
    }
}
