package com.saugat.universitybot.service;

import com.saugat.universitybot.mapper.IBaseMapper;
import com.saugat.universitybot.model.User;
import com.saugat.universitybot.repository.IBaseRepo;
import com.saugat.universitybot.wrapper.UserVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService extends AbstractService<User, UserVo, Long> {

    private final IBaseRepo<User, Long> repo;
    private final IBaseMapper<User, UserVo> mapper;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(IBaseRepo<User, Long> repo, IBaseMapper<User, UserVo> mapper){
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public String getServiceName(){
        return "User";
    }

    @Override
    public IBaseRepo<User, Long> getRepository() {
        return this.repo;
    }

    @Override
    public IBaseMapper<User, UserVo> getMapper() {
        return this.mapper;
    }


}
