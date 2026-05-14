package ua.edu.spring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.edu.spring.service.RandomNumberService;

/**
 * Завдання 3 & 4: Контролер для генерації випадкових чисел.
 *
 * Демонструє:
 *   – @RequestParam з defaultValue та required=false
 *   – передачу помилки у Model для відображення у шаблоні
 *   – перенаправлення логіки у @Service
 */
@Controller
@RequestMapping("/random")
public class RandomController {

    private final RandomNumberService randomService;

    public RandomController(RandomNumberService randomService) {
        this.randomService = randomService;
    }

    /**
     * Завдання 3: GET /random → випадкове число від 0 до 100.
     * Завдання 4: GET /random?min=5&max=50 → число у діапазоні.
     */
    @GetMapping
    public String showRandom(
            @RequestParam(required = false) Integer min,
            @RequestParam(required = false) Integer max,
            Model model) {
        model.addAttribute("currentPage", "random");

        // Якщо параметри відсутні — генеруємо число 0..100 (Завдання 3)
        if (min == null && max == null) {
            model.addAttribute("number",  randomService.getRandomNumber());
            model.addAttribute("rangeMin", 0);
            model.addAttribute("rangeMax", 100);
        } else {
            // Завдання 4 — діапазон вказано
            int lo = (min != null) ? min : 0;
            int hi = (max != null) ? max : 100;
            try {
                int number = randomService.getRandomNumber(lo, hi);
                model.addAttribute("number",   number);
                model.addAttribute("rangeMin", lo);
                model.addAttribute("rangeMax", hi);
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", e.getMessage());
                model.addAttribute("rangeMin", lo);
                model.addAttribute("rangeMax", hi);
            }
        }
        return "random";  // → templates/random.html
    }
}
