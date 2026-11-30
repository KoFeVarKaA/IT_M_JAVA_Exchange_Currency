package exchangecurrency.service.validator;

import exchangecurrency.exeptons.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class ExchangeValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExchangeValidator.class);

    public static void validateAmount(String path, String amount){
        try {
            new BigDecimal(amount);
        } catch (Exception e) {
            if (amount == null || amount.isEmpty()) {
                throwInputError(path, "Некорректный запрос. Не указана сумма");}
            throwInputError(path,
                    "Ошибка валидации суммы. Проверьте корректность написания (Пример 11 или 0.1)");
        }
    }

    private static void throwInputError(String path, String message) {
        LOGGER.warn("{}: {}", path, message);
        throw new ValidationException(message);
    }
}
