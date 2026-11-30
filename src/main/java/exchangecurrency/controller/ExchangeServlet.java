package exchangecurrency.controller;

import exchangecurrency.dao.jdbc.JdbcDaoCurrencies;
import exchangecurrency.dao.jdbc.JdbcDaoRates;
import exchangecurrency.dto.request.RequestGetRateDto;
import exchangecurrency.dto.response.ResponseExchangeDto;
import exchangecurrency.dto.response.ResponseRateDto;
import exchangecurrency.mappers.ResponseExchangeDtoMapper;
import exchangecurrency.service.CurrenciesService;
import exchangecurrency.service.RatesService;
import exchangecurrency.service.validator.CurrencyValidator;
import exchangecurrency.service.validator.ExchangeValidator;
import exchangecurrency.service.validator.RateValidator;
import exchangecurrency.utils.ResponseMakerUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;

@WebServlet(urlPatterns = "/exchange",
        description = "Расчет перевода определенного количества средств " +
                "из одной валюты в другую")
public class ExchangeServlet extends HttpServlet {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExchangeServlet.class);
    private RatesService service;

    public ExchangeServlet () {}

    @Override
    public void init() {
        this.service = new RatesService(new JdbcDaoCurrencies(), new JdbcDaoRates());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws UnsupportedEncodingException {
        request.setCharacterEncoding("UTF-8");
        String path = "doGET - /exchange?";
        LOGGER.info("{}{}", path, request.getQueryString());
        RequestGetRateDto requestDto = new RequestGetRateDto(
                request.getParameter("from"),
                request.getParameter("to")
        );
        CurrencyValidator.validateCode(requestDto.targetCurrencyCode());
        CurrencyValidator.validateCode(requestDto.baseCurrencyCode());
        ResponseRateDto RateDto = service.getRate(requestDto);
        ExchangeValidator.validateAmount(path, request.getParameter("amount"));
        // числа с запаятой в long передавал, конечно, гений
        BigDecimal amount =  new BigDecimal(request.getParameter("amount"));
        BigDecimal convertedAmount = amount.multiply(RateDto.rate());

        ResponseExchangeDto responseDto = ResponseExchangeDtoMapper.INSTANCE.toDto(
            RateDto, amount, convertedAmount
        );
        LOGGER.debug("doGET - /exchange?{} - ответ: {}", request.getQueryString(), responseDto);
        ResponseMakerUtil.sendJson(response, HttpServletResponse.SC_OK, responseDto);
    }
}
