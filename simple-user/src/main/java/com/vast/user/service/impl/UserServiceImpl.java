package com.vast.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.redis.component.RedisOperator;
import com.vast.common.web.exception.BusinessException;
import com.vast.user.dto.UserDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.mapper.UserMapper;
import com.vast.user.service.UserService;
import com.vast.user.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@CacheConfig(cacheNames = "user")
public class UserServiceImpl implements UserService {

    private static final String CACHE_KEY_USERNAME = "user:username";
    private static final String CACHE_KEY_USER_ID = "user:id";
    private static final int ENABLE_NORMAL = 1;
    private static final int INSERT_SUCCESS = 1;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisOperator redisOperator;

    @Transactional
    @Override
    public void register(UserVO userVO) {
        if (userVO == null) {
            throw new IllegalArgumentException("userVO is null");
        }

        // 1. 构建包含 OR 条件的查询包装器
        QueryWrapper<UserDO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", userVO.getUsername())
                .or()
                .eq("mobile", userVO.getMobile())
                .or()
                .eq("email", userVO.getEmail());

        // 2. 执行一次查询，获取匹配的记录总数
        long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("用户名、手机号或邮箱已存在");
        }

        UserDO userDO = new UserDO();
        BeanUtils.copyProperties(userVO, userDO);
        userDO.setEnable(ENABLE_NORMAL);
        int insert = userMapper.insert(userDO);
        if (insert != INSERT_SUCCESS) {
            throw new BusinessException("插入失败");
        }

        redisOperator.hashSet(CACHE_KEY_USERNAME, userDO.getUsername(), userDO);
        redisOperator.hashSet(CACHE_KEY_USER_ID, String.valueOf(userDO.getId()), userDO);

        //TODO 发送注册邮件
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("username is null");
        }
        UserDO userDO;
        if (redisOperator.hashExists(CACHE_KEY_USERNAME, username)) {
            userDO = (UserDO) redisOperator.hashGet(CACHE_KEY_USERNAME, username);
        } else {
            userDO = userMapper.selectOne(new QueryWrapper<UserDO>().eq("username", username));
            if (userDO != null) {
                redisOperator.hashSet(CACHE_KEY_USERNAME, userDO.getUsername(), userDO);
                redisOperator.hashSet(CACHE_KEY_USER_ID, String.valueOf(userDO.getId()), userDO);
            }
        }
        if (userDO == null) {
            throw new BusinessException("未找到用户");
        }
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(userDO, userDTO);
        return userDTO;
    }

    @Override
    public Page<UserDO> getPageUsers(Integer page, Integer size) {
        Page<UserDO> pages = new Page<>(page, size);

        LambdaQueryWrapper<UserDO> wrapper = new LambdaQueryWrapper<>();

        return userMapper.selectPage(pages, wrapper);
    }

    @Cacheable(key = "#id", unless = "#result == null")
    public UserDO getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @CachePut(key = "#user.id")
    public UserDO updateUser(UserDO user) {
        userMapper.updateById(user);
        return user;
    }

    @CacheEvict(key = "#id")
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }
}
