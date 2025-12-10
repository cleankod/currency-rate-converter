package pl.cleankod.exchange.core.gateway;

import feign.Param;
import feign.RequestLine;
import pl.cleankod.exchange.core.domain.nbp.RateWrapper;

public interface ExchangeRatesNbpClient {
    @RequestLine("GET /exchangerates/rates/{table}/{currency}/2022-02-08")
    RateWrapper fetch(@Param("table") String table, @Param("currency") String currency);
}
