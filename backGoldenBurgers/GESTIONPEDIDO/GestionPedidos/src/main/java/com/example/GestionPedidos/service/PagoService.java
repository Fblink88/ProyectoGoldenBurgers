package com.example.GestionPedidos.service;

import com.example.GestionPedidos.dto.CrearPreferenciaRequest;
import com.example.GestionPedidos.model.Pago;
import com.example.GestionPedidos.repository.PagoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.resources.preference.Preference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PagoService {

    Logger logger = LoggerFactory.getLogger(PagoService.class);

    @Autowired
    private PagoRepository pagoRepository;

    @Value("${mercadopago.access.token}")
    private String mercadoPagoAccessToken;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Crear una preferencia de pago en Mercado Pago
     */
    @Transactional
    public Pago crearPreferenciaPago(CrearPreferenciaRequest request) {
        try {
            System.out.println("=== Iniciando creación de preferencia ===");
            System.out.println("Token MP configurado: " + mercadoPagoAccessToken.substring(0, 20) + "...");
            System.out.println("Pedido ID: " + request.getIdPedido());
            System.out.println("Monto: " + request.getMontoPago());
            System.out.println("Descripción: " + request.getDescripcion());
            
            // Configurar el token de Mercado Pago
            MercadoPagoConfig.setAccessToken(mercadoPagoAccessToken);

            // Crear el item de la preferencia
            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .id(String.valueOf(request.getIdPedido()))
                    .title(request.getDescripcion() != null ? request.getDescripcion() : "Pedido #" + request.getIdPedido())
                    .description(request.getDescripcion())
                    .quantity(1)
                    .currencyId("CLP")
                    .unitPrice(request.getMontoPago())
                    .build();

            System.out.println("Item de preferencia creado correctamente");
            
            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(itemRequest);

            // Configurar URLs de retorno
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success("http://localhost:4200/pago/exito")
                    .failure("http://localhost:4200/pago/fallo")
                    .pending("http://localhost:4200/pago/pendiente")
                    .build();

            System.out.println("URLs de retorno configuradas");
            
            // Crear la preferencia
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .backUrls(backUrls)
                    // No usamos autoReturn porque no acepta localhost
                    .externalReference(String.valueOf(request.getIdPedido()))
                    .build();

            System.out.println("Enviando request a API de Mercado Pago...");
            
            // Crear el cliente y la preferencia
            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            System.out.println("✓ Preferencia creada exitosamente!");
            System.out.println("ID Preferencia: " + preference.getId());
            System.out.println("Init Point: " + preference.getInitPoint());
            
            // Convertir la respuesta a JSON para guardarla
            String respuestaJson = objectMapper.writeValueAsString(preference);

            // Crear el pago en la base de datos
            Pago pago = new Pago();
            pago.setIdPedido(request.getIdPedido());
            pago.setMontoPago(request.getMontoPago());
            pago.setEstadoPago(1L); // 1 = Pendiente (según tabla ESTADO_PAGO)
            pago.setMetodoPago("mercado_pago");
            pago.setIdPreferenciaMpos(preference.getId());
            pago.setRespuestaMercadoPago(respuestaJson);

            // Guardar en la base de datos
            Pago pagoGuardado = pagoRepository.save(pago);

            System.out.println("Pago guardado en BD con ID: " + pagoGuardado.getIdPago());
            System.out.println("=== Proceso completado exitosamente ===");
             
            // Agregar la URL de pago para la respuesta al frontend
            pagoGuardado.setRespuestaMercadoPago(preference.getInitPoint());

            return pagoGuardado;

        } catch (MPApiException e) {

            logger.error("Error de API de Mercado Pago: ", e);

            System.err.println("=== ERROR DE API DE MERCADO PAGO ===");
            System.err.println("Status Code: " + e.getStatusCode());
            System.err.println("Mensaje: " + e.getMessage());
            
            if (e.getApiResponse() != null) {
                System.err.println("Contenido del error: " + e.getApiResponse().getContent());
            }
            
            System.err.println("Stack trace:");
            e.printStackTrace();
            System.err.println("=======================================");
            
            String errorDetail = e.getApiResponse() != null ? 
                e.getApiResponse().getContent() : e.getMessage();
            throw new RuntimeException("Error de Mercado Pago: " + errorDetail, e);
            
        } catch (Exception e) {
            System.err.println("=== ERROR al crear preferencia de pago ===");
            System.err.println("Tipo de excepción: " + e.getClass().getName());
            System.err.println("Mensaje de error: " + e.getMessage());
            System.err.println("Stack trace completo:");
            e.printStackTrace();
            System.err.println("===========================================");
            
            throw new RuntimeException("Error al crear preferencia de pago: " + e.getMessage(), e);
        }
    }

    /**
     * Obtener todos los pagos
     */
    public List<Pago> obtenerTodosLosPagos() {
        return pagoRepository.findAll();
    }

    /**
     * Obtener pago por ID
     */
    public Optional<Pago> obtenerPagoPorId(Long id) {
        return pagoRepository.findById(id);
    }

    /**
     * Obtener pagos por ID de pedido
     */
    public List<Pago> obtenerPagosPorPedido(Long idPedido) {
        return pagoRepository.findByIdPedido(idPedido);
    }

    /**
     * Obtener pago por ID de preferencia de Mercado Pago
     */
    public Optional<Pago> obtenerPagoPorPreferencia(String idPreferencia) {
        return pagoRepository.findByIdPreferenciaMpos(idPreferencia);
    }

    /**
     * Actualizar estado del pago
     * CAMBIÉ: nuevoEstado ahora es Long en lugar de String
     */
    @Transactional
    public Pago actualizarEstadoPago(Long idPago, Long nuevoEstado, String idPagoMpos, String respuestaMp) {
        Pago pago = pagoRepository.findById(idPago)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + idPago));
        
        pago.setEstadoPago(nuevoEstado);
        
        if (idPagoMpos != null && !idPagoMpos.isEmpty()) {
            pago.setIdPagoMpos(idPagoMpos);
        }
        
        if (respuestaMp != null && !respuestaMp.isEmpty()) {
            pago.setRespuestaMercadoPago(respuestaMp);
        }
        
        // Si el pago fue aprobado (2), registrar la fecha
        // CAMBIÉ: Ahora compara con 2L en lugar de String
        if (nuevoEstado.equals(2L) && pago.getFechaPago() == null) {
            pago.setFechaPago(new Timestamp(System.currentTimeMillis()));
        }
        
        return pagoRepository.save(pago);
    }

    /**
     * Eliminar/Cancelar pago
     * CAMBIÉ: Ahora usa 3L (Rechazado) en lugar de String
     */
    @Transactional
    public void cancelarPago(Long idPago) {
        Pago pago = pagoRepository.findById(idPago)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + idPago));
        
        // Cambiar estado a rechazado (3) en lugar de eliminar
        pago.setEstadoPago(3L); // CAMBIÉ: 3 = Rechazado
        pagoRepository.save(pago);
    }

    /**
     * Webhook de Mercado Pago (para recibir notificaciones)
     */
    @Transactional
    public void procesarWebhook(String tipo, Long id, String idPago) {
        System.out.println("Webhook recibido - Tipo: " + tipo + ", ID: " + id + ", ID Pago: " + idPago);
        
        if ("payment".equals(tipo) && idPago != null) {
            Optional<Pago> pagoOpt = pagoRepository.findByIdPagoMpos(idPago);
            if (pagoOpt.isPresent()) {
                System.out.println("Procesando pago: " + idPago);
            }
        }
    }
}