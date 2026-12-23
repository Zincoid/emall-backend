package com.dlut.emall.mapper;

import com.dlut.emall.common.pojo.Shop;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShopMapper {
    @Select("select * from shop where owner_id = #{userId}")
    List<Shop> getShopsById(Long userId);

    @Select("select * from shop")
    List<Shop> getAllShops();

    @Insert("insert into shop (owner_id, name, address) VALUES (#{userId}, #{name}, #{address})")
    boolean addShop(Long userId, String name, String address);

    @Update("update shop set name = #{name}, address = #{address} where id = #{shopId}")
    boolean modifyShop(Long shopId, String name, String address);

    @Delete("delete from shop where id = #{shopId}")
    boolean deleteShop(Long shopId);

    // 外部service使用
    @Select("select name from shop where id = #{shopId}")
    String getShopNameById(Long shopId);

    @Select("select owner_id from shop where id = #{shopId}")
    Long getOwnerIdByShopId(Long shopId);

    @Select("select address from shop where id = #{shopId}")
    String getShopAddressById(Long shopId);
}
