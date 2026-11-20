package exchangecurrency.service.validator;

import exchangecurrency.exeptons.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class RateValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(RateValidator.class);

    public static void validateRate(String messageRequest, String rate){
        try {
            BigDecimal parsedRate = new BigDecimal(rate);
        } catch (Exception e) {
            throwInputError(messageRequest,
                    "Ошибка валидации курса. Проверьте корректность написания (Пример 11 или 0.1)");
        }
        BigDecimal parsedRate = new BigDecimal(rate);
        if (parsedRate.compareTo(BigDecimal.ZERO) <= 0) {
            throwInputError(messageRequest,
                    "Ошибка валидации курса. Курс должен быть строго больше 0");
        }
    }

    public static void validateBodyRate(String messageRequest, String body) {
        try {
            String rate = body.split("=")[1];
        } catch (Exception e) {
            throwInputError(messageRequest,
                    "Ошибка валидации курса. Некорректное тело запроса. " +
                            "Поле 'rate' отсутствует или равно null");
        }
        validateRate(messageRequest, body.split("=")[1]);
    }


    public static String getValidCodesStr(String messageRequest, String pathInfo) {
        LOGGER.info("{}{}", messageRequest, pathInfo);
        if (pathInfo == null || pathInfo.equals("/")) {
            String message = "Коды валют не указаны в URL";
            throwInputError(messageRequest, pathInfo, message);
        }
        String codesStr = pathInfo.replace("/", "").trim().toUpperCase();
        if (codesStr.length() != 6) {
            String message = "Не верный формат ввода. Должно быть " +
                    "ровно 6 английских заглавных букв (например, USDRUB)";
            throwInputError(messageRequest, "/" + pathInfo, message);
        }
        return codesStr;
    }

    private static void throwInputError(String messageRequest, String message) {
        LOGGER.warn("{}: {}", messageRequest, message);
        throw new ValidationException(message);
    }

    private static void throwInputError(String messageRequest, String pathInfo, String message) {
        LOGGER.warn("{}{}: {}", messageRequest, pathInfo, message);
        throw new ValidationException(message);
    }

}
