package com.vast.user.converter;

import com.vast.user.dto.UserDTO;
import com.vast.user.dto.UserDetailDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.vo.UserAddVO;
import com.vast.user.vo.UserExcelVO;
import com.vast.user.vo.UserUpdateVO;
import com.vast.user.vo.UserVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 用户对象映射：区分需要保留密文与必须脱敏的场景，保持与原 BeanUtils.copyProperties 一致的行为。
 *
 * <p>原实现中 {@code createUser(UserVO)} 在 {@code addUser(UserAddVO)} 调用时依赖 Spring BeanUtils
 * 按运行时类型读取属性，从而将 {@code UserAddVO.deptId} 复制到 {@code UserDO.deptId}；
 * 此处通过 {@link #toAddDO(UserAddVO)} 显式覆盖该行为，其余 VO 不映射 deptId。
 */
@Mapper(config = MapStructConfig.class)
public interface UserConverter {

    @Mapping(target = "enable", ignore = true)
    @Mapping(target = "deptId", ignore = true)
    @Mapping(target = "avatarFileId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    UserDO toDO(UserVO vo);

    @Mapping(target = "enable", ignore = true)
    @Mapping(target = "avatarFileId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    UserDO toAddDO(UserAddVO vo);

    /** 保留密文密码，供 auth 登录校验使用。avatarUrl 由服务层按当前用户与文件ID拼装。 */
    @Mapping(target = "avatarUrl", ignore = true)
    UserDTO toDTO(UserDO userDO);

    /** 对外输出时密码脱敏（置空）。 */
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    UserDTO toPublicDTO(UserDO userDO);

    @Mapping(target = "username", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "avatarFileId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    UserDO toDO(UserUpdateVO vo);

    /** 导出 Excel 时密码不参与导出。 */
    @Mapping(target = "password", ignore = true)
    UserExcelVO toExcelVO(UserDO userDO);

    @Mapping(target = "avatarUrl", ignore = true)
    UserDetailDTO toDetailDTO(UserDO userDO);
}
