package com.tieedenn.backend.vo;

import lombok.Data;

/**
 * 预览信息对象
 */
@Data
public class PreviewInfoVO {

    /** iframe 入口地址 */
    private String entryUrl;

    /** 前端需给 iframe 加 sandbox */
    private Boolean sandbox;

    /** 有效期秒数 */
    private Integer expiresIn;
}
