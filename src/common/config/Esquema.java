package common.config;


public final class Esquema {

    private Esquema() {
    }

    public static final String SQL = """
            CREATE TABLE IF NOT EXISTS negocio (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                nombre         VARCHAR_IGNORECASE(40) NOT NULL UNIQUE,
                tiene_mesero   BOOLEAN     NOT NULL DEFAULT FALSE,
                tiene_cocinero BOOLEAN     NOT NULL DEFAULT FALSE,
                creado_en      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT negocio_nombre_ck CHECK (LENGTH(nombre) >= 3)
            );

            CREATE TABLE IF NOT EXISTS mesa (
                id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                negocio_id  BIGINT   NOT NULL,
                numero      SMALLINT NOT NULL,
                CONSTRAINT mesa_negocio_fk FOREIGN KEY (negocio_id) REFERENCES negocio (id) ON DELETE CASCADE,
                CONSTRAINT mesa_numero_ck  CHECK (numero BETWEEN 1 AND 999),
                CONSTRAINT mesa_numero_uq  UNIQUE (negocio_id, numero)
            );

            CREATE TABLE IF NOT EXISTS usuario (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                negocio_id     BIGINT       NOT NULL,
                alias          VARCHAR(20)  NOT NULL,
                clave_hash     VARCHAR(100) NOT NULL,
                rol            VARCHAR(10)  NOT NULL,
                activo         BOOLEAN      NOT NULL DEFAULT TRUE,
                creado_por_id  BIGINT,
                creado_en      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT usuario_negocio_fk  FOREIGN KEY (negocio_id)    REFERENCES negocio (id) ON DELETE CASCADE,
                CONSTRAINT usuario_creador_fk  FOREIGN KEY (creado_por_id) REFERENCES usuario (id) ON DELETE SET NULL,
                CONSTRAINT usuario_alias_uq    UNIQUE (negocio_id, alias),
                CONSTRAINT usuario_alias_ck    CHECK (LENGTH(alias) BETWEEN 3 AND 20),
                CONSTRAINT usuario_rol_ck      CHECK (rol IN ('ADMIN', 'MESERO', 'COCINA')),
                CONSTRAINT usuario_admin_ck    CHECK (rol <> 'ADMIN' OR creado_por_id IS NULL)
            );

            CREATE TABLE IF NOT EXISTS producto (
                id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                negocio_id   BIGINT        NOT NULL,
                titulo       VARCHAR(40)   NOT NULL,
                descripcion  VARCHAR(80)   NOT NULL DEFAULT '',
                precio       NUMERIC(10,2) NOT NULL,
                categoria    VARCHAR(10)   NOT NULL,
                agotado      BOOLEAN       NOT NULL DEFAULT FALSE,
                creado_en    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT producto_negocio_fk    FOREIGN KEY (negocio_id) REFERENCES negocio (id) ON DELETE CASCADE,
                CONSTRAINT producto_titulo_ck     CHECK (LENGTH(titulo) >= 2),
                CONSTRAINT producto_precio_ck     CHECK (precio > 0),
                CONSTRAINT producto_categoria_ck  CHECK (categoria IN ('COMIDA', 'BEBIDA', 'POSTRE'))
            );

            CREATE INDEX IF NOT EXISTS producto_negocio_categoria_idx ON producto (negocio_id, categoria);

            CREATE TABLE IF NOT EXISTS ticket (
                id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                negocio_id        BIGINT        NOT NULL,
                numero            INT           NOT NULL,
                numero_mesa       SMALLINT      NOT NULL,
                mesero_id         BIGINT,
                mesero_alias      VARCHAR(20)   NOT NULL,
                cocinero_id       BIGINT,
                cocinero_alias    VARCHAR(20),
                estado            VARCHAR(12)   NOT NULL DEFAULT 'ESPERA',
                total             NUMERIC(12,2) NOT NULL,
                creado_en         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                terminado_en      TIMESTAMP,
                cancelado_en      TIMESTAMP,
                cancelado_por     VARCHAR(10),
                cancelado_motivo  VARCHAR(200),
                CONSTRAINT ticket_negocio_fk  FOREIGN KEY (negocio_id)  REFERENCES negocio (id) ON DELETE CASCADE,
                CONSTRAINT ticket_mesero_fk   FOREIGN KEY (mesero_id)   REFERENCES usuario (id) ON DELETE SET NULL,
                CONSTRAINT ticket_cocinero_fk FOREIGN KEY (cocinero_id) REFERENCES usuario (id) ON DELETE SET NULL,
                CONSTRAINT ticket_numero_uq   UNIQUE (negocio_id, numero),
                CONSTRAINT ticket_numero_ck   CHECK (numero > 0),
                CONSTRAINT ticket_total_ck    CHECK (total >= 0),
                CONSTRAINT ticket_estado_ck   CHECK (estado IN ('ESPERA', 'PREPARANDO', 'TERMINADO', 'ENTREGADO', 'CANCELADO')),
                CONSTRAINT ticket_cancelado_por_ck CHECK (cancelado_por IN ('MESERO', 'COCINA')),
                CONSTRAINT ticket_cancelacion_ck CHECK (
                    (estado = 'CANCELADO' AND cancelado_en IS NOT NULL AND cancelado_por IS NOT NULL) OR
                    (estado <> 'CANCELADO' AND cancelado_en IS NULL AND cancelado_por IS NULL)
                ),
                CONSTRAINT ticket_terminado_ck CHECK (estado NOT IN ('TERMINADO', 'ENTREGADO') OR terminado_en IS NOT NULL),
                CONSTRAINT ticket_motivo_ck   CHECK (cancelado_por IS NULL OR cancelado_por <> 'COCINA' OR cancelado_motivo IS NOT NULL)
            );

            CREATE INDEX IF NOT EXISTS ticket_negocio_estado_idx ON ticket (negocio_id, estado);

            CREATE INDEX IF NOT EXISTS ticket_mesa_idx ON ticket (negocio_id, numero_mesa);

            CREATE TABLE IF NOT EXISTS ticket_item (
                id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                ticket_id        BIGINT        NOT NULL,
                negocio_id       BIGINT        NOT NULL,
                nombre           VARCHAR(40)   NOT NULL,
                precio_unitario  NUMERIC(10,2) NOT NULL,
                cantidad         SMALLINT      NOT NULL,
                CONSTRAINT item_ticket_fk    FOREIGN KEY (ticket_id)  REFERENCES ticket (id)  ON DELETE CASCADE,
                CONSTRAINT item_negocio_fk   FOREIGN KEY (negocio_id) REFERENCES negocio (id) ON DELETE CASCADE,
                CONSTRAINT item_precio_ck    CHECK (precio_unitario >= 0),
                CONSTRAINT item_cantidad_ck  CHECK (cantidad BETWEEN 1 AND 99)
            );

            CREATE INDEX IF NOT EXISTS ticket_item_ticket_idx ON ticket_item (ticket_id);
            """;

}
