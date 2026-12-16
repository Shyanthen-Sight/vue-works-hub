package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
public class LoginUserVO {

    /** 仅登录接口返回 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;

    /** 用户 ID */
    private Long userId;

    /** 登录账号 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** student / admin */
    private String role;
}