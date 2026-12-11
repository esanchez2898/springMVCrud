package org.example.converter;

import org.example.dto.*;
import org.example.entity.*;
import org.example.entity.embedded.PurchaserDetailsValue;

public interface TempConverter {

    ProductDto entityToDto(ProductEntity productEntity);
    CategoryDto entityToDto(CategoryEntity categoryEntity);
    AddressDto entityToDto(AddressEntity addressEntity);
    CustomerDto entityToDto(CustomerEntity customerEntity);
    UserDto entityToDto(UserEntity userEntity);
    CartDto entityToDto(CartEntity cartEntity);
    CartItemDto entityToDto(CartItemEntity cartItemEntity);
    RoleDto entityToDto(RoleEntity roleEntity);
    OrderDto entityToDto(OrderEntity orderEntity);


    ProductEntity dtoToEntity(ProductDto productDto);
    CategoryEntity dtoToEntity(CategoryDto categoryDto);
    AddressEntity dtoToEntity(AddressDto addressDto);
    CustomerEntity dtoToEntity(CustomerDto customerDto);
    UserEntity dtoToEntity(UserDto userDto);
    CartEntity dtoToEntity(CartDto cartDto);
    CartItemEntity dtoToEntity(CartItemDto cartItemDto);
    RoleEntity dtoToEntity(RoleDto roleDto);
    OrderEntity dtoToEntity(OrderDto orderDto);


    PurchaserDetailsValue dtoToValue(PurchaserDetailsDto detailsDto);

    PurchaserDetailsDto valueToDto(PurchaserDetailsValue detailsValue);


}
