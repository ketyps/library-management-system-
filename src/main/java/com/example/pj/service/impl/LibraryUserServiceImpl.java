package com.example.pj.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pj.entity.LibraryUser;
import com.example.pj.mapper.LibraryUserMapper;
import com.example.pj.service.LibraryUserService;
import org.springframework.stereotype.Service;

@Service
public class LibraryUserServiceImpl extends ServiceImpl<LibraryUserMapper, LibraryUser> implements LibraryUserService {
}
