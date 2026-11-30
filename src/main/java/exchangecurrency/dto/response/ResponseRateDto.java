package exchangecurrency.dto.response;

import exchangecurrency.entity.Currency;

import java.math.BigDecimal;

public record ResponseRateDto (
        long id,
        ResponseCurrencyDto baseCurrency,
        ResponseCurrencyDto targetCurrency,
        BigDecimal rate
) {}

