package com.vast.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.redis.component.RedisOperator;
import com.vast.common.util.PasswordUtils;
import com.vast.common.util.RandomUtils;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.context.BaseContextHandler;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.util.I18nUtils;
import com.vast.user.converter.UserConverter;
import com.vast.user.dto.FileInfoDTO;
import com.vast.user.dto.NoticeUserDTO;
import com.vast.user.dto.UserDTO;
import com.vast.user.dto.UserDetailDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.event.UserCreatedEvent;
import com.vast.user.feign.FileFeignClient;
import com.vast.user.feign.OperationLogFeignClient;
import com.vast.user.feign.SysDeptFeignClient;
import com.vast.user.feign.SysRoleFeignClient;
import com.vast.user.mapper.UserMapper;
import com.vast.user.service.UserService;
import com.vast.user.vo.ChangePasswordVO;
import com.vast.user.vo.DeptRoleAssignVO;
import com.vast.user.vo.RegistrationMessageVO;
import com.vast.user.vo.ResetPasswordVO;
import com.vast.user.vo.UserAddVO;
import com.vast.user.vo.UserExcelVO;
import com.vast.user.vo.UserQueryVO;
import com.vast.user.vo.UserRoleAssignVO;
import com.vast.user.vo.UserUpdateVO;
import com.vast.user.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private static final String CACHE_KEY_USERNAME = "user:username";
    private static final String CACHE_KEY_USER_ID = "user:id";
    private static final int ENABLE_NORMAL = 1;
    private static final int ENABLE_DISABLED = 0;
    private static final int INSERT_SUCCESS = 1;
    private static final int DEFAULT_PAGE_NO = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String USERNAME_SEPARATOR = ",";
    private static final int IMPORT_PASSWORD_LENGTH = 12;
    private static final String AVATAR_URL_PREFIX = "/api/users/user/avatar/";
    private static final long DEFAULT_AVATAR_MAX_SIZE = 2L * 1024 * 1024;
    private static final long BYTES_PER_MB = 1024L * 1024;
    private static final Set<String> ALLOWED_AVATAR_CONTENT_TYPES = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList("image/png", "image/jpeg", "image/gif", "image/webp", "image/bmp")));

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OperationLogFeignClient operationLogFeignClient;

    @Autowired
    private SysRoleFeignClient sysRoleFeignClient;

    @Autowired
    private SysDeptFeignClient sysDeptFeignClient;

    @Autowired
    private RedisOperator redisOperator;

    @Autowired
    private UserConverter userConverter;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private FileFeignClient fileFeignClient;

    /** 头像文件大小上限（字节），默认 2MB */
    @Value("${user.avatar.max-size:2097152}")
    private long avatarMaxSize = DEFAULT_AVATAR_MAX_SIZE;

    /** 受保护账号（逗号分隔），禁止删除/禁用，默认保护内置超管账号 admin */
    @Value("${user.protected-usernames:admin}")
    private String protectedUsernames;

    /** 导入用户时使用的初始密码，未配置时随机生成，禁止硬编码弱口令 */
    @Value("${user.default-import-password:}")
    private String defaultImportPassword;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void register(UserVO userVO) {
        createUser(userVO);
        // 注册成功通知由 createUser 发布的用户创建事件在事务提交后异步推送
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addUser(UserAddVO userAddVO) {
        UserDO userDO = createUser(userAddVO);
        if (CollectionUtils.isEmpty(userAddVO.getRoleIds())) {
            return;
        }
        UserRoleAssignVO assignVO = new UserRoleAssignVO();
        assignVO.setUserId(userDO.getId());
        assignVO.setRoleIds(userAddVO.getRoleIds());
        Result<Void> result = sysRoleFeignClient.assignRolesToUser(assignVO);
        if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
            String detail = result == null || result.getMessage() == null
                    ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
            throw new BusinessException(I18nUtils.msg("user.role.assign.failed") + detail);
        }
        // 指定部门时，为所选角色追加角色-部门数据权限关联（不覆盖角色已有部门）
        if (userAddVO.getDeptId() != null) {
            DeptRoleAssignVO deptAssignVO = new DeptRoleAssignVO();
            deptAssignVO.setRoleIds(userAddVO.getRoleIds());
            deptAssignVO.setDeptId(userAddVO.getDeptId());
            Result<Void> deptResult = sysRoleFeignClient.assignDeptsToRole(deptAssignVO);
            if (deptResult == null || !Boolean.TRUE.equals(deptResult.getSuccess())) {
                String detail = deptResult == null || deptResult.getMessage() == null
                        ? "" : I18nUtils.msg("common.message.separator") + deptResult.getMessage();
                throw new BusinessException(I18nUtils.msg("user.role.dept.assign.failed") + detail);
            }
        }
    }

    private UserDO createUser(UserVO userVO) {
        if (userVO == null) {
            throw new IllegalArgumentException("userVO is null");
        }

        checkUnique(userVO.getUsername(), userVO.getMobile(), userVO.getEmail(), null);

        // addUser 传入 UserAddVO 时按运行时类型映射 deptId，与原 BeanUtils 行为一致
        UserDO userDO = userVO instanceof UserAddVO
                ? userConverter.toAddDO((UserAddVO) userVO)
                : userConverter.toDO(userVO);
        assertDeptExists(userDO.getDeptId());
        // 密码加密存储（DB 与 Redis 缓存均保存密文）
        userDO.setPassword(PasswordUtils.encode(userVO.getPassword()));
        userDO.setEnable(ENABLE_NORMAL);
        if (userMapper.insert(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.insert.failed"));
        }

        refreshUserCache(userDO);
        applicationEventPublisher.publishEvent(new UserCreatedEvent(buildRegistrationMessage(userDO), LocaleContextHolder.getLocale()));
        return userDO;
    }

    private RegistrationMessageVO buildRegistrationMessage(UserDO userDO) {
        RegistrationMessageVO message = new RegistrationMessageVO();
        message.setUserId(userDO.getId());
        message.setUsername(userDO.getUsername());
        message.setNickname(userDO.getNickname());
        message.setEmail(userDO.getEmail());
        message.setMobile(userDO.getMobile());
        return message;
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
                refreshUserCache(userDO);
            }
        }
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.found"));
        }
        // 供 auth 登录校验密码，保留密文密码
        return toDTOWithAvatarUrl(userDO);
    }

    @Override
    public Page<UserDO> getPageUsers(Integer page, Integer size) {
        Page<UserDO> pages = new Page<>(normalizePageNo(page), normalizePageSize(size));
        Page<UserDO> result = userMapper.selectPage(pages, new LambdaQueryWrapper<UserDO>());
        // 分页列表属于展示场景，密码脱敏
        result.getRecords().forEach(userDO -> userDO.setPassword(null));
        return result;
    }

    @Override
    public Page<UserDetailDTO> listUsers(UserQueryVO queryVO) {
        Page<UserDO> pages = new Page<>(normalizePageNo(queryVO.getPage()), normalizePageSize(queryVO.getSize()));

        Page<UserDO> result = userMapper.selectPage(pages, buildUserQueryWrapper(queryVO));
        Page<UserDetailDTO> dtoPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        dtoPage.setRecords(result.getRecords().stream()
                .map(this::toDetailDTO)
                .collect(Collectors.toList()));
        return dtoPage;
    }

    @Override
    public UserDetailDTO getUserDetail(Long id) {
        return toDetailDTO(userMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordVO changePasswordVO) {
        Long currentUserId = getCurrentUserId();
        UserDO userDO = userMapper.selectById(currentUserId);
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }
        if (!PasswordUtils.matches(changePasswordVO.getOldPassword(), userDO.getPassword())) {
            throw new BusinessException(I18nUtils.msg("user.old.password.wrong"));
        }
        if (PasswordUtils.matches(changePasswordVO.getNewPassword(), userDO.getPassword())) {
            throw new BusinessException(I18nUtils.msg("user.new.password.same"));
        }
        userDO.setPassword(PasswordUtils.encode(changePasswordVO.getNewPassword()));
        if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.password.change.failed"));
        }
        refreshUserCache(userDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordVO resetPasswordVO) {
        UserDO userDO = userMapper.selectById(resetPasswordVO.getUserId());
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }
        assertNotProtected(Collections.singletonList(userDO), "common.operation.resetPassword");
        userDO.setPassword(PasswordUtils.encode(resetPasswordVO.getNewPassword()));
        if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.password.reset.failed"));
        }
        refreshUserCache(userDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserUpdateVO userUpdateVO) {
        UserDO old = userMapper.selectById(userUpdateVO.getId());
        if (old == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }
        checkUnique(null, userUpdateVO.getMobile(), userUpdateVO.getEmail(), userUpdateVO.getId());
        assertDeptExists(userUpdateVO.getDeptId());

        UserDO userDO = userConverter.toDO(userUpdateVO);
        if (userUpdateVO.getEnable() == null) {
            userDO.setEnable(old.getEnable());
        }
        // 头像通过专用上传接口维护，普通信息更新不覆盖已有头像
        userDO.setAvatarFileId(old.getAvatarFileId());
        if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.update.failed"));
        }
        // 更新后按新数据刷新缓存（username 未变，先删旧 field 再写新值）
        evictUserCache(old);
        refreshUserCache(userMapper.selectById(userUpdateVO.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        UserDO userDO = userMapper.selectById(id);
        if (userDO == null) {
            return;
        }
        assertNotProtected(Collections.singletonList(userDO), "common.operation.remove");
        evictUserCache(userDO);
        userMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchRemove(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<UserDO> userDOList = userMapper.selectBatchIds(ids);
        assertNotProtected(userDOList, "common.operation.remove");
        for (UserDO userDO : userDOList) {
            evictUserCache(userDO);
        }
        userMapper.deleteBatchIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEnable(Long id, Integer enable) {
        assertValidEnable(enable);
        UserDO userDO = userMapper.selectById(id);
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }
        if (Integer.valueOf(ENABLE_DISABLED).equals(enable)) {
            assertNotProtected(Collections.singletonList(userDO), "common.operation.disable");
        }
        userDO.setEnable(enable);
        if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.enable.update.failed"));
        }
        refreshUserCache(userDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateEnable(List<Long> ids, Integer enable) {
        assertValidEnable(enable);
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<UserDO> userDOList = userMapper.selectBatchIds(ids);
        if (Integer.valueOf(ENABLE_DISABLED).equals(enable)) {
            assertNotProtected(userDOList, "common.operation.disable");
        }
        for (UserDO userDO : userDOList) {
            userDO.setEnable(enable);
            if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
                throw new BusinessException(I18nUtils.msg("user.enable.batch.update.failed"));
            }
            refreshUserCache(userDO);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importOne(UserExcelVO userExcel) {
        if (userExcel == null || !StringUtils.hasText(userExcel.getUsername())) {
            throw new BusinessException(I18nUtils.msg("user.username.blank"));
        }

        checkUnique(userExcel.getUsername(), userExcel.getMobile(), userExcel.getEmail(), null);
        assertDeptExists(userExcel.getDeptId());

        UserDO userDO = new UserDO();
        userDO.setDeptId(userExcel.getDeptId());
        userDO.setUsername(userExcel.getUsername());
        userDO.setNickname(userExcel.getNickname());
        userDO.setEmail(userExcel.getEmail());
        userDO.setMobile(userExcel.getMobile());
        userDO.setEnable(userExcel.getEnable() == null ? ENABLE_NORMAL : userExcel.getEnable());
        String rawPassword;
        if (StringUtils.hasText(userExcel.getPassword())) {
            rawPassword = userExcel.getPassword();
        } else if (StringUtils.hasText(defaultImportPassword)) {
            rawPassword = defaultImportPassword;
        } else {
            rawPassword = RandomUtils.randomString(IMPORT_PASSWORD_LENGTH, RandomUtils.MODE_MIXED);
            log.warn("导入用户未配置初始密码，已为 username={} 随机生成初始密码", userExcel.getUsername());
        }
        userDO.setPassword(PasswordUtils.encode(rawPassword));

        if (userMapper.insert(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.insert.failed"));
        }

        refreshUserCache(userDO);
    }

    @Override
    public List<UserExcelVO> exportUsers(UserQueryVO queryVO) {
        List<UserDO> userDOList = userMapper.selectList(buildUserQueryWrapper(queryVO));
        List<UserExcelVO> result = new ArrayList<>(userDOList.size());
        for (UserDO userDO : userDOList) {
            // 密码属于敏感信息，不导出（映射器中已忽略）
            result.add(userConverter.toExcelVO(userDO));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearDeptId(Long deptId) {
        if (deptId == null) {
            return;
        }
        List<UserDO> userDOList = userMapper.selectList(
                new LambdaQueryWrapper<UserDO>().eq(UserDO::getDeptId, deptId));
        for (UserDO userDO : userDOList) {
            evictUserCache(userDO);
            userDO.setDeptId(null);
            if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
                throw new BusinessException(I18nUtils.msg("user.dept.link.clear.failed"));
            }
            refreshUserCache(userDO);
        }
    }

    @Override
    public UserDTO getUserDTOById(Long id) {
        UserDO userDO = userMapper.selectById(id);
        if (userDO == null) {
            return null;
        }
        return toPublicDTO(userDO);
    }

    @Override
    public List<UserDTO> listUsersByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<UserDO> userDOList = userMapper.selectBatchIds(ids);
        List<UserDTO> result = new ArrayList<>(userDOList.size());
        for (UserDO userDO : userDOList) {
            result.add(toPublicDTO(userDO));
        }
        return result;
    }

    @Override
    public List<NoticeUserDTO> listNoticeUsers() {
        List<UserDO> userDOList = userMapper.selectList(
                new LambdaQueryWrapper<UserDO>().eq(UserDO::getEnable, 1));
        List<NoticeUserDTO> result = new ArrayList<>(userDOList.size());
        for (UserDO userDO : userDOList) {
            NoticeUserDTO dto = new NoticeUserDTO();
            dto.setId(userDO.getId());
            dto.setUsername(userDO.getUsername());
            dto.setNickname(userDO.getNickname());
            dto.setEmail(userDO.getEmail());
            dto.setMobile(userDO.getMobile());
            dto.setDeptId(userDO.getDeptId());
            dto.setEnable(userDO.getEnable());
            result.add(dto);
        }
        return result;
    }

    @Override
    public Page<OperationLogRecord> listOperationLogs(OperationLogQueryVO queryVO) {
        Result<Page<OperationLogRecord>> result = operationLogFeignClient.listInternal(queryVO);
        if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
            String detail = result == null || result.getMessage() == null
                    ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
            throw new BusinessException(I18nUtils.msg("user.operation.log.query.failed") + detail);
        }
        return result.getData();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserDetailDTO uploadAvatar(MultipartFile file) {
        validateAvatarFile(file);
        Long currentUserId = getCurrentUserId();
        UserDO userDO = userMapper.selectById(currentUserId);
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }

        Object currentUserName = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER);
        Result<FileInfoDTO> uploadResult = fileFeignClient.upload(file,
                String.valueOf(currentUserId),
                currentUserName == null ? null : currentUserName.toString());
        FileInfoDTO uploaded = extractUploadedFile(uploadResult);

        Long oldFileId = userDO.getAvatarFileId();
        userDO.setAvatarFileId(uploaded.getId());
        try {
            if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
                throw new BusinessException(I18nUtils.msg("user.update.failed"));
            }
        } catch (RuntimeException e) {
            // 头像入库失败时清理刚上传到 MinIO 的对象，避免产生孤儿文件
            deleteAvatarFileQuietly(uploaded.getId());
            throw e;
        }
        refreshUserCache(userDO);
        if (oldFileId != null && !oldFileId.equals(uploaded.getId())) {
            deleteAvatarFileQuietly(oldFileId);
        }
        return toDetailDTO(userDO);
    }

    @Override
    public ResponseEntity<byte[]> getAvatar(Long userId) {
        Long targetUserId = userId == null ? getCurrentUserId() : userId;
        UserDO userDO = userMapper.selectById(targetUserId);
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }
        if (userDO.getAvatarFileId() == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND.getCode(),
                    I18nUtils.msg("user.avatar.not.exists"));
        }
        ResponseEntity<byte[]> response = fileFeignClient.download(userDO.getAvatarFileId());
        if (response == null || response.getBody() == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND.getCode(),
                    I18nUtils.msg("user.avatar.not.exists"));
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAvatar() {
        Long currentUserId = getCurrentUserId();
        UserDO userDO = userMapper.selectById(currentUserId);
        if (userDO == null) {
            throw new BusinessException(I18nUtils.msg("user.not.exists"));
        }
        Long oldFileId = userDO.getAvatarFileId();
        if (oldFileId == null) {
            return;
        }
        userDO.setAvatarFileId(null);
        if (userMapper.updateById(userDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("user.update.failed"));
        }
        refreshUserCache(userDO);
        deleteAvatarFileQuietly(oldFileId);
    }

    private void validateAvatarFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(I18nUtils.msg("user.avatar.file.empty"));
        }
        String contentType = file.getContentType();
        String mimeType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
        if (!ALLOWED_AVATAR_CONTENT_TYPES.contains(mimeType)) {
            throw new IllegalArgumentException(I18nUtils.msg("user.avatar.file.type"));
        }
        if (file.getSize() > avatarMaxSize) {
            throw new IllegalArgumentException(I18nUtils.msg("user.avatar.file.too.large",
                    avatarMaxSize / BYTES_PER_MB));
        }
    }

    private FileInfoDTO extractUploadedFile(Result<FileInfoDTO> uploadResult) {
        if (uploadResult == null || !Boolean.TRUE.equals(uploadResult.getSuccess())
                || uploadResult.getData() == null || uploadResult.getData().getId() == null) {
            String detail = uploadResult == null || uploadResult.getMessage() == null
                    ? "" : I18nUtils.msg("common.message.separator") + uploadResult.getMessage();
            throw new BusinessException(I18nUtils.msg("user.avatar.upload.failed") + detail);
        }
        return uploadResult.getData();
    }

    private void deleteAvatarFileQuietly(Long fileId) {
        try {
            Result<Void> result = fileFeignClient.delete(fileId);
            if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
                log.warn("清理头像文件失败, fileId={}, result={}", fileId, result);
            }
        } catch (Exception e) {
            log.warn("清理头像文件异常, fileId={}", fileId, e);
        }
    }

    private UserDTO toDTOWithAvatarUrl(UserDO userDO) {
        UserDTO dto = userConverter.toDTO(userDO);
        dto.setAvatarUrl(buildAvatarUrl(userDO.getId(), dto.getAvatarFileId()));
        return dto;
    }

    private UserDTO toPublicDTO(UserDO userDO) {
        UserDTO dto = userConverter.toPublicDTO(userDO);
        dto.setAvatarUrl(buildAvatarUrl(userDO.getId(), dto.getAvatarFileId()));
        return dto;
    }

    private UserDetailDTO toDetailDTO(UserDO userDO) {
        if (userDO == null) {
            return null;
        }
        UserDetailDTO dto = userConverter.toDetailDTO(userDO);
        dto.setAvatarUrl(buildAvatarUrl(userDO.getId(), dto.getAvatarFileId()));
        return dto;
    }

    private String buildAvatarUrl(Long userId, Long avatarFileId) {
        return avatarFileId == null ? null : AVATAR_URL_PREFIX + userId + "?fileId=" + avatarFileId;
    }

    private LambdaQueryWrapper<UserDO> buildUserQueryWrapper(UserQueryVO queryVO) {
        UserQueryVO condition = queryVO == null ? new UserQueryVO() : queryVO;
        return new LambdaQueryWrapper<UserDO>()
                .like(StringUtils.hasText(condition.getUsername()), UserDO::getUsername, condition.getUsername())
                .like(StringUtils.hasText(condition.getNickname()), UserDO::getNickname, condition.getNickname())
                .like(StringUtils.hasText(condition.getMobile()), UserDO::getMobile, condition.getMobile())
                .like(StringUtils.hasText(condition.getEmail()), UserDO::getEmail, condition.getEmail())
                .eq(condition.getEnable() != null, UserDO::getEnable, condition.getEnable())
                .eq(condition.getDeptId() != null, UserDO::getDeptId, condition.getDeptId())
                .orderByAsc(UserDO::getId);
    }

    private void assertDeptExists(Long deptId) {
        if (deptId == null) {
            return;
        }
        Result<List<Long>> result = sysDeptFeignClient.listExistingIds(Collections.singletonList(deptId));
        if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
            String detail = result == null || result.getMessage() == null
                    ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
            throw new BusinessException(I18nUtils.msg("user.dept.check.failed") + detail);
        }
        if (CollectionUtils.isEmpty(result.getData())) {
            throw new BusinessException(I18nUtils.msg("user.dept.not.exists"));
        }
    }

    private int normalizePageNo(Integer page) {
        return page == null || page < DEFAULT_PAGE_NO ? DEFAULT_PAGE_NO : page;
    }

    private int normalizePageSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    private void checkUnique(String username, String mobile, String email, Long excludeId) {
        LambdaQueryWrapper<UserDO> wrapper = new LambdaQueryWrapper<UserDO>()
                .and(w -> w.eq(StringUtils.hasText(username), UserDO::getUsername, username)
                        .or(StringUtils.hasText(mobile))
                        .eq(StringUtils.hasText(mobile), UserDO::getMobile, mobile)
                        .or(StringUtils.hasText(email))
                        .eq(StringUtils.hasText(email), UserDO::getEmail, email))
                .ne(excludeId != null, UserDO::getId, excludeId);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(I18nUtils.msg("user.duplicate"));
        }
    }

    private void assertValidEnable(Integer enable) {
        if (!Integer.valueOf(ENABLE_NORMAL).equals(enable) && !Integer.valueOf(ENABLE_DISABLED).equals(enable)) {
            throw new BusinessException(I18nUtils.msg("user.enable.invalid"));
        }
    }

    private Long getCurrentUserId() {
        Object currentUserId = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER_ID);
        if (currentUserId == null || !StringUtils.hasText(currentUserId.toString())) {
            throw new BusinessException(I18nUtils.msg("user.login.context.missing"));
        }
        try {
            return Long.valueOf(currentUserId.toString());
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), I18nUtils.msg("user.login.id.invalid"), e);
        }
    }

    /**
     * 禁止删除/禁用当前登录用户与受保护账号（如内置超管）。
     *
     * @param users        目标用户
     * @param operationKey 操作名称的国际化消息码
     */
    private void assertNotProtected(List<UserDO> users, String operationKey) {
        if (users == null || users.isEmpty()) {
            return;
        }
        Long currentUserId = getCurrentUserIdOrNull();
        Set<String> protectedSet = parseProtectedUsernames();
        for (UserDO userDO : users) {
            String operation = I18nUtils.msg(operationKey);
            if (currentUserId != null && currentUserId.equals(userDO.getId())) {
                throw new BusinessException(I18nUtils.msg("user.protected.self", operation));
            }
            if (protectedSet.contains(userDO.getUsername())) {
                throw new BusinessException(I18nUtils.msg("user.protected.admin", userDO.getUsername(), operation));
            }
        }
    }

    private Long getCurrentUserIdOrNull() {
        Object currentUserId = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER_ID);
        if (currentUserId == null || !StringUtils.hasText(currentUserId.toString())) {
            return null;
        }
        try {
            return Long.valueOf(currentUserId.toString());
        } catch (NumberFormatException e) {
            log.warn("登录用户标识不是合法数字, currentUserId={}", currentUserId, e);
            return null;
        }
    }

    private Set<String> parseProtectedUsernames() {
        Set<String> result = new HashSet<>(16);
        if (StringUtils.hasText(protectedUsernames)) {
            for (String name : protectedUsernames.split(USERNAME_SEPARATOR)) {
                if (StringUtils.hasText(name)) {
                    result.add(name.trim());
                }
            }
        }
        return result;
    }

    private void refreshUserCache(UserDO userDO) {
        redisOperator.hashSet(CACHE_KEY_USERNAME, userDO.getUsername(), userDO);
        redisOperator.hashSet(CACHE_KEY_USER_ID, String.valueOf(userDO.getId()), userDO);
    }

    private void evictUserCache(UserDO userDO) {
        if (userDO == null) {
            return;
        }
        redisOperator.hashDel(CACHE_KEY_USERNAME, userDO.getUsername());
        redisOperator.hashDel(CACHE_KEY_USER_ID, String.valueOf(userDO.getId()));
    }
}
