package com.saugat.universitybot.controller;

import com.saugat.universitybot.service.IService;
import com.saugat.universitybot.wrapper.UserVo;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController extends AbstractController<UserVo, Long> {

    private final IService<UserVo, Long> service;
    public UserController(IService<UserVo, Long> service){
        this.service = service;
    }

    @Override
    protected IService<UserVo, Long> getService() {
        return this.service;
    }

    @Override
    public String getResourceName() {
        return "User";
    }
}
