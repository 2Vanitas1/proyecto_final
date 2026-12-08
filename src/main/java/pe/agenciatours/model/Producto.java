package pe.agenciatours.model;

public class Producto {
    private int id;
    private String codigo;
    private String nombre;
    private double precio;
    private int stock;
    private int idCategoria;

    public Producto(int id, String codigo, String nombre, double precio, int stock, int idCategoria) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.idCategoria = idCategoria;
    }

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public int getIdCategoria() { return idCategoria; }
}
