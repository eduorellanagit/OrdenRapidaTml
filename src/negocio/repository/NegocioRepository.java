package negocio.repository;

import negocio.domain.Negocio;

import java.util.Optional;

public interface NegocioRepository {

    void createNegocio (Negocio negocio);
    void deleteNegocio (Negocio negocio);
    void updateNegocio (Negocio negocio);

    Optional<Negocio> getNegocioPorId (int id);
    Optional<Negocio> getNegocioPorNombre (String nombre);

}
