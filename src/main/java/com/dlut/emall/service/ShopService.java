package com.dlut.emall.service;

import com.dlut.emall.common.pojo.result.Result;

public interface ShopService {
    Result getShop(Long userId);

    Result addShop(Long userId, String name, String address);

    Result modifyShop(Long shopId, String name, String address);

    Result deleteShop(Long shopId);
}
