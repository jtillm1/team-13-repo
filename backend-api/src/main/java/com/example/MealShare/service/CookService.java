package com.example.MealShare.service;

import com.example.MealShare.entity.CookEntity;
import com.example.MealShare.repository.CookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class CookService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final CookRepository cookRepository;

    public CookService(CookRepository cookRepository) {
        this.cookRepository = cookRepository;
    }

    public List<CookEntity> getAllCooks() {
        return cookRepository.findAll();
    }

    /** Cooks that list the given cuisine (case-insensitive). */
    public List<CookEntity> getCooksByCuisine(String cuisine) {
        String wanted = cuisine.trim();
        return cookRepository.findAll().stream()
                .filter(cook -> cook.getCuisineTags().stream().anyMatch(tag -> tag.equalsIgnoreCase(wanted)))
                .toList();
    }

    public CookEntity getCookById(Long id) {
        return cookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "We couldn't find a cook with id " + id + "."));
    }

    public CookEntity createCook(CookEntity cook) {
        requirePassword(cook.getPassword());
        cook.setEmail(normalize(cook.getEmail()));
        if (cookRepository.existsByEmail(cook.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with that email already exists. Try logging in instead.");
        }
        cook.setId(null); // force an INSERT; the database generates the id
        if (cook.getJoinedDate() == null) {
            cook.setJoinedDate(LocalDate.now());
        }
        return cookRepository.save(cook);
    }

    public CookEntity updateCook(Long id, CookEntity updated) {
        CookEntity existing = getCookById(id);

        String email = normalize(updated.getEmail());
        if (cookRepository.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Another account already uses that email.");
        }

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setEmail(email);
        existing.setLocation(updated.getLocation());
        existing.setPhone(updated.getPhone());
        existing.setPriceRange(updated.getPriceRange());
        existing.setCuisineTags(updated.getCuisineTags());
        existing.setDietaryTags(updated.getDietaryTags());

        // Optional on update: keep the old value when the request leaves these out.
        if (updated.getPassword() != null && !updated.getPassword().isBlank()) {
            requirePassword(updated.getPassword());
            existing.setPassword(updated.getPassword());
        }
        if (updated.getRating() != null) {
            existing.setRating(updated.getRating());
        }
        if (updated.getJoinedDate() != null) {
            existing.setJoinedDate(updated.getJoinedDate());
        }
        return cookRepository.save(existing);
    }

    public void deleteCook(Long id) {
        cookRepository.delete(getCookById(id));
    }

    /** Checks the email and password; the same message is used for both so neither is revealed. */
    public CookEntity login(String email, String password) {
        return cookRepository.findByEmail(normalize(email))
                .filter(cook -> password.equals(cook.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "We couldn't find an account with that email and password."));
    }

    private void requirePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}