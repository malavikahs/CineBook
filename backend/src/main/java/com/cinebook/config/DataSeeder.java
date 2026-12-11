package com.cinebook.config;

import com.cinebook.dto.Dtos.ScreenRequest;
import com.cinebook.entity.*;
import com.cinebook.repository.*;
import com.cinebook.service.TheatreService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.List;

/**
 * Runs once at startup and fills an empty database with: roles, the admin account, 12 sample movies,
 * theatres + screens + seats, shows for the next 5 days and coupons. Safe to run many times.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final ShowRepository showRepository;
    private final CouponRepository couponRepository;
    private final TheatreService theatreService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRolesAndAdmin();
        if (movieRepository.count() == 0) seedMovies();
        if (theatreRepository.count() == 0) seedTheatres();
        if (couponRepository.count() == 0) seedCoupons();
        seedShows();
        log.info("CineBook ready. Admin login: admin@cinebook.com / Admin@123");
    }

    private void seedRolesAndAdmin() {
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));
        if (!userRepository.existsByEmail("admin@cinebook.com")) {
            userRepository.save(User.builder().name("CineBook Admin").email("admin@cinebook.com")
                    .password(passwordEncoder.encode("Admin@123")).role(adminRole)
                    .createdAt(LocalDateTime.now()).build());
        }
    }

    private void seedMovies() {
        movie("Midnight Protocol", "Action,Thriller", "English", 138, 8.1, "NOW_SHOWING", "2026-11-20", "Ethan Cross, Mira Voss, Daniel Okoye", "Rhea Malhotra",
                "A burned-out intelligence analyst has one night to stop a cyber-heist that could black out an entire city.");
        movie("Monsoon Letters", "Romance,Drama", "Hindi", 142, 7.9, "NOW_SHOWING", "2026-11-27", "Aarav Kapoor, Naina Sethi", "Kabir Anand",
                "Two strangers exchange handwritten letters through one rainy season in Mumbai and slowly fall for the voice behind the words.");
        movie("Kaaval", "Action,Crime", "Tamil", 155, 8.3, "NOW_SHOWING", "2026-11-13", "Vikram Selvan, Anjali Devi", "Mohan Raj",
                "An honest inspector takes on a powerful smuggling syndicate in a coastal town where everyone owes someone a favour.");
        movie("The Last Orbit", "Sci-Fi,Adventure", "English", 149, 8.4, "NOW_SHOWING", "2026-11-06", "Lena Hart, Marcus Bell, Yuki Tanaka", "Oliver Grant",
                "When their station loses contact with Earth, a crew of five must travel through a debris field to bring humanity's last message home.");
        movie("Mane Habba", "Family,Comedy", "Kannada", 128, 7.6, "NOW_SHOWING", "2026-11-28", "Dhruva Gowda, Meghana Rao", "Suresh Hegde",
                "A big joint family gathers for one chaotic wedding in Mysuru where every secret comes out before the muhurtham.");
        movie("Shadow Lane", "Horror,Mystery", "Telugu", 121, 7.2, "NOW_SHOWING", "2026-12-04", "Priya Varma, Karthik Reddy", "Naveen Chandra",
                "A group of friends renting a heritage house in Hyderabad discover why its last tenants never left.");
        movie("Laugh Riot", "Comedy", "Hindi", 132, 7.0, "NOW_SHOWING", "2026-11-21", "Rohan Mehra, Simran Bedi, Pankaj Tiwari", "Anil Deshmukh",
                "Three failed stand-up comedians accidentally become bodyguards for a very nervous politician.");
        movie("Paper Kingdoms", "Animation,Family,Adventure", "English", 104, 8.0, "NOW_SHOWING", "2026-11-25", "Voices of Ella Brooks, Sam Rivera", "Chloe Winters",
                "A girl folds a paper boat that sails into a hidden world where origami kingdoms are at war.");
        movie("Iron Verdict", "Drama,Crime,Thriller", "Hindi", 160, 8.5, "NOW_SHOWING", "2026-10-30", "Rajat Bhargava, Tanvi Joshi, Irfan Qureshi", "Siddharth Rao",
                "A retired judge reopens the case that ended his career and uncovers who really controlled the courtroom.");
        movie("Neon Dynasty", "Sci-Fi,Action", "English", 144, 0.0, "UPCOMING", "2026-12-25", "Jade Moreno, Kenji Ito", "Victor Hale",
                "In a city ruled by rival corporations, a courier steals data that could topple every dynasty at once.");
        movie("Sandalwood Nights", "Romance,Comedy", "Kannada", 136, 0.0, "UPCOMING", "2026-12-19", "Yash Naik, Shruthi Bhat", "Pavan Kumar",
                "A film-set romance in Bengaluru gets complicated when the lead pair secretly can't stand each other.");
        movie("Rudhra Veeran", "Action,Drama", "Telugu", 165, 0.0, "UPCOMING", "2027-01-14", "Teja Kumar, Lavanya Rao", "S. Prasad",
                "A village warrior returns to defend his land against a ruthless mining baron in this large-scale action drama.");
    }

    private void movie(String title, String genre, String language, int mins, double rating, String status,
                       String release, String cast, String director, String description) {
        movieRepository.save(Movie.builder().title(title).genre(genre).language(language).durationMins(mins)
                .rating(rating).status(status).releaseDate(LocalDate.parse(release)).castMembers(cast)
                .director(director).description(description).createdAt(LocalDateTime.now()).build());
    }

    private void seedTheatres() {
        String[][] data = {
                {"CineBook Grand - Indiranagar", "Bengaluru", "100 Feet Road, Indiranagar"},
                {"Starlight Cinemas - Koramangala", "Bengaluru", "80 Feet Road, Koramangala"},
                {"Galaxy Multiplex - Whitefield", "Bengaluru", "ITPL Main Road, Whitefield"},
                {"Regal Pearl - Andheri", "Mumbai", "Link Road, Andheri West"},
                {"Silver Screen - Jubilee Hills", "Hyderabad", "Road No. 36, Jubilee Hills"},
                {"Marina Cinemas - T Nagar", "Chennai", "Usman Road, T Nagar"}};
        for (String[] d : data) {
            Theatre t = theatreRepository.save(Theatre.builder().name(d[0]).city(d[1]).address(d[2]).build());
            theatreService.createScreen(new ScreenRequest(t.getId(), "Screen 1", 6, 10));
            theatreService.createScreen(new ScreenRequest(t.getId(), "Screen 2", 7, 12));
        }
    }

    private void seedCoupons() {
        LocalDate far = LocalDate.of(2030, 12, 31);
        couponRepository.saveAll(List.of(
                Coupon.builder().code("WELCOME50").description("50% off on your first booking (max Rs.150)")
                        .discountPercent(50).maxDiscount(150).minAmount(200).validTill(far).active(true).build(),
                Coupon.builder().code("MOVIE20").description("20% off on any booking (max Rs.100)")
                        .discountPercent(20).maxDiscount(100).minAmount(300).validTill(far).active(true).build(),
                Coupon.builder().code("WEEKEND10").description("10% off, all week long (max Rs.80)")
                        .discountPercent(10).maxDiscount(80).minAmount(0).validTill(far).active(true).build()));
    }

    /** If there are no upcoming shows (first run, or app restarted days later) create 5 days of shows. */
    private void seedShows() {
        LocalDateTime now = LocalDateTime.now();
        if (!showRepository.findByShowTimeAfterOrderByShowTime(now).isEmpty()) return;
        List<Movie> playing = movieRepository.findByStatusOrderByRatingDesc("NOW_SHOWING");
        List<Screen> screens = screenRepository.findAll();
        if (playing.isEmpty() || screens.isEmpty()) return;

        LocalTime[] slots = {LocalTime.of(10, 0), LocalTime.of(13, 30), LocalTime.of(17, 0), LocalTime.of(21, 0)};
        double[] prices = {150, 180, 200, 220, 250};
        int count = 0;
        for (int day = 0; day < 5; day++) {
            for (int s = 0; s < screens.size(); s++) {
                for (int slot = 0; slot < slots.length; slot++) {
                    LocalDateTime time = LocalDate.now().plusDays(day).atTime(slots[slot]);
                    if (time.isBefore(now)) continue;
                    Movie m = playing.get((s + slot + day) % playing.size());
                    showRepository.save(Show.builder().movie(m).screen(screens.get(s)).showTime(time)
                            .price(prices[(s + slot) % prices.length]).build());
                    count++;
                }
            }
        }
        log.info("Seeded {} shows", count);
    }
}
