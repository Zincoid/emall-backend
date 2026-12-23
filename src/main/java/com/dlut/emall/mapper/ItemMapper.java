package com.dlut.emall.mapper;

import com.dlut.emall.common.pojo.Item;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ItemMapper {
    List<Item> itemSearch(String keyword, String category, String orderBy, Integer status, Long shopId);

    @Insert("insert into item (name, price, stock, image, category, brand, sold, status, create_time, update_time, shop_id) values " +
            "(#{name}, #{price}, #{stock}, #{image}, #{category}, #{brand}, #{sold}, #{status}, #{createTime}, #{updateTime}, #{shopId})")
    boolean addItem(Item item);

//    @Update("update item set name = #{name}, price = #{price}, stock = #{stock}, image = #{image}, category = #{category}, brand = #{brand}, update_time = #{updateTime} " +
//            "where id = #{id}")
    boolean modifyItem(Item item);

    @Delete("delete from item where id = #{itemId}")
    boolean deleteItem(Long itemId);

    @Select("select * from item where id = #{itemId}")
    Item getItemById(Long itemId);

    // 外部service使用
    @Select("select price from item where id = #{itemId}")
    Integer getPriceById(Long itemId);

    @Select("select stock from item where id = #{itemId}")
    Integer getStockById(Long itemId);

    @Select("select sold from item where id = #{itemId}")
    Integer getSoldById(Long itemId);

    @Select("select * from item where shop_id = #{shopId}")
    List<Item> getItemByShopId(Long shopId);

//    @Update("update item set stock = #{stock}, sold = #{sold} where id = #{itemId}")
//    boolean setStockAndSold(Long itemId, Integer stock, Integer sold);

    @Update("update item set stock = #{stock} where id = #{itemId}")
    boolean setStock(Long itemId, Integer stock);

    @Update("update item set sold = #{sold} where id = #{itemId}")
    boolean setSold(Long itemId, Integer sold);

//    @Delete("delete from item where shop_id = #{shopId}")
//    boolean deleteItemByShopId(Long shopId);
}
