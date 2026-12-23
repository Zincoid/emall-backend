package com.dlut.emall.controller;

import com.dlut.emall.common.dto.OrderFormDTO;
import com.dlut.emall.common.pojo.Cart;
import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.service.OrderService;
import com.dlut.emall.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/order")
@RestController
@Slf4j
@RequiredArgsConstructor
@CrossOrigin
public class OrderController {
    private final OrderService orderService;

    @GetMapping("/getOrder")
    public Result getOrder(){
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] GetOrder : userId " + userId);
        Result result = orderService.getOrder(userId);
        if(result.getCode() == 200){
            System.out.println("[OrderService] GetOrder Succeeded.");
            return result;
        }
        System.out.println("[OrderService] GetOrder Failed.");
        return result;
    }

    @GetMapping("/getSellerOrder")
    public Result getSellerOrder(){
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] GetSellerOrder : userId " + userId);
        Result result = orderService.getSellerOrder(userId);
        if(result.getCode() == 200){
            System.out.println("[OrderService] GetSellerOrder Succeeded.");
            return result;
        }
        System.out.println("[OrderService] GetSellerOrder Failed.");
        return result;
    }

    @PostMapping("/createOrder")
    public Result createOrder(@RequestBody List<OrderFormDTO> formList){
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] CreateOrder : userId " + userId);
        int i = 0;
        for (OrderFormDTO form : formList){
            i++;
            Result result = orderService.createOrder(userId, form);
            if(result.getCode() == 200){
                System.out.println("[OrderService] CreateOrder " + i + " Succeeded.");
            } else {
                System.out.println("[OrderService] CreateOrder " + i + " Failed.");
                return result;
            }
        }
        System.out.println("[OrderService] CreateAllOrders Completed.");
        return Result.success().addMsg(i + "个订单创建成功.");
    }

    @PostMapping("/createOrderAtOnce/{addressId}")
    public Result createOrderAtOnce(@PathVariable Long addressId, @RequestBody Cart cart){
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] CreateOrderAtOnce : userId " + userId);
        Result result = orderService.createOrderAtOnce(userId, addressId, cart);
        if(result.getCode() == 200) {
            System.out.println("[OrderService] CreateOrderAtOnce Completed.");
            return result;
        }
        System.out.println("[OrderService] CreateOrderAtOnce Failed.");
        return result;
    }

    @DeleteMapping("/deleteOrder/{orderId}")
    public Result deleteOrder(@PathVariable Long orderId) {
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] DeleteOrder : userId " + userId + " orderId " + orderId);
        Result result = orderService.deleteOrder(orderId);
        if(result.getCode() == 200){
            System.out.println("[OrderService] DeleteOrder Succeeded.");
            return result;
        }
        System.out.println("[OrderService] DeleteOrder Failed.");
        return result;
    }

    @PutMapping("/setOrderStatus/{orderId}/{status}")
    public Result setOrderStatus(@PathVariable Long orderId, @PathVariable Integer status) {
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] SetOrderStatus : userId " + userId + " orderId " + orderId + " status " + status);
        Result result = orderService.setOrderStatus(orderId, status);
        if(result.getCode() == 200){
            System.out.println("[OrderService] SetOrderStatus Succeeded.");
            return result;
        }
        System.out.println("[OrderService] SetOrderStatus Failed.");
        return result;
    }

    @PutMapping("/setOrderPaymentType/{orderId}/{paymentType}")
    public Result setOrderPaymentType(@PathVariable Long orderId, @PathVariable Integer paymentType) {
        Long userId = UserContext.getUser();
        System.out.println("[OrderService] SetOrderPaymentType : userId " + userId + " orderId " + orderId + " paymentType " + paymentType);
        Result result = orderService.setOrderPaymentType(orderId, paymentType);
        if(result.getCode() == 200){
            System.out.println("[OrderService] SetOrderPaymentType Succeeded.");
            return result;
        }
        System.out.println("[OrderService] SetOrderPaymentType Failed.");
        return result;
    }
}
