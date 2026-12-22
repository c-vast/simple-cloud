package com.vast.gateway.client;

import com.vast.gateway.dto.UserPermissionDTO;
import com.vast.gateway.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.cloud.client.loadbalancer.reactive.ReactiveLoadBalancer;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * 网关调用 simple-system 权限接口的客户端（WebFlux 响应式）。
 *
 * <p>服务实例选择使用响应式 {@link ReactiveLoadBalancer}，避免阻塞式
 * LoadBalancerClient.choose() 在 reactor-http-nio 线程上抛出 block 异常。
 */
@Slf4j
@Component
public class PermissionClient {

    private static final String SERVICE_ID = "simple-system";
    private static final String PERMISSION_PATH = "/sysPermission/getUserPermissions";
    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    @Autowired
    private LoadBalancerClientFactory loadBalancerClientFactory;

    @Autowired
    private WebClient.Builder webClientBuilder;

    /**
     * 查询用户权限，失败或无法获取实例时返回空 Mono（fail-open 由上层过滤器决定）。
     */
    public Mono<Result> getUserPermissions(Long userId) {
        ReactiveLoadBalancer<ServiceInstance> loadBalancer = loadBalancerClientFactory.getInstance(SERVICE_ID);
        return Mono.from(loadBalancer.choose())
                .flatMap(response -> callRemote(response, userId))
                .onErrorResume(e -> {
                    log.error("查询用户权限失败, userId={}", userId, e);
                    return Mono.empty();
                });
    }

    private Mono<Result> callRemote(Response<ServiceInstance> response, Long userId) {
        if (!response.hasServer()) {
            log.error("未找到可用实例: {}", SERVICE_ID);
            return Mono.empty();
        }
        ServiceInstance instance = response.getServer();
        String url = instance.getUri().toString() + PERMISSION_PATH;
        return webClientBuilder.build()
                .get()
                .uri(url, uriBuilder -> uriBuilder.queryParam("userId", userId).build())
                .retrieve()
                .bodyToMono(Result.class)
                .timeout(TIMEOUT);
    }
}
