package com.dgp.springollamaatlas.service;

import com.dgp.springollamaatlas.model.Producto;
import com.dgp.springollamaatlas.model.ProductoSearchForm;
import com.dgp.springollamaatlas.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CatalogoService {

    private final ProductoRepository productoRepository;

    public CatalogoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> buscar(ProductoSearchForm form) {
        List<Producto> productos = productoRepository.findAll(Sort.by(Sort.Direction.ASC, "title"));
        return productos.stream()
                .filter(p -> filtraTexto(p, form.getTexto()))
                .filter(p -> filtraCategoria(p, form.getCategory()))
                .filter(p -> filtraMarca(p, form.getManufacturer()))
                .filter(p -> filtraPrecioMin(p, form.getPrecioMin()))
                .filter(p -> filtraPrecioMax(p, form.getPrecioMax()))
                .filter(p -> filtraDestacado(p, form.getSoloDestacados()))
                .sorted(Comparator.comparing(Producto::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll(Sort.by(Sort.Direction.ASC, "title"));
    }

    public List<String> obtenerCategorias() {
        return productoRepository.findAll().stream()
                .map(Producto::getCategory)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    public List<String> obtenerMarcas() {
        return productoRepository.findAll().stream()
                .map(Producto::getManufacturer)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    public Optional<Producto> findById(String id) {
        return productoRepository.findById(id);
    }

    public Optional<Producto> findByEAN(String ean) {
        return productoRepository.findByEAN(ean);
    }

    private boolean filtraTexto(Producto producto, String texto) {
        if (!StringUtils.hasText(texto)) {
            return true;
        }

        String searchable = normalizar(
                safe(producto.getTitle()) + " " +
                        safe(producto.getDescription()) + " " +
                        safe(producto.getManufacturer()) + " " +
                        safe(producto.getCategory()) + " " +
                        String.join(" ", producto.getEtiquetas() == null ? List.of() : producto.getEtiquetas())
        );

        String[] tokens = normalizar(texto).split("\\s+");

        for (String token : tokens) {
            if (!token.isBlank() && !searchable.contains(token)) {
                return false;
            }
        }
        return true;
    }

    private boolean filtraCategoria(Producto producto, String categoria) {
        if (!StringUtils.hasText(categoria)) {
            return true;
        }
        return normalizar(categoria).equals(normalizar(producto.getCategory()));
    }

    private boolean filtraMarca(Producto producto, String marca) {
        if (!StringUtils.hasText(marca)) {
            return true;
        }
        return normalizar(marca).equals(normalizar(producto.getManufacturer()));
    }


    private boolean filtraPrecioMin(Producto producto, Double precioMin) {
        if (precioMin == null) {
            return true;
        }
        return producto.getPrice() != null && producto.getPrice() >= precioMin;
    }

    private boolean filtraPrecioMax(Producto producto, Double precioMax) {
        if (precioMax == null) {
            return true;
        }
        return producto.getPrice() != null && producto.getPrice() <= precioMax;
    }
    private boolean filtraDestacado(Producto producto, Boolean soloDestacados) {
        if (soloDestacados == null || !soloDestacados) {
            return true;
        }
        return Boolean.TRUE.equals(producto.getDestacado());
    }

    private String safe(String valor) {
        return valor == null ? "" : valor;
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String n = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}+", "").toLowerCase();
    }
}