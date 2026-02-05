package com.API.app.service;

import com.API.app.model.Cuentas;
import com.API.app.model.Transacciones;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class CasinoService {

    private final CuentasService cuentasService;
    private final TransaccionesService transaccionesService;
    
    private static final Double COSTE_GIRO = 25.0;
    // Tabla de premios balanceados: mayoría pequeños (2-10€), 2 premios altos (50€, 100€) para incentivar
    private final Double[] TABLA_PREMIOS = {2.0, 8.0, 4.0, 50.0, 6.0, 5.0, 10.0, 100.0, 3.0, 7.0};

    public CasinoService(CuentasService cuentasService, TransaccionesService transaccionesService) {
        this.cuentasService = cuentasService;
        this.transaccionesService = transaccionesService;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> jugarRuleta(Long cuentaId) throws Exception {
        if (cuentaId == null) {
            throw new Exception("ID de cuenta no puede ser nulo");
        }
        Cuentas cuenta = cuentasService.findById(cuentaId)
                .orElseThrow(() -> new Exception("Cuenta no encontrada"));

        if (cuenta.getBalance() < COSTE_GIRO) {
            throw new Exception("Saldo insuficiente (25€ requeridos)");
        }

        ZoneId zonaMadrid = ZoneId.of("Europe/Madrid");

        // 1. Registrar el GASTO (Usamos "retiro" como tipoMovimiento)
        cuenta.setBalance(cuenta.getBalance() - COSTE_GIRO);
        Transacciones tGasto = new Transacciones();
        tGasto.setCuenta(cuenta);
        tGasto.setTipoMovimiento("retiro");
        tGasto.setCantidad(COSTE_GIRO);
        tGasto.setFechaOperacion(ZonedDateTime.now(zonaMadrid).toLocalDate());
        tGasto.setHoraOperacion(ZonedDateTime.now(zonaMadrid).toLocalTime());
        transaccionesService.save(tGasto);

        // 2. Calcular premio
        int indiceAleatorio = new Random().nextInt(TABLA_PREMIOS.length);
        Double premioGanado = TABLA_PREMIOS[indiceAleatorio];

        // 3. Registrar el PREMIO si es > 0 (Usamos "ingreso" como tipoMovimiento)
        if (premioGanado > 0) {
            cuenta.setBalance(cuenta.getBalance() + premioGanado);
            Transacciones tPremio = new Transacciones();
            tPremio.setCuenta(cuenta);
            tPremio.setTipoMovimiento("ingreso");
            tPremio.setCantidad(premioGanado);
            tPremio.setFechaOperacion(ZonedDateTime.now(zonaMadrid).toLocalDate());
            tPremio.setHoraOperacion(ZonedDateTime.now(zonaMadrid).toLocalTime());
            transaccionesService.save(tPremio);
        }

        cuentasService.save(cuenta);

        // Preparamos respuesta para evitar el "undefined" en JS
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("indice", indiceAleatorio);
        resultado.put("valor", premioGanado);
        return resultado;
    }
}