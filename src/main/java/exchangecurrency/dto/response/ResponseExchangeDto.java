package exchangecurrency.dto.response;

import exchangecurrency.entity.Currency;

import java.math.BigDecimal;

public record ResponseExchangeDto (
        ResponseCurrencyDto baseCurrency,
        ResponseCurrencyDto targetCurrency,
        BigDecimal rate,
        BigDecimal amount,
        BigDecimal convertedAmount
){
}
