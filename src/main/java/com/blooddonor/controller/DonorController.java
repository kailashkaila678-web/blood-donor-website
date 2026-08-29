package com.blooddonor.controller;

import com.blooddonor.model.Donor;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.service.PredictionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Controller
public class DonorController {

    private final DonorRepository repo;
    private final PredictionService prediction;

    public DonorController(DonorRepository repo, PredictionService prediction) {
        this.repo = repo;
        this.prediction = prediction;
    }

    /** Empty text boxes (e.g. blank date) become null instead of crashing. */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    public static final List<String> BLOOD_GROUPS =
            List.of("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-");

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("totalDonors", repo.count());
        model.addAttribute("groups", BLOOD_GROUPS);
        return "index";
    }

    // ---------------- Register ----------------

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("groups", BLOOD_GROUPS);
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Donor donor, Model model) {
        if (repo.findByEmail(donor.getEmail()).isPresent()) {
            model.addAttribute("groups", BLOOD_GROUPS);
            model.addAttribute("error", "This email is already registered.");
            return "register";
        }
        if (donor.getTotalDonations() == null) donor.setTotalDonations(0);
        if (donor.getResponseRate() == null) donor.setResponseRate(50);
        if (donor.getAvailable() == null) donor.setAvailable(true);
        repo.save(donor);
        return "redirect:/login?registered=true";
    }

    // ---------------- Login / Logout ----------------

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Optional<Donor> found = repo.findByEmailAndPassword(email, password);
        if (found.isEmpty()) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
        session.setAttribute("donorId", found.get().getId());
        return "redirect:/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ---------------- Dashboard (my details) ----------------

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long id = (Long) session.getAttribute("donorId");
        if (id == null) return "redirect:/login";

        Donor donor = repo.findById(id).orElse(null);
        if (donor == null) return "redirect:/logout";

        prediction.predict(donor);
        model.addAttribute("donor", donor);
        return "dashboard";
    }

    /** Donor records a new donation - behaviour data updates in real time. */
    @PostMapping("/donated")
    public String donated(HttpSession session) {
        Long id = (Long) session.getAttribute("donorId");
        if (id == null) return "redirect:/login";
        repo.findById(id).ifPresent(d -> {
            d.setLastDonationDate(LocalDate.now());
            d.setTotalDonations((d.getTotalDonations() == null ? 0 : d.getTotalDonations()) + 1);
            d.setResponseRate(Math.min(100, (d.getResponseRate() == null ? 50 : d.getResponseRate()) + 5));
            repo.save(d);
        });
        return "redirect:/dashboard";
    }

    @PostMapping("/toggle-availability")
    public String toggle(HttpSession session) {
        Long id = (Long) session.getAttribute("donorId");
        if (id == null) return "redirect:/login";
        repo.findById(id).ifPresent(d -> {
            d.setAvailable(!Boolean.TRUE.equals(d.getAvailable()));
            repo.save(d);
        });
        return "redirect:/dashboard";
    }

    // ---------------- Search donors by blood group ----------------

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String bloodGroup,
                         @RequestParam(required = false) String city,
                         Model model) {
        model.addAttribute("groups", BLOOD_GROUPS);
        model.addAttribute("bloodGroup", bloodGroup);
        model.addAttribute("city", city);

        if (bloodGroup != null && !bloodGroup.isBlank()) {
            List<Donor> donors = (city == null || city.isBlank())
                    ? repo.findByBloodGroup(bloodGroup)
                    : repo.findByBloodGroupAndCityContainingIgnoreCase(bloodGroup, city);

            donors.forEach(prediction::predict);
            donors.sort(Comparator.comparingInt(Donor::getAvailabilityScore).reversed());
            model.addAttribute("donors", donors);
        }
        return "search";
    }
}
