package org.example.converter.impl;

import org.example.converter.TempConverter;
import org.example.dto.*;
import org.example.entity.*;
import org.example.entity.embedded.OrderAddressValue;
import org.example.entity.embedded.OrderProductValue;
import org.example.entity.embedded.PurchaserDetailsValue;
import org.example.exception.exceptions.CategoryNotFoundException;
import org.example.exception.exceptions.InstanceNotFoundException;
import org.example.exception.exceptions.ProductNotFoundException;
import org.example.repository.*;
import org.example.utils.TimeConversionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class TempConverterImpl implements TempConverter {

    private final ModelMapper modelMapper;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final TimeConversionUtils timeConversionUtils;

    @Autowired
    public TempConverterImpl(ModelMapper modelMapper, CategoryRepository categoryRepository, ProductRepository productRepository, AddressRepository addressRepository, CustomerRepository customerRepository, AddressRepository addressRepository1, UserRepository userRepository, RoleRepository roleRepository, CartRepository cartRepository, OrderRepository orderRepository, OrderItemRepository orderItemRepository, CartItemRepository cartItemRepository, TimeConversionUtils timeConversionUtils) {
        this.modelMapper = modelMapper;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository1;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
        this.timeConversionUtils = timeConversionUtils;
    }

    @Override
    public ProductDto entityToDto(ProductEntity productEntity) {

        ProductDto returnValue = modelMapper.map(productEntity, ProductDto.class);

        Optional<CategoryEntity> categoryEntityOptional = Optional.ofNullable(productEntity.getCategory());

        /*if (categoryEntityOptional.isPresent()) {
            CategoryEntity categoryEntity = categoryEntityOptional.get();
            returnValue.setCategoryId(categoryEntity.getId());
        }*/

        categoryEntityOptional.ifPresent(categoryEntity -> returnValue.setCategoryId(categoryEntity.getId()));

        return returnValue;
    }

    @Override
    public CategoryDto entityToDto(CategoryEntity categoryEntity) {
        CategoryDto returnValue = modelMapper.map(categoryEntity, CategoryDto.class);

        Optional<List<ProductEntity>> productsOptional = Optional.ofNullable(categoryEntity.getProducts());

        List<Integer> productsIds = new ArrayList<>();

        if (productsOptional.isPresent()) {
            for (ProductEntity p : productsOptional.get()) {
                productsIds.add(p.getId());
            }
        }

        returnValue.setProductsIds(productsIds);

        return returnValue;
    }

    @Override
    public AddressDto entityToDto(AddressEntity addressEntity) {
        AddressDto returnValue = modelMapper.map(addressEntity, AddressDto.class);

        Optional<CustomerEntity> customerOptional = Optional.ofNullable(addressEntity.getCustomer());

//        if (customerOptional.isPresent()) {
//            CustomerEntity customerEntity = customerOptional.get();
//            returnValue.setCustomerId(customerEntity.getId());
//        }

        customerOptional.ifPresent(customerEntity -> returnValue.setCustomerId(customerEntity.getId()));

        return returnValue;
    }

    @Override
    public CustomerDto entityToDto(CustomerEntity customerEntity) {
        CustomerDto returnValue = modelMapper.map(customerEntity, CustomerDto.class);

        Optional<AddressEntity> addressEntityOptional = Optional.ofNullable(customerEntity.getAddress());
        Optional<UserEntity> userEntityOptional = Optional.ofNullable(customerEntity.getUser());
        Optional<CartEntity> cartEntityOptional = Optional.ofNullable(customerEntity.getCart());

        if (addressEntityOptional.isPresent()) {
            AddressEntity addressEntity = addressEntityOptional.get();
            Integer addressId = addressEntity.getId();
            returnValue.setAddressId(addressId);
        }

        if (userEntityOptional.isPresent()) {
            UserEntity userEntity = userEntityOptional.get();
            Integer userId = userEntity.getId();
            returnValue.setUserId(userId);
        }

        if (cartEntityOptional.isPresent()) {
            CartEntity cartEntity = cartEntityOptional.get();
            Integer cartId = cartEntity.getId();
            returnValue.setCartId(cartId);
        }

        return returnValue;
    }

    @Override
    public UserDto entityToDto(UserEntity userEntity) {
        UserDto returnValue = modelMapper.map(userEntity, UserDto.class);

        List<Integer> rolesIds = new ArrayList<>();

        if (userEntity.getRoles() != null) {
            for (RoleEntity role : userEntity.getRoles()) {
                rolesIds.add(role.getId());
            }
        }

        returnValue.setRolesIds(rolesIds);

        returnValue.setEnabled(userEntity.getEnabled());

        return returnValue;
    }

    @Override
    public CartDto entityToDto(CartEntity cartEntity) {

        CartDto cartDto = modelMapper.map(cartEntity, CartDto.class);

        Optional<List<CartItemEntity>> cartItemEntityOptional = Optional.ofNullable(cartEntity.getCartItems());
        Optional<CustomerEntity> customerEntityOptional = Optional.ofNullable(cartEntity.getCustomer());

        List<Integer> cartItemsIds = new ArrayList<>();

        if (cartItemEntityOptional.isPresent()) {

            for (CartItemEntity c : cartItemEntityOptional.get()) {

                cartItemsIds.add(c.getId());

            }

            cartDto.setCartItemsIds(cartItemsIds);

        }

        if (customerEntityOptional.isPresent()) {
            Integer customerId = customerEntityOptional.get().getId();
            cartDto.setCustomerId(customerId);
        }

        return cartDto;
    }

    @Override
    public CartItemDto entityToDto(CartItemEntity cartItemEntity) {

        CartItemDto returnValue = modelMapper.map(cartItemEntity, CartItemDto.class);

        Optional<ProductEntity> productEntityOptional = Optional.ofNullable(cartItemEntity.getProduct());
        Optional<CartEntity> cartEntityOptional = Optional.ofNullable(cartItemEntity.getCart());

        if (productEntityOptional.isPresent()) {
            ProductEntity productEntity = productEntityOptional.get();

            returnValue.setProductId(productEntity.getId());

            Double discount = productEntity.getDiscount();
            Double productPrice = productEntity.getPrice();
            double itemPrice = productPrice - ((discount * productPrice) / 100);
            itemPrice = itemPrice * returnValue.getQuantity();

            returnValue.setTotalPrice(itemPrice);
        }

        cartEntityOptional.ifPresent(cart -> {
            returnValue.setCartId(cart.getId());
        });

        return returnValue;
    }

    @Override
    public RoleDto entityToDto(RoleEntity roleEntity) {

        RoleDto returnValue = modelMapper.map(roleEntity, RoleDto.class);

        Optional<List<UserEntity>> usersOptional = Optional.ofNullable(roleEntity.getUsers());
        List<Integer> usersIds = new ArrayList<>();

        if (usersOptional.isPresent()) {
            List<UserEntity> users = usersOptional.get();

            for (UserEntity user : users) {
                usersIds.add(user.getId());
            }
        }

        returnValue.setUsersIds(usersIds);

        return returnValue;
    }

    @Override
    public OrderDto entityToDto(OrderEntity orderEntity) {

        OrderDto returnValue = modelMapper.map(orderEntity, OrderDto.class);

        Optional<Timestamp> createdTimeOptional = Optional.ofNullable(orderEntity.getCreatedTime());

        if (createdTimeOptional.isPresent()) {
            Timestamp createdTime = createdTimeOptional.get();
            String createdTimeStr = timeConversionUtils.timestamToString(createdTime);
            returnValue.setCreatedTimeStr(createdTimeStr);
        }

        Optional<PurchaserDetailsValue> detailsValueOptional = Optional.ofNullable(orderEntity.getPurchaserDetails());

        if (detailsValueOptional.isPresent()) {
            PurchaserDetailsValue detailsValue = detailsValueOptional.get();
            returnValue.setPurchaserDetails(valueToDto(detailsValue));
        }

        Optional<List<OrderItemEntity>> itemEntitiesOptional = Optional.ofNullable(orderEntity.getOrderItems());
        List<Integer> itemIds = new ArrayList<>();
        List<OrderItemDto> items = new ArrayList<>();

        if (itemEntitiesOptional.isPresent()) {
            for (OrderItemEntity item : itemEntitiesOptional.get()) {
                itemIds.add(item.getId());
                items.add(entityToDto(item)); // reuses the OrderItemEntity converter
            }
        }
        returnValue.setOrderItemIds(itemIds);
        returnValue.setItems(items);


        Optional<OrderAddressValue> orderAddressValueOptional = Optional.ofNullable(orderEntity.getOrderAddress());
        if (orderAddressValueOptional.isPresent()) {
            returnValue.setOrderAddress(valueToDto(orderAddressValueOptional.get()));
        }

        return returnValue;
    }

    @Override
    public OrderItemDto entityToDto(OrderItemEntity orderItemEntity) {
        OrderItemDto returnValue = modelMapper.map(orderItemEntity, OrderItemDto.class);

        Optional<OrderEntity> orderEntityOptional = Optional.ofNullable(orderItemEntity.getOrder());

        if (orderEntityOptional.isPresent()) {
            OrderEntity orderEntity = orderEntityOptional.get();
            returnValue.setOrderId(orderEntity.getId());
        }

        Optional<OrderProductValue> orderProductOptional = Optional.ofNullable(orderItemEntity.getOrderProduct());

        if (orderProductOptional.isPresent()) {
            OrderProductValue orderProductValue = orderProductOptional.get();
            returnValue.setOrderProduct(valueToDto(orderProductValue));
        }

        return returnValue;
    }


    // DTO ---> ENTITY


    @Override
    public ProductEntity dtoToEntity(ProductDto productDto) {

        ProductEntity returnValue = modelMapper.map(productDto, ProductEntity.class);

        Optional<Integer> categoryIdOptional = Optional.ofNullable(productDto.getCategoryId());

        if (categoryIdOptional.isPresent()) {

            Integer categoryId = categoryIdOptional.get();

            Optional<CategoryEntity> categoryEntityOptional = categoryRepository.findById(categoryId);

            if (categoryEntityOptional.isEmpty()) {
                throw new CategoryNotFoundException("Category was not Found");
            }
            returnValue.setCategory(categoryEntityOptional.get());
        }

        return returnValue;
    }

    @Override
    public CategoryEntity dtoToEntity(CategoryDto categoryDto) {
        CategoryEntity returnValue = modelMapper.map(categoryDto, CategoryEntity.class);
        Optional<Integer> categoryIdOptional = Optional.ofNullable(categoryDto.getId());

        if (categoryIdOptional.isPresent()) {
            Integer categoryId = categoryIdOptional.get();
            List<ProductEntity> productList = productRepository.findAllByCategoryId(categoryId);
            returnValue.setProducts(productList);
        }

        return returnValue;
    }

    @Override
    public AddressEntity dtoToEntity(AddressDto addressDto) {
        AddressEntity returnValue = modelMapper.map(addressDto, AddressEntity.class);

        Optional<Integer> customerIdOptional = Optional.ofNullable(addressDto.getCustomerId());

        if (customerIdOptional.isPresent()) {
            Integer customerId = customerIdOptional.get();
            CustomerEntity customerEntity = customerRepository.findById(customerId).orElse(null);

            if (customerEntity != null) {
                returnValue.setCustomer(customerEntity);
            }

        }
        return returnValue;
    }

    @Override
    public CustomerEntity dtoToEntity(CustomerDto customerDto) {
        CustomerEntity returnValue = modelMapper.map(customerDto, CustomerEntity.class);

        Optional<Integer> addressIdOptional = Optional.ofNullable(customerDto.getAddressId());
        Optional<Integer> userIdOptional = Optional.ofNullable(customerDto.getUserId());
        Optional<Integer> cartIdOptional = Optional.ofNullable(customerDto.getCartId());

        if (addressIdOptional.isPresent()) {
            Integer addressId = addressIdOptional.get();
            AddressEntity addressEntity = addressRepository.findById(addressId).orElse(null);
            if (addressEntity != null) {
                returnValue.setAddress(addressEntity);
            }
        }

        if (userIdOptional.isPresent()) {
            Integer userId = userIdOptional.get();
            UserEntity userEntity = userRepository.findById(userId).orElse(null);
            if (userEntity != null) {
                returnValue.setUser(userEntity);
            }
        }

        if (cartIdOptional.isPresent()) {
            Integer cartId = cartIdOptional.get();
            CartEntity cartEntity = cartRepository.findById(cartId).orElse(null);
            if (cartEntity != null) {
                returnValue.setCart(cartEntity);
            }
        }

        return returnValue;
    }

    @Override
    public UserEntity dtoToEntity(UserDto userDto) {

        UserEntity returnValue = modelMapper.map(userDto, UserEntity.class);
        List<RoleEntity> roleEntities = new ArrayList<>();

        if (userDto.getId() != null) {
            roleEntities = roleRepository.findAllByUserId(userDto.getId());
        }

        returnValue.setRoles(roleEntities);

        returnValue.setEnabled((byte) userDto.getEnabled());

        return returnValue;
    }

    @Override
    public CartEntity dtoToEntity(CartDto cartDto) {
        CartEntity returnValue = modelMapper.map(cartDto, CartEntity.class);

        Optional<Integer> cartIdOptional = Optional.ofNullable(cartDto.getId());
        Optional<Integer> customerIdOptional = Optional.ofNullable(cartDto.getCustomerId());

        List<CartItemEntity> cartItems = new ArrayList<>();

        if (cartIdOptional.isPresent()) {
            Integer cartId = cartIdOptional.get();
            cartItems = cartItemRepository.findAllByCartId(cartId);
        }
        returnValue.setCartItems(cartItems);

        if (customerIdOptional.isPresent()) {
            Integer customerId = customerIdOptional.get();
            customerRepository.findById(customerId).ifPresent(customerEntity -> {
                returnValue.setCustomer(customerEntity);
            });
        }

        return returnValue;
    }

    @Override
    public CartItemEntity dtoToEntity(CartItemDto cartItemDto) {

        CartItemEntity returnValue = modelMapper.map(cartItemDto, CartItemEntity.class);

        Optional<Integer> productIdOptional = Optional.ofNullable(cartItemDto.getProductId());

        if (productIdOptional.isPresent()) {
            Integer productId = productIdOptional.get();
            Optional<ProductEntity> productEntity = productRepository.findById(productId);

            productEntity.ifPresent(product -> {

                Double discount = product.getDiscount();
                Double productPrice = product.getPrice();
                double itemPrice = productPrice - ((discount * productPrice) / 100);
                Double totalPrice = itemPrice * returnValue.getQuantity();

                returnValue.setTotalPrice(totalPrice);
                returnValue.setProduct(product);
            });
        }

        if (cartItemDto.getCartId() != null) {
            Optional<CartEntity> cartEntityOptional = cartRepository.findById(cartItemDto.getCartId());

            cartEntityOptional.ifPresent(returnValue::setCart);
        }

        return returnValue;
    }

    @Override
    public RoleEntity dtoToEntity(RoleDto roleDto) {
        RoleEntity returnValue = modelMapper.map(roleDto, RoleEntity.class);

        List<UserEntity> users = new ArrayList<>();

        if (roleDto.getId() != null) {
            users = userRepository.findAllByRoleId(roleDto.getId()); // -> this fix n + 1 problem
        }

        returnValue.setUsers(users);

        return returnValue;
    }

    @Override
    public OrderEntity dtoToEntity(OrderDto orderDto) {

        OrderEntity returnValue = modelMapper.map(orderDto, OrderEntity.class);

        Optional<String> createdTimeStrOptional = Optional.ofNullable(orderDto.getCreatedTimeStr());

        if (createdTimeStrOptional.isPresent()) {
            String createdTime = createdTimeStrOptional.get();
            returnValue.setCreatedTime(timeConversionUtils.stringToTimestamp(createdTime));
        }

        Optional<PurchaserDetailsDto> detailsDtoOptional = Optional.ofNullable(orderDto.getPurchaserDetails());
        if (detailsDtoOptional.isPresent()) {
            returnValue.setPurchaserDetails(dtoToValue(detailsDtoOptional.get()));
        }

        Optional<Integer> orderIdOptional = Optional.ofNullable(orderDto.getId());
        List<OrderItemEntity> orderItems = new ArrayList<>();

        if (orderIdOptional.isPresent()) {
            orderItems = orderItemRepository.findAllByOrderId(orderIdOptional.get());
        }
        returnValue.setOrderItems(orderItems);


        Optional<OrderAddressDto> addressDtoOptional = Optional.ofNullable(orderDto.getOrderAddress());
        if (addressDtoOptional.isPresent()) {
            returnValue.setOrderAddress(dtoToValue(addressDtoOptional.get()));
        }

        return returnValue;
    }

    @Override
    public OrderItemEntity dtoToEntity(OrderItemDto orderItemDto) {
        OrderItemEntity returnValue = modelMapper.map(orderItemDto, OrderItemEntity.class);

        Optional<Integer> orderIdOptional = Optional.ofNullable(orderItemDto.getOrderId());

        if (orderIdOptional.isPresent()) {
            Integer orderId = orderIdOptional.get();

            returnValue.setOrder(orderRepository.findById(orderId).orElseThrow(() -> new InstanceNotFoundException("Order with id: " + orderId + " was not found")));
        }

        Optional<OrderProductDto> orderProductDtoOptional = Optional.ofNullable(orderItemDto.getOrderProduct());

        if(orderProductDtoOptional.isPresent()) {
            OrderProductDto orderProductDto = orderProductDtoOptional.get();
            returnValue.setOrderProduct(dtoToValue(orderProductDto));
        }

        return returnValue;
    }

    @Override
    public PurchaserDetailsValue dtoToValue(PurchaserDetailsDto detailsDto) {
        return modelMapper.map(detailsDto, PurchaserDetailsValue.class);
    }

    @Override
    public OrderAddressValue dtoToValue(OrderAddressDto orderAddressDto) {
        return modelMapper.map(orderAddressDto, OrderAddressValue.class);
    }

    @Override
    public OrderProductValue dtoToValue(OrderProductDto orderProductDto) {
        return modelMapper.map(orderProductDto, OrderProductValue.class);
    }

    @Override
    public PurchaserDetailsDto valueToDto(PurchaserDetailsValue detailsValue) {
        return modelMapper.map(detailsValue, PurchaserDetailsDto.class);
    }

    @Override
    public OrderAddressDto valueToDto(OrderAddressValue orderAddressValue) {
        return modelMapper.map(orderAddressValue, OrderAddressDto.class);
    }

    @Override
    public OrderProductDto valueToDto(OrderProductValue orderProductValue) {
        return modelMapper.map(orderProductValue, OrderProductDto.class);
    }

    @Override
    public OrderAddressDto addresDtoToOrderAddressDto(AddressDto addressDto) {
        return modelMapper.map(addressDto, OrderAddressDto.class);
    }

}
