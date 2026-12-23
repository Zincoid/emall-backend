package com.dlut.emall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.dlut.emall.common.dto.OrderFormDTO;
import com.dlut.emall.common.enums.OrderStatus;
import com.dlut.emall.common.pojo.*;
import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.common.vo.OrderVO;
import com.dlut.emall.mapper.*;
import com.dlut.emall.service.ItemService;
import com.dlut.emall.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderMapper orderMapper;
    private final CartMapper cartMapper;
    private final AddressMapper addressMapper;
    private final ShopMapper shopMapper;
    private final ItemMapper itemMapper;
    private final SpecMapper specMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final UserMapper userMapper;

    private final ItemService itemService;

    @Override
    public Result getOrder(Long userId) {
        List<Order> o = null;
        if(userMapper.getUserById(userId).getUserType() == 3){
            o = orderMapper.getAllOrders();
        } else {
            o = orderMapper.getOrder(userId);
        }
        if(o != null) {
            List<OrderVO> ovo = new ArrayList<OrderVO>();
            for(Order oi : o){
                OrderVO vo = BeanUtil.copyProperties(oi, OrderVO.class);
                vo.setShopName(shopMapper.getShopNameById(oi.getShopId()));
                ovo.add(vo);
            }
            return Result.success().addMsg("订单查询成功.").addData("orderList",ovo);
        }
        return Result.fail().addMsg("订单查询失败.");
    }

    @Override
    public Result getSellerOrder(Long userId) {
        List<Order> o = null;
        if(userMapper.getUserById(userId).getUserType() == 3){
            o = orderMapper.getAllOrders();
        } else {
            o = orderMapper.getSellerOrder(userId);
        }
        if(o != null) {
            return Result.success().addMsg("卖家订单查询成功.").addData("orderList",o);
        }
        return Result.fail().addMsg("卖家订单查询失败.");
    }

    @Override
    public Result createOrder(Long userId, OrderFormDTO form) {
        Long shopId = form.getShopId();
        String shopAddress = shopMapper.getShopAddressById(shopId);
        Long addressId = form.getAddressId();
        List<Long> cartIds = form.getCartIds();
        System.out.println("shopId " + shopId + " addressId " + addressId + " cartIds " + cartIds);

        Integer totalPrice = 0;
        for(Long cartId : cartIds) {
            Cart cart = cartMapper.getCartById(cartId);
            Integer price = itemMapper.getPriceById(cart.getItemId());
            totalPrice += cart.getAmount() * price;
        }
        Long sellerId = shopMapper.getOwnerIdByShopId(shopId);
        Address address = addressMapper.getAddressById(addressId);
        String addressStr = shopAddress + " 至 " + address.getProvince() + " " + address.getCity() + " " + address.getTown() + " " + address.getStreet()
                + " " + address.getReceiver() + " " + address.getMobile();
        Order order = new Order(null, totalPrice, 0, sellerId, userId, shopId, addressStr, OrderStatus.UNPAID, LocalDateTime.now(), null, null, null);

        if(orderMapper.createOrder(order)) {
            System.out.println(order.toString());
            for(Long cartId : cartIds) {
                // 创建orderDetail并移除cart
                Cart cart = cartMapper.getCartById(cartId);
                Item item = itemMapper.getItemById(cart.getItemId());
                String spec = specMapper.getSpecById(cart.getSpecId());
                OrderDetail orderDetail = new OrderDetail(null, order.getId(), item.getId(), cart.getAmount(), item.getName(), spec, item.getPrice(), item.getImage());
                if(orderDetailMapper.createOrderDetail(orderDetail) && itemService.deductStock(cart.getItemId(), cart.getAmount())){
                    System.out.println(orderDetail.toString());
                } else {
                    return Result.fail().addMsg("订单详情创建失败.");
                }
                cartMapper.deleteCart(cartId); // 下单后删掉对应购物车条目 测试先注了
            }
            return Result.success().addMsg("订单创建成功.");
        }
        return Result.fail().addMsg("订单创建失败.");
    }

    @Override
    public Result createOrderAtOnce(Long userId, Long addressId, Cart cart) {
        Item item = itemMapper.getItemById(cart.getItemId());
        Long shopId = item.getShopId();
        String shopAddress = shopMapper.getShopAddressById(shopId);
        Integer amount = cart.getAmount();
        Address address = addressMapper.getAddressById(addressId);
        String addressStr = shopAddress + " 至 " + address.getProvince() + " " + address.getCity() + " " + address.getTown() + " " + address.getStreet()
                + " " + address.getReceiver() + " " + address.getMobile();
        Order order = new Order(null, item.getPrice() * amount, 0, shopMapper.getOwnerIdByShopId(shopId), userId, shopId, addressStr, OrderStatus.UNPAID, LocalDateTime.now(), null, null, null);

        if(orderMapper.createOrder(order)) {
            System.out.println(order.toString());
            String spec = specMapper.getSpecById(cart.getSpecId());
            OrderDetail orderDetail = new OrderDetail(null, order.getId(), item.getId(), amount, item.getName(), spec, item.getPrice(), item.getImage());
            if(orderDetailMapper.createOrderDetail(orderDetail) && itemService.deductStock(item.getId(), amount)){
                System.out.println(orderDetail.toString());
            } else {
                return Result.fail().addMsg("订单详情创建失败(立即支付).");
            }
            return Result.success().addMsg("订单创建成功(立即支付).");
        }
        return Result.fail().addMsg("订单创建失败(立即支付).");
    }

    @Override
    public Result deleteOrder(Long orderId) {
        if(orderDetailMapper.deleteOrderDetailByOrderId(orderId) && orderMapper.deleteOrder(orderId)) {
            return Result.success().addMsg("订单删除成功.");
        }
        return Result.fail().addMsg("订单删除失败.");
    }

    @Override
    public Result deleteOrderByUserId(Long userId) {
        List<Order> orders = orderMapper.getOrder(userId);
        for(Order order : orders) {
            if(deleteOrder(order.getId()).getCode() != 200) {
                return Result.fail().addMsg("用户全部订单删除失败.");
            }
        }
        return Result.success().addMsg("用户全部订单删除成功.");
    }

    @Override
    public Result setOrderStatus(Long orderId, Integer status) {
        Integer orderStatus = orderMapper.getOrderStatus(orderId);
        if(orderStatus == 4 || orderStatus == 5 || orderStatus == 7) {
            Result.fail().addMsg("订单流程已结束.");
        }
        List<OrderDetail> orderDetails = null;
        switch(status) {
            case 2:
                orderMapper.setPayTime(orderId, LocalDateTime.now());
                break;
            case 3:
                orderMapper.setConsignTime(orderId, LocalDateTime.now());
                break;
            case 5:
            case 7:
                orderDetails = orderDetailMapper.getOrderDetail(orderId);
                for(OrderDetail orderDetail : orderDetails) {
                    if(itemService.increaseStock(orderDetail.getItemId(), orderDetail.getAmount())) {
                        System.out.println(orderDetail.toString() + " Recovered.");
                    } else {
                        return Result.fail().addMsg("订单状态修改失败, 商品数据恢复错误.");
                    }
                }
                orderMapper.setEndTime(orderId, LocalDateTime.now());
                break;
            case 4:
                orderDetails = orderDetailMapper.getOrderDetail(orderId);
                for(OrderDetail orderDetail : orderDetails) {
                    if(itemService.increaseSold(orderDetail.getItemId(), orderDetail.getAmount())) {
                        System.out.println(orderDetail.toString() + " Recovered.");
                    } else {
                        return Result.fail().addMsg("订单状态修改失败, 商品销量更新错误.");
                    }
                }
                orderMapper.setEndTime(orderId, LocalDateTime.now());
                break;
        }
        if(orderMapper.setOrderStatus(orderId, status)) {
            return Result.success().addMsg("订单状态修改成功.");
        }
        return Result.fail().addMsg("订单状态修改失败.");
    }

    @Override
    public Result setOrderPaymentType(Long orderId, Integer paymentType) {
        if(orderMapper.setOrderPaymentType(orderId, paymentType)) {
            return Result.success().addMsg("订单支付方式修改成功.");
        }
        return Result.fail().addMsg("订单支付方式修改失败.");
    }
}
