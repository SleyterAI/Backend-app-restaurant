package com.api.PolleriaExample.service;

import com.api.PolleriaExample.dto.PedidoRequest;
import com.api.PolleriaExample.model.DetallePedido;
import com.api.PolleriaExample.model.Pedido;
import com.api.PolleriaExample.model.Producto;
import com.api.PolleriaExample.model.Usuario;
import com.api.PolleriaExample.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ProductoService productoService;

    @Transactional
    public Pedido crearPedido(PedidoRequest request) {
        // Obtener usuario
        Usuario usuario = usuarioService.obtenerUsuarioPorId(request.getUsuarioId());

        // Crear pedido
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setMetodoPago(request.getMetodoPago());
        pedido.setDireccionEntrega(request.getDireccionEntrega());
        pedido.setEstado("PENDIENTE");

        BigDecimal total = BigDecimal.ZERO;

        // Agregar detalles del pedido
        for (PedidoRequest.ItemPedido item : request.getItems()) {
            Producto producto = productoService.obtenerProductoPorId(item.getProductoId());

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));
            detalle.setSubtotal(subtotal);

            pedido.addDetalle(detalle);
            total = total.add(subtotal);
        }

        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }

    public List<Pedido> obtenerPedidosDelUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByCreatedAtDesc(usuarioId);
    }

    public Pedido obtenerPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
    }

    @Transactional
    public Pedido actualizarEstadoPedido(Long id, String estado) {
        Pedido pedido = obtenerPedidoPorId(id);
        pedido.setEstado(estado);
        return pedidoRepository.save(pedido);
    }
}
