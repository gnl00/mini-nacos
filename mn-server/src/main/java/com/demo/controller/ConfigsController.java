package com.demo.controller;

import com.demo.entity.Configs;
import com.demo.repository.ConfigsMapper;
import com.demo.service.ConfigsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ForkJoinPool;

@Slf4j
@RestController
public class ConfigsController {

    // 用于存储配置的版本信息
    static final Map<String, Long> VERSION = new HashMap<>();

    // 用于存储appKey与DeferredResult之间的映射，以支持异步返回配置版本信息
    static final MultiValueMap<String, DeferredResult<Long>> appKeyDeferredResult = new LinkedMultiValueMap<>();

    @Autowired
    ConfigsMapper mapper;

    @Autowired
    ConfigsService service;

    /**
     * 查询配置列表
     *
     * @param app 应用名称
     * @param env 环境标识
     * @param ns 命名空间
     * @return 配置列表
     */
    @GetMapping("/list")
    public List<Configs> list(@RequestParam("app") String app,
                              @RequestParam("env") String env,
                              @RequestParam("ns") String ns) {
        return mapper.list(app, env, ns);
    }

    /**
     * 更新配置
     *
     * @param app 应用名称
     * @param env 环境标识
     * @param ns 命名空间
     * @param params 要更新的配置参数映射
     * @return 更新后的配置列表
     */
    @PostMapping("/update")
    public List<Configs> update(@RequestParam("app") String app,
                                @RequestParam("env") String env,
                                @RequestParam("ns") String ns,
                                @RequestBody Map<String, String> params) {
        String appKey = getAppKey(app, env, ns);
        log.info("config update. push {} {}", app, params);

        // 查询或更新配置, 并更新版本号
        List<Configs> configs = params.entrySet().stream().map(e ->
                Configs.builder()
                        .app(app)
                        .env(env)
                        .ns(ns)
                        .pkey(e.getKey())
                        .pval(e.getValue())
                        .build()
            ).toList();
        service.updateAll(configs);
        VERSION.put(appKey, System.currentTimeMillis());

        // 如果有配置更新, 返回获取版本 /version 的请求
        List<DeferredResult<Long>> deferredResults = appKeyDeferredResult.get(appKey);
        if (deferredResults != null) {
            deferredResults.forEach(deferredResult -> {
                Long version = VERSION.getOrDefault(appKey, -1L);
                deferredResult.setResult(version);
                log.debug("config version poll set defer for {} {}", ns, version);
            });
        }
        return mapper.list(app, env, ns);
    }

    /**
     * 异步查询配置版本。
     *
     * @param app 应用名称
     * @param env 环境标识
     * @param ns 命名空间
     * @return DeferredResult，异步返回配置的版本号
     */
    @Async
    @GetMapping("/version")
    public DeferredResult<Long> version(@RequestParam("app") String app,
                                        @RequestParam("env") String env,
                                        @RequestParam("ns") String ns) {
        String appKey = getAppKey(app, env, ns);
        log.info("config version poll {}", appKey);

        // 对 DeferredResult 设置超时的默认值
        DeferredResult<Long> deferredResult = new DeferredResult<>(10000L, -1L);
        appKeyDeferredResult.add(appKey, deferredResult);

        deferredResult.onCompletion(() -> appKeyDeferredResult.remove(appKey));
        deferredResult.onTimeout(() -> appKeyDeferredResult.remove(appKey));
        deferredResult.onError(e -> {
            log.error("[ConfigsController] asyncDeferredResult error", e);
            appKeyDeferredResult.remove(appKey);
        });

        return deferredResult;
    }

    @GetMapping("/asyncDeferredResult")
    public DeferredResult<String> asyncDeferredResult() {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        // 在新的线程中执行耗时操作
        try {
            // 模拟耗时操作
            Thread.sleep(2000);
            deferredResult.setResult("DeferredResult Response");
        } catch (InterruptedException e) {
            deferredResult.setErrorResult(e);
        }

        return deferredResult;
    }

    /**
     * 生成应用键
     */
    static String getAppKey(String app, String env, String ns) {
        return app + "-" + env + "-" + ns;
    }

}
