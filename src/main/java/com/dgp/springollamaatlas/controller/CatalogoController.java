package com.dgp.springollamaatlas.controller;

import com.dgp.springollamaatlas.model.Producto;
import com.dgp.springollamaatlas.model.ProductoSearchForm;
import com.dgp.springollamaatlas.service.CatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    private void aplicarFiltroPrecioDesdePrompt(ProductoSearchForm form, String q) {
        Double valor = extraerPrimerNumero(q);
        if (valor == null) {
            return;
        }

        if (esPrecioMin(q)) {
            form.setPrecioMin(valor);
        } else if (esPrecioMax(q)) {
            form.setPrecioMax(valor);
        }
        // si no se entiende si es minimo o maximo, no aplicar ninguno
    }
    private boolean esPrecioMin(String q) {
        return q.contains("mayor que")
                || q.contains("mas de")
                || q.contains("por encima de")
                || q.contains("superior a")
                || q.contains("a partir de")
                || q.contains("desde ")
                || q.contains("como minimo")
                || q.contains("minimo de")
                || q.contains("al menos");
    }
    private boolean esPrecioMax(String q) {
        return q.contains("menor que")
                || q.contains("menos de")
                || q.contains("por debajo de")
                || q.contains("inferior a")
                || q.contains("hasta ")
                || q.contains("como maximo")
                || q.contains("maximo de")
                || q.contains("no mas de");
    }

    private Double extraerPrimerNumero(String q) {
        String limpio = q.replace("euros", " ")
                .replace("euro", " ")
                .replace("€", " ");

        String[] tokens = limpio.split("[^0-9]+");
        for (String t : tokens) {
            if (!t.isBlank()) {
                try {
                    double valor = Double.parseDouble(t);
                    if (valor > 0 && valor < 100000) {
                        return valor;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return null;
    }
    private void resetFiltrosManuales(ProductoSearchForm form) {
        form.setTexto(null);
        form.setCategory(null);
        form.setManufacturer(null);
        form.setPrecioMin(null);
        form.setPrecioMax(null);
        form.setSoloDestacados(null);
    }
    @GetMapping("/")
    public String inicio(Model model) {
        ProductoSearchForm form = new ProductoSearchForm();
        List<Producto> productos = catalogoService.listarTodos();
        cargarModelo(model, form, productos, null);
        return "index";
    }

    @PostMapping("/buscar")
    public String buscar(@ModelAttribute("searchForm") ProductoSearchForm form,
                         @RequestParam(name = "modo", defaultValue = "manual") String modo,
                         Model model) {

        String consultaAplicada;

        if ("prompt".equalsIgnoreCase(modo)) {
            resetFiltrosManuales(form);
            aplicarAyudasDesdeConsultaNatural(form);
            consultaAplicada = construirConsultaAplicada(form);
        } else {
            form.setConsultaNatural(null);
            consultaAplicada = construirConsultaManual(form);
        }

        List<Producto> productos = catalogoService.buscar(form);
        cargarModelo(model, form, productos, consultaAplicada);
        return "index";
    }

    @GetMapping("/producto/{id}")
    public String verProducto(@PathVariable String id, Model model) {
        var productoOpt = catalogoService.findById(id);
        if (productoOpt.isEmpty()) {
            model.addAttribute("error", "Producto no encontrado");
            return "error";
        }
        model.addAttribute("producto", productoOpt.get());
        return "producto";
    }

    @GetMapping("/producto/ean/{ean}")
    public String verProductoPorEAN(@PathVariable String ean, Model model) {
        var productoOpt = catalogoService.findByEAN(ean);
        if (productoOpt.isEmpty()) {
            model.addAttribute("error", "Producto no encontrado");
            return "error";
        }
        model.addAttribute("producto", productoOpt.get());
        return "producto";
    }

    private void cargarModelo(Model model,
                              ProductoSearchForm form,
                              List<Producto> productos,
                              String consultaAplicada) {
        model.addAttribute("searchForm", form);
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", catalogoService.obtenerCategorias());
        model.addAttribute("marcas", catalogoService.obtenerMarcas());
        model.addAttribute("consultaAplicada", consultaAplicada);
    }

    private void aplicarAyudasDesdeConsultaNatural(ProductoSearchForm form) {
        if (!StringUtils.hasText(form.getConsultaNatural())) {
            return;
        }

        String q = normalizar(form.getConsultaNatural());

        if (!StringUtils.hasText(form.getCategory())) {
            if (q.contains("portatil") || q.contains("portatiles")) {
                form.setCategory("portatiles");
            } else if (q.contains("monitor") || q.contains("monitores")) {
                form.setCategory("monitores");
            } else if (q.contains("grafica") || q.contains("graficas")) {
                form.setCategory("tarjetas_graficas");
            } else if (q.contains("ssd") || q.contains("almacenamiento")) {
                form.setCategory("almacenamiento");
            } else if (q.contains("teclado") || q.contains("raton") || q.contains("perifericos")) {
                form.setCategory("perifericos");
            } else if (q.contains("router") || q.contains("wifi") || q.contains("red")) {
                form.setCategory("redes");
            }
        }

        if (!StringUtils.hasText(form.getManufacturer())) {
            if (q.contains("lenovo")) form.setManufacturer("Lenovo");
            else if (q.contains("hp")) form.setManufacturer("HP");
            else if (q.contains("acer")) form.setManufacturer("Acer");
            else if (q.contains("lg")) form.setManufacturer("LG");
            else if (q.contains("samsung")) form.setManufacturer("Samsung");
            else if (q.contains("msi")) form.setManufacturer("MSI");
            else if (q.contains("gigabyte")) form.setManufacturer("Gigabyte");
            else if (q.contains("kingston")) form.setManufacturer("Kingston");
            else if (q.contains("logitech")) form.setManufacturer("Logitech");
            else if (q.contains("tp-link")) form.setManufacturer("TP-Link");
        }
        if (form.getPrecioMin() == null && form.getPrecioMax() == null) {
            aplicarFiltroPrecioDesdePrompt(form, q);
        }
      
        if (form.getSoloDestacados() == null || !form.getSoloDestacados()) {
            if (q.contains("destacado") || q.contains("destacados") || q.contains("recomendado")) {
                form.setSoloDestacados(true);
            }
        }
        boolean hayFiltrosEstructurados =
                StringUtils.hasText(form.getCategory()) ||
                        StringUtils.hasText(form.getManufacturer()) ||
                        form.getPrecioMin() != null ||
                        form.getPrecioMax() != null ||
                        Boolean.TRUE.equals(form.getSoloDestacados());

        if (!StringUtils.hasText(form.getTexto()) && !hayFiltrosEstructurados) {
            form.setTexto(form.getConsultaNatural());
        }
    }

    private String construirConsultaAplicada(ProductoSearchForm form) {
        List<String> partes = new ArrayList<>();

        if (StringUtils.hasText(form.getConsultaNatural())) {
            partes.add("prompt=\"" + form.getConsultaNatural().trim() + "\"");
        }
        if (StringUtils.hasText(form.getTexto())) {
            partes.add("texto=\"" + form.getTexto().trim() + "\"");
        }
        if (StringUtils.hasText(form.getCategory())) {
            partes.add("categoria=\"" + form.getCategory().trim() + "\"");
        }
        if (StringUtils.hasText(form.getManufacturer())) {
            partes.add("marca=\"" + form.getManufacturer().trim() + "\"");
        }
        if (form.getPrecioMin() != null) {
            partes.add("precioMin=" + form.getPrecioMin());
        }
        if (form.getPrecioMax() != null) {
            partes.add("precioMax=" + form.getPrecioMax());
        }
        if (Boolean.TRUE.equals(form.getSoloDestacados())) {
            partes.add("soloDestacados=true");
        }

        return partes.isEmpty() ? null : String.join(" ; ", partes);
    }


    private String construirConsultaManual(ProductoSearchForm form) {
        List<String> partes = new ArrayList<>();

        if (StringUtils.hasText(form.getTexto())) {
            partes.add("texto=\"" + form.getTexto().trim() + "\"");
        }
        if (StringUtils.hasText(form.getCategory())) {
            partes.add("categoria=\"" + form.getCategory().trim() + "\"");
        }
        if (StringUtils.hasText(form.getManufacturer())) {
            partes.add("marca=\"" + form.getManufacturer().trim() + "\"");
        }
        if (form.getPrecioMin() != null) {
            partes.add("precioMin=" + form.getPrecioMin());
        }
        if (form.getPrecioMax() != null) {
            partes.add("precioMax=" + form.getPrecioMax());
        }
        if (Boolean.TRUE.equals(form.getSoloDestacados())) {
            partes.add("soloDestacados=true");
        }

        return partes.isEmpty() ? "Busqueda manual sin filtros" : String.join(" ; ", partes);
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String n = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}+", "").toLowerCase();
    }
}
