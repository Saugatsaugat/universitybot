package com.saugat.universitybot.repository;

import com.saugat.universitybot.model.User;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends IBaseRepo<User, Long> {
}
