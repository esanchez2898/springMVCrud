package org.example.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import org.example.entity.CartEntity;
import org.example.entity.OrderEntity;
import org.example.entity.OrderItemEntity;
import org.example.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class OrderRepositoryImpl implements OrderRepository {

    @Autowired
    private EntityManager entityManager;

    @Override
    public List<OrderEntity> findAllByCustomerId(Integer customerId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderEntity> criteriaQuery = criteriaBuilder.createQuery(OrderEntity.class);
        Root<OrderEntity> root = criteriaQuery.from(OrderEntity.class);

        root.fetch("orderItems", JoinType.LEFT);

        criteriaQuery.select(root)
                .where(criteriaBuilder.equal(root.get("customerId"), customerId))
                .orderBy(criteriaBuilder.desc(root.get("createdTime"))) // newest first
                .distinct(true);

        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public List<OrderEntity> findAll() {

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderEntity> criteriaQuery = criteriaBuilder.createQuery(OrderEntity.class);
        Root<OrderEntity> root = criteriaQuery.from(OrderEntity.class);

        root.fetch("orderItems", JoinType.LEFT);

        criteriaQuery.select(root).distinct(true);

        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public Optional<OrderEntity> findById(Integer orderId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderEntity> criteriaQuery = criteriaBuilder.createQuery(OrderEntity.class);
        Root<OrderEntity> root = criteriaQuery.from(OrderEntity.class);

        root.fetch("orderItems", JoinType.LEFT);

        Predicate predicate = criteriaBuilder.equal(root.get("id"), orderId);

        criteriaQuery.where(predicate).distinct(true);

        List<OrderEntity> resultList = entityManager.createQuery(criteriaQuery).getResultList();

        if (resultList.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(resultList.getFirst());
        }
    }

    @Override
    public OrderEntity save(OrderEntity orderEntity) {
        if (orderEntity.getId() == null) {
            entityManager.persist(orderEntity);
        } else {
            entityManager.merge(orderEntity);
        }
        entityManager.flush();

        return orderEntity;
    }

    @Override
    public void deleteById(Integer orderId) {
        Optional<OrderEntity> orderEntityOptional = findById(orderId);

        if (orderEntityOptional.isPresent()) {
            OrderEntity orderEntity = orderEntityOptional.get();
            entityManager.remove(orderEntity);
        }

    }
}
