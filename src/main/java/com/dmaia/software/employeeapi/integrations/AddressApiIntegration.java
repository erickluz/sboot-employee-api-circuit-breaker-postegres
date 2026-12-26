package com.dmaia.software.employeeapi.integrations;

import com.dmaia.software.employeeapi.exeptions.AddressUnavailableException;
import com.dmaia.software.employeeapi.services.redis.AddressRedisService;
import com.dmaia.software.provider.api.AddressesApi;
import com.dmaia.software.provider.model.AddressResponseVO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class AddressApiIntegration {

    private final RestClient client;
    private final AddressRedisService redisService;

    public AddressApiIntegration(RestClient.Builder builder,
                                 @Value("${api.base.url.address}") String baseUrl,
                                 AddressRedisService redisService) {
        this.client = builder.baseUrl(baseUrl).build();
        this.redisService = redisService;
    }

    @CircuitBreaker(name = "address", fallbackMethod = "getAddressFallback")
    public AddressResponseVO findByZipCode(String zipCode) {
        var address = client.get()
                .uri("/api/v1" + AddressesApi.PATH_FIND_BY_ZIP_CODE + "?zipCode={zipCode}", zipCode)
                .retrieve()
                .body(AddressResponseVO.class);

        if (address == null) {
            throw new IllegalStateException("Empty response from the address API");
        }

        try {
            redisService.save(address, zipCode);
        } catch (DataAccessException ex) {
            log.warn("Could not cache the address", ex);
        }
        return address;
    }

    private AddressResponseVO getAddressFallback(String zipCode, Throwable cause) {
        log.warn("Looking up the cached address after {}", cause.getClass().getSimpleName());
        try {
            var address = redisService.findByZipCode(zipCode);
            if (address != null) {
                return address;
            }
        } catch (DataAccessException ex) {
            throw new AddressUnavailableException(ex);
        }
        throw new AddressUnavailableException(cause);
    }
}
