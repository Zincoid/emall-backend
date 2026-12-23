package com.dlut.emall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.dlut.emall.common.dto.ItemFormDTO;
import com.dlut.emall.common.enums.ItemStatus;
import com.dlut.emall.common.pojo.Item;
import com.dlut.emall.common.pojo.PageBean;
import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.mapper.ItemMapper;
import com.dlut.emall.mapper.SpecMapper;
import com.dlut.emall.service.ItemService;
import com.dlut.emall.utils.AliOSSUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemMapper itemMapper;
    private final SpecMapper specMapper;

    private final AliOSSUtils aliOSSUtils;

    @Override
    public Result getItem(Long itemId) {
        Item item = itemMapper.getItemById(itemId);
        if(item != null) {
            return Result.success().addMsg("商品获取成功.").addData("item", item);
        }
        return Result.fail().addMsg("商品获取失败.");
    }

    @Override
    public Result itemSearch(Integer pageSize, Integer currentPage, String keyword, String category, String orderBy, Long shopId) {
        PageHelper.startPage(currentPage, pageSize);
        List<Item> itemList = itemMapper.itemSearch(keyword, category, orderBy, 1, shopId);
        Page<Item> p = (Page<Item>)itemList;
        PageBean pageBean = new PageBean(p.getTotal(),p.getPageSize(),p.getPageNum(),p.getPages(),p.getResult());
        return Result.success().addMsg("商品查询成功.").addData("itemPages", pageBean);
    }

    @Override
    public Result addItem(ItemFormDTO form) {
        Item item = BeanUtil.copyProperties(form, Item.class);
        item.setCreateTime(LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());
        item.setStatus(ItemStatus.NORMAL);
        item.setSold(0);
        System.out.println(item.toString());
        if(itemMapper.addItem(item)) {
            return Result.success().addMsg("商品添加成功.");
        }
        return Result.fail().addMsg("商品添加失败.");
    }

    @Override
    public Result modifyItem(Item item) {
        // 删除原图片oss文件逻辑
        if(item.getImage() != null) {
            String url = itemMapper.getItemById(item.getId()).getImage();
            if(url != null){
                String fileName = url.substring(url.lastIndexOf("/")+1);
                if(aliOSSUtils.delete(fileName)){
                    System.out.println("[OSS] Old Item Image File Deleted. FileName : " + fileName);
                }
            }
        }

        item.setUpdateTime(LocalDateTime.now());
        System.out.println(item.toString());
        if(itemMapper.modifyItem(item)) {
            return Result.success().addMsg("商品修改成功.");
        }
        return Result.fail().addMsg("商品修改失败.");
    }

    @Override
    public Result deleteItem(Long itemId) {
        String url = itemMapper.getItemById(itemId).getImage();
        if(url != null){
            String fileName = url.substring(url.lastIndexOf("/")+1);
            if(aliOSSUtils.delete(fileName)){
                System.out.println("[OSS] Item Image File Deleted. FileName : " + fileName);
            }
        }

        specMapper.deleteSpecByItemId(itemId);
        if(itemMapper.deleteItem(itemId)) {
            return Result.success().addMsg("商品删除成功.");
        }
        return Result.fail().addMsg("商品删除失败.");
    }

    @Override
    public Result deleteItemByShopId(Long shopId) {
        List<Item> items = itemMapper.getItemByShopId(shopId);
        for (Item item : items) {
            if(deleteItem(item.getId()).getCode() != 200){
                return Result.fail().addMsg("商店全部商品删除失败.");
            }
        }
        return Result.success().addMsg("商店全部商品删除成功.");
    }

//    @Override
//    public boolean deductStockAndIncreaseSold(Long itemId, Integer amount) {
//        Integer stock = itemMapper.getStockById(itemId);
//        Integer sold = itemMapper.getSoldById(itemId);
//        return itemMapper.setStockAndSold(itemId, stock - amount, sold + amount);
//    }

//    @Override
//    public boolean increaseStockAndDeductSold(Long itemId, Integer amount) {
//        Integer stock = itemMapper.getStockById(itemId);
//        Integer sold = itemMapper.getSoldById(itemId);
//        return itemMapper.setStockAndSold(itemId, stock + amount, sold - amount);
//    }

    @Override
    public boolean deductStock(Long itemId, Integer amount) {
        Integer stock = itemMapper.getStockById(itemId);
        Integer sold = itemMapper.getSoldById(itemId);
        return itemMapper.setStock(itemId, stock - amount);
    }

    @Override
    public boolean increaseStock(Long itemId, Integer amount) {
        Integer stock = itemMapper.getStockById(itemId);
        Integer sold = itemMapper.getSoldById(itemId);
        return itemMapper.setStock(itemId, stock + amount);
    }

    @Override
    public boolean increaseSold(Long itemId, Integer amount) {
        Integer stock = itemMapper.getStockById(itemId);
        Integer sold = itemMapper.getSoldById(itemId);
        return itemMapper.setSold(itemId, sold + amount);
    }
}
