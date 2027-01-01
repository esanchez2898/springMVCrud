package org.example.service.impl;

import org.example.converter.TempConverter;
import org.example.dto.AuthenticationRequest;
import org.example.dto.ProductDto;
import org.example.dto.UserDto;
import org.example.entity.ProductEntity;
import org.example.entity.RoleEntity;
import org.example.entity.UserEntity;
import org.example.exception.exceptions.DuplicateFoundException;
import org.example.exception.exceptions.InstanceNotFoundException;
import org.example.exception.exceptions.UserNotFoundException;
import org.example.repository.RoleRepository;
import org.example.repository.UserRepository;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TempConverter converte;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, TempConverter converte, BCryptPasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.converte = converte;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public List<UserDto> getAllUsers() {
        List<UserEntity> users = userRepository.findAll();
        List<UserDto> returnValue = new ArrayList<>();

        for (UserEntity user : users) {
            returnValue.add(converte.entityToDto(user));
        }

        return returnValue;
    }

    @Override
    public UserDto getUserById(Integer userId) {
        Optional<UserEntity> userEntityOptional = userRepository.findById(userId);

        if (userEntityOptional.isEmpty()) {
            throw new UserNotFoundException("User was not found");
        }

        return converte.entityToDto(userEntityOptional.get());
    }

    @Override
    public UserDto getUserByEmal(String userEmail) {
        Optional<UserEntity> userEntityOptional = userRepository.findByEmail(userEmail);

        if (userEntityOptional.isEmpty()) {
            throw new UserNotFoundException("User was not found");
        }

        return converte.entityToDto(userEntityOptional.get());
    }

    @Override
    public UserDto getCurrentUser() {
        UserDto returnValue = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            assert authentication != null;
            String currentUsername = authentication.getName();

            Optional<UserEntity> userOptional = userRepository.findByEmail(currentUsername);

            if (userOptional.isPresent()) {
                UserEntity userEntity = userOptional.get();

                returnValue = converte.entityToDto(userEntity);

            } else {
                throw new InstanceNotFoundException("Invalid user");
            }

        } else {
            throw new InstanceNotFoundException("Invalid user");
        }

        return returnValue;
    }

    @Override
    public UserDto addUser(UserDto userDto) {

        Optional<UserEntity> userEntityOptional = userRepository.findByEmail(userDto.getEmail());

        if (userEntityOptional.isPresent()) {
            throw new DuplicateFoundException("User with email " + userDto.getEmail() + " already exist");
        }
        userDto.setEnabled((short) 1);

        userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));

        UserEntity userEntity = converte.dtoToEntity(userDto);

        String roleName = "ROLE_USER";

        RoleEntity roleEntity = roleRepository.findByName(roleName).orElseThrow(() -> new InstanceNotFoundException("Role " + roleName + " was not found"));

        List<RoleEntity> roles = new ArrayList<>();
        roles.add(roleEntity);

        userEntity.setRoles(roles);

        UserEntity userEntitySaved =  userRepository.save(userEntity);

        return converte.entityToDto(userEntitySaved);
    }

    @Override
    public UserDto updateUser(Integer userId, UserDto userDto) {

        // Make sure the userId belongs to the current user
        Integer currentUserId = getCurrentUser().getId();
        Integer cartIdItemRequest = getUserById(userId).getId();

        if (!Objects.equals(currentUserId, cartIdItemRequest)) {
            throw new InstanceNotFoundException("User with id " + userId + " was not found");
        }

        UserDto currentUser = getUserById(userId);
        Optional<UserEntity> userEntityOptional = userRepository.findByEmail(userDto.getEmail());

        if (userEntityOptional.isPresent()) {
            if (!Objects.equals(userEntityOptional.get().getId(), currentUser.getId())) {
                throw new DuplicateFoundException("User with email " + userDto.getEmail() + " already exist");
            }
        }

        //change
        UserEntity userEntity = userRepository.findById(userId).orElseThrow(() -> new InstanceNotFoundException("User was not found"));
        userEntity.setId(userId);
        userEntity.setFirstname(userDto.getFirstname());
        userEntity.setLastname(userDto.getLastname());
        userEntity.setEmail(userDto.getEmail());

        UserEntity userEntitySaved = userRepository.save(userEntity);
        return converte.entityToDto(userEntitySaved);

    }

    @Override
    public void deleteUserById(Integer userId) {
        getUserById(userId);
        userRepository.deleteById(userId);
    }

    @Override
    public void deactivateUserById(Integer userId) {
        UserDto userDto = getUserById(userId);
        userDto.setEnabled((short) 0);
        userRepository.save(converte.dtoToEntity(userDto));
    }

    @Override
    public void activateUserById(Integer userId) {
        UserDto userDto = getUserById(userId);
        userDto.setEnabled((short) 1);
        userRepository.save(converte.dtoToEntity(userDto));
    }

    @Override
    public Optional<Authentication> authentocationUser(AuthenticationRequest authenticationRequest) {

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                authenticationRequest.getUsername(), authenticationRequest.getPassword());

        Optional<UserEntity> userEntityOptional = userRepository.findByEmail(authenticationRequest.getUsername());

        if (userEntityOptional.isPresent()) {
            //UserEntity userEntity = userEntityOptional.get();
            try {
                Authentication authentication = authenticationManager.authenticate(token);
                return Optional.of(authentication);

            } catch (AuthenticationException e) {
                return Optional.empty();
            }
        }

        return Optional.empty();
    }
}
