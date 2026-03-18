package com.dgp.springollamaatlas.model;

public class ProductoSearchForm {

    private String consultaNatural;
    private String texto;
    private String category;
    private String manufacturer;
    private Double precioMin;
    private Double precioMax;
    private Boolean soloDestacados;

    public String getConsultaNatural() {
        return consultaNatural;
    }

    public void setConsultaNatural(String consultaNatural) {
        this.consultaNatural = consultaNatural;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public Double getPrecioMin() {
        return precioMin;
    }

    public void setPrecioMin(Double precioMin) {
        this.precioMin = precioMin;
    }

    public Double getPrecioMax() {
        return precioMax;
    }

    public void setPrecioMax(Double precioMax) {
        this.precioMax = precioMax;
    }

    public Boolean getSoloDestacados() {
        return soloDestacados;
    }

    public void setSoloDestacados(Boolean soloDestacados) {
        this.soloDestacados = soloDestacados;
    }
}
//necesito que sepueda obtener un listado con el nombre, precio y categoria de todos los items , si losm clickeas vas a una pagina de detalles
//poder ver detalles especificos de un item a traves de la url de las siguientes formas
//identificador interno del producto
//codigo EAN