-- --------------------------------------------------------------------------------------------------
-- EDATOS-5969 - Eliminar los datos de una version de dataset
--
-- Crea la tabla generica de eventos de auditoria (tipo de evento, recurso afectado, operacion, usuario, fecha
-- y justificacion opcional). El primer tipo de evento es DATASET_VERSION_DATA_DELETED (borrado de los
-- datos de una version).
-- --------------------------------------------------------------------------------------------------

CREATE sequence SEQ_AUDIT_EVENT;

CREATE TABLE TB_AUDIT_EVENT (
	ID BIGINT NOT NULL,
	EVENT_TYPE VARCHAR(255) NOT NULL,
	RESOURCE_URN VARCHAR(4000),
	STATISTICAL_OPERATION_URN VARCHAR(4000),
	PRINCIPAL VARCHAR(255) NOT NULL,
	EVENT_DATE_TZ VARCHAR(50) NOT NULL,
	EVENT_DATE TIMESTAMP NOT NULL,
	VERSION BIGINT NOT NULL,
	JUSTIFICATION_FK BIGINT,
	CONSTRAINT PK_TB_AUDIT_EVENT PRIMARY KEY (ID)
);

ALTER TABLE TB_AUDIT_EVENT ADD CONSTRAINT UQ_TB_AUDIT_EVENT UNIQUE (ID);

ALTER TABLE TB_AUDIT_EVENT ADD CONSTRAINT FK_TB_AUDIT_EVENT_JUSTIFICATION_FK FOREIGN KEY (JUSTIFICATION_FK) REFERENCES TB_INTERNATIONAL_STRINGS (ID);
