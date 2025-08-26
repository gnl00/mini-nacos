package com.demo.entity;

public record ConfigMeta(String app, String env, String ns, String configServer) {

    public String genKey() {
        return this.app() + "_" + this.env() + "_" + this.ns();
    }

    /**
     * 构建配置服务请求的通用路径。
     *
     * @param context 请求的上下文路径。
     * @return String 返回配置服务请求的完整路径。
     */
    private String path(String context) {
        return this.configServer() + "/" + context + "?app=" + this.app()
                + "&env=" + this.env() + "&ns=" + this.ns();
    }

    /**
     * 获取配置列表的请求路径。
     *
     * @return String 返回配置列表的HTTP请求路径。
     */
    public String listPath() {
        return this.path("list");
    }

    /**
     * 获取配置版本信息的请求路径。
     *
     * @return String 返回配置版本信息的HTTP请求路径。
     */
    public String versionPath() {
        return this.path("version");
    }

}
