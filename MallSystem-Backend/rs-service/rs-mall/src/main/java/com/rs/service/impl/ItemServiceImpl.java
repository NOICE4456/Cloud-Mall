package com.rs.service.impl;

import com.rs.core.ElasticSearchTemplate;
import com.rs.mapper.ItemMapper;
import com.rs.model.PageResult;
import com.rs.model.dto.PageQueryDTO;
import com.rs.model.mall.Item;
import com.rs.service.ItemService;
import com.rs.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;

    private final StringRedisTemplate stringRedisTemplate;

    private final ElasticSearchTemplate elasticSearchTemplate;

    @Override
    public PageResult<Item> page(Integer page, Integer size, String sortBy, Boolean isAsc, String category) {
        PageUtil.startPage(page, size);
        if (sortBy != null && isAsc != null) {
            if (isAsc) {
                sortBy = sortBy + " ASC";
            }else {
                sortBy = sortBy + " DESC";
            }
        }
        List<Item> items = itemMapper.pageQuery(sortBy, category);
        return PageUtil.buildPageResult(items);
    }

    @Override
    public List<String> getCategories() {
        List<String> list = stringRedisTemplate.opsForList().range("mall:items:categories", 0, -1);
        if (list != null && !list.isEmpty()) {
            return list;
        }
        list = itemMapper.getCategories();
        stringRedisTemplate.opsForList().rightPushAll("mall:items:categories", list);
        return list;
    }

    @Override
    public PageResult<Item> search(Integer page, Integer size, String sortBy, Boolean isAsc, String keyword) {
        try {
            PageQueryDTO pageQueryDTO = new PageQueryDTO();
            pageQueryDTO.setPageNum(page);
            pageQueryDTO.setPageSize(size);
            pageQueryDTO.setOrderBy1(sortBy);
            pageQueryDTO.setIsAsc1(isAsc);
            return elasticSearchTemplate.opsForDoc().searchForPage("item", keyword, pageQueryDTO, Item.class);
        } catch (Exception e) {
            // Elasticsearch 未部署或不可用时，按文档约定降级为 MySQL LIKE 查询，
            // 仅返回在售商品(status=1)，排序退化为 create_time desc。
            log.warn("Elasticsearch 不可用，搜索降级为 MySQL LIKE。keyword={}, cause={}", keyword, e.toString());
            PageUtil.startPage(page, size);
            List<Item> items = itemMapper.adminPage(keyword, null, 1);
            return PageUtil.buildPageResult(items);
        }
    }

    @Override
    public PageResult<Item> panicList(Integer page, Integer size) {
        PageUtil.startPage(page, size);
        List<Item> items = itemMapper.queryPanicList();
        return PageUtil.buildPageResult(items);
    }

    @Override
    public Item detail(Long id) {
        return itemMapper.getItemById(id);
    }

    @Override
    public PageResult<Item> adminPage(String name, String category, Integer status, Integer pageNum, Integer pageSize) {
        PageUtil.startPage(pageNum, pageSize);
        List<Item> items = itemMapper.adminPage(name, category, status);
        return PageUtil.buildPageResult(items);
    }

    @Override
    public void add(Item item) {
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        itemMapper.insert(item);
        stringRedisTemplate.delete("mall:items:categories");
        // ES 作为搜索索引，同步失败不应阻断商品入库（本地未部署 ES 时降级）
        try {
            elasticSearchTemplate.opsForDoc().insert("item", item);
        } catch (Exception e) {
            log.warn("Elasticsearch 同步失败，已跳过（商品已入库）。itemId={}, cause={}", item.getId(), e.toString());
        }
    }

    @Override
    public void update(Item item) {
        itemMapper.update(item);
        stringRedisTemplate.delete("mall:items:categories");
        Item dbItem = itemMapper.getItemById(item.getId());
        if (dbItem != null) {
            try {
                elasticSearchTemplate.opsForDoc().updateById("item", dbItem);
            } catch (Exception e) {
                log.warn("Elasticsearch 同步失败，已跳过（商品已更新）。itemId={}, cause={}", item.getId(), e.toString());
            }
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        itemMapper.updateStatus(id, status);
        stringRedisTemplate.delete("mall:items:categories");
        try {
            if (status != null && status == 3) {
                elasticSearchTemplate.opsForDoc().deleteById("item", id);
            } else {
                Item dbItem = itemMapper.getItemById(id);
                if (dbItem != null) {
                    elasticSearchTemplate.opsForDoc().updateById("item", dbItem);
                }
            }
        } catch (Exception e) {
            log.warn("Elasticsearch 同步失败，已跳过（状态已更新）。itemId={}, status={}, cause={}", id, status, e.toString());
        }
    }

    @Override
    public void delete(Long id) {
        updateStatus(id, 3);
    }
}
