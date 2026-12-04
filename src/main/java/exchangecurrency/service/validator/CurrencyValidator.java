package exchangecurrency.service.validator;

import exchangecurrency.dto.request.RequestPostCurrencyDto;
import exchangecurrency.exeptons.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CurrencyValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(CurrencyValidator.class);

    private static final String CURRENCY_CODE_REGEX  = "^[A-Z]+$";
    private static final String CURRENCY_NAME_REGEX = "^[a-zA-Z ]+$";

    public static void validate(RequestPostCurrencyDto dto) {
        if (dto.fullName() == null || dto.code() == null || dto.sign() == null){
            throwInputError("Ошибка ввода. В одно из полей передано нулевое значение");
        }
        else if (dto.sign().length() > 10 || dto.sign().isEmpty()) {
            throwInputError("Ошибка ввода. Длина знака валюты должна быть от 1 до 10 символов");}
        else if (dto.fullName().isEmpty() || !dto.fullName().matches(CURRENCY_NAME_REGEX)) {
            throwInputError("Ошибка ввода. Имя валюты может содержать только английские буквы");}
        else {validateCode(dto.code());}

    }

    public static void validateCode(String code){
        if (code == null || code.isEmpty()) {
            throwInputError("Некорректный запрос. Не указан код валюты");}
        else if (code.length() != 3) {
            throwInputError("Ошибка ввода. Длина кода валюты должна составлять 3 символа");}
        else if (!code.matches(CURRENCY_CODE_REGEX)) {
            throwInputError("Ошибка ввода. Код может состоять только из английский заглавных букв");}
    }

    public static void validateCodes(String CurrencyCode1, String CurrencyCode2) {
        validateCode(CurrencyCode1);
        validateCode(CurrencyCode2);
    }

    public static String getValidCodesStr(String messageRequest, String pathInfo) {
        LOGGER.info("{}{}", messageRequest, pathInfo);
        if (pathInfo == null || pathInfo.equals("/")) {
            String message = "Коды валют не указаны в URL";
            throwInputError(messageRequest, pathInfo, message);
        }
        String codesStr = pathInfo.replace("/", "").trim();
        if (codesStr.length() != 6) {
            String message = "Некорректная длина кодов валют. Должно быть " +
                    "ровно 6 английских заглавных букв (например, USDRUB)";
            throwInputError(messageRequest, "/" + pathInfo, message);
        }
        if (!codesStr.substring(0, 3).matches(CURRENCY_CODE_REGEX) ||
                !codesStr.substring(3, 6).matches(CURRENCY_CODE_REGEX)) {
            String message = "Не верный формат ввода. Должно быть " +
                    "ровно 6 английских заглавных букв (например, USDRUB)";
            throwInputError(messageRequest, "/" + pathInfo, message);
        }
        return codesStr;
    }

    private static void throwInputError(String message) {
        LOGGER.warn("doPost - /currencies: {}", message);
        throw new ValidationException(message);
    }

    private static void throwInputError(String messageRequest, String pathInfo, String message) {
        LOGGER.warn("{}{}: {}", messageRequest, pathInfo, message);
        throw new ValidationException(message);
    }
}
