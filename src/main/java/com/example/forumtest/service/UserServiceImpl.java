package com.example.forumtest.service;

import com.example.forumtest.annotation.Loggable;
import com.example.forumtest.dto.request.UserCreatRequest;
import com.example.forumtest.dto.response.UserResponse;
import com.example.forumtest.mapper.UserMapper;
import com.example.forumtest.pojo.User;
import com.example.forumtest.pojo.Role;
import com.example.forumtest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /* <--------------------------------------------增加业务----------------------------------------------------->*/
    @Loggable("创建用户业务处理")
    @Override
    public UserResponse createUser(UserCreatRequest userRequest) {
        User ExistUser = userRepository.findByEmail(userRequest.getEmail());
        if (ExistUser!= null) {
            throw new RuntimeException("邮箱: " + userRequest.getEmail()+"已被注册");
        }

        User user = userMapper.toEntity(userRequest);

        // 加密密码
        String encodedPassword = passwordEncoder.encode(userRequest.getPassword());
        user.setPassword(encodedPassword);

        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Loggable("创建管理员业务处理")
    @Override
    public UserResponse createAdmin(UserCreatRequest userRequest) {
        User ExistUser = userRepository.findByEmail(userRequest.getEmail());
        if (ExistUser != null) {
            throw new RuntimeException("邮箱: " + userRequest.getEmail() + "已被注册");
        }
        User user = userMapper.toEntity(userRequest);
        // 加密密码
        String encodedPassword = passwordEncoder.encode(userRequest.getPassword());
        user.setPassword(encodedPassword);

        user.setRole(Role.ADMIN);
        user = userRepository.save(user);
        UserResponse userResponse = userMapper.toResponse(user);
        return userResponse;
    }
    /* <--------------------------------------------查询业务----------------------------------------------------->*/

    @Override
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserResponse> userResponses = userMapper.toResponses(users);
        return userResponses;
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("邮箱: " + email + "不存在");
        }
        UserResponse userResponse = userMapper.toResponse(user);
        return userResponse;
    }

    @Override
    public List<UserResponse> getUserByUsername(String username) {
        List<User> users = userRepository.findByUserName(username);
        if (users == null){
            throw new RuntimeException("用户名: " + username + "不存在");
        }

        List<UserResponse> userResponses = userMapper.toResponses(users);
        return userResponses;
    }
//    @Override
//    public UserResponse getUserById(int id) {
//        Optional<User> userOptional = userRepository.findById(id);
//        UserResponse userResponse = userMapper.toResponse(userOptional.orElse(null));
//        return userResponse;
//    }
    @Override
    public UserResponse getUserById(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID: " + id));
        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> getUsersByRole(Role role) {
        List<User> users = userRepository.findByRole(role);
        List<UserResponse> userResponses = userMapper.toResponses(users);
        return userResponses;
    }


    /* <--------------------------------------------删除业务----------------------------------------------------->*/

    @Override
    public void deleteUser(int id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("用户不存在，ID: " + id);
        }
        userRepository.deleteById(id);
    }

    /* <--------------------------------------------更新业务----------------------------------------------------->*/

    @Override
    public UserResponse updateUser(int id, UserCreatRequest userRequest) {

        User user = userMapper.toEntity(userRequest);
        User existingUser = userRepository.getById(id);
        if (existingUser == null) {
            throw new RuntimeException("更新失败：用户不存在，ID: " + id);
        }
        // 如果修改了邮箱，检查新邮箱是否已被其他用户使用
        if (!existingUser.getEmail().equals(userRequest.getEmail())) {
            User userWithSameEmail = userRepository.findByEmail(userRequest.getEmail());
            if (userWithSameEmail != null && userWithSameEmail.getUserId() != id) {
                throw new RuntimeException("邮箱 " + userRequest.getEmail() + " 已被其他用户使用");
            }
        }

        // 更新用户信息
        existingUser.setUserName(userRequest.getUserName());
        existingUser.setEmail(userRequest.getEmail());

        // 如果密码不为空，更新密码（加密）
        if (userRequest.getPassword() != null && !userRequest.getPassword().trim().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(userRequest.getPassword());
            existingUser.setPassword(encodedPassword);
        }

        User updatedUser = userRepository.save(existingUser);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    public UserResponse updateUserRole(int id, Role role) {
        User user = userRepository.getById(id);
        if (user == null) {
            throw new RuntimeException("更新失败：用户不存在，ID: " + id);
        }
        user.setRole(role);
        userRepository.save(user);
        return userMapper.toResponse(user);
    }
}
