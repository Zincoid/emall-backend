package com.dlut.emall.service;

import com.dlut.emall.common.dto.UserFormDTO;
import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.common.pojo.User;

public interface UserService {
    Result login(User user);

    Result register(User user);

    Result cancel(Long userId);

    Result modifyIcon(Long userId, String url);

    Result getUser(Long userId);

    Result modifyUser(Long userId, UserFormDTO form);

    Result modifyMail(Long userId, String mail);

    Result modifyPwd(Long userId, String password);
}
