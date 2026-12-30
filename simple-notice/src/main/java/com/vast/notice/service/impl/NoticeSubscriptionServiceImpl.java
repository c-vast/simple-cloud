package com.vast.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.util.IdUtils;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import com.vast.notice.dto.NoticeSubscriptionDTO;
import com.vast.notice.entity.NoticeSubscriptionDO;
import com.vast.notice.enums.NoticeCategory;
import com.vast.notice.enums.NoticeChannel;
import com.vast.notice.mapper.NoticeSubscriptionMapper;
import com.vast.notice.service.NoticeSubscriptionService;
import com.vast.notice.vo.NoticeSubscriptionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户订阅偏好服务实现。
 *
 * <p>解析优先级：用户+分类配置 &gt; 用户+全局默认(*) &gt; 系统默认（仅站内消息）。
 */
@Service
public class NoticeSubscriptionServiceImpl implements NoticeSubscriptionService {

    /** 全局默认分类编码 */
    public static final String GLOBAL_CATEGORY = "*";

    @Autowired
    private NoticeSubscriptionMapper subscriptionMapper;

    @Override
    public List<NoticeSubscriptionDTO> listMySubscriptions(Long userId) {
        Map<String, NoticeSubscriptionDO> custom = loadByUser(userId);
        List<NoticeSubscriptionDTO> result = new ArrayList<>();
        result.add(toDTO(GLOBAL_CATEGORY, "全局默认", custom.get(GLOBAL_CATEGORY)));
        for (NoticeCategory category : NoticeCategory.values()) {
            result.add(toDTO(category.getCode(), category.getLabel(), custom.get(category.getCode())));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSubscriptions(Long userId, List<NoticeSubscriptionVO> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        Map<String, NoticeSubscriptionDO> existing = loadByUser(userId);
        for (NoticeSubscriptionVO item : items) {
            String category = item.getCategory() == null ? "" : item.getCategory().trim();
            if (!GLOBAL_CATEGORY.equals(category) && !NoticeCategory.contains(category)) {
                throw new BusinessException(I18nUtils.msg("notice.category.invalid"));
            }
            NoticeSubscriptionDO entity = existing.get(category);
            if (entity == null) {
                entity = new NoticeSubscriptionDO();
                entity.setId(IdUtils.getSnowflakeId());
                entity.setUserId(userId);
                entity.setCategory(category);
                entity.setEnabled(item.getEnabled() == null ? 1 : boolToInt(item.getEnabled()));
                entity.setInApp(item.getInApp() == null ? 1 : boolToInt(item.getInApp()));
                entity.setEmail(item.getEmail() == null ? 0 : boolToInt(item.getEmail()));
                entity.setSms(item.getSms() == null ? 0 : boolToInt(item.getSms()));
                subscriptionMapper.insert(entity);
                existing.put(category, entity);
            } else {
                if (item.getEnabled() != null) {
                    entity.setEnabled(boolToInt(item.getEnabled()));
                }
                if (item.getInApp() != null) {
                    entity.setInApp(boolToInt(item.getInApp()));
                }
                if (item.getEmail() != null) {
                    entity.setEmail(boolToInt(item.getEmail()));
                }
                if (item.getSms() != null) {
                    entity.setSms(boolToInt(item.getSms()));
                }
                subscriptionMapper.updateById(entity);
            }
        }
    }

    @Override
    public NoticeSubscriptionDTO resolvePreference(Long userId, String category) {
        if (userId == null) {
            return defaultDTO(category, "DEFAULT");
        }
        NoticeSubscriptionDO custom = subscriptionMapper.selectOne(
                new LambdaQueryWrapper<NoticeSubscriptionDO>()
                        .eq(NoticeSubscriptionDO::getUserId, userId)
                        .eq(NoticeSubscriptionDO::getCategory, category));
        if (custom != null) {
            return toDTO(category, categoryLabel(category), custom);
        }
        NoticeSubscriptionDO global = subscriptionMapper.selectOne(
                new LambdaQueryWrapper<NoticeSubscriptionDO>()
                        .eq(NoticeSubscriptionDO::getUserId, userId)
                        .eq(NoticeSubscriptionDO::getCategory, GLOBAL_CATEGORY));
        if (global != null) {
            return toDTO(category, categoryLabel(category), global);
        }
        return defaultDTO(category, "DEFAULT");
    }

    @Override
    public boolean isChannelAllowed(Long userId, String category, NoticeChannel channel) {
        NoticeSubscriptionDTO preference = resolvePreference(userId, category);
        if (!preference.isEnabled()) {
            return false;
        }
        switch (channel) {
            case IN_APP:
                return preference.isInApp();
            case EMAIL:
                return preference.isEmail();
            case SMS:
                return preference.isSms();
            default:
                return false;
        }
    }

    private Map<String, NoticeSubscriptionDO> loadByUser(Long userId) {
        List<NoticeSubscriptionDO> list = subscriptionMapper.selectList(
                new LambdaQueryWrapper<NoticeSubscriptionDO>().eq(NoticeSubscriptionDO::getUserId, userId));
        Map<String, NoticeSubscriptionDO> map = new LinkedHashMap<>();
        for (NoticeSubscriptionDO item : list) {
            map.put(item.getCategory(), item);
        }
        return map;
    }

    private NoticeSubscriptionDTO toDTO(String category, String label, NoticeSubscriptionDO entity) {
        if (entity == null) {
            return defaultDTO(category, "DEFAULT");
        }
        NoticeSubscriptionDTO dto = new NoticeSubscriptionDTO();
        dto.setCategory(category);
        dto.setCategoryLabel(label);
        dto.setEnabled(isTrue(entity.getEnabled()));
        dto.setInApp(isTrue(entity.getInApp()));
        dto.setEmail(isTrue(entity.getEmail()));
        dto.setSms(isTrue(entity.getSms()));
        dto.setSource("CUSTOM");
        return dto;
    }

    private NoticeSubscriptionDTO defaultDTO(String category, String source) {
        NoticeSubscriptionDTO dto = new NoticeSubscriptionDTO();
        dto.setCategory(category);
        dto.setCategoryLabel(categoryLabel(category));
        dto.setEnabled(true);
        dto.setInApp(true);
        dto.setEmail(false);
        dto.setSms(false);
        dto.setSource(source);
        return dto;
    }

    private String categoryLabel(String category) {
        if (GLOBAL_CATEGORY.equals(category)) {
            return "全局默认";
        }
        for (NoticeCategory item : NoticeCategory.values()) {
            if (item.getCode().equals(category)) {
                return item.getLabel();
            }
        }
        return category;
    }

    private int boolToInt(Boolean value) {
        return Boolean.TRUE.equals(value) ? 1 : 0;
    }

    private boolean isTrue(Integer value) {
        return value != null && value == 1;
    }
}
