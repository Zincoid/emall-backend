package com.dlut.emall.service.impl;

import com.dlut.emall.common.dto.UserFormDTO;
import com.dlut.emall.common.enums.OrderStatus;
import com.dlut.emall.common.enums.UserStatus;
import com.dlut.emall.common.pojo.Order;
import com.dlut.emall.common.pojo.Shop;
import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.common.pojo.User;
import com.dlut.emall.mapper.*;
import com.dlut.emall.service.OrderService;
import com.dlut.emall.service.ShopService;
import com.dlut.emall.service.UserService;
import com.dlut.emall.utils.AliOSSUtils;
import com.dlut.emall.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;

    private final CartMapper cartMapper;
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final ShopMapper shopMapper;
    private final ShopService shopService;
    private final AddressMapper addressMapper;

    private final AliOSSUtils aliOSSUtils;

    @Override
    public Result login(User user) {
        // 1.查询用户
        String username = user.getUsername();
        String password = user.getPassword();
        User u = userMapper.getUserByUsername(username);
        if(u == null) {
            return Result.fail().addMsg("用户不存在.");
        }
        // 2.校验是否禁用
        if (user.getStatus() == UserStatus.FROZEN) {
            return Result.fail().addMsg("用户被冻结.");
        }
        // 3.校验密码
        if (!password.equals(u.getPassword())) {
            System.out.println(password);
            System.out.println(user.getPassword());
            return Result.fail().addMsg("密码错误.");
        }
        // 4.生成TOKEN
        Map<String, Object> claims = new HashMap<>();
        claims.put("id",u.getId());
        claims.put("name",u.getUsername());
        String jwt = JwtUtil.generateJwt(claims);
        u.setPassword(null);
        return Result.success().addMsg("登录成功.").addData("token",jwt).addData("user",u);
    }

    @Override
    public Result register(User user) {
        if(userMapper.getUserByUsername(user.getUsername()) != null) {
            return Result.fail().addMsg("用户已存在.");
        }
        if(user.getUserType() == 3) {
            return Result.fail().addMsg("不可注册管理员.");
        }
        user.setPassword(user.getPassword()); // 暂不加密
        user.setNickname(user.getUsername());
        user.setStatus(UserStatus.NORMAL);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        if(userMapper.addUser(user)) {
            return Result.success().addMsg("用户 "+ user.getUsername() + " 注册成功.");
        }
        return Result.fail().addMsg("用户 "+ user.getUsername() + " 注册失败.");
    }

    @Override
    public Result cancel(Long userId) {
        // 先判断是否有订单没结束，不然无法注销
        List<Order> orders = orderMapper.getOrder(userId);
        for(Order order : orders) {
            OrderStatus status = order.getStatus();
            if(status != OrderStatus.CANCELED && status != OrderStatus.RECEIVED && status != OrderStatus.REFUNDED) {
                return Result.fail().addMsg("注销失败,存在未完成的订单.");
            }
        }

        String url = userMapper.getIcon(userId);
        if(url != null){
            String fileName = url.substring(url.lastIndexOf("/")+1);
            if(aliOSSUtils.delete(fileName)){
                System.out.println("[OSS] User Icon File Deleted. FileName : " + fileName);
            }
        }

        if(userMapper.cancel(userId)) {
            // 关联数据库的信息删除
            addressMapper.deleteAddressByUserId(userId);
            cartMapper.deleteCartByUserId(userId);
            List<Shop> shops = shopMapper.getShopsById(userId);
            for (Shop shop : shops) {
                shopService.deleteShop(shop.getId());
            }
            orderService.deleteOrderByUserId(userId);
            return Result.success().addMsg("注销成功.");
        }
        return Result.fail().addMsg("注销失败.");
    }

    @Override
    public Result modifyIcon(Long userId, String url) {
        String oldUrl = userMapper.getIcon(userId);
        if(oldUrl != null) {
            String fileName = oldUrl.substring(oldUrl.lastIndexOf("/")+1);
            if(aliOSSUtils.delete(fileName)){
                System.out.println("[OSS] Old User Icon File Deleted. FileName : " + fileName);
            }
        }

        if(userMapper.modifyIconPath(userId, url) && userMapper.setUpdateTime(userId ,LocalDateTime.now())) {
            return Result.success().addMsg("头像修改成功.");
        }
        return Result.fail().addMsg("头像修改失败.");
    }

    @Override
    public Result getUser(Long userId) {
        User u = userMapper.getUserById(userId);
        if(u != null) {
            return Result.success().addMsg("用户 "+ u.getUsername() + " 查询成功.").addData("user",u);
        }
        return Result.fail().addMsg("用户查询失败.");
    }

    @Override
    public Result modifyUser(Long userId, UserFormDTO form) {
        // 因为根据前端设计UserFormDTO可能有变动所以用反射
        Field[] fields = UserFormDTO.class.getDeclaredFields();
        for(Field f : fields) {
            f.setAccessible(true);
            try {
                if(!userMapper.setAttribute(userId, f.getName(), f.get(form))){
                    return Result.fail().addMsg("用户信息更新失败.");
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        userMapper.setUpdateTime(userId ,LocalDateTime.now());
        return Result.success().addMsg("用户信息更新成功.");
    }

    @Override
    public Result modifyMail(Long userId, String mail) {
        if(userMapper.modifyMail(userId, mail) && userMapper.setUpdateTime(userId ,LocalDateTime.now())) {
            return Result.success().addMsg("邮箱修改成功.");
        }
        return Result.fail().addMsg("邮箱修改失败.");
    }

    @Override
    public Result modifyPwd(Long userId, String password) {
        if(userMapper.modifyPwd(userId, password) && userMapper.setUpdateTime(userId ,LocalDateTime.now())) {
            return Result.success().addMsg("密码修改成功.");
        }
        return Result.fail().addMsg("密码修改失败.");
    }
}
