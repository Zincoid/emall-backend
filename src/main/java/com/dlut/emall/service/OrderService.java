package com.dlut.emall.service;

import com.dlut.emall.common.dto.OrderFormDTO;
import com.dlut.emall.common.pojo.Cart;
import com.dlut.emall.common.pojo.result.Result;

public interface OrderService {
    Result getOrder(Long userId);

    Result getSellerOrder(Long userId);

    Result createOrder(Long userId, OrderFormDTO form);

    Result deleteOrder(Long orderId);

    Result setOrderStatus(Long orderId, Integer status);

    Result createOrderAtOnce(Long userId, Long addressId, Cart cart);

    Result setOrderPaymentType(Long orderId, Integer paymentType);

    Result deleteOrderByUserId(Long userId);
}
