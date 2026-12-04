package exchangecurrency.service;

import exchangecurrency.dao.DaoCurrencies;
import exchangecurrency.dao.DaoRates;
import exchangecurrency.dao.jdbc.JdbcDaoCurrencies;
import exchangecurrency.dao.jdbc.JdbcDaoRates;
import exchangecurrency.dto.request.RequestGetRateDto;
import exchangecurrency.dto.request.RequestPatchRateDto;
import exchangecurrency.dto.response.ResponseRateDto;
import exchangecurrency.entity.Currency;
import exchangecurrency.entity.Rate;
import exchangecurrency.entity.RateCurrency;
import exchangecurrency.exeptons.DatabaseException;
import exchangecurrency.exeptons.ObjectAlreadyExistsException;
import exchangecurrency.exeptons.ObjectNotFoundException;
import exchangecurrency.exeptons.ValidationException;
import exchangecurrency.mappers.RateMapper;
import exchangecurrency.mappers.ResponseRateDtoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class RatesService {
    private final DaoCurrencies daoCurrencies;
    private final DaoRates daoRates;
    private static final Logger LOGGER = LoggerFactory.getLogger(RatesService.class);

    public RatesService (DaoCurrencies daoCurrencies, DaoRates daoRates) {
        this.daoCurrencies = daoCurrencies;
        this.daoRates = daoRates;
    }

    public ResponseRateDto getRate(RequestGetRateDto dto) {
        Optional<Currency> baseCurrencyOpt = daoCurrencies.getByCode(dto.baseCurrencyCode());
        Optional<Currency> targetCurrencyOpt = daoCurrencies.getByCode(dto.targetCurrencyCode());
        if (baseCurrencyOpt.isEmpty() || targetCurrencyOpt.isEmpty()) {
            LOGGER.warn("Валюты с code = '{}' и/или '{}' не найдены",
                    dto.baseCurrencyCode(), dto.targetCurrencyCode());
            throw new ObjectNotFoundException("Валюты с code = '%s' и/или '%s' не найдены"
                    .formatted(dto.baseCurrencyCode(), dto.targetCurrencyCode()));
        }

        String baseCurrencyId = String.valueOf(baseCurrencyOpt.get().id());
        String targetCurrencyId = String.valueOf(targetCurrencyOpt.get().id());

        Optional<Rate> rateAB = daoRates.getByIds(baseCurrencyId, targetCurrencyId);
        if (rateAB.isPresent()) {return ResponseRateDtoMapper.INSTANCE.toDto(
                rateAB.get(), baseCurrencyOpt.get(), targetCurrencyOpt.get());
        }
        String message = """
                Курс обмена для валютных пар с id %s:%s не найден\
                """.formatted(baseCurrencyId, targetCurrencyId);
        LOGGER.warn("{}", message);
        throw new ObjectNotFoundException(message);
    }

    public List<ResponseRateDto> getAllRates() {
        Optional<List<RateCurrency>> ratesOpt = daoRates.getAll();
        return ratesOpt.map(rates -> rates.stream()
                        .map(ResponseRateDtoMapper.INSTANCE::toDto).toList())
                .orElse(Collections.emptyList());
    }

    public ResponseRateDto postUpdateRate(RequestPatchRateDto dto, boolean isNew){
        String rateCodesMessage = "с code = '%s' и/или '%s'"
                .formatted(dto.baseCurrencyCode(), dto.targetCurrencyCode());

        if (dto.baseCurrencyCode().equals(dto.targetCurrencyCode())){
            String message = "Ошибка валидации. Коды валют не могу совпадать";
            LOGGER.warn(message);
            throw new ValidationException(message);
        }

        Optional<Currency> baseCurrencyOpt = daoCurrencies.getByCode(dto.baseCurrencyCode());
        Optional<Currency> targetCurrencyOpt = daoCurrencies.getByCode(dto.targetCurrencyCode());
        if (baseCurrencyOpt.isEmpty() || targetCurrencyOpt.isEmpty()) {
            LOGGER.warn(" Валюты {} не найдены", rateCodesMessage);
            throw new ObjectNotFoundException("Валюты " +rateCodesMessage+ " не найдены");
        }

        String baseCurrencyId = String.valueOf(baseCurrencyOpt.get().id());
        String targetCurrencyId = String.valueOf(targetCurrencyOpt.get().id());

        if (isNew) {
            Optional<Rate> rateInstance = daoRates.getByIds(baseCurrencyId, targetCurrencyId);
            if (rateInstance.isPresent()) {
                String message = "Обменный курс для валют " + rateCodesMessage + "уже существует";
                LOGGER.warn("{}", message);
                throw new ObjectAlreadyExistsException(message);
            }

            daoRates.post(RateMapper.INSTANCE.toEntity(0,
                    Long.parseLong(baseCurrencyId),
                    Long.parseLong(targetCurrencyId),
                    dto.rate()
            ));
        } else {
            Optional<Rate> rateInstance = daoRates.getByIds(baseCurrencyId, targetCurrencyId);
            if (rateInstance.isEmpty()) {
                String message = "Обменного курса для валют " + rateCodesMessage + "не существует";
                LOGGER.warn("{}", message);
                throw new ObjectNotFoundException(message);
            }
            daoRates.update(RateMapper.INSTANCE.toEntity(
                    rateInstance.get().id(),
                    Long.parseLong(baseCurrencyId),
                    Long.parseLong(targetCurrencyId),
                    dto.rate()
            ));
        }
        Optional<Rate> savedRateOpt = daoRates.getByIds(baseCurrencyId, targetCurrencyId);
        if (savedRateOpt.isEmpty()) {
        String message = "Ошибка создания или получения обменного курса для валют "
                +rateCodesMessage;
        LOGGER.error("{}", message);
        throw new DatabaseException(message);
        }
        return ResponseRateDtoMapper.INSTANCE.toDto(
                savedRateOpt.get(), baseCurrencyOpt.get(), targetCurrencyOpt.get());
    }
}


