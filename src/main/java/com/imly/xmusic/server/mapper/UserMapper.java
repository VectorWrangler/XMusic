package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
