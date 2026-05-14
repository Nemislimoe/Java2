package ua.edu.spring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.edu.spring.service.DayOfWeekService;

/**
 * Завдання 1 & 2: Контролер для відображення дня тижня.
 *
 * @Controller — Spring MVC реєструє цей клас як обробник HTTP-запитів.
 * Методи повертають назви Thymeleaf-шаблонів (рядки).
 *
 * Dependency Injection через конструктор:
 * Spring сам знаходить bean DayOfWeekService і передає в конструктор.
 */
@Controller
@RequestMapping("/day")
public class DayController {

    private final DayOfWeekService dayService;

    // Constructor Injection — рекомендований Spring спосіб
    public DayController(DayOfWeekService dayService) {
        this.dayService = dayService;
    }

    /**
     * Завдання 1: GET /day → показати поточний день (українська).
     * Завдання 2: GET /day?lang=en → показати день на вибраній мові.
     *
     * @RequestParam(defaultValue = "uk") — якщо параметр відсутній, використовує "uk"
     * Model — контейнер для передачі даних у Thymeleaf-шаблон
     */
    @GetMapping
    public String showDay(@RequestParam(defaultValue = "uk") String lang, Model model) {
        model.addAttribute("dayName",   dayService.getCurrentDay(lang));
        model.addAttribute("dayNumber", dayService.getDayNumber());
        model.addAttribute("lang",      lang);
        model.addAttribute("locales",   dayService.getSupportedLocales());
        model.addAttribute("currentPage", "day");
        return "day";   // → src/main/resources/templates/day.html
    }
}
