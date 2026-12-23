package com.vast.common.web.feign;

import com.vast.common.web.aspect.OperationLogAspect;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;

/**
 * 为所有 Feign 内部调用打上标记头，配合 OperationLogAspect 跳过内部调用的重复审计。
 */
@Component
public class InternalCallFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        template.header(OperationLogAspect.INTERNAL_CALL_HEADER, "true");
    }
}
