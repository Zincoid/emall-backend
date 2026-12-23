package com.dlut.emall.controller;

import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.service.OrderDetailService;
import com.dlut.emall.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/orderDetail")
@RestController
@Slf4j
@RequiredArgsConstructor
@CrossOrigin
public class OrderDetailController {
    private final OrderDetailService orderDetailService;

    @GetMapping("/getOrderDetail/{orderId}")
    public Result getOrderDetail(@PathVariable Long orderId){
        Long userId = UserContext.getUser();
        System.out.println("[OrderDetailService] GetOrderDetail : userId " + userId + " orderId " + orderId);
        Result result = orderDetailService.getOrderDetail(orderId);
        if(result.getCode() == 200){
            System.out.println("[OrderDetailService] GetOrderDetail Succeeded.");
            return result;
        }
        System.out.println("[OrderDetailService] GetOrderDetail Failed.");
        return result;
    }
}
