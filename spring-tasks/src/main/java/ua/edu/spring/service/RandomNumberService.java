package ua.edu.spring.service;

import org.springframework.stereotype.Service;
import java.util.Random;

/**
 * Завдання 3 & 4: Сервіс для генерації випадкових чисел.
 *
 * @Service реєструє клас як Spring bean.
 * Spring сам керує його життєвим циклом (створення, ін'єкція, знищення).
 */
@Service
public class RandomNumberService {

    private final Random random = new Random();

    /**
     * Завдання 3: Повертає випадкове число від 0 до 100.
     */
    public int getRandomNumber() {
        return random.nextInt(101); // 0..100
    }

    /**
     * Завдання 4: Повертає випадкове число в заданому діапазоні [min, max].
     *
     * @param min нижня межа (включно)
     * @param max верхня межа (включно)
     * @return випадкове число у діапазоні
     * @throws IllegalArgumentException якщо min > max
     */
    public int getRandomNumber(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException(
                "min (%d) не може бути більше за max (%d)".formatted(min, max));
        }
        return min + random.nextInt(max - min + 1);
    }

    /**
     * Допоміжний: повертає кілька випадкових чисел одночасно.
     */
    public int[] getMultipleNumbers(int min, int max, int count) {
        return random.ints(count, min, max + 1).toArray();
    }
}
