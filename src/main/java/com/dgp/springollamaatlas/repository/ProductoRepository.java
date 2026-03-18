package com.dgp.springollamaatlas.repository;

import com.dgp.springollamaatlas.model.Producto;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends MongoRepository<Producto, String> {

    List<Producto> findByCategoryIgnoreCase(String category);

    List<Producto> findByManufacturerIgnoreCase(String manufacturer);

    List<Producto> findByDestacadoTrue();

    List<Producto> findByPriceLessThanEqual(Double priceMax);

    List<Producto> findByTitleContainingIgnoreCase(String text);

    List<Producto> findByCategoryIgnoreCaseAndPriceLessThanEqual(String category, Double priceMax);

    Optional<Producto> findByEAN(String EAN);
}