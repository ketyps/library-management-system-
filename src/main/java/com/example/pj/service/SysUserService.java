package com.example.pj.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pj.entity.SysUser;

public interface SysUserService extends IService<SysUser> {

    SysUser findByUsername(String username);

    boolean checkPassword(String rawPassword, String encodedPassword);

    String encodePassword(String rawPassword);
}
