package com.saugat.universitybot.mapper;

import com.saugat.universitybot.model.User;
import com.saugat.universitybot.wrapper.UserVo;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public abstract class AbstractTransformation {

    @Named("userTransformation")
    public UserVo userTransformation(User user){
        return user == null ? null : new UserVo(user.getId(), null, null, null);
    }
}
