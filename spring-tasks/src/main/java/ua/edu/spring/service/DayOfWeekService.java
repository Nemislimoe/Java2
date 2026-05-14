package ua.edu.spring.service;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Завдання 1 & 2: Сервіс що повертає поточний день тижня.
 *
 * @Service — Spring створює один екземпляр (Singleton bean)
 * і впроваджує його скрізь де він потрібен через @Autowired або конструктор.
 */
@Service
public class DayOfWeekService {

    // Підтримувані мови: код → Locale
    private static final Map<String, Locale> SUPPORTED_LOCALES = new LinkedHashMap<>();

    static {
        SUPPORTED_LOCALES.put("uk", new Locale("uk"));          // Українська
        SUPPORTED_LOCALES.put("en", Locale.ENGLISH);            // Англійська
        SUPPORTED_LOCALES.put("de", Locale.GERMAN);             // Німецька
        SUPPORTED_LOCALES.put("it", Locale.ITALIAN);            // Італійська
        SUPPORTED_LOCALES.put("fr", Locale.FRENCH);             // Французька
        SUPPORTED_LOCALES.put("pl", new Locale("pl"));          // Польська
    }

    /**
     * Завдання 1: Повертає поточний день тижня (мова за замовчуванням — українська).
     */
    public String getCurrentDay() {
        return getCurrentDay("uk");
    }

    /**
     * Завдання 2: Повертає поточний день тижня на вказаній мові.
     *
     * @param langCode код мови (uk, en, de, it, fr, pl)
     * @return назва дня тижня на вибраній мові
     */
    public String getCurrentDay(String langCode) {
        Locale locale = SUPPORTED_LOCALES.getOrDefault(langCode, Locale.getDefault());
        return LocalDate.now()
                        .getDayOfWeek()
                        .getDisplayName(TextStyle.FULL, locale);
    }

    /**
     * Повертає номер дня тижня (1=Понеділок … 7=Неділя)
     */
    public int getDayNumber() {
        return LocalDate.now().getDayOfWeek().getValue();
    }

    /**
     * Повертає список всіх підтримуваних мов.
     */
    public Map<String, Locale> getSupportedLocales() {
        return Collections.unmodifiableMap(SUPPORTED_LOCALES);
    }
}
