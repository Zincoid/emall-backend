package com.dlut.emall.common.vo;

import com.dlut.emall.common.enums.OrderStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class OrderVO {
    private Long id;
    private Integer totalPrice;
    private Integer paymentType;
    private Long sellerId;
    private Long buyerId;
    private Long shopId;
    private String shopName;
    private String address;
    private OrderStatus status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime consignTime;
    private LocalDateTime endTime;

//    private List<OrderDetailVO> orderDetails;
}
