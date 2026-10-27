package com.rs.mapper;

import com.rs.model.mall.Item;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ItemMapper {

    Item getItemById(Long id);

    List<Item> pageQuery(String sortBy, String category);

    List<String> getCategories();

    List<Item> selectAll();

    int deductStock(Long itemId, Integer quantity);

    int increaseSold(Long itemId, Integer quantity);

    List<Item> adminPage(String name, String category, Integer status);

    /** 查询抢购商品列表（is_panic=1 且在售），按抢购开始时间升序 */
    List<Item> queryPanicList();

    int insert(Item item);

    int update(Item item);

    int updateStatus(Long id, Integer status);
}
