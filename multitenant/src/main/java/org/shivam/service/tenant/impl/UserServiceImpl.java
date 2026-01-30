//package org.shivam.service.tenant.impl;
//
//import org.shivam.dto.UserDto;
//import org.shivam.dto.generic.ErrorDTO;
//import org.shivam.exception.ResourceNotFoundException;
//import org.shivam.mapper.UserMapper;
//import org.shivam.model.tenant.security.User;
//import org.shivam.repository.tenant.UserRepository;
//import org.shivam.service.tenant.UserService;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class UserServiceImpl implements UserService {
//
//    private final UserRepository userRepository;
//    private final UserMapper userMapper;
//
//    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
//        this.userRepository = userRepository;
//        this.userMapper = userMapper;
//    }
//
//    @Override
//    public UserDto findUserDtoById(int userId) {
//        User user = this.userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("User not found",
//                        List.of(ErrorDTO.of("userId", String.valueOf(userId)))));
//
//        return this.userMapper.toDto(user);
//    }
//
//    @Override
//    public User findUserById(int userId) {
//        return this.userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("User not found",
//                        List.of(ErrorDTO.of("userId", String.valueOf(userId)))));
//    }
//
//    @Override
//    public User findByUserName(String username) {
//        return this.userRepository.findByUsername(username)
//                .orElseThrow(() -> new ResourceNotFoundException("User not found",
//                        List.of(ErrorDTO.of("username", username))));
//    }
//}
