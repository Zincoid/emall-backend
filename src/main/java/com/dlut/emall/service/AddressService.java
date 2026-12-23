package com.dlut.emall.service;

import com.dlut.emall.common.pojo.Address;
import com.dlut.emall.common.pojo.result.Result;

public interface AddressService {
    Result getAddress(Long userId);

    Result addAddress(Long userId, Address address);

    Result modifyAddress(Address address);

    Result deleteAddress(Integer addressId);

    Result setDefaultAddress(Long userId, Integer addressId);
}
