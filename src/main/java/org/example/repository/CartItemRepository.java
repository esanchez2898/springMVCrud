package org.example.repository;

import org.example.entity.CartEntity;
import org.example.entity.CartItemEntity;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository {
    List<CartItemEntity> findAllByCartId(Integer cartId);
    List<CartItemEntity> findAllByProductId(Integer productId);
    Optional<CartItemEntity> findById(Integer itemId);
    List<Integer> findCartIdsByProductId(Integer productId);

    CartItemEntity save(CartItemEntity itemEntity);

    void deleteById(Integer itemId);
    void deleteAllByCartId(Integer cartId);
    void deleteAllByProductId(Integer productId);
}
