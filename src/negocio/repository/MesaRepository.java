package negocio.repository;

import negocio.domain.Mesa;

import java.util.List;
import java.util.Optional;

public interface MesaRepository {

    void createMesa (Mesa mesa);
    void deleteMesa (Mesa mesa);

    int contarMesas (int negocioId);

    Optional<Mesa> getMesaPorNumero (int negocioId, int numero);

    List<Mesa> getMesas (int negocioId);

}
