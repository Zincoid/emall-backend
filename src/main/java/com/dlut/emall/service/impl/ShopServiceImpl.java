package com.dlut.emall.service.impl;

import com.dlut.emall.common.pojo.Shop;
import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.mapper.ShopMapper;
import com.dlut.emall.mapper.UserMapper;
import com.dlut.emall.service.ItemService;
import com.dlut.emall.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {
    private final ShopMapper shopMapper;
    private final UserMapper userMapper;

    private final ItemService itemService;

    @Override
    public Result getShop(Long userId) {
        Integer userType = userMapper.getUserTypeById(userId);
        if(userType == 1) {
            return Result.fail().addMsg("买家无查询商店功能.");
        } else if(userType == 2) {
            List<Shop> s = shopMapper.getShopsById(userId);
            if(s != null) {
                return Result.success().addMsg("卖家商店查询成功.").addData("shopList",s);
            }
        } else if(userType == 3) {
            List<Shop> s = shopMapper.getAllShops();
            if(s != null) {
                return Result.success().addMsg("管理员商店查询成功.").addData("shopList",s);
            }
        }
        return Result.fail().addMsg("商店查询失败.");
    }

    @Override
    public Result addShop(Long userId, String name, String address) {
        if(shopMapper.addShop(userId, name, address)) {
            return Result.success().addMsg("商店新建成功.");
        }
        return Result.fail().addMsg("商店新建失败.");
    }

    @Override
    public Result modifyShop(Long shopId, String name, String address) {
        if(shopMapper.modifyShop(shopId, name, address)) {
            return Result.success().addMsg("商店修改成功.");
        }
        return Result.fail().addMsg("商店修改失败.");
    }

    @Override
    public Result deleteShop(Long shopId) {
        if(itemService.deleteItemByShopId(shopId).getCode() == 200 && shopMapper.deleteShop(shopId)) {
            return Result.success().addMsg("商店删除成功.");
        }
        return Result.fail().addMsg("商店删除失败.");
    }
}
