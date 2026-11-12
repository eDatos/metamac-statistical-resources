package org.siemac.metamac.statistical.resources.core.audit.mapper;

import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.base.mapper.BaseDo2DtoMapper;
import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;

public interface AuditDo2DtoMapper extends BaseDo2DtoMapper {

    public AuditEventDto auditEventDoToDto(AuditEvent source) throws MetamacException;
}
