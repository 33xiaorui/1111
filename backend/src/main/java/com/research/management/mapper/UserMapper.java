package com.research.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.management.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
}
