package exchangecurrency.service.validator;

import exchangecurrency.exeptons.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class RateValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(RateValidator.class);

    public static void validateRate(String messageRequest, String rate){
        try {
            if (rate == null) {
                throwInputError(messageRequest,
                        "Поле rate пустое, rate = null");
            }
            BigDecimal parsedRate = new BigDecimal(rate);
        } catch (NumberFormatException e) {
            throwInputError(messageRequest,
                    "Проверьте корректность написания (Пример 11 или 0.1)");
        }
        BigDecimal parsedRate = new BigDecimal(rate);
        if (parsedRate.compareTo(BigDecimal.ZERO) <= 0) {
            throwInputError(messageRequest,
                    "Курс должен быть строго больше 0");
        }
    }

    public static void validateBodyRate(String messageRequest, String body) {
        try {
            String rate = body.split("=")[1];
        } catch (Exception e) {
            throwInputError(messageRequest,
                    "Некорректное тело запроса. " +
                            "Поле 'rate' отсутствует или равно null");
        }
        validateRate(messageRequest, body.split("=")[1]);
    }

    private static void throwInputError(String messageRequest, String message) {
        LOGGER.warn("{}: Ошибка валидации курса. {}", messageRequest, message);
        throw new ValidationException(message);
    }
}
