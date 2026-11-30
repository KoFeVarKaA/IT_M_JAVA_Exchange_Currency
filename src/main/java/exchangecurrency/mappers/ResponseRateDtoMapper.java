package exchangecurrency.mappers;

import exchangecurrency.dto.request.RequestPostCurrencyDto;
import exchangecurrency.dto.response.ResponseCurrencyDto;
import exchangecurrency.dto.response.ResponseRateDto;
import exchangecurrency.entity.Currency;
import exchangecurrency.entity.Rate;
import exchangecurrency.entity.RateCurrency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

@Mapper(uses = CurrencyMapper.class)
public interface ResponseRateDtoMapper {
    ResponseRateDtoMapper INSTANCE = Mappers.getMapper(ResponseRateDtoMapper.class);

    @Mapping(source = "rate.id", target = "id")
    ResponseRateDto toDto(Rate rate,
                          Currency baseCurrency,
                          Currency targetCurrency);

    @Mapping(source = "rate.id", target = "id")
    @Mapping(source = "customRate", target = "rate")
    ResponseRateDto toDto(Rate rate,
                          Currency baseCurrency,
                          Currency targetCurrency,
                          BigDecimal customRate);

    ResponseRateDto toDto(RateCurrency rateCurrency);

    @Mapping(source = "fullName", target = "name")
    ResponseCurrencyDto toCurrencyDto(Currency currency);
}
