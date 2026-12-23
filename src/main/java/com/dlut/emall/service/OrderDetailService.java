package com.dlut.emall.service;

import com.dlut.emall.common.pojo.result.Result;

public interface OrderDetailService {
    Result getOrderDetail(Long orderId);
}
