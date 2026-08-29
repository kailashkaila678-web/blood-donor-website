package com.blooddonor.service;

import com.blooddonor.model.Donor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Donor Behaviour Analytics.
 *
 * Real-time availability score (0-100) calculated from:
 *  1. Days since last donation  (medical eligibility gap: 90 days)
 *  2. Past response rate        (how often donor said yes)
 *  3. Donation history / loyalty
 *  4. Donor's own availability toggle
 */
@Service
public class PredictionService {

    public void predict(Donor d) {
        int score = 0;

        // 1. Recency / eligibility (max 45 points)
        long days = d.getLastDonationDate() == null
                ? 400
                : ChronoUnit.DAYS.between(d.getLastDonationDate(), LocalDate.now());

        if (days >= 120) score += 45;
        else if (days >= 90) score += 38;
        else if (days >= 60) score += 20;
        else if (days >= 30) score += 8;
        else score += 0; // recently donated -> not eligible

        // 2. Response behaviour (max 30 points)
        int rr = d.getResponseRate() == null ? 50 : d.getResponseRate();
        score += Math.round(rr * 0.30f);

        // 3. Loyalty (max 15 points)
        int td = d.getTotalDonations() == null ? 0 : d.getTotalDonations();
        score += Math.min(td * 3, 15);

        // 4. Self declared availability (max 10 points)
        if (Boolean.TRUE.equals(d.getAvailable())) score += 10;

        if (score > 100) score = 100;
        if (days < 90) score = Math.min(score, 40); // medically not eligible yet

        d.setAvailabilityScore(score);
        d.setAvailabilityLabel(label(score, days));
    }

    private String label(int score, long days) {
        if (days < 90) return "Not Eligible Yet";
        if (score >= 75) return "Highly Available";
        if (score >= 50) return "Likely Available";
        if (score >= 30) return "May Be Available";
        return "Unlikely";
    }
}
