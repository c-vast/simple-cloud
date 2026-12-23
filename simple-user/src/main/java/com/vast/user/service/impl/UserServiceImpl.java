package com.vast.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.redis.component.RedisOperator;
import com.vast.common.util.PasswordUtils;
import com.vast.common.web.exception.BusinessException;
import com.vast.user.dto.UserDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.mapper.UserMapper;
import com.vast.user.service.UserService;
import com.vast.user.vo.UserExcel;
import com.vast.user.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
//@CacheConfig(cacheNames = "user")
public class UserServiceImpl implements UserService {

    private static final String CACHE_KEY_USERNAME = "user:username";
    private static final String CACHE_KEY_USER_ID = "user:id";
    private static final int ENABLE_NORMAL = 1;
    private static final int INSERT_SUCCESS = 1;
    private static final String DEFAULT_IMPORT_PASSWORD = "123456";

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
        // 密码加密存储（DB 与 Redis 缓存均保存密文）
        userDO.setPassword(PasswordUtils.encode(userVO.getPassword()));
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
        Page<UserDO> result = userMapper.selectPage(pages, wrapper);
        // 分页列表属于展示场景，密码脱敏
        result.getRecords().forEach(userDO -> userDO.setPassword(null));
        return result;
    }

//    @Cacheable(key = "#id", unless = "#result == null")
//    public UserDO getUserById(Long id) {
//        return userMapper.selectById(id);
//    }
//
//    @CachePut(key = "#user.id")
//    public UserDO updateUser(UserDO user) {
//        userMapper.updateById(user);
//        return user;
//    }

//    @CacheEvict(key = "#id")
//    public void deleteUser(Long id) {
//        userMapper.deleteById(id);
//    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importOne(UserExcel userExcel) {
        if (userExcel == null || !StringUtils.hasText(userExcel.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }

        long count = userMapper.selectCount(new QueryWrapper<UserDO>()
                .eq("username", userExcel.getUsername())
                .or()
                .eq("mobile", userExcel.getMobile())
                .or()
                .eq("email", userExcel.getEmail()));
        if (count > 0) {
            throw new BusinessException("用户名、手机号或邮箱已存在");
        }

        UserDO userDO = new UserDO();
        userDO.setUsername(userExcel.getUsername());
        userDO.setNickname(userExcel.getNickname());
        userDO.setEmail(userExcel.getEmail());
        userDO.setMobile(userExcel.getMobile());
        userDO.setEnable(userExcel.getEnable() == null ? ENABLE_NORMAL : userExcel.getEnable());
        String rawPassword = StringUtils.hasText(userExcel.getPassword())
                ? userExcel.getPassword() : DEFAULT_IMPORT_PASSWORD;
        userDO.setPassword(PasswordUtils.encode(rawPassword));

        int insert = userMapper.insert(userDO);
        if (insert != INSERT_SUCCESS) {
            throw new BusinessException("插入失败");
        }

        redisOperator.hashSet(CACHE_KEY_USERNAME, userDO.getUsername(), userDO);
        redisOperator.hashSet(CACHE_KEY_USER_ID, String.valueOf(userDO.getId()), userDO);
    }

    @Override
    public List<UserExcel> exportUsers() {
        List<UserDO> userDOList = userMapper.selectList(null);
        List<UserExcel> result = new ArrayList<>(userDOList.size());
        for (UserDO userDO : userDOList) {
            UserExcel userExcel = new UserExcel();
            BeanUtils.copyProperties(userDO, userExcel);
            // 密码属于敏感信息，不导出
            userExcel.setPassword(null);
            result.add(userExcel);
        }
        return result;
    }

    @Override
//    @Cacheable(key = "'id:' + #id", unless = "#result == null")
    public UserDTO getUserDTOById(Long id) {
        UserDO userDO = userMapper.selectById(id);
        if (userDO == null) {
            return null;
        }
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(userDO, userDTO);
        userDTO.setPassword(null);
        return userDTO;
    }

    @Override
    public List<UserDTO> listUsersByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<UserDO> userDOList = userMapper.selectBatchIds(ids);
        List<UserDTO> result = new ArrayList<>(userDOList.size());
        for (UserDO userDO : userDOList) {
            UserDTO userDTO = new UserDTO();
            BeanUtils.copyProperties(userDO, userDTO);
            userDTO.setPassword(null);
            result.add(userDTO);
        }
        return result;
    }
}
