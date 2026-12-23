package com.dlut.emall.service;

import com.dlut.emall.common.dto.ItemFormDTO;
import com.dlut.emall.common.pojo.Item;
import com.dlut.emall.common.pojo.result.Result;

public interface ItemService {
    Result getItem(Long itemId);

    Result itemSearch(Integer pageSize, Integer currentPage, String keyword, String category, String orderBy, Long shopId);

    Result addItem(ItemFormDTO form);

    Result modifyItem(Item item);

    Result deleteItem(Long itemId);

    Result deleteItemByShopId(Long shopId);

//    boolean deductStockAndIncreaseSold(Long itemId, Integer amount);

//    boolean increaseStockAndDeductSold(Long itemId, Integer amount);

    boolean deductStock(Long itemId, Integer amount);

    boolean increaseStock(Long itemId, Integer amount);

    boolean increaseSold(Long itemId, Integer amount);
}
