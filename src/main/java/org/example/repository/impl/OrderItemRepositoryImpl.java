package org.example.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import org.example.entity.CartItemEntity;
import org.example.entity.OrderItemEntity;
import org.example.repository.OrderItemRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class OrderItemRepositoryImpl implements OrderItemRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<OrderItemEntity> findAllByOrderId(Integer orderId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderItemEntity> criteriaQuery = criteriaBuilder.createQuery(OrderItemEntity.class);
        Root<OrderItemEntity> root = criteriaQuery.from(OrderItemEntity.class);

        root.fetch("order", JoinType.INNER);

        Predicate predicate = criteriaBuilder.equal(root.get("order").get("id"), orderId);

        criteriaQuery.where(predicate).distinct(true);

        return entityManager.createQuery(criteriaQuery).getResultList();
    }
























    @Override
    public List<OrderItemEntity> findAll() {
        return List.of();
    }

    @Override
    public Optional<OrderItemEntity> findById(Integer orderItemId) {
        return Optional.empty();
    }



    @Override
    public OrderItemEntity save(OrderItemEntity orderItemEntity) {
        return null;
    }

    @Override
    public void deleteById(Integer orderItemId) {

    }
}
