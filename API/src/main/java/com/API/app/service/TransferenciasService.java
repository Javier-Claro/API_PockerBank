package com.API.app.service;

import com.API.app.model.Transferencias;
import com.API.app.model.Cuentas;
import com.API.app.repository.TransferenciasRepository;
import com.API.app.repository.CuentasRepository;
import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;

@Service
public class TransferenciasService {

	private final TransferenciasRepository transferenciasRepository;
	private final CuentasRepository cuentasRepository;

	public TransferenciasService(TransferenciasRepository transferenciasRepository, CuentasRepository cuentasRepository) {
		this.transferenciasRepository = transferenciasRepository;
		this.cuentasRepository = cuentasRepository;
	}

	/** Devuelve todas las transferencias. */
	public List<Transferencias> findAll() {
        return transferenciasRepository.findAll();
    }

    /** Busca una transferencia por su id. */
    public Optional<Transferencias> findById(@NonNull Long id) {
        return transferenciasRepository.findById(id);
    }

	/** Crea o actualiza una transferencia. */
	public Transferencias save(@NonNull Transferencias t) {
		return transferenciasRepository.save(t);
	}

	/** Crea un movimiento de transferencia (retiro o ingreso). */
	public Transferencias crearMovimientoTransferencia(String cuentaNumero, Double cantidad, String tipoMovimiento, String concepto) {
		Optional<Cuentas> cuenta = cuentasRepository.findByNumeroCuenta(cuentaNumero);

		if (cuenta.isPresent()) {
			Transferencias t = new Transferencias();
			t.setCuenta(cuenta.get());
			t.setCantidad(cantidad);
			t.setTipoMovimiento(tipoMovimiento);
			t.setConcepto(concepto);
			return transferenciasRepository.save(t);
		}
		return null;
	}

	/** Elimina una transferencia por su id. */
	public void deleteById(@NonNull Long id) {
		transferenciasRepository.deleteById(id);
	}

}
