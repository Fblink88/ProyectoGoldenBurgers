package com.example.Microservicio_Gestion_Venta.service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Microservicio_Gestion_Venta.model.Boleta;
import com.example.Microservicio_Gestion_Venta.model.Venta;
import com.example.Microservicio_Gestion_Venta.repository.BoletaRepository;
import com.example.Microservicio_Gestion_Venta.repository.VentaRepository;

@Service
@Transactional
public class VentaService {

    @Autowired //para inyectar el repositorio
    private VentaRepository ventaRepository;

    @Autowired
    private BoletaRepository boletaRepository;

    @Autowired
    private PedidoClienteService pedidoClienteService;

    //CRUD

    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    public Venta guardarVenta(Venta venta) {
        return ventaRepository.save(venta);
    }   

    public void eliminarVenta(Long id) {
        ventaRepository.deleteById(id);
    }

    public Venta obtenerVentaPorId(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

     /**
     * Crea una Venta y Boleta 
     * Ambas entidades se relacionan por id_pedido
     */
    
    public Venta crearVentaDesdePedidoconBoleta(Long idPedido , String token) {
        try {
            System.out.println(" Iniciando creación de venta desde pedido: " + idPedido);
            
            // 1. Consultar el pedido desde GestionPedido (API REST)
            Map<String, Object> pedidoData = pedidoClienteService.obtenerPedidoCompleto(idPedido, token);


            // 2. Extraer datos del pedido
            Double montoTotal = getDoubleValue(pedidoData.get("montoTotal"));
            
            if (montoTotal == null || montoTotal <= 0) {
                throw new RuntimeException("El monto del pedido es inválido");
            }

            // 3. Crear registro de Venta 
            Venta venta = new Venta();
            venta.setId_pedido(idPedido);
            venta.setTotal_venta(montoTotal);
            venta.setFecha_venta(Timestamp.valueOf(LocalDateTime.now()));
            
            
            Venta ventaGuardada = ventaRepository.save(venta);
           

            // 4.  Crear registro de Boleta 
           Boleta boleta = new Boleta();

            // Asociar la venta recién creada
            boleta.setVenta(ventaGuardada);

            // Calcular IVA (monto monetario, no porcentaje)
            Double iva = montoTotal * 0.19;
            
            boleta.setIva(iva);

            // Generar folio y otros campos
            boleta.setNumero_sii(generarNumeroSII(ventaGuardada.getId_venta()));
            boleta.setUrl_documento(null); // o podrías asignar la URL real del PDF
            boleta.setTotalConIva(montoTotal+iva);

            // Guardar boleta
            boletaRepository.save(boleta);
            System.out.println("Boleta creada: " + boleta.getNumero_sii());

            System.out.println("Venta y Boleta creadas exitosamente para pedido: " + idPedido);
            return ventaGuardada;

        } catch (Exception e) {
            System.err.println("Error al crear venta desde pedido: " + e.getMessage());
            throw new RuntimeException("Error al crear venta desde pedido: " + e.getMessage(), e);
        }
    }

    /**
     * Genera un número de boleta según formato SII
     */
    private String generarNumeroSII(Long idVenta) {
        int anio = LocalDateTime.now().getYear();
        return String.format("BOL-%d-%08d", anio, idVenta);
    }

    private Double getDoubleValue(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        if (value instanceof Double) return (Double) value;
        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    

    

    
   
}
