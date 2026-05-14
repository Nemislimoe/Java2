package ua.edu.spring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.edu.spring.model.Quote;
import ua.edu.spring.service.QuoteService;

import java.util.Optional;

/**
 * Завдання 5 & 6: Контролер для випадкових цитат.
 *
 * Демонструє:
 *   – роботу з Optional<T>
 *   – передачу списку категорій у шаблон
 *   – обробку відсутнього результату
 */
@Controller
@RequestMapping("/quote")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    /**
     * Завдання 5: GET /quote → випадкова цитата будь-якої категорії.
     * Завдання 6: GET /quote?category=Технології → цитата з конкретної категорії.
     *
     * @RequestParam(required = false) — параметр необов'язковий
     */
    @GetMapping
    public String showQuote(
            @RequestParam(required = false) String category,
            Model model) {
        model.addAttribute("currentPage", "quote");

        // Завдання 5 & 6: вибір цитати (з категорією або без)
        if (category == null || category.isBlank()) {
            Quote q = quoteService.getRandomQuote();
            model.addAttribute("quote", q);
        } else {
            Optional<Quote> optQuote = quoteService.getRandomQuote(category);
            if (optQuote.isPresent()) {
                model.addAttribute("quote", optQuote.get());
            } else {
                model.addAttribute("error",
                    "Цитат у категорії «" + category + "» не знайдено.");
            }
            model.addAttribute("selectedCategory", category);
        }

        // Завжди передаємо список категорій для відображення фільтру
        model.addAttribute("categories", quoteService.getCategories());
        return "quote";  // → templates/quote.html
    }
}
