package edu.eci.dosw.sportlife.core.util;

public class MessageUtil {

    private MessageUtil() {}

    // Auth
    public static final String REGISTER_SUCCESS = "Usuario registrado exitosamente";
    public static final String LOGIN_SUCCESS = "Login exitoso";
    public static final String INVALID_CREDENTIALS = "Correo o contraseña incorrectos";
    public static final String EMAIL_ALREADY_EXISTS = "El correo ya está registrado";

    // Products
    public static final String PRODUCT_NOT_FOUND = "Producto no encontrado";
    public static final String PRODUCT_CREATED = "Producto creado exitosamente";
    public static final String PRODUCT_UPDATED = "Producto actualizado exitosamente";
    public static final String PRODUCT_INACTIVE = "El producto no está disponible";

    // Cart
    public static final String CART_ITEM_ADDED = "Producto agregado al carrito";
    public static final String CART_ITEM_REMOVED = "Producto eliminado del carrito";
    public static final String CART_EMPTY = "El carrito está vacío";
    public static final String STOCK_NOT_AVAILABLE = "Stock insuficiente";

    // Orders
    public static final String ORDER_NOT_FOUND = "Orden no encontrada";
    public static final String ORDER_PAID = "Pago aprobado exitosamente";
    public static final String ORDER_REJECTED = "Pago rechazado, puede reintentar";
    public static final String ORDER_RETRY_INVALID = "Solo se puede reintentar órdenes en estado REJECTED";
}