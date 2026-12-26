package com.dmaia.software.employeeapi.services.redis;

import com.dmaia.software.provider.model.AddressResponseVO;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class AddressRedisService {

    private static final String KEY = "address";

    private final HashOperations<String, String, AddressResponseVO> addresses;

    public AddressRedisService(RedisTemplate<String, AddressResponseVO> redisTemplate) {
        this.addresses = redisTemplate.opsForHash();
    }

    public void save(AddressResponseVO address, String zipCode) {
        addresses.put(KEY, zipCode, address);
    }

    public AddressResponseVO findByZipCode(String zipCode) {
        return addresses.get(KEY, zipCode);
    }
}
