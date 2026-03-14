package io.github.vector_wrangler.xmusic_server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.vector_wrangler.xmusic_server.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
