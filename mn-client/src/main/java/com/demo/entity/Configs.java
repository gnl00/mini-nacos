package com.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Configs {
    private String app;     // 应用
    private String env;     // 环境
    private String ns;      // 命名空间
    private String pkey;    // 配置键
    private String pval;    // 配置值
}
