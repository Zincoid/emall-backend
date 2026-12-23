package com.dlut.emall.service;

import com.dlut.emall.common.pojo.Cart;
import com.dlut.emall.common.pojo.result.Result;

public interface CartService {
    Result getCart(Long userId);

    Result addCart(Long userId, Cart cart);

    Result modifyCartAmount(Long cartId, Integer amount);

    Result deleteCart(Long cartId);
}
