package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.common.result.PageResult;

import java.util.function.Consumer;
import java.util.function.Function;

public interface BaseService<T> extends IService<T> {

    /**
     * 通用分页查询
     * @param pageReq 分页请求参数
     * @param wrapperBuilder 条件构建器（可选）
     * @param mapper Entity 到 VO 的转换函数
     */
    default <V> PageResult<V> pageQuery(PageDTO pageReq,
                                        Consumer<LambdaQueryWrapper<T>> wrapperBuilder,
                                        Function<T, V> mapper) {
        // 1. 构建分页对象
        Page<T> page = new Page<>(pageReq.getCurrent(), pageReq.getSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
        if (wrapperBuilder != null) {
            wrapperBuilder.accept(wrapper);
        }

        // 3. 处理排序
        if (pageReq.getOrderBy() != null && !pageReq.getOrderBy().isEmpty()) {
            boolean isAsc = "asc".equalsIgnoreCase(pageReq.getOrderDirection());
            if (isAsc) {
                page.addOrder(OrderItem.asc(pageReq.getOrderBy()));
            } else {
                page.addOrder(OrderItem.desc(pageReq.getOrderBy()));
            }
        }

        // 4. 执行分页查询
        IPage<T> result = this.page(page, wrapper);

        // 5. 转换并返回
        return new PageResult<>(result).map(mapper);
    }
}
